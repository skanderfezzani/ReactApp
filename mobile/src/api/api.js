import axios from 'axios';
import { API_URL } from '../config';
import { clearTokens, getTokens, saveTokens } from '../storage/tokenStorage';

/**
 * Client HTTP.
 *
 * Le backend ne possède PAS de route /auth/refresh (un seul JWT, 24 h).
 * REFRESH_PATH reste null : on ne fabrique pas d'endpoint.
 * Structure quand même prête (instance séparée, _retry, promesse partagée)
 * pour ne pas boucler si un 401 arrive pendant une tentative.
 *
 * Les routes /auth/login et /auth/logout sont exclues :
 * un 401 au login signifie "mauvais mot de passe", pas "session morte".
 * Une erreur réseau ne supprime pas le jeton.
 */

const REFRESH_PATH = null;

let onAuthFailure = null;
let refreshPromise = null;
let sessionEnding = false;

export function setAuthFailureHandler(handler) {
  onAuthFailure = handler;
}

export const api = axios.create({
  baseURL: API_URL,
  timeout: 15000,
  headers: {
    Accept: 'application/json',
    'Content-Type': 'application/json',
  },
});

/** Instance SANS intercepteur, réservée à un éventuel refresh. Ne pas réutiliser api ici. */
export const refreshClient = axios.create({
  baseURL: API_URL,
  timeout: 15000,
  headers: {
    Accept: 'application/json',
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use(async (config) => {
  const { token } = await getTokens();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

function refreshOnce() {
  if (!refreshPromise) {
    refreshPromise = performRefresh().finally(() => {
      // Laisse les 401 simultanés partager la même promesse.
      setTimeout(() => {
        refreshPromise = null;
      }, 50);
    });
  }
  return refreshPromise;
}

async function performRefresh() {
  if (!REFRESH_PATH) {
    const error = new Error('NO_REFRESH_ENDPOINT');
    error.code = 'NO_REFRESH_ENDPOINT';
    throw error;
  }
  const { token } = await getTokens();
  const { data } = await refreshClient.post(REFRESH_PATH, { token });
  if (!data?.token) {
    throw new Error('REFRESH_FAILED');
  }
  await saveTokens({ token: data.token });
  return data.token;
}

async function forceLogout() {
  if (sessionEnding) return;
  sessionEnding = true;
  try {
    await clearTokens();
    if (onAuthFailure) onAuthFailure();
  } finally {
    setTimeout(() => {
      sessionEnding = false;
    }, 500);
  }
}

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    if (!error.response) {
      return Promise.reject(error);
    }

    const status = error.response.status;
    const original = error.config;
    const path = original?.url || '';
    const isLogin = path.includes('/auth/login');
    const isLogout = path.includes('/auth/logout');
    const isAuthRoute = path.includes('/auth/');

    if (status === 403) {
      return Promise.reject(error);
    }

    if (status !== 401 || isLogin || isLogout || !original) {
      return Promise.reject(error);
    }

    // Un seul essai. Les routes /auth ne sont pas rejouées.
    if (!original._retry && !isAuthRoute) {
      original._retry = true;
      try {
        const newToken = await refreshOnce();
        original.headers.Authorization = `Bearer ${newToken}`;
        return api(original);
      } catch {
        await forceLogout();
        return Promise.reject(error);
      }
    }

    await forceLogout();
    return Promise.reject(error);
  }
);
