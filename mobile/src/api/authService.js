import axios from 'axios';
import { API_URL } from '../config';
import { api } from './api';

/**
 * Authentification réelle du backend :
 *   POST /auth/login           { email, password } -> { token, id, fullName, email, role }
 *   GET  /auth/me              Bearer              -> même forme, token = null
 *   POST /auth/logout          message texte, toujours considéré réussi côté client
 *   POST /auth/change-password { currentPassword, newPassword }
 *
 * Pas de /auth/refresh.
 */

const plain = axios.create({
  baseURL: API_URL,
  timeout: 15000,
  headers: { Accept: 'application/json', 'Content-Type': 'application/json' },
});

export async function login(email, password) {
  const { data } = await plain.post('/auth/login', { email, password });
  return data;
}

export async function fetchMe(signal) {
  const { data } = await api.get('/auth/me', { signal });
  return data;
}

/** La déconnexion locale doit réussir même si le réseau est coupé. */
export async function logout() {
  try {
    await api.post('/auth/logout');
  } catch {
    // Ignoré volontairement.
  }
}

export async function changePassword({ currentPassword, newPassword }) {
  const { data } = await api.post('/auth/change-password', {
    currentPassword,
    newPassword,
  });
  return data;
}
