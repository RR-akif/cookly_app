import React, { Component, ErrorInfo, ReactNode, useEffect, useState } from 'react';
import {
  AuthLandingScreen,
  LoginScreen,
  RegisterScreen,
  WelcomeScreen,
} from './components/AuthScreens';
import { DesktopTopBar, MobileBottomNav } from './components/BottomNav';
import { CooklyAiChatScreen } from './components/CooklyAiChatScreen';
import { CookingInstructionsScreen } from './components/CookingInstructionsScreen';
import { HomeDiscoveryScreen } from './components/HomeDiscoveryScreen';
import { RecipeDetailsScreen } from './components/RecipeDetailsScreen';
import { AccountProfileScreen, SavedRecipesScreen } from './components/SavedAndAccountScreens';
import { SearchRecipesScreen } from './components/SearchRecipesScreen';
import { CURATED_RECIPES, INITIAL_SAVED_RECIPE_IDS, STITCH_IMAGES } from './data/recipes';
import {
  auth,
  changeFirebasePassword,
  clearAllSavedRecipesFromFirestore,
  ensureUserProfileDoc,
  incrementAiGuidesCooked,
  loginWithEmail,
  loginWithGoogle,
  logoutFirebase,
  mapAuthErrorMessage,
  markOnboardingCompleted,
  onAuthStateChanged,
  registerWithEmail,
  removeSavedRecipeFromFirestore,
  saveRecipeToFirestore,
  sendPasswordReset,
  subscribeSavedRecipes,
  testFirestoreConnection,
  updateUserProfileDetails,
} from './services/firebase';
import { Recipe, ScreenName, UserProfile } from './types/cookly';
import { toggleIngredientInList } from './utils/recipeLogic';

class AppErrorBoundary extends Component<
  { children: ReactNode },
  { hasError: boolean; message: string }
> {
  constructor(props: { children: ReactNode }) {
    super(props);
    this.state = { hasError: false, message: '' };
  }

  static getDerivedStateFromError(error: Error) {
    return { hasError: true, message: error.message || 'An unexpected error occurred.' };
  }

  componentDidCatch(error: Error, info: ErrorInfo) {
    console.error('Cookly ErrorBoundary caught error:', error, info);
  }

  render() {
    if (this.state.hasError) {
      return (
        <div className="min-h-screen bg-light-surface text-light-on-surface flex items-center justify-center p-2xl">
          <div className="max-w-md w-full rounded-2xl bg-light-surface-container-lowest p-2xl shadow-md flex flex-col gap-md text-center">
            <h1 className="font-headline text-headline-md text-light-on-surface">
              Something went wrong
            </h1>
            <p className="font-body text-body-md text-light-on-surface-variant">
              {this.state.message}
            </p>
            <button
              type="button"
              onClick={() => window.location.reload()}
              className="px-2xl py-md rounded-full bg-light-primary text-light-on-primary font-label text-label-lg cursor-pointer"
            >
              Reload Cookly
            </button>
          </div>
        </div>
      );
    }
    return this.props.children;
  }
}

const DEFAULT_PREVIEW_USER: UserProfile = {
  uid: 'preview-maya',
  email: 'maya.lin@cookly.app',
  displayName: 'Maya Lin',
  avatarUrl: STITCH_IMAGES.avatarMaya,
  onboardingCompleted: true,
  aiGuidesCooked: 18,
  memberSince: '2025',
};

const STORAGE_KEYS = {
  previewActive: 'cookly_preview_active',
  previewUser: 'cookly_preview_user',
  savedIds: 'cookly_preview_saved_recipes',
  recentSearches: 'cookly_recent_searches',
  checkedMap: 'cookly_checked_ingredients',
};

function readJsonStorage<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    return raw ? (JSON.parse(raw) as T) : fallback;
  } catch {
    return fallback;
  }
}

export function CooklyApp() {
  const autostart =
    typeof window !== 'undefined' &&
    new URLSearchParams(window.location.search).get('autostart') === '1';

  const [authReady, setAuthReady] = useState(false);
  const [isFirebaseAuthenticated, setIsFirebaseAuthenticated] = useState(false);
  const [isPreviewSession, setIsPreviewSession] = useState<boolean>(() =>
    autostart ? true : readJsonStorage(STORAGE_KEYS.previewActive, false)
  );
  const [user, setUser] = useState<UserProfile>(() =>
    readJsonStorage(STORAGE_KEYS.previewUser, DEFAULT_PREVIEW_USER)
  );
  const [screen, setScreen] = useState<ScreenName>(() => {
    if (autostart) return 'home';
    return readJsonStorage(STORAGE_KEYS.previewActive, false) ? 'home' : 'auth-landing';
  });

  const [authLoading, setAuthLoading] = useState(false);
  const [authError, setAuthError] = useState<string | null>(null);

  const [selectedRecipe, setSelectedRecipe] = useState<Recipe>(CURATED_RECIPES[0]);
  const [searchInitialCategory, setSearchInitialCategory] = useState<string | null>(null);
  const [recentSearches, setRecentSearches] = useState<string[]>(() =>
    readJsonStorage(STORAGE_KEYS.recentSearches, ['Butter Chicken', 'Kacchi Biryani'])
  );

  // Saved recipes: Firestore-backed when authenticated, localStorage-backed in preview
  const [savedRecipes, setSavedRecipes] = useState<Recipe[]>(() => {
    const savedIds = readJsonStorage<string[]>(STORAGE_KEYS.savedIds, INITIAL_SAVED_RECIPE_IDS);
    return CURATED_RECIPES.filter((r) => savedIds.includes(r.id));
  });

  const [checkedByRecipe, setCheckedByRecipe] = useState<Record<string, string[]>>(() =>
    readJsonStorage(STORAGE_KEYS.checkedMap, {
      'velvety-butter-chicken': ['Boneless chicken thighs'],
    })
  );

  // Persist preview/local state
  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.recentSearches, JSON.stringify(recentSearches));
    } catch {}
  }, [recentSearches]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.checkedMap, JSON.stringify(checkedByRecipe));
    } catch {}
  }, [checkedByRecipe]);

  useEffect(() => {
    if (!isFirebaseAuthenticated) {
      try {
        localStorage.setItem(STORAGE_KEYS.previewActive, JSON.stringify(isPreviewSession));
        localStorage.setItem(STORAGE_KEYS.previewUser, JSON.stringify(user));
        localStorage.setItem(
          STORAGE_KEYS.savedIds,
          JSON.stringify(savedRecipes.map((r) => r.id))
        );
      } catch {}
    }
  }, [isFirebaseAuthenticated, isPreviewSession, user, savedRecipes]);

  // Boot Firestore check + Auth listener
  useEffect(() => {
    testFirestoreConnection();

    let unsubscribeSaved: (() => void) | null = null;
    const unsubscribeAuth = onAuthStateChanged(auth, async (firebaseUser) => {
      if (unsubscribeSaved) {
        unsubscribeSaved();
        unsubscribeSaved = null;
      }

      if (firebaseUser) {
        setIsFirebaseAuthenticated(true);
        setIsPreviewSession(false);
        try {
          const profile = await ensureUserProfileDoc(firebaseUser);
          setUser(profile);
          unsubscribeSaved = subscribeSavedRecipes(firebaseUser.uid, (recipes) => {
            setSavedRecipes(recipes);
          });
          setScreen((prev) => {
            if (prev === 'auth-landing' || prev === 'login' || prev === 'register') {
              return profile.onboardingCompleted ? 'home' : 'welcome';
            }
            return prev;
          });
        } catch (err) {
          console.error('Profile sync error:', err);
        }
      } else {
        setIsFirebaseAuthenticated(false);
      }
      setAuthReady(true);
    });

    return () => {
      unsubscribeAuth();
      if (unsubscribeSaved) unsubscribeSaved();
    };
  }, []);

  const handleLogin = async (email: string, password: string) => {
    setAuthLoading(true);
    setAuthError(null);
    try {
      const profile = await loginWithEmail(email, password);
      setUser(profile);
      setScreen(profile.onboardingCompleted ? 'home' : 'welcome');
    } catch (err) {
      setAuthError(mapAuthErrorMessage(err));
    } finally {
      setAuthLoading(false);
    }
  };

  const handleRegister = async (email: string, password: string) => {
    setAuthLoading(true);
    setAuthError(null);
    try {
      const profile = await registerWithEmail(email, password);
      setUser(profile);
      setScreen('welcome');
    } catch (err) {
      setAuthError(mapAuthErrorMessage(err));
    } finally {
      setAuthLoading(false);
    }
  };

  const handleGoogleLogin = async () => {
    setAuthLoading(true);
    setAuthError(null);
    try {
      const profile = await loginWithGoogle();
      setUser(profile);
      setScreen(profile.onboardingCompleted ? 'home' : 'welcome');
    } catch (err) {
      setAuthError(mapAuthErrorMessage(err));
    } finally {
      setAuthLoading(false);
    }
  };

  const handleResetPassword = async (email: string) => {
    setAuthError(null);
    try {
      await sendPasswordReset(email);
    } catch (err) {
      setAuthError(mapAuthErrorMessage(err));
    }
  };

  const handleDemoEnter = () => {
    setAuthError(null);
    setIsPreviewSession(true);
    setUser(DEFAULT_PREVIEW_USER);
    setSavedRecipes(CURATED_RECIPES.filter((r) => INITIAL_SAVED_RECIPE_IDS.includes(r.id)));
    setScreen('welcome');
  };

  const handleCompleteOnboarding = async () => {
    setUser((prev) => ({ ...prev, onboardingCompleted: true }));
    if (isFirebaseAuthenticated && user.uid) {
      markOnboardingCompleted(user.uid).catch(() => {});
    }
    setScreen('home');
  };

  const handleToggleSave = async (recipe: Recipe) => {
    const exists = savedRecipes.some((r) => r.id === recipe.id);
    if (isFirebaseAuthenticated && user.uid) {
      if (exists) {
        await removeSavedRecipeFromFirestore(user.uid, recipe.id);
      } else {
        await saveRecipeToFirestore(user.uid, recipe);
      }
      return;
    }

    setSavedRecipes((prev) =>
      exists ? prev.filter((r) => r.id !== recipe.id) : [recipe, ...prev]
    );
  };

  const handleRemoveSaved = async (recipeId: string) => {
    if (isFirebaseAuthenticated && user.uid) {
      await removeSavedRecipeFromFirestore(user.uid, recipeId);
      return;
    }
    setSavedRecipes((prev) => prev.filter((r) => r.id !== recipeId));
  };

  const handleClearSaved = async () => {
    if (isFirebaseAuthenticated && user.uid) {
      await clearAllSavedRecipesFromFirestore(user.uid);
      return;
    }
    setSavedRecipes([]);
  };

  const handleUpdateProfile = async (displayName: string, avatarUrl: string) => {
    if (isFirebaseAuthenticated && user.uid) {
      await updateUserProfileDetails(user.uid, { displayName, avatarUrl });
    }
    setUser((prev) => ({ ...prev, displayName, avatarUrl }));
  };

  const handleChangePassword = async (newPassword: string) => {
    if (isFirebaseAuthenticated) {
      await changeFirebasePassword(newPassword);
    }
  };

  const handleLogout = async () => {
    if (isFirebaseAuthenticated) {
      await logoutFirebase();
    }
    setIsPreviewSession(false);
    setIsFirebaseAuthenticated(false);
    setAuthError(null);
    setScreen('auth-landing');
  };

  const handleFinishDish = () => {
    setUser((prev) => ({ ...prev, aiGuidesCooked: prev.aiGuidesCooked + 1 }));
    if (isFirebaseAuthenticated && user.uid) {
      incrementAiGuidesCooked(user.uid).catch(() => {});
    }
  };

  if (!authReady && !autostart && !isPreviewSession) {
    return (
      <div className="min-h-screen bg-light-surface flex items-center justify-center">
        <div className="flex flex-col items-center gap-md">
          <div className="w-12 h-12 rounded-full bg-light-primary text-light-on-primary flex items-center justify-center animate-pulse">
            <span className="material-symbols-outlined text-[24px]">skillet</span>
          </div>
          <span className="font-headline text-title-md text-light-on-surface">Cookly</span>
        </div>
      </div>
    );
  }

  // Auth & Onboarding screens (no bottom navigation bar)
  if (screen === 'auth-landing') {
    return (
      <AuthLandingScreen
        onGoLogin={() => {
          setAuthError(null);
          setScreen('login');
        }}
        onGoRegister={() => {
          setAuthError(null);
          setScreen('register');
        }}
        onGoogleLogin={handleGoogleLogin}
        onDemoEnter={handleDemoEnter}
        authLoading={authLoading}
        authError={authError}
      />
    );
  }

  if (screen === 'login') {
    return (
      <LoginScreen
        onBack={() => {
          setAuthError(null);
          setScreen('auth-landing');
        }}
        onGoRegister={() => {
          setAuthError(null);
          setScreen('register');
        }}
        onLogin={handleLogin}
        onGoogleLogin={handleGoogleLogin}
        onResetPassword={handleResetPassword}
        authLoading={authLoading}
        authError={authError}
      />
    );
  }

  if (screen === 'register') {
    return (
      <RegisterScreen
        onBack={() => {
          setAuthError(null);
          setScreen('auth-landing');
        }}
        onGoLogin={() => {
          setAuthError(null);
          setScreen('login');
        }}
        onRegister={handleRegister}
        onGoogleLogin={handleGoogleLogin}
        authLoading={authLoading}
        authError={authError}
      />
    );
  }

  if (screen === 'welcome') {
    return <WelcomeScreen userName={user.displayName} onEnter={handleCompleteOnboarding} />;
  }

  // Full-screen detail/cooking/chat flows (hide mobile bottom nav, show desktop top bar)
  if (screen === 'recipe-details') {
    const isSaved = savedRecipes.some((r) => r.id === selectedRecipe.id);
    const checkedIngredients = checkedByRecipe[selectedRecipe.id] || [];

    return (
      <div className="min-h-screen bg-light-surface flex flex-col">
        <DesktopTopBar currentScreen={screen} onNavigate={setScreen} user={user} />
        <RecipeDetailsScreen
          recipe={selectedRecipe}
          isSaved={isSaved}
          checkedIngredients={checkedIngredients}
          onToggleIngredient={(name) =>
            setCheckedByRecipe((prev) => ({
              ...prev,
              [selectedRecipe.id]: toggleIngredientInList(prev[selectedRecipe.id] || [], name),
            }))
          }
          onToggleSave={() => handleToggleSave(selectedRecipe)}
          onBack={() => setScreen('home')}
          onChatWithAi={() => setScreen('ai-chat')}
          onGenerateFood={() => setScreen('cooking-instructions')}
        />
      </div>
    );
  }

  if (screen === 'cooking-instructions') {
    return (
      <div className="min-h-screen bg-light-surface flex flex-col">
        <DesktopTopBar currentScreen={screen} onNavigate={setScreen} user={user} />
        <CookingInstructionsScreen
          recipe={selectedRecipe}
          onBack={() => setScreen('recipe-details')}
          onOpenChat={() => setScreen('ai-chat')}
          onFinishDish={handleFinishDish}
        />
      </div>
    );
  }

  if (screen === 'ai-chat') {
    return (
      <div className="min-h-screen bg-light-surface flex flex-col">
        <DesktopTopBar currentScreen={screen} onNavigate={setScreen} user={user} />
        <CooklyAiChatScreen
          recipe={selectedRecipe}
          user={user}
          isFirebaseAuthenticated={isFirebaseAuthenticated}
          onBack={() => setScreen('recipe-details')}
        />
      </div>
    );
  }

  if (screen === 'search') {
    return (
      <div className="min-h-screen bg-light-surface flex flex-col">
        <DesktopTopBar currentScreen={screen} onNavigate={setScreen} user={user} />
        <SearchRecipesScreen
          recipes={CURATED_RECIPES}
          initialCategory={searchInitialCategory}
          recentSearches={recentSearches}
          onRemoveRecent={(term) =>
            setRecentSearches((prev) => prev.filter((item) => item !== term))
          }
          onAddRecent={(term) =>
            setRecentSearches((prev) =>
              [term, ...prev.filter((i) => i.toLowerCase() !== term.toLowerCase())].slice(0, 6)
            )
          }
          onBack={() => {
            setSearchInitialCategory(null);
            setScreen('home');
          }}
          onSelectRecipe={(recipe) => {
            setSelectedRecipe(recipe);
            setScreen('recipe-details');
          }}
        />
      </div>
    );
  }

  // Primary 3-Destination Shell: Home, Saved, Account
  return (
    <div className="min-h-screen bg-light-surface flex flex-col justify-between">
      <DesktopTopBar currentScreen={screen} onNavigate={setScreen} user={user} />

      {screen === 'home' && (
        <HomeDiscoveryScreen
          user={user}
          recipes={CURATED_RECIPES}
          onOpenSearch={(category) => {
            setSearchInitialCategory(category || null);
            setScreen('search');
          }}
          onSelectRecipe={(recipe) => {
            setSelectedRecipe(recipe);
            setScreen('recipe-details');
          }}
          onOpenAccount={() => setScreen('account')}
        />
      )}

      {screen === 'saved' && (
        <SavedRecipesScreen
          savedRecipes={savedRecipes}
          onSelectRecipe={(recipe) => {
            setSelectedRecipe(recipe);
            setScreen('recipe-details');
          }}
          onCookNow={(recipe) => {
            setSelectedRecipe(recipe);
            setScreen('cooking-instructions');
          }}
          onRemoveRecipe={handleRemoveSaved}
          onClearAll={handleClearSaved}
          onExploreRecipes={() => setScreen('home')}
        />
      )}

      {screen === 'account' && (
        <AccountProfileScreen
          user={user}
          savedCount={savedRecipes.length}
          isFirebaseAuthenticated={isFirebaseAuthenticated}
          onOpenSaved={() => setScreen('saved')}
          onUpdateProfile={handleUpdateProfile}
          onChangePassword={handleChangePassword}
          onLogout={handleLogout}
        />
      )}

      <MobileBottomNav currentScreen={screen} onNavigate={setScreen} />
    </div>
  );
}

function AppShell() {
  const params =
    typeof window !== 'undefined' ? new URLSearchParams(window.location.search) : null;
  const isEmbedMobile = params?.get('embed') === 'mobile';
  const autostart = params?.get('autostart') === '1';

  const [viewMode, setViewMode] = useState<'mobile' | 'desktop'>('mobile');
  const [isDesktopViewport, setIsDesktopViewport] = useState<boolean>(() =>
    typeof window !== 'undefined' ? window.innerWidth >= 768 : true
  );

  useEffect(() => {
    const onResize = () => setIsDesktopViewport(window.innerWidth >= 768);
    window.addEventListener('resize', onResize);
    return () => window.removeEventListener('resize', onResize);
  }, []);

  if (isEmbedMobile || !isDesktopViewport || viewMode === 'desktop') {
    return (
      <>
        {!isEmbedMobile && isDesktopViewport && (
          <div className="fixed bottom-5 right-5 z-50 flex items-center gap-xs rounded-full bg-light-on-surface text-light-on-primary p-xs shadow-xl border border-light-outline-variant/30">
            <button
              type="button"
              onClick={() => setViewMode('mobile')}
              className="inline-flex items-center gap-xs px-md py-xs rounded-full font-label text-label-md hover:bg-white/10 transition-colors cursor-pointer"
            >
              <span className="material-symbols-outlined text-[16px]" aria-hidden="true">
                smartphone
              </span>
              <span>Mobile Preview</span>
            </button>
            <button
              type="button"
              onClick={() => setViewMode('desktop')}
              className="inline-flex items-center gap-xs px-md py-xs rounded-full bg-light-primary text-light-on-primary font-label text-label-md cursor-pointer"
            >
              <span className="material-symbols-outlined text-[16px]" aria-hidden="true">
                desktop_windows
              </span>
              <span>Desktop</span>
            </button>
          </div>
        )}
        <CooklyApp />
      </>
    );
  }

  const iframeSrc = `/?embed=mobile${autostart ? '&autostart=1' : ''}`;

  return (
    <div className="min-h-screen w-full bg-[#EFECE6] flex flex-col items-center justify-center p-lg gap-md">
      <div className="w-full max-w-4xl flex items-center justify-between gap-md px-md">
        <div className="flex items-center gap-sm">
          <div className="w-9 h-9 rounded-full bg-light-primary text-light-on-primary flex items-center justify-center shadow-sm">
            <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
              skillet
            </span>
          </div>
          <div>
            <h1 className="font-headline text-title-md text-light-on-surface leading-tight">
              Cookly Mobile Preview
            </h1>
            <p className="font-body text-body-sm text-light-on-surface-variant">
              Interactive 390 × 844 Android viewport · Use &ldquo;Explore Preview&rdquo; or sign in
            </p>
          </div>
        </div>

        <div className="inline-flex items-center gap-xs rounded-full bg-light-surface-container-lowest p-xs border border-light-outline-variant/60 shadow-sm">
          <button
            type="button"
            onClick={() => setViewMode('mobile')}
            className="inline-flex items-center gap-xs px-md py-xs rounded-full bg-light-primary text-light-on-primary font-label text-label-md cursor-pointer"
          >
            <span className="material-symbols-outlined text-[16px]" aria-hidden="true">
              smartphone
            </span>
            <span>Mobile (390px)</span>
          </button>
          <button
            type="button"
            onClick={() => setViewMode('desktop')}
            className="inline-flex items-center gap-xs px-md py-xs rounded-full text-light-on-surface-variant hover:text-light-primary font-label text-label-md cursor-pointer"
          >
            <span className="material-symbols-outlined text-[16px]" aria-hidden="true">
              desktop_windows
            </span>
            <span>Full Web</span>
          </button>
        </div>
      </div>

      {/* Android Phone Device Bezel */}
      <div className="relative w-[390px] h-[820px] max-h-[calc(100vh-100px)] rounded-[40px] bg-[#1B1C1A] p-[10px] shadow-[0_24px_60px_-12px_rgba(27,28,26,0.35)] border border-[#343632]">
        <div className="w-full h-full rounded-[30px] overflow-hidden bg-light-surface flex flex-col">
          {/* Android Status Bar Safe Area */}
          <div
            aria-hidden="true"
            className="h-7 shrink-0 bg-light-surface flex items-center justify-between px-5 border-b border-light-outline-variant/20 select-none"
          >
            <span className="font-mono text-[11px] font-semibold text-light-on-surface">9:41</span>
            <span className="w-3 h-3 rounded-full bg-[#1B1C1A]" />
            <div className="flex items-center gap-1 text-light-on-surface">
              <span className="material-symbols-outlined text-[13px]">signal_cellular_alt</span>
              <span className="material-symbols-outlined text-[13px]">wifi</span>
              <span className="material-symbols-outlined text-[13px]">battery_full</span>
            </div>
          </div>

          <iframe
            title="Cookly Android Mobile Preview"
            src={iframeSrc}
            className="w-full flex-1 border-0"
          />
        </div>
      </div>
    </div>
  );
}

export default function App() {
  return (
    <AppErrorBoundary>
      <AppShell />
    </AppErrorBoundary>
  );
}
