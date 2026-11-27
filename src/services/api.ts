import { ChatMessage, CookingGuide, Recipe } from '../types/cookly';
import { normalizeMealDbRecipe, RawMealDbMeal } from '../utils/recipeLogic';
import { getAuthBearerToken } from './firebase';

async function buildHeaders(): Promise<HeadersInit> {
  const token = await getAuthBearerToken();
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
  };
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  return headers;
}

export async function generateAiCookingGuide(params: {
  recipe: Recipe;
  dietaryPreference?: string;
}): Promise<CookingGuide> {
  const headers = await buildHeaders();
  const resp = await fetch('/api/cooking-guide', {
    method: 'POST',
    headers,
    body: JSON.stringify({
      recipeName: params.recipe.title,
      ingredients: params.recipe.ingredients.map((i) => ({ name: i.name, quantity: i.quantity })),
      servings: params.recipe.servings,
      dietaryPreference: params.dietaryPreference,
    }),
  });

  const data = await resp.json();
  if (!resp.ok) {
    throw new Error(data.error || 'Failed to generate AI cooking guide.');
  }
  return data as CookingGuide;
}

export async function sendCooklyChatMessage(params: {
  message: string;
  history: ChatMessage[];
  recipe?: Recipe | null;
  userName?: string;
}): Promise<string> {
  const headers = await buildHeaders();
  const resp = await fetch('/api/chat', {
    method: 'POST',
    headers,
    body: JSON.stringify({
      message: params.message,
      history: params.history.map((m) => ({ role: m.role, text: m.text })),
      userName: params.userName,
      recipeContext: params.recipe
        ? {
            title: params.recipe.title,
            category: params.recipe.category,
            prepTimeMinutes: params.recipe.prepTimeMinutes,
            cookTimeMinutes: params.recipe.cookTimeMinutes,
            servings: params.recipe.servings,
            ingredients: params.recipe.ingredients.map((i) => ({ name: i.name, quantity: i.quantity })),
          }
        : undefined,
    }),
  });

  const data = await resp.json();
  if (!resp.ok) {
    throw new Error(data.error || 'Cookly AI could not respond.');
  }
  return String(data.reply || '');
}

export async function searchMealDbRecipes(query: string): Promise<Recipe[]> {
  if (!query.trim()) return [];
  const resp = await fetch(`/api/mealdb/search?q=${encodeURIComponent(query.trim())}`);
  if (!resp.ok) return [];
  const data = (await resp.json()) as { meals?: RawMealDbMeal[] | null };
  if (!Array.isArray(data.meals)) return [];
  return data.meals.slice(0, 8).map(normalizeMealDbRecipe);
}
