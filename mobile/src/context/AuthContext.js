import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import * as authService from '../api/authService';
import { updateUser } from '../api/adminService';
import { setAuthFailureHandler } from '../api/api';
import { clearTokens, getTokens, saveTokens } from '../storage/tokenStorage';
import { normalizeRole } from '../utils/format';

const AuthContext = createContext(null);

function mapUser(data) {
  if (!data) return null;
  return {
    id: data.id ?? null,
    fullName: data.fullName || data.email || '',
    email: data.email || '',
    role: normalizeRole(data.role),
    profileIncomplete: false,
  };
}

/** Secours hors-ligne : lit le payload JWT (déjà en clair) sans le journaliser. */
function userFromToken(token) {
  try {
    const part = token.split('.')[1];
    if (!part || typeof global.atob !== 'function') return null;
    const base64 = part.replace(/-/g, '+').replace(/_/g, '/');
    const padded = base64 + '='.repeat((4 - (base64.length % 4)) % 4);
    const payload = JSON.parse(global.atob(padded));
    return {
      id: null,
      fullName: payload.sub || '',
      email: payload.sub || '',
      role: normalizeRole(payload.role),
      profileIncomplete: true,
    };
  } catch {
    return {
      id: null,
      fullName: '',
      email: '',
      role: null,
      profileIncomplete: true,
    };
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    let active = true;

    setAuthFailureHandler(() => {
      if (!active) return;
      setUser(null);
      setError(null);
    });

    async function restore() {
      try {
        const { token } = await getTokens();
        if (!token) {
          if (active) setUser(null);
          return;
        }
        try {
          const me = await authService.fetchMe();
          if (active) setUser(mapUser(me));
        } catch (requestError) {
          if (!active) return;
          if (!requestError.response) {
            // Panne réseau : on garde le jeton et une session minimale.
            setUser(userFromToken(token));
            setError('Serveur injoignable. Session conservée sur cet appareil.');
            return;
          }
          if (requestError.response.status === 401) {
            await clearTokens();
            setUser(null);
            return;
          }
          setUser(userFromToken(token));
        }
      } finally {
        if (active) setLoading(false);
      }
    }

    restore();
    return () => {
      active = false;
      setAuthFailureHandler(null);
    };
  }, []);

  const login = useCallback(async (email, password) => {
    setError(null);
    const data = await authService.login(email, password);
    if (!data?.token) {
      throw new Error('Réponse de connexion invalide : jeton absent.');
    }
    await saveTokens({ token: data.token });
    const next = mapUser(data);
    setUser(next);
    return next;
  }, []);

  const logout = useCallback(async () => {
    await authService.logout();
    await clearTokens();
    setUser(null);
    setError(null);
  }, []);

  const refreshProfile = useCallback(async () => {
    const me = await authService.fetchMe();
    const next = mapUser(me);
    setUser(next);
    setError(null);
    return next;
  }, []);

  /**
   * Pas de route dédiée. On vérifie le mot de passe actuel avec POST /auth/login.
   * Seul un ADMIN peut ensuite l'enregistrer via PUT /admin/users/{id}
   * (le champ password est optionnel côté backend, l'ancien mot de passe n'y est pas contrôlé).
   * Les jetons déjà émis ne sont pas révoqués.
   */
  const changePassword = useCallback(async ({ currentPassword, newPassword }) => {
    if (!user?.email) {
      throw new Error('Session incomplète. Actualisez le profil avant de continuer.');
    }
    const data = await authService.login(user.email, currentPassword);
    if (!data?.token) {
      throw new Error('Réponse de connexion invalide : jeton absent.');
    }
    await saveTokens({ token: data.token });
    const next = mapUser(data);
    setUser(next);

    if (next.role !== 'ADMIN') {
      const unsupported = new Error(
        'Mot de passe actuel accepté, mais le serveur ne permet pas à un étudiant ou un professeur de le changer. Il n’existe pas de route /auth/change-password. Seul un administrateur peut définir un mot de passe avec PUT /admin/users/{id}.'
      );
      unsupported.code = 'PASSWORD_CHANGE_UNSUPPORTED';
      throw unsupported;
    }

    await updateUser(next.id, {
      fullName: next.fullName,
      email: next.email,
      role: next.role,
      password: newPassword,
    });
  }, [user]);

  const hasRole = useCallback(
    (...roles) => {
      if (!user?.role) return false;
      return roles.includes(user.role);
    },
    [user]
  );

  const value = useMemo(
    () => ({
      user,
      role: user?.role ?? null,
      loading,
      error,
      login,
      logout,
      changePassword,
      refreshProfile,
      isAuthenticated: Boolean(user),
      hasRole,
    }),
    [user, loading, error, login, logout, changePassword, refreshProfile, hasRole]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth doit être utilisé dans AuthProvider.');
  }
  return context;
}
