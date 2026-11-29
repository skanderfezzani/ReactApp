import { Platform } from 'react-native';
import * as SecureStore from 'expo-secure-store';

/**
 * Stockage du JWT.
 * Un seul jeton d'accès : le backend ne délivre pas de refresh token.
 * Jamais AsyncStorage, jamais le mot de passe, jamais de log du jeton.
 * Sur le web, expo-secure-store n'est pas disponible : mémoire vive + avertissement.
 */
const TOKEN_KEY = 'access_token';

let webToken = null;
let webWarningShown = false;

function warnWebOnce() {
  if (webWarningShown) return;
  webWarningShown = true;
  console.warn(
    'SecureStore est indisponible sur le web. Le jeton reste en mémoire pour cet onglet seulement. Utilisez Expo Go sur Android ou iOS.'
  );
}

export async function getTokens() {
  if (Platform.OS === 'web') {
    warnWebOnce();
    return { token: webToken };
  }
  try {
    const token = await SecureStore.getItemAsync(TOKEN_KEY);
    return { token: token || null };
  } catch (error) {
    console.warn('Lecture SecureStore impossible.', error?.message || 'erreur');
    return { token: null };
  }
}

export async function saveTokens({ token }) {
  if (!token) return;
  if (Platform.OS === 'web') {
    warnWebOnce();
    webToken = token;
    return;
  }
  await SecureStore.setItemAsync(TOKEN_KEY, token);
}

export async function clearTokens() {
  if (Platform.OS === 'web') {
    webToken = null;
    return;
  }
  try {
    await SecureStore.deleteItemAsync(TOKEN_KEY);
  } catch {
    // Déjà absent : la déconnexion locale doit quand même réussir.
  }
}
