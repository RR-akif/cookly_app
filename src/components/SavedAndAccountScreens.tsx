import React, { useState } from 'react';
import { STITCH_IMAGES } from '../data/recipes';
import { Recipe, UserProfile } from '../types/cookly';
import { validatePassword } from '../utils/recipeLogic';
import { SafeImage } from './SafeImage';

interface SavedRecipesProps {
  savedRecipes: Recipe[];
  onSelectRecipe: (recipe: Recipe) => void;
  onCookNow: (recipe: Recipe) => void;
  onRemoveRecipe: (recipeId: string) => void;
  onClearAll: () => void;
  onExploreRecipes: () => void;
}

export const SavedRecipesScreen: React.FC<SavedRecipesProps> = ({
  savedRecipes,
  onSelectRecipe,
  onCookNow,
  onRemoveRecipe,
  onClearAll,
  onExploreRecipes,
}) => {
  return (
    <div className="flex-1 flex flex-col">
      <header className="sticky top-0 z-20 bg-light-surface/95 backdrop-blur-md px-xl md:px-2xl pt-xl pb-md border-b border-light-outline-variant/30">
        <div className="max-w-5xl mx-auto flex items-center justify-between">
          <div className="flex flex-col">
            <h1 className="font-headline text-headline-lg-mobile md:text-headline-lg text-light-on-surface">
              Saved Recipes
            </h1>
            <span className="font-body text-body-sm text-light-on-surface-variant tabular-nums">
              {savedRecipes.length} favourite {savedRecipes.length === 1 ? 'dish' : 'dishes'}
            </span>
          </div>
          {savedRecipes.length > 0 && (
            <button
              type="button"
              onClick={onClearAll}
              className="px-md py-xs rounded-full bg-light-surface-container-low text-light-on-surface-variant font-label text-label-md border border-light-outline-variant/60 hover:bg-light-surface-container cursor-pointer"
            >
              Clear all
            </button>
          )}
        </div>
      </header>

      <main className="flex-1 max-w-5xl w-full mx-auto px-xl md:px-2xl py-xl flex flex-col gap-lg">
        {savedRecipes.length === 0 ? (
          <section className="flex-1 flex flex-col items-center justify-center text-center px-lg py-3xl gap-lg">
            <div className="w-20 h-20 rounded-full bg-light-primary-container text-light-on-primary-container flex items-center justify-center">
              <span className="material-symbols-outlined text-[36px]" aria-hidden="true">
                bookmark_heart
              </span>
            </div>
            <div className="flex flex-col gap-xs w-full max-w-sm">
              <h2 className="font-headline text-headline-md text-light-on-surface">No saved recipes yet</h2>
              <p className="font-body text-body-md text-light-on-surface-variant text-pretty">
                Tap the heart icon on any dish to build your personal Cookly recipe book.
              </p>
            </div>
            <button
              type="button"
              onClick={onExploreRecipes}
              className="px-2xl py-md rounded-full bg-light-primary text-light-on-primary font-label text-label-lg shadow-sm hover:opacity-95 cursor-pointer"
            >
              Explore Recipes
            </button>
          </section>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-lg">
            {savedRecipes.map((recipe) => (
              <article
                key={recipe.id}
                className="rounded-xl bg-light-surface-container-lowest p-md shadow-[0_4px_20px_-2px_rgba(27,28,26,0.06)] flex items-center gap-md"
              >
                <button
                  type="button"
                  onClick={() => onSelectRecipe(recipe)}
                  className="shrink-0 rounded-lg overflow-hidden cursor-pointer"
                  aria-label={`View ${recipe.title}`}
                >
                  <SafeImage
                    src={recipe.imageUrl}
                    alt={recipe.title}
                    className="w-24 h-24 rounded-lg object-cover"
                  />
                </button>
                <div className="flex-1 flex flex-col gap-xs min-w-0">
                  <button
                    type="button"
                    onClick={() => onSelectRecipe(recipe)}
                    className="flex flex-col gap-xs text-left cursor-pointer"
                  >
                    <h2 className="font-title text-title-md text-light-on-surface truncate">
                      {recipe.title}
                    </h2>
                    <p className="font-body text-body-sm text-light-on-surface-variant tabular-nums">
                      {recipe.prepTimeMinutes + recipe.cookTimeMinutes} min · {recipe.difficulty}
                    </p>
                  </button>
                  <div className="flex items-center justify-between pt-xs gap-sm">
                    <button
                      type="button"
                      onClick={() => onCookNow(recipe)}
                      className="font-label text-label-md text-light-primary hover:underline cursor-pointer"
                    >
                      Cook now
                    </button>
                    <button
                      type="button"
                      onClick={() => onRemoveRecipe(recipe.id)}
                      aria-label={`Remove ${recipe.title}`}
                      className="inline-flex items-center gap-xs px-md py-xs rounded-full bg-accent-soft text-light-secondary font-label text-label-md hover:opacity-90 cursor-pointer"
                    >
                      <span className="material-symbols-outlined text-[14px]" aria-hidden="true">
                        heart_minus
                      </span>
                      <span>Remove</span>
                    </button>
                  </div>
                </div>
              </article>
            ))}
          </div>
        )}
      </main>
    </div>
  );
};

interface AccountProfileProps {
  user: UserProfile;
  savedCount: number;
  isFirebaseAuthenticated: boolean;
  onOpenSaved: () => void;
  onUpdateProfile: (displayName: string, avatarUrl: string) => Promise<void>;
  onChangePassword: (newPassword: string) => Promise<void>;
  onLogout: () => Promise<void>;
}

const AVATAR_CHOICES = [
  STITCH_IMAGES.avatarMaya,
  STITCH_IMAGES.heroAuthTable,
  STITCH_IMAGES.recipeButterChicken,
  STITCH_IMAGES.recipeAvocadoToast,
];

export const AccountProfileScreen: React.FC<AccountProfileProps> = ({
  user,
  savedCount,
  isFirebaseAuthenticated,
  onOpenSaved,
  onUpdateProfile,
  onChangePassword,
  onLogout,
}) => {
  const [editingProfile, setEditingProfile] = useState(false);
  const [changingPassword, setChangingPassword] = useState(false);
  const [nameDraft, setNameDraft] = useState(user.displayName);
  const [avatarDraft, setAvatarDraft] = useState(user.avatarUrl);
  const [newPassword, setNewPassword] = useState('');
  const [statusMessage, setStatusMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  const handleSaveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!nameDraft.trim()) {
      setErrorMessage('Display name cannot be empty.');
      return;
    }
    setSaving(true);
    setErrorMessage(null);
    try {
      await onUpdateProfile(nameDraft.trim(), avatarDraft);
      setEditingProfile(false);
      setStatusMessage('Profile updated.');
    } catch (err) {
      setErrorMessage(err instanceof Error ? err.message : 'Failed to update profile.');
    } finally {
      setSaving(false);
    }
  };

  const handleSavePassword = async (e: React.FormEvent) => {
    e.preventDefault();
    const pwErr = validatePassword(newPassword);
    if (pwErr) {
      setErrorMessage(pwErr);
      return;
    }
    setSaving(true);
    setErrorMessage(null);
    try {
      await onChangePassword(newPassword);
      setChangingPassword(false);
      setNewPassword('');
      setStatusMessage(
        isFirebaseAuthenticated
          ? 'Password updated in Firebase Authentication.'
          : 'Password updated for this preview session.'
      );
    } catch (err) {
      setErrorMessage(err instanceof Error ? err.message : 'Unable to update password.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="flex-1 flex flex-col">
      <header className="sticky top-0 z-20 bg-light-surface/95 backdrop-blur-md px-xl md:px-2xl pt-xl pb-md border-b border-light-outline-variant/30">
        <div className="w-full max-w-3xl mx-auto">
          <h1 className="font-headline text-headline-lg-mobile md:text-headline-lg text-light-on-surface">
            Account
          </h1>
        </div>
      </header>

      <main className="flex-1 max-w-3xl w-full mx-auto px-xl md:px-2xl py-xl flex flex-col gap-2xl">
        {/* Profile Identity Card */}
        <section className="rounded-2xl bg-light-surface-container-lowest p-xl shadow-[0_4px_20px_-2px_rgba(27,28,26,0.06)] flex items-center gap-lg">
          <SafeImage
            src={user.avatarUrl || STITCH_IMAGES.avatarMaya}
            alt={`${user.displayName} profile`}
            className="w-16 h-16 rounded-full object-cover border-2 border-light-primary-container shrink-0"
          />
          <div className="flex flex-col gap-xs flex-1 min-w-0">
            <h2 className="font-headline text-headline-sm text-light-on-surface truncate">
              {user.displayName}
            </h2>
            <p className="font-body text-body-md text-light-on-surface-variant truncate">{user.email}</p>
            <span className="self-start px-sm py-xs rounded-full bg-light-primary-container text-light-on-primary-container font-label text-label-md">
              Home Chef · Member since {user.memberSince}
            </span>
          </div>
        </section>

        {statusMessage && (
          <div className="rounded-lg bg-success-soft px-lg py-md text-body-sm text-light-on-primary-container">
            {statusMessage}
          </div>
        )}
        {errorMessage && (
          <div role="alert" className="rounded-lg bg-light-error-container px-lg py-md text-body-sm text-light-on-error-container">
            {errorMessage}
          </div>
        )}

        {/* Stats Grid */}
        <section className="grid grid-cols-2 gap-md">
          <button
            type="button"
            onClick={onOpenSaved}
            className="rounded-xl bg-light-surface-container-lowest p-lg shadow-[0_4px_20px_-2px_rgba(27,28,26,0.06)] flex flex-col gap-xs text-left hover:shadow-md transition-shadow cursor-pointer"
          >
            <div className="flex items-center justify-between w-full">
              <span
                className="material-symbols-outlined text-[20px] text-accent"
                style={{ fontVariationSettings: "'FILL' 1" }}
                aria-hidden="true"
              >
                favorite
              </span>
              <span className="material-symbols-outlined text-[18px] text-light-outline" aria-hidden="true">
                chevron_right
              </span>
            </div>
            <span className="font-headline text-headline-md text-light-on-surface tabular-nums">
              {savedCount}
            </span>
            <span className="font-body text-body-sm text-light-on-surface-variant">Saved Recipes</span>
          </button>

          <div className="rounded-xl bg-light-surface-container-lowest p-lg shadow-[0_4px_20px_-2px_rgba(27,28,26,0.06)] flex flex-col gap-xs">
            <span className="material-symbols-outlined text-[20px] text-light-primary" aria-hidden="true">
              auto_awesome
            </span>
            <span className="font-headline text-headline-md text-light-on-surface tabular-nums">
              {user.aiGuidesCooked}
            </span>
            <span className="font-body text-body-sm text-light-on-surface-variant">AI Guides Cooked</span>
          </div>
        </section>

        {/* Account Settings Actions */}
        <section className="rounded-xl bg-light-surface-container-lowest shadow-[0_4px_20px_-2px_rgba(27,28,26,0.06)] divide-y divide-light-outline-variant/40 overflow-hidden">
          <button
            type="button"
            onClick={() => {
              setNameDraft(user.displayName);
              setAvatarDraft(user.avatarUrl);
              setEditingProfile((v) => !v);
              setChangingPassword(false);
              setErrorMessage(null);
            }}
            className="w-full px-lg py-lg flex items-center justify-between hover:bg-light-surface-container-low transition-colors cursor-pointer"
          >
            <div className="flex items-center gap-md">
              <span className="w-9 h-9 rounded-full bg-light-surface-container-low text-light-primary inline-flex items-center justify-center">
                <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
                  edit
                </span>
              </span>
              <div className="flex flex-col items-start">
                <span className="font-title text-title-md text-light-on-surface">Edit profile</span>
                <span className="font-body text-body-sm text-light-on-surface-variant">
                  Update name and avatar
                </span>
              </div>
            </div>
            <span className="material-symbols-outlined text-[20px] text-light-outline" aria-hidden="true">
              chevron_right
            </span>
          </button>

          {editingProfile && (
            <form onSubmit={handleSaveProfile} className="p-lg bg-light-surface-container-low/60 flex flex-col gap-md">
              <label className="flex flex-col gap-xs">
                <span className="font-label text-label-md text-light-on-surface">Display Name</span>
                <input
                  type="text"
                  value={nameDraft}
                  onChange={(e) => setNameDraft(e.target.value)}
                  className="rounded-lg bg-light-surface-container-lowest border border-light-outline-variant px-md py-sm text-body-md text-light-on-surface outline-none focus:border-light-primary"
                />
              </label>
              <div className="flex flex-col gap-xs">
                <span className="font-label text-label-md text-light-on-surface">Choose Avatar</span>
                <div className="flex items-center gap-sm">
                  {AVATAR_CHOICES.map((url, idx) => (
                    <button
                      key={url}
                      type="button"
                      onClick={() => setAvatarDraft(url)}
                      aria-label={`Select avatar ${idx + 1}`}
                      className={`rounded-full p-0.5 cursor-pointer ${
                        avatarDraft === url ? 'ring-2 ring-light-primary' : ''
                      }`}
                    >
                      <SafeImage src={url} alt={`Avatar option ${idx + 1}`} className="w-11 h-11 rounded-full object-cover" />
                    </button>
                  ))}
                </div>
              </div>
              <div className="flex items-center gap-sm">
                <button
                  type="submit"
                  disabled={saving}
                  className="px-xl py-sm rounded-full bg-light-primary text-light-on-primary font-label text-label-md cursor-pointer"
                >
                  {saving ? 'Saving...' : 'Save Profile'}
                </button>
                <button
                  type="button"
                  onClick={() => setEditingProfile(false)}
                  className="px-lg py-sm rounded-full bg-light-surface-container text-light-on-surface font-label text-label-md cursor-pointer"
                >
                  Cancel
                </button>
              </div>
            </form>
          )}

          <button
            type="button"
            onClick={() => {
              setChangingPassword((v) => !v);
              setEditingProfile(false);
              setErrorMessage(null);
            }}
            className="w-full px-lg py-lg flex items-center justify-between hover:bg-light-surface-container-low transition-colors cursor-pointer"
          >
            <div className="flex items-center gap-md">
              <span className="w-9 h-9 rounded-full bg-light-surface-container-low text-light-primary inline-flex items-center justify-center">
                <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
                  lock_reset
                </span>
              </span>
              <div className="flex flex-col items-start">
                <span className="font-title text-title-md text-light-on-surface">Change password</span>
                <span className="font-body text-body-sm text-light-on-surface-variant">
                  Keep your account secure
                </span>
              </div>
            </div>
            <span className="material-symbols-outlined text-[20px] text-light-outline" aria-hidden="true">
              chevron_right
            </span>
          </button>

          {changingPassword && (
            <form onSubmit={handleSavePassword} className="p-lg bg-light-surface-container-low/60 flex flex-col gap-md">
              <label className="flex flex-col gap-xs">
                <span className="font-label text-label-md text-light-on-surface">New Password</span>
                <input
                  type="password"
                  value={newPassword}
                  onChange={(e) => setNewPassword(e.target.value)}
                  placeholder="Minimum 8 characters with a number"
                  className="rounded-lg bg-light-surface-container-lowest border border-light-outline-variant px-md py-sm text-body-md text-light-on-surface outline-none focus:border-light-primary"
                />
              </label>
              <div className="flex items-center gap-sm">
                <button
                  type="submit"
                  disabled={saving}
                  className="px-xl py-sm rounded-full bg-light-primary text-light-on-primary font-label text-label-md cursor-pointer"
                >
                  {saving ? 'Updating...' : 'Update Password'}
                </button>
                <button
                  type="button"
                  onClick={() => setChangingPassword(false)}
                  className="px-lg py-sm rounded-full bg-light-surface-container text-light-on-surface font-label text-label-md cursor-pointer"
                >
                  Cancel
                </button>
              </div>
            </form>
          )}
        </section>

        {/* Isolated Logout Action */}
        <section className="pt-sm">
          <button
            type="button"
            onClick={onLogout}
            className="w-full inline-flex items-center justify-center gap-sm px-2xl py-md rounded-full bg-light-error-container text-light-on-error-container font-label text-label-lg hover:opacity-95 active:scale-[0.98] transition-all cursor-pointer"
          >
            <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
              logout
            </span>
            <span>Log Out</span>
          </button>
        </section>
      </main>
    </div>
  );
};
