export function isAbort(error) {
  return (
    error?.code === 'ERR_CANCELED' ||
    error?.name === 'CanceledError' ||
    error?.name === 'AbortError'
  );
}

function textFromBody(data) {
  if (!data) return '';
  if (typeof data === 'string') return data.trim();
  if (typeof data.message === 'string' && data.message !== 'error') return data.message;
  if (typeof data.detail === 'string') return data.detail;
  if (Array.isArray(data.errors)) {
    const joined = data.errors
      .map((item) => item?.defaultMessage || item?.message)
      .filter(Boolean)
      .join('\n');
    if (joined) return joined;
  }
  if (typeof data.error === 'string' && data.error !== 'Bad Request') return data.error;
  return '';
}

/**
 * Traduit une erreur Axios.
 * 401 = identifiants ou session refusés.
 * Pas de réponse HTTP = serveur injoignable (la session locale ne doit pas être effacée).
 * 403 = accès refusé, sans déconnexion.
 */
export function getErrorMessage(error) {
  if (!error || isAbort(error)) return '';
  if (!error.response) {
    if (!error.isAxiosError) return error.message || 'Erreur inattendue.';
    if (error.code === 'ECONNABORTED') {
      return 'Délai dépassé. Le serveur ne répond pas. Vérifiez l’IP, le port 8085 et le pare-feu.';
    }
    return 'Serveur injoignable. Vérifiez l’URL API affichée, le Wi-Fi et que le backend tourne.';
  }

  const status = error.response.status;
  const serverText = textFromBody(error.response.data);

  if (status === 401) return 'Email ou mot de passe incorrect.';
  if (status === 403) {
    if (!serverText || serverText === 'Forbidden' || serverText === 'Access Denied') {
      return 'Accès refusé.';
    }
    return serverText;
  }
  if (status === 400 || status === 422) return serverText || 'Données invalides.';
  if (status === 404) return serverText || 'Ressource introuvable.';
  return serverText || 'Erreur serveur.';
}
