export type DifficultyLevel = 'Easy' | 'Medium' | 'Chef Level';

export interface Ingredient {
  name: string;
  quantity: string;
  icon: string;
}

export interface CookingStep {
  stepNumber: number;
  title: string;
  instruction: string;
  estimatedMinutes: number;
  temperatureTip?: string;
  imageUrl?: string;
}

export interface Recipe {
  id: string;
  title: string;
  description: string;
  category: string;
  cuisine: string;
  imageUrl: string;
  prepTimeMinutes: number;
  cookTimeMinutes: number;
  difficulty: DifficultyLevel;
  servings: number;
  tags: string[];
  section?: 'popular' | 'trending' | 'quick' | 'recommended';
  ingredients: Ingredient[];
  steps: CookingStep[];
}

export interface CookingGuide {
  prepSummary: string;
  prepTimeMinutes: number;
  cookTimeMinutes: number;
  steps: CookingStep[];
  tips: string[];
  substitutions: Array<{
    original: string;
    substitute: string;
    note?: string;
  }>;
}

export interface ChatMessage {
  id: string;
  role: 'user' | 'assistant';
  text: string;
  timestampLabel: string;
}

export interface UserProfile {
  uid: string;
  email: string;
  displayName: string;
  avatarUrl: string;
  onboardingCompleted: boolean;
  aiGuidesCooked: number;
  memberSince: string;
}

export type ScreenName =
  | 'auth-landing'
  | 'login'
  | 'register'
  | 'welcome'
  | 'home'
  | 'search'
  | 'recipe-details'
  | 'cooking-instructions'
  | 'ai-chat'
  | 'saved'
  | 'account';
