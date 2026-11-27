import React, { useEffect, useState } from 'react';
import { generateAiCookingGuide } from '../services/api';
import { CookingGuide, Recipe } from '../types/cookly';
import { computeCookingProgress } from '../utils/recipeLogic';
import { SafeImage } from './SafeImage';

interface CookingInstructionsProps {
  recipe: Recipe;
  onBack: () => void;
  onOpenChat: () => void;
  onFinishDish: () => void;
}

export const CookingInstructionsScreen: React.FC<CookingInstructionsProps> = ({
  recipe,
  onBack,
  onOpenChat,
  onFinishDish,
}) => {
  const [currentStep, setCurrentStep] = useState(1);
  const [aiGuide, setAiGuide] = useState<CookingGuide | null>(null);
  const [dietaryNote, setDietaryNote] = useState('');
  const [loadingAi, setLoadingAi] = useState(false);
  const [aiError, setAiError] = useState<string | null>(null);
  const [finishedBanner, setFinishedBanner] = useState(false);

  const steps = aiGuide?.steps && aiGuide.steps.length > 0 ? aiGuide.steps : recipe.steps;
  const progress = computeCookingProgress(currentStep, steps.length);
  const activeStep = steps[progress.step - 1] || steps[0];

  useEffect(() => {
    setCurrentStep(1);
    setAiGuide(null);
    setAiError(null);
    setFinishedBanner(false);
  }, [recipe.id]);

  const handleGenerateAiGuide = async (e?: React.FormEvent) => {
    if (e) e.preventDefault();
    setLoadingAi(true);
    setAiError(null);
    try {
      const generated = await generateAiCookingGuide({
        recipe,
        dietaryPreference: dietaryNote.trim() || undefined,
      });
      setAiGuide(generated);
      setCurrentStep(1);
    } catch (err) {
      setAiError(err instanceof Error ? err.message : 'Unable to generate AI guide right now.');
    } finally {
      setLoadingAi(false);
    }
  };

  const handleNextOrFinish = () => {
    if (!progress.isLast) {
      setCurrentStep((prev) => prev + 1);
    } else {
      setFinishedBanner(true);
      onFinishDish();
    }
  };

  return (
    <div className="min-h-screen w-full bg-light-surface flex flex-col justify-between">
      {/* Top Bar with Progress */}
      <header className="sticky top-0 z-20 bg-light-surface px-xl md:px-2xl pt-xl pb-md border-b border-light-outline-variant/40">
        <div className="max-w-4xl mx-auto flex flex-col gap-md">
          <div className="flex items-center justify-between gap-md">
            <button
              type="button"
              onClick={onBack}
              aria-label="Back to recipe details"
              className="inline-flex items-center justify-center w-11 h-11 rounded-full bg-light-surface-container-lowest text-light-on-surface border border-light-outline-variant/60 shrink-0 hover:bg-light-surface-container-low cursor-pointer"
            >
              <span className="material-symbols-outlined text-[20px]">arrow_back</span>
            </button>

            <div className="flex items-center gap-xs px-md py-xs rounded-full bg-accent-soft text-light-secondary">
              <span className="material-symbols-outlined text-[16px]" aria-hidden="true">
                auto_awesome
              </span>
              <span className="font-label text-label-md">AI Cooking Guide</span>
            </div>

            <button
              type="button"
              onClick={onOpenChat}
              aria-label="Ask Cookly AI"
              className="inline-flex items-center justify-center w-11 h-11 rounded-full bg-light-primary-container text-light-on-primary-container shrink-0 hover:opacity-90 cursor-pointer"
            >
              <span className="material-symbols-outlined text-[20px]">chat</span>
            </button>
          </div>

          {/* Progress Indicator */}
          <div className="flex flex-col gap-xs">
            <div className="flex items-center justify-between">
              <span className="font-label text-label-md text-light-primary tabular-nums">
                Step {progress.step} of {progress.total}
              </span>
              <span className="font-mono text-mono-md text-light-on-surface-variant tabular-nums">
                {progress.percent}%
              </span>
            </div>
            <div className="w-full h-2 rounded-full bg-light-surface-container-high overflow-hidden">
              <div
                style={{ width: `${progress.percent}%` }}
                className="h-full rounded-full bg-light-primary transition-all duration-300"
              />
            </div>
          </div>
        </div>
      </header>

      {/* Main Cooking Content */}
      <main className="flex-1 max-w-4xl w-full mx-auto px-xl md:px-2xl py-xl flex flex-col gap-xl">
        <div className="grid grid-cols-1 md:grid-cols-12 gap-xl items-start">
          {/* Summary + Ingredients + AI Customization */}
          <div className="md:col-span-5 flex flex-col gap-lg">
            {/* Recipe Summary Card */}
            <section className="rounded-xl bg-light-surface-container-lowest p-md shadow-[0_4px_20px_-2px_rgba(27,28,26,0.06)] flex items-center gap-md">
              <SafeImage
                src={recipe.imageUrl}
                alt={recipe.title}
                className="w-20 h-20 rounded-lg object-cover shrink-0"
              />
              <div className="flex flex-col gap-xs flex-1">
                <h1 className="font-headline text-headline-sm text-light-on-surface">{recipe.title}</h1>
                <div className="flex flex-wrap gap-sm text-light-on-surface-variant font-body text-body-sm tabular-nums">
                  <span>Prep: {aiGuide?.prepTimeMinutes ?? recipe.prepTimeMinutes}m</span>
                  <span>· Cook: {aiGuide?.cookTimeMinutes ?? recipe.cookTimeMinutes}m</span>
                  <span>· {recipe.servings} servings</span>
                </div>
              </div>
            </section>

            {/* Compact Required Ingredients Strip */}
            <details className="rounded-xl bg-light-surface-container-low px-lg py-md">
              <summary className="flex items-center justify-between cursor-pointer list-none">
                <span className="font-label text-label-lg text-light-on-surface">
                  Required ingredients ({recipe.ingredients.length})
                </span>
                <span className="material-symbols-outlined text-[20px] text-light-on-surface-variant">
                  expand_more
                </span>
              </summary>
              <ul className="mt-md pt-md border-t border-light-outline-variant/50 flex flex-col gap-xs text-body-sm text-light-on-surface-variant">
                {recipe.ingredients.map((item) => (
                  <li key={item.name} className="flex justify-between gap-md">
                    <span>{item.name}</span>
                    <span className="font-mono tabular-nums shrink-0">{item.quantity}</span>
                  </li>
                ))}
              </ul>
            </details>

            {/* Real Gemini AI Personalization Trigger */}
            <form
              onSubmit={handleGenerateAiGuide}
              className="rounded-xl bg-light-surface-container-lowest p-lg shadow-[0_4px_20px_-2px_rgba(27,28,26,0.06)] flex flex-col gap-sm"
            >
              <div className="flex items-center justify-between gap-sm">
                <span className="font-label text-label-md text-light-primary">
                  Customize with Gemini AI
                </span>
                {aiGuide && (
                  <span className="font-label text-label-md text-success">AI Guide Active</span>
                )}
              </div>
              <input
                type="text"
                value={dietaryNote}
                onChange={(e) => setDietaryNote(e.target.value)}
                placeholder="e.g. dairy-free, extra spicy, air fryer..."
                aria-label="Dietary preference or equipment note"
                className="w-full rounded-lg bg-light-surface-container-low border border-light-outline-variant px-md py-sm text-body-sm text-light-on-surface placeholder:text-light-outline focus:border-light-primary outline-none"
              />
              <button
                type="submit"
                disabled={loadingAi}
                className="w-full inline-flex items-center justify-center gap-xs px-lg py-sm rounded-full bg-light-primary-container text-light-on-primary-container font-label text-label-md hover:opacity-90 transition-opacity cursor-pointer disabled:opacity-60"
              >
                <span className="material-symbols-outlined text-[16px]" aria-hidden="true">
                  auto_awesome
                </span>
                <span>{loadingAi ? 'Generating AI steps...' : 'Generate AI Cooking Guide'}</span>
              </button>
              {aiError && (
                <p role="alert" className="font-body text-body-sm text-light-error">
                  {aiError}
                </p>
              )}
            </form>
          </div>

          {/* Step Card */}
          <div className="md:col-span-7 flex flex-col gap-lg">
            {loadingAi ? (
              <div className="rounded-2xl bg-light-surface-container-lowest p-xl shadow-[0_6px_24px_-4px_rgba(27,28,26,0.08)] flex flex-col gap-lg animate-pulse">
                <div className="h-6 w-24 rounded-full bg-light-surface-container" />
                <div className="h-40 w-full rounded-lg bg-light-surface-container" />
                <div className="h-6 w-2/3 rounded bg-light-surface-container" />
                <div className="h-20 w-full rounded bg-light-surface-container" />
              </div>
            ) : (
              activeStep && (
                <article className="rounded-2xl bg-light-surface-container-lowest p-xl shadow-[0_6px_24px_-4px_rgba(27,28,26,0.08)] flex flex-col gap-lg">
                  <div className="flex items-center justify-between gap-sm">
                    <span className="px-md py-xs rounded-full bg-light-primary text-light-on-primary font-mono text-mono-md tabular-nums">
                      Step {String(activeStep.stepNumber).padStart(2, '0')}
                    </span>
                    <span className="font-label text-label-md text-light-secondary tabular-nums">
                      ~{activeStep.estimatedMinutes} min
                      {activeStep.temperatureTip ? ` · ${activeStep.temperatureTip}` : ''}
                    </span>
                  </div>

                  {activeStep.imageUrl && (
                    <SafeImage
                      src={activeStep.imageUrl}
                      alt={activeStep.title}
                      className="w-full h-44 md:h-56 rounded-lg object-cover"
                    />
                  )}

                  <div className="flex flex-col gap-sm">
                    <h2 className="font-headline text-headline-md text-light-on-surface">{activeStep.title}</h2>
                    <p className="font-body text-body-lg text-light-on-surface-variant text-pretty">
                      {activeStep.instruction}
                    </p>
                  </div>

                  {/* Step Quick Jumper Pills */}
                  <div className="flex items-center gap-xs pt-sm border-t border-light-outline-variant/40 flex-wrap">
                    {steps.map((s) => (
                      <button
                        key={s.stepNumber}
                        type="button"
                        onClick={() => setCurrentStep(s.stepNumber)}
                        className={`px-md py-xs rounded-full font-mono text-mono-md tabular-nums transition-colors cursor-pointer ${
                          s.stepNumber === progress.step
                            ? 'bg-light-primary-container text-light-on-primary-container'
                            : 'bg-light-surface-container-low text-light-on-surface-variant hover:bg-light-surface-container'
                        }`}
                      >
                        {String(s.stepNumber).padStart(2, '0')}
                      </button>
                    ))}
                  </div>
                </article>
              )
            )}

            {/* AI Chef Tips & Substitutions (when generated by Gemini) */}
            {aiGuide && (
              <section className="rounded-xl bg-light-surface-container-low p-lg flex flex-col gap-md">
                {aiGuide.prepSummary && (
                  <p className="font-body text-body-md text-light-on-surface">
                    <strong>Prep Note:</strong> {aiGuide.prepSummary}
                  </p>
                )}
                {aiGuide.tips.length > 0 && (
                  <div className="flex flex-col gap-xs">
                    <h3 className="font-label text-label-lg text-light-primary">Chef Tips</h3>
                    <ul className="list-disc pl-lg font-body text-body-sm text-light-on-surface-variant flex flex-col gap-xs">
                      {aiGuide.tips.map((tip, i) => (
                        <li key={i}>{tip}</li>
                      ))}
                    </ul>
                  </div>
                )}
                {aiGuide.substitutions.length > 0 && (
                  <div className="flex flex-col gap-xs">
                    <h3 className="font-label text-label-lg text-light-secondary">Smart Substitutions</h3>
                    <ul className="font-body text-body-sm text-light-on-surface-variant flex flex-col gap-xs">
                      {aiGuide.substitutions.map((sub, i) => (
                        <li key={i}>
                          <strong>{sub.original}</strong> → {sub.substitute}
                          {sub.note ? ` (${sub.note})` : ''}
                        </li>
                      ))}
                    </ul>
                  </div>
                )}
              </section>
            )}

            {finishedBanner && (
              <div className="rounded-xl bg-success-soft p-lg flex items-center justify-between gap-md">
                <div className="flex items-center gap-sm">
                  <span className="material-symbols-outlined text-[22px] text-success" aria-hidden="true">
                    check_circle
                  </span>
                  <div>
                    <p className="font-title text-title-md text-light-on-primary-container">
                      Dish completed!
                    </p>
                    <p className="font-body text-body-sm text-light-on-primary-container/90">
                      Added to your cooked guides count.
                    </p>
                  </div>
                </div>
                <button
                  type="button"
                  onClick={onBack}
                  className="px-lg py-sm rounded-full bg-light-primary text-light-on-primary font-label text-label-md shrink-0 cursor-pointer"
                >
                  Done
                </button>
              </div>
            )}
          </div>
        </div>
      </main>

      {/* Sticky Previous & Next Footer */}
      <footer className="sticky bottom-0 z-20 bg-light-surface-container-lowest border-t border-light-outline-variant/60 px-xl md:px-2xl py-lg">
        <div className="max-w-4xl mx-auto flex items-center justify-between gap-md">
          <button
            type="button"
            disabled={progress.isFirst}
            onClick={() => setCurrentStep((prev) => Math.max(1, prev - 1))}
            className={`flex-1 md:flex-none md:min-w-[160px] inline-flex items-center justify-center gap-xs px-lg py-md rounded-full bg-light-surface-container-low border border-light-outline-variant/60 transition-all cursor-pointer disabled:opacity-50 ${
              progress.isFirst ? 'text-light-outline' : 'text-light-on-surface'
            }`}
          >
            <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
              arrow_back
            </span>
            <span className="font-label text-label-lg">Previous</span>
          </button>

          <button
            type="button"
            onClick={handleNextOrFinish}
            className="flex-1 md:flex-none md:min-w-[180px] inline-flex items-center justify-center gap-xs px-lg py-md rounded-full bg-light-primary text-light-on-primary shadow-sm hover:opacity-95 active:scale-[0.98] transition-all cursor-pointer"
          >
            <span className="font-label text-label-lg">
              {progress.isLast ? 'Finish Dish' : 'Next Step'}
            </span>
            <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
              arrow_forward
            </span>
          </button>
        </div>
      </footer>
    </div>
  );
};
