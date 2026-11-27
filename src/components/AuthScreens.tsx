import React, { useState } from 'react';
import { STITCH_IMAGES } from '../data/recipes';
import { validateConfirmPassword, validateEmail, validatePassword, getGreetingByHour } from '../utils/recipeLogic';
import { SafeImage } from './SafeImage';

interface AuthLandingProps {
  onGoLogin: () => void;
  onGoRegister: () => void;
  onGoogleLogin: () => Promise<void>;
  onDemoEnter: () => void;
  authLoading: boolean;
  authError: string | null;
}

export const AuthLandingScreen: React.FC<AuthLandingProps> = ({
  onGoLogin,
  onGoRegister,
  onGoogleLogin,
  onDemoEnter,
  authLoading,
  authError,
}) => {
  return (
    <div className="min-h-screen w-full bg-light-surface flex flex-col">
      <div className="w-full max-w-[390px] md:max-w-5xl mx-auto flex-1 flex flex-col justify-between px-xl md:px-3xl py-lg md:py-2xl gap-lg md:gap-2xl">
        {/* Brand Header */}
        <header className="flex items-center justify-between pt-xs">
          <div className="flex items-center gap-sm">
            <div className="w-10 h-10 rounded-full bg-light-primary flex items-center justify-center text-light-on-primary shadow-sm">
              <span className="material-symbols-outlined text-[22px]" aria-hidden="true">
                skillet
              </span>
            </div>
            <div className="flex flex-col">
              <span className="font-headline text-headline-sm text-light-on-surface tracking-tight">Cookly</span>
              <span className="font-label text-label-md text-light-secondary">Discover · Cook · Enjoy</span>
            </div>
          </div>
          <span className="inline-flex items-center gap-xs px-md py-xs rounded-full bg-accent-soft text-light-secondary">
            <span className="material-symbols-outlined text-[14px]" aria-hidden="true">
              auto_awesome
            </span>
            <span className="font-label text-label-md">Gemini AI</span>
          </span>
        </header>

        {/* Main Content: stacked on mobile, 2-column split on desktop */}
        <main className="flex-1 grid grid-cols-1 md:grid-cols-2 items-center gap-lg md:gap-3xl">
          <div className="relative rounded-2xl overflow-hidden shadow-[0_12px_32px_-8px_rgba(27,28,26,0.14)] bg-light-surface-container-low">
            <SafeImage
              src={STITCH_IMAGES.heroAuthTable}
              alt="Warm wooden dining table with artisan dishes, fresh basil, and roasted chicken"
              className="w-full h-[270px] md:h-[480px] object-cover"
            />
          </div>

          <div className="flex flex-col gap-lg md:gap-2xl">
            <div className="flex flex-col gap-sm text-center md:text-left px-sm md:px-0">
              <h1 className="font-headline text-display-lg-mobile md:text-display-lg text-light-on-surface text-balance">
                Your next favourite meal starts here.
              </h1>
              <p className="font-body text-body-md md:text-body-lg text-light-on-surface-variant text-pretty">
                Explore curated global recipes, step-by-step AI cooking guidance, and instant ingredient swaps tailored to your kitchen.
              </p>
            </div>

            {authError && (
              <div role="alert" className="rounded-lg bg-light-error-container px-lg py-md text-body-sm text-light-on-error-container">
                {authError}
              </div>
            )}

            <div className="flex flex-col gap-sm md:gap-md pb-xs">
              <button
                type="button"
                onClick={onGoLogin}
                className="w-full inline-flex items-center justify-center gap-sm px-2xl py-md md:py-lg rounded-full bg-light-primary text-light-on-primary shadow-sm hover:opacity-95 active:scale-[0.98] transition-all cursor-pointer"
              >
                <span className="font-label text-label-lg">Log In</span>
              </button>

              <button
                type="button"
                onClick={onGoRegister}
                className="w-full inline-flex items-center justify-center gap-sm px-2xl py-lg rounded-full bg-light-surface-container-lowest text-light-primary border border-light-outline-variant hover:bg-light-surface-container-low active:scale-[0.98] transition-all cursor-pointer"
              >
                <span className="font-label text-label-lg">Create Account</span>
              </button>

              <div className="flex items-center justify-between pt-xs gap-md">
                <button
                  type="button"
                  disabled={authLoading}
                  onClick={onGoogleLogin}
                  className="flex-1 inline-flex items-center justify-center gap-xs px-lg py-sm rounded-full bg-light-surface-container-low text-light-on-surface font-label text-label-md hover:bg-light-surface-container transition-colors cursor-pointer disabled:opacity-60"
                >
                  <span className="material-symbols-outlined text-[16px]" aria-hidden="true">
                    account_circle
                  </span>
                  <span>Continue with Google</span>
                </button>
                <button
                  type="button"
                  onClick={onDemoEnter}
                  className="px-md py-sm font-label text-label-md text-light-primary hover:underline whitespace-nowrap cursor-pointer"
                >
                  Explore Preview
                </button>
              </div>
            </div>
          </div>
        </main>

        <div className="hidden md:block" />
      </div>
    </div>
  );
};

interface LoginScreenProps {
  onBack: () => void;
  onGoRegister: () => void;
  onLogin: (email: string, password: string) => Promise<void>;
  onGoogleLogin: () => Promise<void>;
  onResetPassword: (email: string) => Promise<void>;
  authLoading: boolean;
  authError: string | null;
}

export const LoginScreen: React.FC<LoginScreenProps> = ({
  onBack,
  onGoRegister,
  onLogin,
  onGoogleLogin,
  onResetPassword,
  authLoading,
  authError,
}) => {
  const [email, setEmail] = useState('maya.lin@cookly.app');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [emailError, setEmailError] = useState<string | null>(null);
  const [pwError, setPwError] = useState<string | null>(null);
  const [resetMessage, setResetMessage] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const eErr = validateEmail(email);
    const pErr = password.length < 6 ? 'Password must be at least 6 characters.' : null;
    setEmailError(eErr);
    setPwError(pErr);
    if (eErr || pErr) return;
    await onLogin(email, password);
  };

  const handleForgotPassword = async () => {
    const eErr = validateEmail(email);
    if (eErr) {
      setEmailError('Enter your email above to receive a password reset link.');
      return;
    }
    setEmailError(null);
    await onResetPassword(email);
    setResetMessage(`Password reset instructions requested for ${email.trim()}.`);
  };

  return (
    <div className="min-h-screen w-full bg-light-surface flex flex-col">
      <div className="min-h-screen w-full max-w-[390px] md:max-w-md mx-auto flex flex-col justify-between px-xl py-2xl gap-2xl">
        <header className="flex items-center justify-between">
          <button
            type="button"
            onClick={onBack}
            aria-label="Back to welcome"
            className="inline-flex items-center justify-center w-11 h-11 rounded-full bg-light-surface-container-lowest text-light-on-surface border border-light-outline-variant/60 shadow-sm hover:bg-light-surface-container-low cursor-pointer"
          >
            <span className="material-symbols-outlined text-[20px]">arrow_back</span>
          </button>
          <div className="flex items-center gap-xs">
            <span className="material-symbols-outlined text-[20px] text-light-primary" aria-hidden="true">
              skillet
            </span>
            <span className="font-headline text-title-md text-light-primary">Cookly</span>
          </div>
          <div className="w-11" />
        </header>

        <main className="flex-1 flex flex-col gap-2xl pt-md">
          <div className="flex flex-col gap-xs">
            <h1 className="font-headline text-headline-lg-mobile text-light-on-surface">Welcome back</h1>
            <p className="font-body text-body-md text-light-on-surface-variant">
              Sign in to access your saved recipes and Cookly AI kitchen assistant.
            </p>
          </div>

          {authError && (
            <div role="alert" className="rounded-lg bg-light-error-container px-lg py-md text-body-sm text-light-on-error-container">
              {authError}
            </div>
          )}

          <form onSubmit={handleSubmit} className="flex flex-col gap-lg" noValidate>
            <label className="flex flex-col gap-xs">
              <span className="font-label text-label-md text-light-on-surface">Email address</span>
              <div className="relative flex items-center">
                <span aria-hidden="true" className="material-symbols-outlined text-[20px] text-light-outline absolute left-lg pointer-events-none">
                  mail
                </span>
                <input
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="you@cookly.app"
                  inputMode="email"
                  required
                  className="w-full rounded-lg bg-light-surface-container-lowest border border-light-outline-variant pl-11 pr-lg py-md text-body-md text-light-on-surface placeholder:text-light-outline focus:border-light-primary focus:ring-1 focus:ring-light-primary outline-none"
                />
              </div>
              {emailError && (
                <span role="alert" className="font-body text-body-sm text-light-error">
                  {emailError}
                </span>
              )}
            </label>

            <div className="flex flex-col gap-xs">
              <label className="flex flex-col gap-xs">
                <span className="font-label text-label-md text-light-on-surface">Password</span>
                <div className="relative flex items-center">
                  <span aria-hidden="true" className="material-symbols-outlined text-[20px] text-light-outline absolute left-lg pointer-events-none">
                    lock
                  </span>
                  <input
                    type={showPassword ? 'text' : 'password'}
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    placeholder="Enter your password"
                    autoComplete="current-password"
                    required
                    className="w-full rounded-lg bg-light-surface-container-lowest border border-light-outline-variant pl-11 pr-12 py-md text-body-md text-light-on-surface placeholder:text-light-outline focus:border-light-primary focus:ring-1 focus:ring-light-primary outline-none"
                  />
                  <button
                    type="button"
                    onClick={() => setShowPassword((prev) => !prev)}
                    aria-label="Toggle password visibility"
                    className="absolute right-md inline-flex items-center justify-center w-9 h-9 rounded-full text-light-on-surface-variant hover:bg-light-surface-container-low cursor-pointer"
                  >
                    <span className="material-symbols-outlined text-[20px]">
                      {showPassword ? 'visibility_off' : 'visibility'}
                    </span>
                  </button>
                </div>
              </label>
              <div className="flex items-center justify-between pt-xs">
                {pwError ? (
                  <span role="alert" className="font-body text-body-sm text-light-error">
                    {pwError}
                  </span>
                ) : (
                  <span />
                )}
                <button
                  type="button"
                  onClick={handleForgotPassword}
                  className="ml-auto font-label text-label-md text-light-secondary hover:underline cursor-pointer"
                >
                  Forgot password?
                </button>
              </div>
            </div>

            {resetMessage && (
              <div className="rounded-lg bg-success-soft px-lg py-md flex items-start gap-sm">
                <span className="material-symbols-outlined text-[18px] text-success mt-0.5" aria-hidden="true">
                  check_circle
                </span>
                <p className="font-body text-body-sm text-light-on-primary-container">{resetMessage}</p>
              </div>
            )}

            <div className="pt-sm flex flex-col gap-md">
              <button
                type="submit"
                disabled={authLoading}
                className="w-full inline-flex items-center justify-center gap-sm px-2xl py-lg rounded-full bg-light-primary text-light-on-primary shadow-sm hover:opacity-95 active:scale-[0.98] transition-all cursor-pointer disabled:opacity-60"
              >
                <span className="font-label text-label-lg">{authLoading ? 'Signing in...' : 'Log In'}</span>
              </button>

              <button
                type="button"
                disabled={authLoading}
                onClick={onGoogleLogin}
                className="w-full inline-flex items-center justify-center gap-sm px-2xl py-md rounded-full bg-light-surface-container-lowest text-light-on-surface border border-light-outline-variant hover:bg-light-surface-container-low transition-colors cursor-pointer disabled:opacity-60"
              >
                <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                  account_circle
                </span>
                <span className="font-label text-label-lg">Sign in with Google</span>
              </button>
            </div>
          </form>
        </main>

        <footer className="text-center pb-sm">
          <p className="font-body text-body-md text-light-on-surface-variant">
            New to Cookly?{' '}
            <button
              type="button"
              onClick={onGoRegister}
              className="font-label text-label-lg text-light-primary hover:underline ml-xs cursor-pointer"
            >
              Create Account
            </button>
          </p>
        </footer>
      </div>
    </div>
  );
};

interface RegisterScreenProps {
  onBack: () => void;
  onGoLogin: () => void;
  onRegister: (email: string, password: string) => Promise<void>;
  onGoogleLogin: () => Promise<void>;
  authLoading: boolean;
  authError: string | null;
}

export const RegisterScreen: React.FC<RegisterScreenProps> = ({
  onBack,
  onGoLogin,
  onRegister,
  onGoogleLogin,
  authLoading,
  authError,
}) => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [showPw, setShowPw] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);
  const [emailError, setEmailError] = useState<string | null>(null);
  const [pwError, setPwError] = useState<string | null>(null);
  const [confirmError, setConfirmError] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const eErr = validateEmail(email);
    const pErr = validatePassword(password);
    const cErr = validateConfirmPassword(password, confirm);
    setEmailError(eErr);
    setPwError(pErr);
    setConfirmError(cErr);
    if (eErr || pErr || cErr) return;
    await onRegister(email, password);
  };

  return (
    <div className="min-h-screen w-full bg-light-surface flex flex-col">
      <div className="min-h-screen w-full max-w-[390px] md:max-w-md mx-auto flex flex-col justify-between px-xl py-2xl gap-2xl">
        <header className="flex items-center justify-between">
          <button
            type="button"
            onClick={onBack}
            aria-label="Back to welcome"
            className="inline-flex items-center justify-center w-11 h-11 rounded-full bg-light-surface-container-lowest text-light-on-surface border border-light-outline-variant/60 shadow-sm hover:bg-light-surface-container-low cursor-pointer"
          >
            <span className="material-symbols-outlined text-[20px]">arrow_back</span>
          </button>
          <div className="flex items-center gap-xs">
            <span className="material-symbols-outlined text-[20px] text-light-primary" aria-hidden="true">
              skillet
            </span>
            <span className="font-headline text-title-md text-light-primary">Cookly</span>
          </div>
          <div className="w-11" />
        </header>

        <main className="flex-1 flex flex-col gap-2xl pt-md">
          <div className="flex flex-col gap-xs">
            <h1 className="font-headline text-headline-lg-mobile text-light-on-surface">Start your kitchen</h1>
            <p className="font-body text-body-md text-light-on-surface-variant">
              Create your Cookly account to save recipes and cook with Gemini AI.
            </p>
          </div>

          {authError && (
            <div role="alert" className="rounded-lg bg-light-error-container px-lg py-md text-body-sm text-light-on-error-container">
              {authError}
            </div>
          )}

          <form onSubmit={handleSubmit} className="flex flex-col gap-lg" noValidate>
            <label className="flex flex-col gap-xs">
              <span className="font-label text-label-md text-light-on-surface">Email address</span>
              <div className="relative flex items-center">
                <span aria-hidden="true" className="material-symbols-outlined text-[20px] text-light-outline absolute left-lg pointer-events-none">
                  mail
                </span>
                <input
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="maya.lin@cookly.app"
                  inputMode="email"
                  required
                  className="w-full rounded-lg bg-light-surface-container-lowest border border-light-outline-variant pl-11 pr-lg py-md text-body-md text-light-on-surface placeholder:text-light-outline focus:border-light-primary focus:ring-1 focus:ring-light-primary outline-none"
                />
              </div>
              {emailError && (
                <span role="alert" className="font-body text-body-sm text-light-error">
                  {emailError}
                </span>
              )}
            </label>

            <div className="flex flex-col gap-xs">
              <label className="flex flex-col gap-xs">
                <span className="font-label text-label-md text-light-on-surface">Password</span>
                <div className="relative flex items-center">
                  <span aria-hidden="true" className="material-symbols-outlined text-[20px] text-light-outline absolute left-lg pointer-events-none">
                    lock
                  </span>
                  <input
                    type={showPw ? 'text' : 'password'}
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    placeholder="Minimum 8 characters"
                    autoComplete="new-password"
                    required
                    className="w-full rounded-lg bg-light-surface-container-lowest border border-light-outline-variant pl-11 pr-12 py-md text-body-md text-light-on-surface placeholder:text-light-outline focus:border-light-primary focus:ring-1 focus:ring-light-primary outline-none"
                  />
                  <button
                    type="button"
                    onClick={() => setShowPw((prev) => !prev)}
                    aria-label="Toggle password visibility"
                    className="absolute right-md inline-flex items-center justify-center w-9 h-9 rounded-full text-light-on-surface-variant hover:bg-light-surface-container-low cursor-pointer"
                  >
                    <span className="material-symbols-outlined text-[20px]">
                      {showPw ? 'visibility_off' : 'visibility'}
                    </span>
                  </button>
                </div>
              </label>
              <span className={`font-body text-body-sm ${pwError ? 'text-light-error' : 'text-light-on-surface-variant'}`}>
                {pwError || 'Use at least 8 characters with a number.'}
              </span>
            </div>

            <label className="flex flex-col gap-xs">
              <span className="font-label text-label-md text-light-on-surface">Confirm password</span>
              <div className="relative flex items-center">
                <span aria-hidden="true" className="material-symbols-outlined text-[20px] text-light-outline absolute left-lg pointer-events-none">
                  verified_user
                </span>
                <input
                  type={showConfirm ? 'text' : 'password'}
                  value={confirm}
                  onChange={(e) => setConfirm(e.target.value)}
                  placeholder="Re-enter your password"
                  autoComplete="new-password"
                  required
                  className="w-full rounded-lg bg-light-surface-container-lowest border border-light-outline-variant pl-11 pr-12 py-md text-body-md text-light-on-surface placeholder:text-light-outline focus:border-light-primary focus:ring-1 focus:ring-light-primary outline-none"
                />
                <button
                  type="button"
                  onClick={() => setShowConfirm((prev) => !prev)}
                  aria-label="Toggle confirm password visibility"
                  className="absolute right-md inline-flex items-center justify-center w-9 h-9 rounded-full text-light-on-surface-variant hover:bg-light-surface-container-low cursor-pointer"
                >
                  <span className="material-symbols-outlined text-[20px]">
                    {showConfirm ? 'visibility_off' : 'visibility'}
                  </span>
                </button>
              </div>
              {confirmError && (
                <span role="alert" className="font-body text-body-sm text-light-error">
                  {confirmError}
                </span>
              )}
            </label>

            <div className="pt-sm flex flex-col gap-md">
              <button
                type="submit"
                disabled={authLoading}
                className="w-full inline-flex items-center justify-center gap-sm px-2xl py-lg rounded-full bg-light-primary text-light-on-primary shadow-sm hover:opacity-95 active:scale-[0.98] transition-all cursor-pointer disabled:opacity-60"
              >
                <span className="font-label text-label-lg">
                  {authLoading ? 'Creating Account...' : 'Create Account'}
                </span>
              </button>

              <button
                type="button"
                disabled={authLoading}
                onClick={onGoogleLogin}
                className="w-full inline-flex items-center justify-center gap-sm px-2xl py-md rounded-full bg-light-surface-container-lowest text-light-on-surface border border-light-outline-variant hover:bg-light-surface-container-low transition-colors cursor-pointer disabled:opacity-60"
              >
                <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                  account_circle
                </span>
                <span className="font-label text-label-lg">Continue with Google</span>
              </button>
            </div>
          </form>
        </main>

        <footer className="text-center pb-sm">
          <p className="font-body text-body-md text-light-on-surface-variant">
            Already have an account?{' '}
            <button
              type="button"
              onClick={onGoLogin}
              className="font-label text-label-lg text-light-primary hover:underline ml-xs cursor-pointer"
            >
              Log In
            </button>
          </p>
        </footer>
      </div>
    </div>
  );
};

interface WelcomeScreenProps {
  userName: string;
  onEnter: () => void;
}

export const WelcomeScreen: React.FC<WelcomeScreenProps> = ({ userName, onEnter }) => {
  const greeting = getGreetingByHour(new Date().getHours());
  const firstName = userName.split(' ')[0] || 'Chef';

  return (
    <div className="relative min-h-[100dvh] w-full overflow-hidden flex flex-col justify-between bg-light-on-surface">
      <SafeImage
        src={STITCH_IMAGES.welcomeBgKitchen}
        alt="Fresh culinary ingredients on a dark kitchen counter"
        className="absolute inset-0 w-full h-full object-cover"
      />
      <div className="absolute inset-0 bg-gradient-to-b from-light-scrim/55 via-light-scrim/35 to-light-scrim/85" />

      <div className="relative z-10 w-full max-w-[390px] md:max-w-3xl mx-auto flex-1 flex flex-col justify-between px-xl py-2xl md:py-3xl gap-xl">
        <header className="flex items-center justify-between gap-sm">
          <div className="inline-flex items-center gap-sm px-md py-sm rounded-full bg-light-surface-container-lowest/90 text-light-on-surface shadow-sm">
            <span className="material-symbols-outlined text-[18px] text-light-primary" aria-hidden="true">
              skillet
            </span>
            <span className="font-label text-label-lg text-light-primary">Cookly</span>
          </div>
          <span className="inline-flex items-center gap-xs px-md py-xs rounded-full bg-light-primary text-light-on-primary">
            <span className="material-symbols-outlined text-[14px]" aria-hidden="true">
              auto_awesome
            </span>
            <span className="font-label text-label-md">Ready to cook</span>
          </span>
        </header>

        <main className="flex flex-col gap-xl md:gap-2xl w-full max-w-xl">
          <div className="flex flex-col gap-md">
            <span className="font-label text-label-lg text-light-primary-container">
              {greeting}, {firstName}
            </span>
            <h1 className="font-headline text-display-lg-mobile md:text-display-lg text-light-on-primary text-balance">
              Your personal kitchen, reimagined.
            </h1>
            <p className="font-body text-body-md md:text-body-lg text-light-on-primary/90 text-pretty">
              Discover handpicked recipes from around the world, generate clear step-by-step cooking guides, and ask Cookly AI anything while you cook.
            </p>
          </div>

          <button
            type="button"
            onClick={onEnter}
            className="w-full md:w-auto md:self-start inline-flex items-center justify-center gap-sm px-3xl py-lg rounded-full bg-light-primary text-light-on-primary shadow-lg hover:opacity-95 active:scale-[0.98] transition-all cursor-pointer"
          >
            <span className="font-label text-label-lg">Enter</span>
            <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
              arrow_forward
            </span>
          </button>
        </main>
      </div>
    </div>
  );
};
