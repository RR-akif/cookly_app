import React from 'react';
import { Recipe } from '../types/cookly';
import { SafeImage } from './SafeImage';

interface RecipeDetailsProps {
  recipe: Recipe;
  isSaved: boolean;
  checkedIngredients: string[];
  onToggleIngredient: (name: string) => void;
  onToggleSave: () => void;
  onBack: () => void;
  onChatWithAi: () => void;
  onGenerateFood: () => void;
}

export const RecipeDetailsScreen: React.FC<RecipeDetailsProps> = ({
  recipe,
  isSaved,
  checkedIngredients,
  onToggleIngredient,
  onToggleSave,
  onBack,
  onChatWithAi,
  onGenerateFood,
}) => {
  const totalMinutes = recipe.prepTimeMinutes + recipe.cookTimeMinutes;

  return (
    <div className="min-h-screen flex-1 flex flex-col bg-light-surface">
      <div className="flex-1 max-w-5xl w-full mx-auto md:py-2xl md:px-2xl">
        <div className="md:grid md:grid-cols-12 md:gap-2xl items-start">
          {/* Left Column: Hero Photo + Metrics (Desktop) */}
          <div className="md:col-span-5 md:sticky md:top-24 flex flex-col gap-lg">
            <div className="relative w-full h-72 md:h-96 md:rounded-2xl overflow-hidden bg-light-surface-container-low shadow-sm">
              <SafeImage
                src={recipe.imageUrl}
                alt={recipe.title}
                className="w-full h-full object-cover"
              />
              <div className="absolute inset-x-0 top-0 p-xl flex items-center justify-between">
                <button
                  type="button"
                  onClick={onBack}
                  aria-label="Back to home"
                  className="inline-flex items-center justify-center w-11 h-11 rounded-full bg-light-surface-container-lowest/90 text-light-on-surface shadow-md hover:bg-light-surface-container-lowest cursor-pointer"
                >
                  <span className="material-symbols-outlined text-[20px]">arrow_back</span>
                </button>
                <button
                  type="button"
                  onClick={onToggleSave}
                  aria-label={isSaved ? 'Remove recipe from favourites' : 'Save recipe to favourites'}
                  aria-pressed={isSaved}
                  className={`inline-flex items-center justify-center w-11 h-11 rounded-full bg-light-surface-container-lowest/90 shadow-md transition-transform active:scale-90 cursor-pointer ${
                    isSaved ? 'text-accent' : 'text-light-on-surface'
                  }`}
                >
                  <span
                    className="material-symbols-outlined text-[22px]"
                    style={isSaved ? { fontVariationSettings: "'FILL' 1" } : undefined}
                  >
                    {isSaved ? 'favorite' : 'favorite_border'}
                  </span>
                </button>
              </div>
            </div>

            {/* Desktop Dual Action Buttons */}
            <div className="hidden md:grid grid-cols-2 gap-md">
              <button
                type="button"
                onClick={onChatWithAi}
                className="inline-flex items-center justify-center gap-xs px-lg py-md rounded-full bg-light-secondary text-light-on-secondary shadow-sm hover:opacity-95 active:scale-[0.98] transition-all cursor-pointer"
              >
                <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                  auto_awesome
                </span>
                <span className="font-label text-label-lg">Chat with AI</span>
              </button>
              <button
                type="button"
                onClick={onGenerateFood}
                className="inline-flex items-center justify-center gap-xs px-lg py-md rounded-full bg-light-primary text-light-on-primary shadow-sm hover:opacity-95 active:scale-[0.98] transition-all cursor-pointer"
              >
                <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                  skillet
                </span>
                <span className="font-label text-label-lg">Generate Food</span>
              </button>
            </div>
          </div>

          {/* Right Column: Title, Metrics & Ingredients Checklist */}
          <main className="md:col-span-7 flex-1 -mt-6 md:mt-0 relative z-10 rounded-t-2xl md:rounded-none bg-light-surface px-xl md:px-0 pt-2xl md:pt-0 pb-xl flex flex-col gap-2xl">
            <section className="flex flex-col gap-sm">
              <div className="flex items-center gap-sm flex-wrap">
                <span className="px-md py-xs rounded-full bg-light-primary-container text-light-on-primary-container font-label text-label-md">
                  {recipe.category}
                </span>
                {recipe.tags[0] && (
                  <span className="px-md py-xs rounded-full bg-accent-soft text-light-secondary font-label text-label-md">
                    {recipe.tags[0]}
                  </span>
                )}
              </div>
              <h1 className="font-headline text-headline-lg-mobile md:text-headline-lg text-light-on-surface">
                {recipe.title}
              </h1>
              <p className="font-body text-body-md text-light-on-surface-variant text-pretty">
                {recipe.description}
              </p>
            </section>

            {/* Key Metrics Strip */}
            <section className="grid grid-cols-3 gap-md">
              <div className="rounded-lg bg-light-surface-container-lowest p-md shadow-[0_2px_12px_-2px_rgba(27,28,26,0.05)] flex flex-col items-center gap-xs text-center">
                <span className="material-symbols-outlined text-[20px] text-light-primary" aria-hidden="true">
                  schedule
                </span>
                <span className="font-mono text-mono-md text-light-on-surface tabular-nums">
                  {totalMinutes} min
                </span>
                <span className="font-body text-body-sm text-light-on-surface-variant">
                  Prep {recipe.prepTimeMinutes}m · Cook {recipe.cookTimeMinutes}m
                </span>
              </div>

              <div className="rounded-lg bg-light-surface-container-lowest p-md shadow-[0_2px_12px_-2px_rgba(27,28,26,0.05)] flex flex-col items-center gap-xs text-center">
                <span className="material-symbols-outlined text-[20px] text-light-secondary" aria-hidden="true">
                  signal_cellular_alt
                </span>
                <span className="font-label text-label-lg text-light-on-surface">{recipe.difficulty}</span>
                <span className="font-body text-body-sm text-light-on-surface-variant">Difficulty</span>
              </div>

              <div className="rounded-lg bg-light-surface-container-lowest p-md shadow-[0_2px_12px_-2px_rgba(27,28,26,0.05)] flex flex-col items-center gap-xs text-center">
                <span className="material-symbols-outlined text-[20px] text-light-primary" aria-hidden="true">
                  group
                </span>
                <span className="font-mono text-mono-md text-light-on-surface tabular-nums">
                  {recipe.servings}
                </span>
                <span className="font-body text-body-sm text-light-on-surface-variant">Servings</span>
              </div>
            </section>

            {/* Ingredients Checklist */}
            <section className="flex flex-col gap-md">
              <div className="flex items-center justify-between">
                <h2 className="font-headline text-headline-md text-light-on-surface">Ingredients</h2>
                <span className="font-label text-label-md text-light-on-surface-variant tabular-nums">
                  {checkedIngredients.length}/{recipe.ingredients.length} ready
                </span>
              </div>

              <div className="rounded-xl bg-light-surface-container-lowest p-md shadow-[0_4px_20px_-2px_rgba(27,28,26,0.06)] flex flex-col divide-y divide-light-outline-variant/40">
                {recipe.ingredients.map((item, idx) => {
                  const checked = checkedIngredients.includes(item.name);
                  return (
                    <label
                      key={item.name}
                      className="flex items-center justify-between gap-md py-md px-sm cursor-pointer hover:bg-light-surface-container-low/50 rounded-md transition-colors"
                    >
                      <div className="flex items-center gap-md">
                        <input
                          type="checkbox"
                          checked={checked}
                          onChange={() => onToggleIngredient(item.name)}
                          className="rounded text-light-primary focus:ring-light-primary border-light-outline-variant w-5 h-5 accent-light-primary"
                        />
                        <span
                          className={`w-8 h-8 rounded-full bg-light-surface-container-low inline-flex items-center justify-center shrink-0 ${
                            idx % 2 === 0 ? 'text-light-primary' : 'text-light-secondary'
                          }`}
                        >
                          <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                            {item.icon}
                          </span>
                        </span>
                        <span
                          className={`font-body text-body-md transition-colors ${
                            checked ? 'line-through text-light-on-surface-variant' : 'text-light-on-surface'
                          }`}
                        >
                          {item.name}
                        </span>
                      </div>
                      <span className="font-mono text-mono-md text-light-on-surface-variant tabular-nums shrink-0">
                        {item.quantity}
                      </span>
                    </label>
                  );
                })}
              </div>
            </section>
          </main>
        </div>
      </div>

      {/* Mobile Sticky Dual Action Footer */}
      <footer className="md:hidden sticky bottom-0 z-20 bg-light-surface-container-lowest border-t border-light-outline-variant/60 px-xl py-lg grid grid-cols-2 gap-md">
        <button
          type="button"
          onClick={onChatWithAi}
          className="inline-flex items-center justify-center gap-xs px-lg py-md rounded-full bg-light-secondary text-light-on-secondary shadow-sm hover:opacity-95 active:scale-[0.98] transition-all cursor-pointer"
        >
          <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
            auto_awesome
          </span>
          <span className="font-label text-label-lg">Chat with AI</span>
        </button>

        <button
          type="button"
          onClick={onGenerateFood}
          className="inline-flex items-center justify-center gap-xs px-lg py-md rounded-full bg-light-primary text-light-on-primary shadow-sm hover:opacity-95 active:scale-[0.98] transition-all cursor-pointer"
        >
          <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
            skillet
          </span>
          <span className="font-label text-label-lg">Generate Food</span>
        </button>
      </footer>
    </div>
  );
};
