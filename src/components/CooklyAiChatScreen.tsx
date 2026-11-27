import React, { useEffect, useRef, useState } from 'react';
import { sendCooklyChatMessage } from '../services/api';
import { saveConversationMessage } from '../services/firebase';
import { ChatMessage, Recipe, UserProfile } from '../types/cookly';

interface CooklyAiChatProps {
  recipe: Recipe | null;
  user: UserProfile;
  isFirebaseAuthenticated: boolean;
  onBack: () => void;
}

const SUGGESTED_QUESTIONS = [
  'Can I replace butter with olive oil?',
  "What if I don't have an oven?",
  'How can I make this recipe spicier?',
  'Can you suggest a vegetarian alternative?',
];

export const CooklyAiChatScreen: React.FC<CooklyAiChatProps> = ({
  recipe,
  user,
  isFirebaseAuthenticated,
  onBack,
}) => {
  const firstName = user.displayName.split(' ')[0] || 'Maya';
  const [messages, setMessages] = useState<ChatMessage[]>(() => [
    {
      id: 'welcome-1',
      role: 'assistant',
      text: recipe
        ? `Hi ${firstName}! I am Cookly AI. We are looking at ${recipe.title}—ask me about ingredient swaps, spice levels, or pan alternatives.`
        : `Hi ${firstName}! I am Cookly AI. Ask me anything about recipes, substitutions, cooking temperatures, or meal ideas.`,
      timestampLabel: 'Just now',
    },
  ]);
  const [inputValue, setInputValue] = useState('');
  const [isThinking, setIsThinking] = useState(false);
  const [chatError, setChatError] = useState<string | null>(null);
  const threadEndRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    threadEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, isThinking]);

  const sendMessage = async (textToSend: string) => {
    const trimmed = textToSend.trim();
    if (!trimmed || isThinking) return;

    const timeLabel = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    const userMsg: ChatMessage = {
      id: `user_${Date.now()}`,
      role: 'user',
      text: trimmed,
      timestampLabel: timeLabel,
    };

    const nextHistory = [...messages, userMsg];
    setMessages(nextHistory);
    setInputValue('');
    setChatError(null);
    setIsThinking(true);

    if (isFirebaseAuthenticated && user.uid && recipe) {
      saveConversationMessage(user.uid, recipe.id, recipe.title, userMsg).catch(() => {});
    }

    try {
      const replyText = await sendCooklyChatMessage({
        message: trimmed,
        history: nextHistory,
        recipe,
        userName: firstName,
      });

      const aiMsg: ChatMessage = {
        id: `ai_${Date.now()}`,
        role: 'assistant',
        text: replyText,
        timestampLabel: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
      };

      setMessages((prev) => [...prev, aiMsg]);

      if (isFirebaseAuthenticated && user.uid && recipe) {
        saveConversationMessage(user.uid, recipe.id, recipe.title, aiMsg).catch(() => {});
      }
    } catch (err) {
      setChatError(err instanceof Error ? err.message : 'Unable to reach Cookly AI right now.');
    } finally {
      setIsThinking(false);
    }
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    sendMessage(inputValue);
  };

  return (
    <div className="min-h-[100dvh] w-full max-w-full overflow-x-hidden bg-light-surface flex flex-col justify-between">
      {/* Header */}
      <header className="sticky top-0 z-20 w-full bg-light-surface-container-lowest border-b border-light-outline-variant/60 px-xl md:px-2xl py-md">
        <div className="w-full max-w-3xl mx-auto flex items-center justify-between gap-sm md:gap-md">
          <div className="flex items-center gap-sm md:gap-md min-w-0">
            <button
              type="button"
              onClick={onBack}
              aria-label="Back to recipe"
              className="inline-flex items-center justify-center w-10 h-10 rounded-full bg-light-surface-container-low text-light-on-surface hover:bg-light-surface-container shrink-0 cursor-pointer"
            >
              <span className="material-symbols-outlined text-[20px]">arrow_back</span>
            </button>
            <div className="flex items-center gap-sm min-w-0">
              <div className="w-10 h-10 rounded-full bg-light-primary text-light-on-primary flex items-center justify-center shadow-sm shrink-0">
                <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
                  auto_awesome
                </span>
              </div>
              <div className="flex flex-col min-w-0">
                <h1 className="font-headline text-title-md text-light-on-surface whitespace-nowrap">Cookly AI</h1>
                <span className="font-body text-body-sm text-light-primary whitespace-nowrap">Powered by Gemini</span>
              </div>
            </div>
          </div>

          {recipe && (
            <span className="px-md py-xs rounded-full bg-light-surface-container-low text-light-on-surface-variant font-label text-label-md truncate max-w-[108px] md:max-w-xs shrink-0">
              {recipe.title}
            </span>
          )}
        </div>
      </header>

      {/* Chat Messages Thread */}
      <main className="flex-1 max-w-3xl w-full min-w-0 mx-auto flex flex-col gap-lg px-xl md:px-2xl py-xl overflow-y-auto overflow-x-hidden">
        {messages.map((msg) =>
          msg.role === 'user' ? (
            <div
              key={msg.id}
              className="self-end max-w-[82%] rounded-2xl rounded-br-sm bg-light-primary text-light-on-primary p-lg shadow-sm flex flex-col gap-xs"
            >
              <p className="font-body text-body-md whitespace-pre-wrap break-words">{msg.text}</p>
              <span className="font-body text-body-sm text-light-primary-container self-end">
                {msg.timestampLabel}
              </span>
            </div>
          ) : (
            <div key={msg.id} className="flex items-end gap-sm max-w-[88%] min-w-0">
              <div className="w-7 h-7 rounded-full bg-light-primary text-light-on-primary flex items-center justify-center shrink-0">
                <span className="material-symbols-outlined text-[15px]" aria-hidden="true">
                  auto_awesome
                </span>
              </div>
              <div className="min-w-0 rounded-2xl rounded-bl-sm bg-light-surface-container-lowest p-lg shadow-[0_2px_12px_-2px_rgba(27,28,26,0.06)] flex flex-col gap-xs">
                <p className="font-body text-body-md text-light-on-surface whitespace-pre-wrap break-words">
                  {msg.text}
                </p>
                <span className="font-body text-body-sm text-light-on-surface-variant">
                  {msg.timestampLabel}
                </span>
              </div>
            </div>
          )
        )}

        {isThinking && (
          <div className="flex items-center gap-sm max-w-[80%]">
            <div className="w-7 h-7 rounded-full bg-light-primary text-light-on-primary flex items-center justify-center shrink-0">
              <span className="material-symbols-outlined text-[15px]" aria-hidden="true">
                auto_awesome
              </span>
            </div>
            <div className="rounded-full bg-light-surface-container-low px-lg py-sm flex items-center gap-xs">
              <span className="font-body text-body-sm text-light-on-surface-variant">
                Cookly AI is thinking...
              </span>
            </div>
          </div>
        )}

        {chatError && (
          <div
            role="alert"
            className="rounded-xl bg-light-error-container px-lg py-md text-body-sm text-light-on-error-container"
          >
            {chatError}
          </div>
        )}

        <div ref={threadEndRef} />
      </main>

      {/* Suggested Questions + Input Composer */}
      <footer className="sticky bottom-0 z-20 w-full overflow-hidden bg-light-surface-container-lowest border-t border-light-outline-variant/60 px-xl md:px-2xl pt-md pb-lg">
        <div className="w-full max-w-3xl mx-auto flex flex-col gap-md">
          <div className="flex gap-sm overflow-x-auto no-scrollbar pb-xs">
            {SUGGESTED_QUESTIONS.map((q, idx) => (
              <button
                key={q}
                type="button"
                disabled={isThinking}
                onClick={() => sendMessage(q)}
                className={`shrink-0 px-md py-xs rounded-full font-label text-label-md transition-opacity hover:opacity-90 cursor-pointer disabled:opacity-50 ${
                  idx === 0
                    ? 'bg-accent-soft text-light-secondary'
                    : 'bg-light-surface-container-low text-light-on-surface border border-light-outline-variant/60'
                }`}
              >
                {q}
              </button>
            ))}
          </div>

          <form onSubmit={handleSubmit} className="flex items-center gap-sm w-full min-w-0">
            <input
              type="text"
              value={inputValue}
              onChange={(e) => setInputValue(e.target.value)}
              placeholder="Ask Cookly AI about this recipe..."
              aria-label="Ask Cookly AI about this recipe"
              className="flex-1 min-w-0 rounded-full bg-light-surface-container-low border border-light-outline-variant px-lg py-md text-body-md text-light-on-surface placeholder:text-light-outline focus:border-light-primary focus:ring-1 focus:ring-light-primary outline-none"
            />
            <button
              type="submit"
              disabled={isThinking || !inputValue.trim()}
              aria-label="Send message"
              className="w-11 h-11 rounded-full bg-light-primary text-light-on-primary inline-flex items-center justify-center shadow-sm hover:opacity-95 active:scale-95 transition-all shrink-0 cursor-pointer disabled:opacity-50"
            >
              <span className="material-symbols-outlined text-[20px]">send</span>
            </button>
          </form>
        </div>
      </footer>
    </div>
  );
};
