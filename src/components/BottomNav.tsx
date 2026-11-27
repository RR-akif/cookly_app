import React from 'react';
import { ScreenName, UserProfile } from '../types/cookly';
import { SafeImage } from './SafeImage';
import { STITCH_IMAGES } from '../data/recipes';

interface NavBarProps {
  currentScreen: ScreenName;
  onNavigate: (screen: ScreenName) => void;
  user?: UserProfile | null;
}

export const DesktopTopBar: React.FC<NavBarProps> = ({ currentScreen, onNavigate, user }) => {
  const navItems: Array<{ id: ScreenName; label: string }> = [
    { id: 'home', label: 'Home' },
    { id: 'search', label: 'Search' },
    { id: 'saved', label: 'Saved' },
    { id: 'ai-chat', label: 'Cookly AI' },
  ];

  return (
    <header className="hidden md:flex items-center justify-between gap-8 px-2xl py-lg bg-light-surface-container-lowest/90 backdrop-blur-md border-b border-light-outline-variant/50 sticky top-0 z-30">
      <button
        type="button"
        onClick={() => onNavigate('home')}
        className="flex items-center gap-sm whitespace-nowrap shrink-0 cursor-pointer"
      >
        <span className="w-9 h-9 rounded-full bg-light-primary text-light-on-primary inline-flex items-center justify-center">
          <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
            skillet
          </span>
        </span>
        <span className="font-headline text-headline-sm text-light-on-surface">Cookly</span>
      </button>

      <nav aria-label="Desktop primary navigation" className="flex items-center gap-2xl">
        {navItems.map((item) => {
          const active = currentScreen === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => onNavigate(item.id)}
              aria-current={active ? 'page' : undefined}
              className={`font-label text-label-lg whitespace-nowrap shrink-0 pb-xs border-b-2 transition-colors cursor-pointer ${
                active
                  ? 'text-light-primary border-light-primary'
                  : 'text-light-on-surface-variant border-transparent hover:text-light-primary'
              }`}
            >
              {item.label}
            </button>
          );
        })}
      </nav>

      <button
        type="button"
        onClick={() => onNavigate('account')}
        aria-label="Open account profile"
        className="flex items-center gap-sm px-md py-xs rounded-full bg-light-surface-container-low hover:bg-light-surface-container transition-colors whitespace-nowrap shrink-0 cursor-pointer"
      >
        <SafeImage
          src={user?.avatarUrl || STITCH_IMAGES.avatarMaya}
          alt={user?.displayName || 'Maya Lin'}
          className="w-8 h-8 rounded-full object-cover border border-light-primary-container"
        />
        <span className="font-label text-label-md text-light-on-surface">
          {user?.displayName || 'Maya Lin'}
        </span>
      </button>
    </header>
  );
};

export const MobileBottomNav: React.FC<Pick<NavBarProps, 'currentScreen' | 'onNavigate'>> = ({
  currentScreen,
  onNavigate,
}) => {
  const tabs: Array<{ id: ScreenName; label: string; icon: string }> = [
    { id: 'home', label: 'Home', icon: 'home' },
    { id: 'saved', label: 'Saved', icon: 'favorite' },
    { id: 'account', label: 'Account', icon: 'person' },
  ];

  return (
    <nav
      aria-label="Primary navigation"
      className="md:hidden sticky bottom-0 z-30 bg-light-surface-container-lowest border-t border-light-outline-variant/60 px-xl py-sm flex items-center justify-around"
    >
      {tabs.map((tab) => {
        const active = currentScreen === tab.id;
        return (
          <button
            key={tab.id}
            type="button"
            onClick={() => onNavigate(tab.id)}
            aria-current={active ? 'page' : undefined}
            className={`flex flex-col items-center gap-xs px-lg py-xs rounded-full transition-colors cursor-pointer ${
              active ? 'text-light-primary' : 'text-light-on-surface-variant hover:text-light-primary'
            }`}
          >
            <span
              className={`px-lg py-xs rounded-full flex items-center justify-center transition-colors ${
                active ? 'bg-light-primary-container/70' : ''
              }`}
            >
              <span
                className="material-symbols-outlined text-[22px]"
                style={active ? { fontVariationSettings: "'FILL' 1" } : undefined}
                aria-hidden="true"
              >
                {tab.icon}
              </span>
            </span>
            <span className="font-label text-label-md whitespace-nowrap">{tab.label}</span>
          </button>
        );
      })}
    </nav>
  );
};
