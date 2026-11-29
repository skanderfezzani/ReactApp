/**
 * Configuration de l'API.
 * L'URL vient uniquement de EXPO_PUBLIC_API_URL (.env). Aucune IP en dur ici.
 *
 * Téléphone réel, même Wi-Fi : http://IP_DU_PC:8085
 * Émulateur Android          : http://10.0.2.2:8085
 * Émulateur iOS              : http://localhost:8085
 * Production                 : HTTPS obligatoire. HTTP seulement en développement local.
 */
const rawUrl = process.env.EXPO_PUBLIC_API_URL || '';

export const API_URL = rawUrl.trim().replace(/\/+$/, '');

export const API_PORT = 8085;
