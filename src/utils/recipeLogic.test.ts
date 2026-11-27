import test from 'node:test';
import assert from 'node:assert/strict';
import { CURATED_RECIPES } from '../data/recipes';
import {
  computeCookingProgress,
  filterRecipes,
  getGreetingByHour,
  normalizeMealDbRecipe,
  toggleIngredientInList,
  validateConfirmPassword,
  validateEmail,
  validatePassword,
} from './recipeLogic';

test('filterRecipes supports case-insensitive partial title and ingredient queries', () => {
  const byTitle = filterRecipes(CURATED_RECIPES, { query: 'chicken' });
  assert.ok(byTitle.some((r) => r.id === 'velvety-butter-chicken'));
  assert.ok(byTitle.some((r) => r.id === 'chipotle-street-tacos'));

  const byIngredient = filterRecipes(CURATED_RECIPES, { query: 'basmati' });
  assert.equal(byIngredient.length, 1);
  assert.equal(byIngredient[0].id, 'dhakai-kacchi-biryani');
});

test('filterRecipes filters accurately by category and quick tag', () => {
  const mexican = filterRecipes(CURATED_RECIPES, { query: '', category: 'Mexican' });
  assert.equal(mexican.length, 1);
  assert.equal(mexican[0].id, 'chipotle-street-tacos');

  const quick = filterRecipes(CURATED_RECIPES, { query: '', tag: '30-minute dinners' });
  assert.ok(quick.length >= 4);
  assert.ok(quick.every((r) => r.prepTimeMinutes + r.cookTimeMinutes <= 30 || r.tags.includes('30-minute dinners')));
});

test('auth form validators enforce email, password strength, and confirmation', () => {
  assert.equal(validateEmail('maya.lin@cookly.app'), null);
  assert.ok(validateEmail('invalid-email') !== null);

  assert.equal(validatePassword('secret123'), null);
  assert.ok(validatePassword('short1') !== null);
  assert.ok(validatePassword('nonumberhere') !== null);

  assert.equal(validateConfirmPassword('secret123', 'secret123'), null);
  assert.ok(validateConfirmPassword('secret123', 'mismatch') !== null);
});

test('computeCookingProgress calculates step bounds and percentages cleanly', () => {
  assert.deepEqual(computeCookingProgress(1, 4), {
    step: 1,
    total: 4,
    percent: 25,
    isFirst: true,
    isLast: false,
  });

  assert.deepEqual(computeCookingProgress(4, 4), {
    step: 4,
    total: 4,
    percent: 100,
    isFirst: false,
    isLast: true,
  });

  assert.equal(computeCookingProgress(10, 4).step, 4);
});

test('toggleIngredientInList adds and removes ingredients immutably', () => {
  const initial = ['Boneless chicken thighs'];
  const added = toggleIngredientInList(initial, 'Heavy cream');
  assert.deepEqual(added, ['Boneless chicken thighs', 'Heavy cream']);
  assert.deepEqual(initial, ['Boneless chicken thighs']);

  const removed = toggleIngredientInList(added, 'Boneless chicken thighs');
  assert.deepEqual(removed, ['Heavy cream']);
});

test('getGreetingByHour returns time-appropriate greeting', () => {
  assert.equal(getGreetingByHour(9), 'Good morning');
  assert.equal(getGreetingByHour(14), 'Good afternoon');
  assert.equal(getGreetingByHour(20), 'Good evening');
});

test('normalizeMealDbRecipe transforms raw TheMealDB payload into typed Recipe', () => {
  const normalized = normalizeMealDbRecipe({
    idMeal: '52772',
    strMeal: 'Teriyaki Chicken Casserole',
    strCategory: 'Chicken',
    strArea: 'Japanese',
    strMealThumb: 'https://example.com/meal.jpg',
    strInstructions: 'Preheat oven to 350F.\r\nCombine soy sauce and ginger in a pan.',
    strIngredient1: 'soy sauce',
    strMeasure1: '3/4 cup',
    strIngredient2: 'ginger',
    strMeasure2: '1 tsp',
  });

  assert.equal(normalized.id, 'mealdb-52772');
  assert.equal(normalized.title, 'Teriyaki Chicken Casserole');
  assert.equal(normalized.ingredients.length, 2);
  assert.equal(normalized.steps.length, 2);
});
