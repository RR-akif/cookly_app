import React from 'react';
import {
  ALL_CATEGORIES,
  FEATURED_VISUAL_CATEGORIES,
  REMAINING_CATEGORIES,
  STITCH_IMAGES,
} from '../data/recipes';
import { Recipe, UserProfile } from '../types/cookly';
import { getGreetingByHour } from '../utils/recipeLogic';
import { SafeImage } from './SafeImage';

interface HomeDiscoveryProps {
  user: UserProfile;
  recipes: Recipe[];
  onOpenSearch: (initialCategory?: string) => void;
  onSelectRecipe: (recipe: Recipe) => void;
  onOpenAccount: () => void;
}

export const HomeDiscoveryScreen: React.FC<HomeDiscoveryProps> = ({
  user,
  recipes,
  onOpenSearch,
  onSelectRecipe,
  onOpenAccount,
}) => {
  const greeting = getGreetingByHour(new Date().getHours());
  const firstName = user.displayName.split(' ')[0] || 'Maya';

  const popularRecipes = recipes.filter((r) => r.section === 'popular');
  const trendingRecipes = recipes.filter((r) => r.section === 'trending');
  const quickRecipes = recipes.filter((r) => r.section === 'quick');
  const recommendedRecipes = recipes.filter((r) => r.section === 'recommended');

  return (
    <div className="flex-1 flex flex-col">
      {/* Mobile Top Greeting & Avatar Header */}
      <header className="md:hidden sticky top-0 z-20 bg-light-surface/95 backdrop-blur-md px-xl pt-xl pb-md flex flex-col gap-md border-b border-light-outline-variant/30">
        <div className="flex items-center justify-between">
          <div className="flex flex-col">
            <span className="font-label text-label-md text-light-secondary">
              {greeting}, {firstName}
            </span>
            <h1 className="font-headline text-headline-lg-mobile text-light-on-surface">
              What are we cooking?
            </h1>
          </div>
          <button
            type="button"
            onClick={onOpenAccount}
            aria-label="Open account profile"
            className="shrink-0 rounded-full cursor-pointer"
          >
            <SafeImage
              src={user.avatarUrl || STITCH_IMAGES.avatarMaya}
              alt={`${user.displayName} profile`}
              className="w-11 h-11 rounded-full object-cover border-2 border-light-primary-container shadow-sm"
            />
          </button>
        </div>

        <button
          type="button"
          onClick={() => onOpenSearch()}
          className="flex items-center gap-md w-full rounded-full bg-light-surface-container-lowest border border-light-outline-variant/80 px-lg py-md shadow-[0_2px_10px_-2px_rgba(27,28,26,0.05)] hover:border-light-primary transition-colors text-left cursor-pointer"
        >
          <span className="material-symbols-outlined text-[20px] text-light-primary" aria-hidden="true">
            search
          </span>
          <span className="font-body text-body-md text-light-on-surface-variant flex-1">
            Search recipes, ingredients, cuisines...
          </span>
          <span className="material-symbols-outlined text-[18px] text-light-secondary" aria-hidden="true">
            auto_awesome
          </span>
        </button>
      </header>

      {/* Desktop Intro & Search Row */}
      <div className="hidden md:flex items-end justify-between gap-2xl px-2xl pt-2xl pb-md max-w-6xl w-full mx-auto">
        <div className="flex flex-col gap-xs">
          <span className="font-label text-label-md text-light-secondary">
            {greeting}, {firstName}
          </span>
          <h1 className="font-headline text-headline-lg text-light-on-surface">
            What are we cooking?
          </h1>
        </div>
        <button
          type="button"
          onClick={() => onOpenSearch()}
          className="flex items-center gap-md w-full md:w-[380px] shrink-0 rounded-full bg-light-surface-container-lowest border border-light-outline-variant/80 px-lg py-md shadow-[0_2px_10px_-2px_rgba(27,28,26,0.05)] hover:border-light-primary transition-colors text-left cursor-pointer"
        >
          <span className="material-symbols-outlined text-[20px] text-light-primary" aria-hidden="true">
            search
          </span>
          <span className="font-body text-body-md text-light-on-surface-variant flex-1 truncate">
            Search recipes, ingredients, cuisines...
          </span>
          <span className="material-symbols-outlined text-[18px] text-light-secondary shrink-0" aria-hidden="true">
            auto_awesome
          </span>
        </button>
      </div>

      {/* Main Discovery Feed */}
      <main className="flex-1 flex flex-col gap-2xl px-xl md:px-2xl py-xl max-w-6xl w-full mx-auto">
        {/* Food Categories */}
        <section className="flex flex-col gap-md">
          <div className="flex items-center justify-between">
            <h2 className="font-headline text-headline-md text-light-on-surface">Food Categories</h2>
            <span className="font-label text-label-md text-light-primary tabular-nums">
              {ALL_CATEGORIES.length} cuisines
            </span>
          </div>

          <div className="flex md:grid md:grid-cols-6 gap-md overflow-x-auto no-scrollbar pb-xs -mx-xl px-xl md:mx-0 md:px-0">
            {FEATURED_VISUAL_CATEGORIES.map((cat) => (
              <button
                key={cat.name}
                type="button"
                onClick={() => onOpenSearch(cat.name)}
                className="shrink-0 w-24 md:w-full flex flex-col items-center gap-xs group cursor-pointer"
              >
                <SafeImage
                  src={cat.imageUrl}
                  alt={cat.name}
                  className="w-20 h-20 md:w-full md:h-24 rounded-xl object-cover shadow-sm group-hover:scale-[1.03] transition-transform"
                />
                <span className="font-label text-label-md text-light-on-surface text-center leading-tight">
                  {cat.name}
                </span>
              </button>
            ))}
          </div>

          <div className="flex flex-wrap gap-sm">
            {REMAINING_CATEGORIES.map((cat) => (
              <button
                key={cat}
                type="button"
                onClick={() => onOpenSearch(cat)}
                className="px-md py-xs rounded-full bg-light-surface-container-low text-light-on-surface font-label text-label-md border border-light-outline-variant/50 hover:border-light-primary hover:bg-light-primary-container/40 transition-colors whitespace-nowrap cursor-pointer"
              >
                {cat}
              </button>
            ))}
          </div>
        </section>

        {/* Popular Recipes */}
        <section className="flex flex-col gap-md">
          <div className="flex items-center justify-between">
            <h2 className="font-headline text-headline-md text-light-on-surface">Popular Recipes</h2>
            <button
              type="button"
              onClick={() => onOpenSearch()}
              className="font-label text-label-md text-light-primary hover:underline cursor-pointer"
            >
              See all
            </button>
          </div>
          <div className="flex md:grid md:grid-cols-2 lg:grid-cols-3 gap-lg overflow-x-auto no-scrollbar pb-xs -mx-xl px-xl md:mx-0 md:px-0">
            {popularRecipes.map((recipe) => (
              <button
                key={recipe.id}
                type="button"
                onClick={() => onSelectRecipe(recipe)}
                className="shrink-0 w-64 md:w-full rounded-xl bg-light-surface-container-lowest overflow-hidden shadow-[0_4px_20px_-2px_rgba(27,28,26,0.06)] flex flex-col text-left hover:shadow-md transition-shadow cursor-pointer"
              >
                <SafeImage
                  src={recipe.imageUrl}
                  alt={recipe.title}
                  className="w-full h-40 md:h-48 object-cover"
                />
                <div className="p-lg flex flex-col gap-xs w-full">
                  <div className="flex items-center justify-between gap-sm">
                    <span className="font-label text-label-md text-light-secondary">{recipe.category}</span>
                    <span className="font-mono text-mono-md text-light-on-surface-variant tabular-nums">
                      {recipe.prepTimeMinutes + recipe.cookTimeMinutes} min
                    </span>
                  </div>
                  <h3 className="font-title text-title-md text-light-on-surface">{recipe.title}</h3>
                  <p className="font-body text-body-sm text-light-on-surface-variant tabular-nums">
                    {recipe.difficulty} · {recipe.servings} servings
                  </p>
                </div>
              </button>
            ))}
          </div>
        </section>

        {/* Trending Recipes */}
        <section className="flex flex-col gap-md">
          <div className="flex items-center justify-between">
            <h2 className="font-headline text-headline-md text-light-on-surface">Trending Recipes</h2>
            <span className="inline-flex items-center gap-xs px-sm py-xs rounded-full bg-accent-soft text-light-secondary font-label text-label-md">
              <span className="material-symbols-outlined text-[14px]" aria-hidden="true">
                trending_up
              </span>
              <span>This week</span>
            </span>
          </div>
          <div className="grid grid-cols-2 md:grid-cols-3 gap-md md:gap-lg items-stretch">
            {trendingRecipes.map((recipe) => (
              <button
                key={recipe.id}
                type="button"
                onClick={() => onSelectRecipe(recipe)}
                className="rounded-xl bg-light-surface-container-lowest overflow-hidden shadow-[0_4px_20px_-2px_rgba(27,28,26,0.06)] flex flex-col h-full text-left hover:shadow-md transition-shadow cursor-pointer"
              >
                <SafeImage
                  src={recipe.imageUrl}
                  alt={recipe.title}
                  className="w-full h-28 md:h-40 object-cover"
                />
                <div className="p-md md:p-lg flex flex-col gap-xs flex-1 justify-between w-full">
                  <h3 className="font-title text-title-md text-light-on-surface">{recipe.title}</h3>
                  <p className="font-body text-body-sm text-light-on-surface-variant tabular-nums">
                    {recipe.prepTimeMinutes + recipe.cookTimeMinutes} min · {recipe.difficulty}
                  </p>
                </div>
              </button>
            ))}
          </div>
        </section>

        {/* Quick & Easy + Recommended Grid on Desktop */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-2xl pb-md">
          {/* Quick & Easy Meals */}
          <section className="flex flex-col gap-md">
            <div className="flex items-center justify-between">
              <h2 className="font-headline text-headline-md text-light-on-surface">Quick &amp; Easy Meals</h2>
              <span className="font-label text-label-md text-light-primary">Under 20 min</span>
            </div>
            {quickRecipes.map((recipe) => (
              <button
                key={recipe.id}
                type="button"
                onClick={() => onSelectRecipe(recipe)}
                className="rounded-xl bg-light-surface-container-lowest p-md shadow-[0_4px_20px_-2px_rgba(27,28,26,0.06)] flex items-center gap-md text-left hover:shadow-md transition-shadow cursor-pointer"
              >
                <SafeImage
                  src={recipe.imageUrl}
                  alt={recipe.title}
                  className="w-24 h-24 rounded-lg object-cover shrink-0"
                />
                <div className="flex flex-col gap-xs flex-1">
                  <span className="self-start px-sm py-xs rounded-full bg-light-primary-container text-light-on-primary-container font-label text-label-md">
                    {recipe.category}
                  </span>
                  <h3 className="font-title text-title-md text-light-on-surface">{recipe.title}</h3>
                  <p className="font-body text-body-sm text-light-on-surface-variant tabular-nums">
                    {recipe.prepTimeMinutes + recipe.cookTimeMinutes} min · {recipe.difficulty}
                  </p>
                </div>
              </button>
            ))}
          </section>

          {/* Recommended for You */}
          <section className="flex flex-col gap-md">
            <div className="flex items-center justify-between">
              <h2 className="font-headline text-headline-md text-light-on-surface">Recommended for You</h2>
              <span className="font-label text-label-md text-light-secondary">AI Pick</span>
            </div>
            {recommendedRecipes.map((recipe) => (
              <button
                key={recipe.id}
                type="button"
                onClick={() => onSelectRecipe(recipe)}
                className="rounded-xl bg-light-surface-container-lowest overflow-hidden shadow-[0_4px_20px_-2px_rgba(27,28,26,0.06)] flex flex-col text-left hover:shadow-md transition-shadow cursor-pointer"
              >
                <SafeImage
                  src={recipe.imageUrl}
                  alt={recipe.title}
                  className="w-full h-44 object-cover"
                />
                <div className="p-lg flex items-center justify-between gap-md w-full">
                  <div className="flex flex-col gap-xs">
                    <h3 className="font-title text-title-lg text-light-on-surface">{recipe.title}</h3>
                    <p className="font-body text-body-sm text-light-on-surface-variant tabular-nums">
                      {recipe.prepTimeMinutes + recipe.cookTimeMinutes} min · {recipe.difficulty} · High Protein
                    </p>
                  </div>
                  <span className="w-10 h-10 rounded-full bg-light-primary-container text-light-on-primary-container inline-flex items-center justify-center shrink-0">
                    <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
                      arrow_forward
                    </span>
                  </span>
                </div>
              </button>
            ))}
          </section>
        </div>
      </main>
    </div>
  );
};
