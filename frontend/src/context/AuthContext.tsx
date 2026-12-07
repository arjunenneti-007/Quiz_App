import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { authService } from '../services/authService';
import { setAccessToken } from '../services/apiClient';
import { AuthResponse, UserRole, UserSummary } from '../types/auth';
import { AccentColor, ThemeMode, useTheme } from './ThemeContext';

interface AuthContextValue {
  user: UserSummary | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (email: string, password: string, expectedRole?: UserRole) => Promise<UserSummary>;
  logout: () => Promise<void>;
  refreshSession: () => Promise<void>;
  hasRole: (role: UserRole) => boolean;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<UserSummary | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const { setTheme, setAccent } = useTheme();

  const applySession = useCallback(
    (auth: AuthResponse) => {
      setAccessToken(auth.accessToken);
      setUser(auth.user);
      if (auth.user.themePreference) {
        setTheme(auth.user.themePreference as ThemeMode);
      }
      if (auth.user.accentColor) {
        setAccent(auth.user.accentColor as AccentColor);
      }
    },
    [setTheme, setAccent]
  );

  const refreshSession = useCallback(async () => {
    const res = await authService.refresh();
    if (res.data) {
      applySession(res.data);
    }
  }, [applySession]);

  useEffect(() => {
    let mounted = true;
    authService
      .refresh()
      .then((res) => {
        if (mounted && res.data) {
          applySession(res.data);
        }
      })
      .catch(() => {
        if (mounted) {
          setAccessToken(null);
          setUser(null);
        }
      })
      .finally(() => {
        if (mounted) {
          setIsLoading(false);
        }
      });

    return () => {
      mounted = false;
    };
  }, [applySession]);

  const login = useCallback(
    async (email: string, password: string, expectedRole?: UserRole) => {
      const res = await authService.login({ email, password, expectedRole });
      applySession(res.data);
      return res.data.user;
    },
    [applySession]
  );

  const logout = useCallback(async () => {
    try {
      await authService.logout();
    } finally {
      setAccessToken(null);
      setUser(null);
    }
  }, []);

  const hasRole = useCallback((role: UserRole) => Boolean(user?.roles.includes(role)), [user]);

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated: Boolean(user),
        isLoading,
        login,
        logout,
        refreshSession,
        hasRole,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used inside AuthProvider');
  }
  return ctx;
};
