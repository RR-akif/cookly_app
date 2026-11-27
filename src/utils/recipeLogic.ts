import { Recipe } from '../types/cookly';

export interface SearchFilterOptions {
  query: string;
  category?: string | null;
  tag?: string | null;
}

export function filterRecipes(recipes: Recipe[], options: SearchFilterOptions): Recipe[] {
  const normalizedQuery = options.query.trim().toLowerCase();
  const normalizedCategory = options.category?.trim().toLowerCase() || '';
  const normalizedTag = options.tag?.trim().toLowerCase() || '';

  return recipes.filter((recipe) => {
    if (normalizedCategory) {
      const catMatch =
        recipe.category.toLowerCase() === normalizedCategory ||
        recipe.cuisine.toLowerCase() === normalizedCategory ||
        recipe.tags.some((t) => t.toLowerCase() === normalizedCategory);
      if (!catMatch) return false;
    }

    if (normalizedTag) {
      const tagMatch =
        recipe.tags.some((t) => t.toLowerCase() === normalizedTag) ||
        (normalizedTag === '30-minute dinners' && recipe.prepTimeMinutes + recipe.cookTimeMinutes <= 30);
      if (!tagMatch) return false;
    }

    if (!normalizedQuery) return true;

    const inTitle = recipe.title.toLowerCase().includes(normalizedQuery);
    const inCategory = recipe.category.toLowerCase().includes(normalizedQuery);
    const inCuisine = recipe.cuisine.toLowerCase().includes(normalizedQuery);
    const inDescription = recipe.description.toLowerCase().includes(normalizedQuery);
    const inIngredients = recipe.ingredients.some((i) => i.name.toLowerCase().includes(normalizedQuery));
    const inTags = recipe.tags.some((t) => t.toLowerCase().includes(normalizedQuery));

    return inTitle || inCategory || inCuisine || inDescription || inIngredients || inTags;
  });
}

export function validateEmail(email: string): string | null {
  const trimmed = email.trim();
  if (!trimmed || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(trimmed)) {
    return 'Please enter a valid email address.';
  }
  return null;
}

export function validatePassword(password: string): string | null {
  if (!password || password.length < 8) {
    return 'Password must be at least 8 characters.';
  }
  if (!/\d/.test(password)) {
    return 'Password must include at least one number.';
  }
  return null;
}

export function validateConfirmPassword(password: string, confirm: string): string | null {
  if (!confirm || password !== confirm) {
    return 'Passwords do not match.';
  }
  return null;
}

export function computeCookingProgress(currentStep: number, totalSteps: number) {
  const safeTotal = Math.max(1, totalSteps);
  const clampedStep = Math.min(Math.max(1, currentStep), safeTotal);
  const percent = Math.round((clampedStep / safeTotal) * 100);
  return {
    step: clampedStep,
    total: safeTotal,
    percent,
    isFirst: clampedStep === 1,
    isLast: clampedStep === safeTotal,
  };
}

export function toggleIngredientInList(selected: string[], ingredientName: string): string[] {
  if (selected.includes(ingredientName)) {
    return selected.filter((item) => item !== ingredientName);
  }
  return [...selected, ingredientName];
}

export function getGreetingByHour(hour: number): string {
  if (hour < 12) return 'Good morning';
  if (hour < 17) return 'Good afternoon';
  return 'Good evening';
}

export interface RawMealDbMeal {
  idMeal: string;
  strMeal: string;
  strCategory?: string;
  strArea?: string;
  strInstructions?: string;
  strMealThumb?: string;
  [key: string]: unknown;
}

export function normalizeMealDbRecipe(meal: RawMealDbMeal): Recipe {
  const ingredients = [];
  for (let i = 1; i <= 20; i++) {
    const ing = String(meal[`strIngredient${i}`] ?? '').trim();
    const measure = String(meal[`strMeasure${i}`] ?? '').trim();
    if (ing) {
      ingredients.push({
        name: ing,
        quantity: measure || 'to taste',
        icon: i % 2 === 0 ? 'eco' : 'nutrition',
      });
    }
  }

  const rawInstructions = String(meal.strInstructions ?? '')
    .split(/\r?\n/)
    .map((line) => line.trim())
    .filter((line) => line.length > 10);

  const steps =
    rawInstructions.length > 0
      ? rawInstructions.slice(0, 8).map((text, idx) => ({
          stepNumber: idx + 1,
          title: `Step ${idx + 1}`,
          instruction: text,
          estimatedMinutes: 6,
        }))
      : [
          {
            stepNumber: 1,
            title: 'Prepare ingredients & cook',
            instruction: 'Gather all listed ingredients and simmer over medium heat until tender and aromatic.',
            estimatedMinutes: 20,
          },
        ];

  return {
    id: `mealdb-${meal.idMeal}`,
    title: meal.strMeal,
    description: `${meal.strArea || 'Global'} ${meal.strCategory || 'Specialty'} prepared fresh with authentic pantry spices.`,
    category: meal.strCategory || 'Global Cuisine',
    cuisine: meal.strArea || 'International',
    imageUrl: meal.strMealThumb || '',
    prepTimeMinutes: 15,
    cookTimeMinutes: Math.max(15, steps.length * 5),
    difficulty: steps.length > 5 ? 'Medium' : 'Easy',
    servings: 4,
    tags: [meal.strArea || 'Global', meal.strCategory || 'Dinner'].filter(Boolean),
    ingredients,
    steps,
  };
}
