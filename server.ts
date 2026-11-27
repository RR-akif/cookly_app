import 'dotenv/config';
import express, { type Request, type Response, type NextFunction } from 'express';
import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';
import { GoogleGenAI, Type } from '@google/genai';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const PORT = Number(process.env.PORT) || 3000;

// Load public Firebase config to verify Firebase ID tokens via Identity Toolkit (no Admin IAM needed on Spark plan)
let firebaseWebApiKey = '';
try {
  const cfgPath = path.resolve(__dirname, 'firebase-applet-config.json');
  if (fs.existsSync(cfgPath)) {
    const cfg = JSON.parse(fs.readFileSync(cfgPath, 'utf-8'));
    firebaseWebApiKey = cfg.apiKey || '';
  }
} catch {
  // Handled gracefully
}

// Initialize Gemini client strictly on the server
function getGeminiClient(): GoogleGenAI {
  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey || apiKey === 'MY_GEMINI_API_KEY') {
    throw new Error('GEMINI_API_KEY is not configured on the server.');
  }
  return new GoogleGenAI({
    apiKey,
    httpOptions: {
      headers: {
        'User-Agent': 'aistudio-build',
      },
    },
  });
}

// Simple sliding-window in-memory rate limiter for AI endpoints
const rateLimitMap = new Map<string, { count: number; resetAt: number }>();
function rateLimit(req: Request, res: Response, next: NextFunction) {
  const key = req.ip || 'anonymous';
  const now = Date.now();
  const windowMs = 60_000;
  const maxRequests = 30;
  const entry = rateLimitMap.get(key);
  if (!entry || now > entry.resetAt) {
    rateLimitMap.set(key, { count: 1, resetAt: now + windowMs });
    return next();
  }
  if (entry.count >= maxRequests) {
    return res.status(429).json({ error: 'Too many requests. Please wait a minute and try again.' });
  }
  entry.count += 1;
  return next();
}

// Optional/strict Firebase ID token verification helper using Firebase Auth REST lookup
async function verifyFirebaseBearerToken(req: Request): Promise<{ uid?: string; email?: string } | null> {
  const authHeader = req.headers.authorization;
  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return null;
  }
  const idToken = authHeader.slice('Bearer '.length).trim();
  if (!idToken || !firebaseWebApiKey) {
    return null;
  }
  try {
    const resp = await fetch(
      `https://identitytoolkit.googleapis.com/v1/accounts:lookup?key=${encodeURIComponent(firebaseWebApiKey)}`,
      {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ idToken }),
      }
    );
    if (!resp.ok) return null;
    const data = (await resp.json()) as { users?: Array<{ localId?: string; email?: string }> };
    const user = data.users?.[0];
    if (!user?.localId) return null;
    return { uid: user.localId, email: user.email };
  } catch {
    return null;
  }
}

// Retry wrapper for transient Gemini errors
async function withRetry<T>(fn: () => Promise<T>, retries = 2): Promise<T> {
  let lastError: unknown;
  for (let i = 0; i <= retries; i++) {
    try {
      return await fn();
    } catch (err) {
      lastError = err;
      if (i < retries) {
        await new Promise((r) => setTimeout(r, 400 * (i + 1)));
      }
    }
  }
  throw lastError;
}

const app = express();
app.use(express.json({ limit: '1mb' }));
app.use('/api', (req, res, next) => {
  res.setHeader('Access-Control-Allow-Origin', '*');
  res.setHeader('Access-Control-Allow-Methods', 'GET, POST, OPTIONS');
  res.setHeader('Access-Control-Allow-Headers', 'Content-Type, Authorization');
  if (req.method === 'OPTIONS') {
    return res.sendStatus(204);
  }
  return next();
});

// Health check
app.get('/api/health', (_req: Request, res: Response) => {
  res.json({ ok: true, service: 'cookly-api', timestamp: new Date().toISOString() });
});

// Live TheMealDB proxy + enrichment endpoint
app.get('/api/mealdb/search', async (req: Request, res: Response) => {
  try {
    const q = String(req.query.q || '').trim();
    const category = String(req.query.category || '').trim();

    if (category && !q) {
      const url = `https://www.themealdb.com/api/json/v1/1/filter.php?c=${encodeURIComponent(category)}`;
      const upstream = await fetch(url, { signal: AbortSignal.timeout(6000) });
      if (!upstream.ok) {
        return res.status(502).json({ error: 'Upstream recipe service returned an error.' });
      }
      const data = await upstream.json();
      return res.json(data);
    }

    const url = `https://www.themealdb.com/api/json/v1/1/search.php?s=${encodeURIComponent(q)}`;
    const upstream = await fetch(url, { signal: AbortSignal.timeout(6000) });
    if (!upstream.ok) {
      return res.status(502).json({ error: 'Upstream recipe service returned an error.' });
    }
    const data = await upstream.json();
    return res.json(data);
  } catch (err) {
    const message = err instanceof Error ? err.message : 'Failed to reach TheMealDB.';
    return res.status(502).json({ error: message });
  }
});

app.get('/api/mealdb/lookup/:id', async (req: Request, res: Response) => {
  try {
    const id = String(req.params.id || '').replace(/[^a-zA-Z0-9_-]/g, '');
    if (!id) return res.status(400).json({ error: 'Invalid meal ID' });
    const url = `https://www.themealdb.com/api/json/v1/1/lookup.php?i=${encodeURIComponent(id)}`;
    const upstream = await fetch(url, { signal: AbortSignal.timeout(6000) });
    if (!upstream.ok) {
      return res.status(502).json({ error: 'Upstream recipe lookup failed.' });
    }
    const data = await upstream.json();
    return res.json(data);
  } catch (err) {
    const message = err instanceof Error ? err.message : 'Failed to lookup recipe.';
    return res.status(502).json({ error: message });
  }
});

// Structured AI Cooking Guide Generation via Gemini
app.post('/api/cooking-guide', rateLimit, async (req: Request, res: Response) => {
  try {
    if (req.headers.authorization) {
      const verified = await verifyFirebaseBearerToken(req);
      if (!verified) {
        return res.status(401).json({ error: 'Invalid or expired Firebase ID token.' });
      }
    }

    const { recipeName, ingredients, servings, dietaryPreference } = req.body as {
      recipeName?: string;
      ingredients?: Array<{ name: string; quantity: string }>;
      servings?: number;
      dietaryPreference?: string;
    };

    if (!recipeName || typeof recipeName !== 'string' || recipeName.trim().length === 0) {
      return res.status(400).json({ error: 'recipeName is required.' });
    }
    if (!Array.isArray(ingredients) || ingredients.length === 0) {
      return res.status(400).json({ error: 'ingredients list is required.' });
    }

    const ai = getGeminiClient();
    const ingredientLines = ingredients
      .slice(0, 40)
      .map((i) => `- ${String(i.name).slice(0, 100)} (${String(i.quantity).slice(0, 40)})`)
      .join('\n');

    const prompt = `Create a clear, structured step-by-step cooking guide for "${recipeName.trim()}" serving ${Number(servings) || 4} people.
${dietaryPreference ? `Dietary preference / note: ${dietaryPreference.trim()}\n` : ''}Available ingredients:
${ingredientLines}

Provide preparation notes, numbered cooking steps (4 to 6 concise, practical steps), estimated minutes per step, temperature guidance where relevant, helpful chef tips, and practical ingredient substitutions.`;

    const response = await withRetry(() =>
      ai.models.generateContent({
        model: 'gemini-4-hydrogen',
        contents: prompt,
        config: {
          systemInstruction:
            'You are Cookly AI, an approachable culinary instructor. Return clean, accurate JSON strictly matching the requested schema. Include exact temperatures and realistic cooking times.',
          responseMimeType: 'application/json',
          responseSchema: {
            type: Type.OBJECT,
            properties: {
              prepSummary: { type: Type.STRING, description: 'Concise preparation overview before turning on heat.' },
              prepTimeMinutes: { type: Type.INTEGER },
              cookTimeMinutes: { type: Type.INTEGER },
              steps: {
                type: Type.ARRAY,
                items: {
                  type: Type.OBJECT,
                  properties: {
                    stepNumber: { type: Type.INTEGER },
                    title: { type: Type.STRING },
                    instruction: { type: Type.STRING },
                    estimatedMinutes: { type: Type.INTEGER },
                    temperatureTip: { type: Type.STRING },
                  },
                  required: ['stepNumber', 'title', 'instruction', 'estimatedMinutes'],
                },
              },
              tips: {
                type: Type.ARRAY,
                items: { type: Type.STRING },
              },
              substitutions: {
                type: Type.ARRAY,
                items: {
                  type: Type.OBJECT,
                  properties: {
                    original: { type: Type.STRING },
                    substitute: { type: Type.STRING },
                    note: { type: Type.STRING },
                  },
                  required: ['original', 'substitute'],
                },
              },
            },
            required: ['prepSummary', 'prepTimeMinutes', 'cookTimeMinutes', 'steps', 'tips', 'substitutions'],
          },
        },
      })
    );

    const rawText = (response.text ?? '').trim();
    if (!rawText) {
      return res.status(502).json({ error: 'Gemini returned an empty cooking guide response.' });
    }

    const parsed = JSON.parse(rawText);
    return res.json(parsed);
  } catch (err) {
    const message = err instanceof Error ? err.message : 'Failed to generate AI cooking guide.';
    return res.status(500).json({ error: message });
  }
});

// Context-Aware Cookly AI Chat via Gemini
app.post('/api/chat', rateLimit, async (req: Request, res: Response) => {
  try {
    if (req.headers.authorization) {
      const verified = await verifyFirebaseBearerToken(req);
      if (!verified) {
        return res.status(401).json({ error: 'Invalid or expired Firebase ID token.' });
      }
    }

    const { message, history, recipeContext, userName } = req.body as {
      message?: string;
      history?: Array<{ role: 'user' | 'assistant'; text: string }>;
      recipeContext?: {
        title?: string;
        category?: string;
        prepTimeMinutes?: number;
        cookTimeMinutes?: number;
        servings?: number;
        ingredients?: Array<{ name: string; quantity: string }>;
      };
      userName?: string;
    };

    if (!message || typeof message !== 'string' || message.trim().length === 0) {
      return res.status(400).json({ error: 'Message text is required.' });
    }
    if (message.length > 2000) {
      return res.status(400).json({ error: 'Message is too long (max 2000 characters).' });
    }

    const ai = getGeminiClient();

    const recipeSummary = recipeContext?.title
      ? `Active Recipe: ${recipeContext.title} (${recipeContext.category || 'Global Cuisine'}, ${recipeContext.servings || 4} servings, ${recipeContext.prepTimeMinutes || 15}m prep, ${recipeContext.cookTimeMinutes || 20}m cook).
Ingredients: ${(recipeContext.ingredients || []).map((i) => `${i.name} (${i.quantity})`).join(', ')}.`
      : 'No specific recipe selected — answer general culinary and cooking questions.';

    const conversationHistory = Array.isArray(history)
      ? history
          .slice(-10)
          .map((m) => `${m.role === 'user' ? 'User' : 'Cookly AI'}: ${String(m.text).slice(0, 1000)}`)
          .join('\n')
      : '';

    const fullPrompt = `${conversationHistory ? `Previous conversation:\n${conversationHistory}\n\n` : ''}User question: ${message.trim()}`;

    const response = await withRetry(() =>
      ai.models.generateContent({
        model: 'gemini-4-hydrogen',
        contents: fullPrompt,
        config: {
          systemInstruction: `You are Cookly AI, a warm, knowledgeable personal kitchen assistant helping ${userName || 'the cook'}.
${recipeSummary}
Give practical, concise, delicious culinary answers (2–4 sentences or a brief bullet list). Include exact measurements, heat levels, or swap ratios when asked about substitutions, spice adjustments, or equipment alternatives.`,
        },
      })
    );

    const reply = (response.text ?? '').trim();
    if (!reply) {
      return res.status(502).json({ error: 'Cookly AI returned an empty reply.' });
    }

    return res.json({ reply });
  } catch (err) {
    const message = err instanceof Error ? err.message : 'Cookly AI request failed.';
    return res.status(500).json({ error: message });
  }
});

app.all('/api/*', (_req: Request, res: Response) => {
  res.status(404).json({ error: 'API endpoint not found.' });
});

async function startServer() {
  if (process.env.NODE_ENV === 'production') {
    app.use('/src/assets/images', express.static(path.resolve(__dirname, 'src/assets/images')));
    const distPath = path.resolve(__dirname, 'dist');
    app.use(express.static(distPath));
    app.get('*', (_req, res) => {
      res.sendFile(path.join(distPath, 'index.html'));
    });
  } else {
    const { createServer: createViteServer } = await import('vite');
    const vite = await createViteServer({
      server: {
        middlewareMode: true,
        hmr: process.env.DISABLE_HMR !== 'true',
      },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  }

  app.listen(PORT, '0.0.0.0', () => {
    console.log(`Cookly server listening on http://0.0.0.0:${PORT}`);
  });
}

startServer().catch((err) => {
  console.error('Failed to start Cookly server:', err);
  process.exit(1);
});
