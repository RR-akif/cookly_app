import React, { useEffect, useState } from 'react';
import { SEARCH_SUGGESTIONS } from '../data/recipes';
import { searchMealDbRecipes } from '../services/api';
import { Recipe } from '../types/cookly';
import { filterRecipes } from '../utils/recipeLogic';
import { SafeImage } from './SafeImage';

interface SearchRecipesProps {
  recipes: Recipe[];
  initialCategory?: string | null;
  recentSearches: string[];
  onRemoveRecent: (term: string) => void;
  onAddRecent: (term: string) => void;
  onBack: () => void;
  onSelectRecipe: (recipe: Recipe) => void;
}

export const SearchRecipesScreen: React.FC<SearchRecipesProps> = ({
  recipes,
  initialCategory,
  recentSearches,
  onRemoveRecent,
  onAddRecent,
  onBack,
  onSelectRecipe,
}) => {
  const [query, setQuery] = useState('');
  const [debouncedQuery, setDebouncedQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState<string | null>(initialCategory || null);
  const [selectedTag, setSelectedTag] = useState<string | null>(null);
  const [remoteMeals, setRemoteMeals] = useState<Recipe[]>([]);
  const [loadingRemote, setLoadingRemote] = useState(false);
  const [remoteError, setRemoteError] = useState<string | null>(null);

  useEffect(() => {
    setSelectedCategory(initialCategory || null);
  }, [initialCategory]);

  // Debounce search input (350ms)
  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedQuery(query);
      if (query.trim().length >= 3) {
        onAddRecent(query.trim());
      }
    }, 350);
    return () => clearTimeout(timer);
  }, [query]);

  // Fetch live TheMealDB results when user types a query >= 2 chars
  useEffect(() => {
    const trimmed = debouncedQuery.trim();
    if (trimmed.length < 2) {
      setRemoteMeals([]);
      setRemoteError(null);
      return;
    }

    let cancelled = false;
    setLoadingRemote(true);
    setRemoteError(null);
    searchMealDbRecipes(trimmed)
      .then((meals) => {
        if (!cancelled) {
          setRemoteMeals(meals);
        }
      })
      .catch(() => {
        if (!cancelled) {
          setRemoteError('Could not fetch extra online recipes right now. Showing local catalog matches.');
        }
      })
      .finally(() => {
        if (!cancelled) setLoadingRemote(false);
      });

    return () => {
      cancelled = true;
    };
  }, [debouncedQuery]);

  const localResults = filterRecipes(recipes, {
    query: debouncedQuery,
    category: selectedCategory,
    tag: selectedTag,
  });

  // Merge unique live TheMealDB results not already in curated results
  const combinedResults = [...localResults];
  if (!selectedCategory && !selectedTag) {
    const existingTitles = new Set(combinedResults.map((r) => r.title.toLowerCase()));
    for (const remote of remoteMeals) {
      if (!existingTitles.has(remote.title.toLowerCase())) {
        combinedResults.push(remote);
      }
    }
  }

  return (
    <div className="flex-1 flex flex-col">
      {/* Sticky Search Header */}
      <header className="sticky top-0 z-20 bg-light-surface px-xl md:px-2xl pt-xl pb-md border-b border-light-outline-variant/40">
        <div className="max-w-5xl mx-auto flex items-center gap-md">
          <button
            type="button"
            onClick={onBack}
            aria-label="Back to home"
            className="inline-flex items-center justify-center w-11 h-11 rounded-full bg-light-surface-container-lowest text-light-on-surface border border-light-outline-variant/60 shrink-0 hover:bg-light-surface-container-low cursor-pointer"
          >
            <span className="material-symbols-outlined text-[20px]">arrow_back</span>
          </button>
          <div className="relative flex-1 flex items-center">
            <span className="material-symbols-outlined text-[20px] text-light-primary absolute left-md pointer-events-none" aria-hidden="true">
              search
            </span>
            <input
              type="search"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="Search recipes or ingredients..."
              aria-label="Search recipes or ingredients"
              className="w-full rounded-full bg-light-surface-container-lowest border border-light-outline-variant pl-10 pr-lg py-sm text-body-md text-light-on-surface focus:border-light-primary focus:ring-1 focus:ring-light-primary outline-none"
            />
          </div>
        </div>
      </header>

      <main className="flex-1 flex flex-col gap-2xl px-xl md:px-2xl py-xl max-w-5xl w-full mx-auto">
        {selectedCategory && (
          <div className="flex items-center justify-between rounded-xl bg-light-primary-container/50 px-lg py-md">
            <div className="flex items-center gap-sm">
              <span className="material-symbols-outlined text-[18px] text-light-primary" aria-hidden="true">
                filter_alt
              </span>
              <span className="font-label text-label-md text-light-on-primary-container">
                Category: {selectedCategory}
              </span>
            </div>
            <button
              type="button"
              onClick={() => setSelectedCategory(null)}
              className="font-label text-label-md text-light-primary hover:underline cursor-pointer"
            >
              Clear filter
            </button>
          </div>
        )}

        {/* Recently Searched */}
        {recentSearches.length > 0 && (
          <section className="flex flex-col gap-sm">
            <h2 className="font-label text-label-lg text-light-on-surface-variant">Recently searched</h2>
            <div className="flex flex-wrap gap-sm">
              {recentSearches.map((term) => (
                <span
                  key={term}
                  className="inline-flex items-center gap-xs pl-md pr-xs py-xs rounded-full bg-light-surface-container text-light-on-surface"
                >
                  <button
                    type="button"
                    onClick={() => setQuery(term)}
                    className="font-label text-label-md hover:text-light-primary cursor-pointer"
                  >
                    {term}
                  </button>
                  <button
                    type="button"
                    onClick={() => onRemoveRecent(term)}
                    aria-label={`Remove ${term}`}
                    className="w-6 h-6 rounded-full inline-flex items-center justify-center text-light-on-surface-variant hover:bg-light-surface-container-high cursor-pointer"
                  >
                    <span className="material-symbols-outlined text-[14px]">close</span>
                  </button>
                </span>
              ))}
            </div>
          </section>
        )}

        {/* Suggestions */}
        <section className="flex flex-col gap-sm">
          <h2 className="font-label text-label-lg text-light-on-surface-variant">Suggestions</h2>
          <div className="flex flex-wrap gap-sm">
            {SEARCH_SUGGESTIONS.map((tag) => {
              const active = selectedTag === tag;
              return (
                <button
                  key={tag}
                  type="button"
                  onClick={() => setSelectedTag((prev) => (prev === tag ? null : tag))}
                  className={`px-md py-xs rounded-full border font-label text-label-md transition-colors cursor-pointer ${
                    active
                      ? 'bg-light-primary text-light-on-primary border-light-primary'
                      : 'bg-light-surface-container-low border-light-outline-variant/60 text-light-on-surface hover:border-light-primary'
                  }`}
                >
                  {tag}
                </button>
              );
            })}
          </div>
        </section>

        {/* Results */}
        <section className="flex flex-col gap-md">
          <div className="flex items-center justify-between">
            <h2 className="font-headline text-headline-md text-light-on-surface">Results</h2>
            <span className="font-label text-label-md text-light-on-surface-variant tabular-nums">
              {loadingRemote ? 'Searching...' : `${combinedResults.length} ${combinedResults.length === 1 ? 'recipe' : 'recipes'}`}
            </span>
          </div>

          {remoteError && (
            <p className="font-body text-body-sm text-warning bg-warning-soft px-md py-sm rounded-lg">
              {remoteError}
            </p>
          )}

          {combinedResults.length === 0 ? (
            <div className="rounded-xl bg-light-surface-container-lowest p-3xl text-center flex flex-col items-center gap-md shadow-[0_4px_20px_-2px_rgba(27,28,26,0.06)]">
              <span className="material-symbols-outlined text-[36px] text-light-outline" aria-hidden="true">
                search_off
              </span>
              <h3 className="font-headline text-headline-sm text-light-on-surface">No matching recipes</h3>
              <p className="font-body text-body-md text-light-on-surface-variant">
                Try searching for chicken, biryani, ramen, tacos, or clear active filters.
              </p>
              <button
                type="button"
                onClick={() => {
                  setQuery('');
                  setSelectedCategory(null);
                  setSelectedTag(null);
                }}
                className="px-xl py-sm rounded-full bg-light-primary text-light-on-primary font-label text-label-md cursor-pointer"
              >
                Reset Search
              </button>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-lg">
              {combinedResults.map((recipe) => (
                <button
                  key={recipe.id}
                  type="button"
                  onClick={() => onSelectRecipe(recipe)}
                  className="rounded-xl bg-light-surface-container-lowest overflow-hidden shadow-[0_4px_20px_-2px_rgba(27,28,26,0.06)] flex flex-col text-left hover:shadow-md transition-shadow cursor-pointer"
                >
                  <SafeImage
                    src={recipe.imageUrl}
                    alt={recipe.title}
                    className="w-full h-40 object-cover"
                  />
                  <div className="p-lg flex flex-col gap-xs w-full">
                    <div className="flex items-center justify-between gap-sm">
                      <h3 className="font-title text-title-lg text-light-on-surface">{recipe.title}</h3>
                      <span className="inline-flex items-center gap-xs px-sm py-xs rounded-full bg-light-primary-container text-light-on-primary-container font-mono text-mono-md tabular-nums shrink-0">
                        {recipe.prepTimeMinutes + recipe.cookTimeMinutes} min
                      </span>
                    </div>
                    <p className="font-body text-body-md text-light-on-surface-variant line-clamp-2">
                      {recipe.description}
                    </p>
                  </div>
                </button>
              ))}
            </div>
          )}
        </section>
      </main>
    </div>
  );
};
