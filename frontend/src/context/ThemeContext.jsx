import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { api } from '@/api/client';
import { useAuth } from '@/context/AuthContext';
import { useToast } from '@/context/ToastContext';

const ThemeContext = createContext(null);
const STORAGE_KEY = 'todo_theme';
const VALID = ['light', 'dark', 'system'];

const systemPrefersDark = () => window.matchMedia('(prefers-color-scheme: dark)').matches;

export function ThemeProvider({ children }) {
  const { user } = useAuth();
  const toast = useToast();
  const [theme, setThemeState] = useState(() => {
    const saved = localStorage.getItem(STORAGE_KEY);
    return VALID.includes(saved) ? saved : 'system';
  });
  const [systemDark, setSystemDark] = useState(systemPrefersDark);

  const resolved = theme === 'system' ? (systemDark ? 'dark' : 'light') : theme;

  useEffect(() => {
    const mq = window.matchMedia('(prefers-color-scheme: dark)');
    const onChange = (e) => setSystemDark(e.matches);
    mq.addEventListener('change', onChange);
    return () => mq.removeEventListener('change', onChange);
  }, []);

  useEffect(() => {
    document.documentElement.classList.toggle('dark', resolved === 'dark');
  }, [resolved]);

  // On sign-in, the preference saved in the user's account wins.
  useEffect(() => {
    if (user && VALID.includes(user.theme)) {
      setThemeState(user.theme);
      localStorage.setItem(STORAGE_KEY, user.theme);
    }
  }, [user?.id]); // eslint-disable-line react-hooks/exhaustive-deps

  const setTheme = useCallback(
    (next) => {
      if (!VALID.includes(next)) return;
      setThemeState(next);
      localStorage.setItem(STORAGE_KEY, next);
      if (user) api.users.updatePreferences(next).catch(() => toast.error('Could not save your theme preference.'));
    },
    [user, toast]
  );

  const toggle = useCallback(() => setTheme(resolved === 'dark' ? 'light' : 'dark'), [resolved, setTheme]);

  const value = useMemo(() => ({ theme, resolved, setTheme, toggle }), [theme, resolved, setTheme, toggle]);
  return <ThemeContext.Provider value={value}>{children}</ThemeContext.Provider>;
}

export const useTheme = () => {
  const ctx = useContext(ThemeContext);
  if (!ctx) throw new Error('useTheme must be used inside ThemeProvider');
  return ctx;
};
