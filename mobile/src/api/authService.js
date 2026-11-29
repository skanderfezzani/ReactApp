import axios from 'axios';
import { API_URL } from '../config';
import { api } from './api';

/**
 * Authentification réelle du backend :
 *   POST /auth/login   { email, password } -> { token, id, fullName, email, role }
 *   GET  /auth/me      Bearer              -> même forme, token = null
 *   POST /auth/logout  message texte, toujours considéré réussi côté client
 *
 * Pas de /auth/refresh.
 * Pas de /auth/change-password.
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

/** Test de joignabilité : un 401 prouve que le serveur répond (route protégée). */
export async function probeServer() {
  const response = await plain.get('/posts', {
    timeout: 8000,
    validateStatus: () => true,
  });
  return response.status;
}
