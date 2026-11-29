/** Retire le préfixe Spring Security "ROLE_" s'il est présent dans le JWT. */
export function normalizeRole(role) {
  if (!role || typeof role !== 'string') return null;
  return role.replace(/^ROLE_/, '');
}

export function roleLabel(role) {
  switch (normalizeRole(role)) {
    case 'ADMIN':
      return 'Administrateur';
    case 'PROF':
      return 'Professeur';
    case 'STUDENT':
      return 'Étudiant';
    default:
      return role || 'Inconnu';
  }
}

/** N'expose jamais le mot de passe même si une réponse JSON le contenait. */
export function publicUser(user) {
  if (!user || typeof user !== 'object') return null;
  const { password, ...safe } = user;
  return safe;
}

export function sameId(a, b) {
  if (a == null || b == null) return false;
  return String(a) === String(b);
}

export function formatDate(value) {
  if (!value) return '';
  let date;
  if (Array.isArray(value)) {
    const [year, month, day, hour = 0, minute = 0, second = 0] = value;
    date = new Date(year, (month || 1) - 1, day || 1, hour, minute, second);
  } else {
    date = new Date(value);
  }
  if (Number.isNaN(date.getTime())) return String(value);
  try {
    return date.toLocaleString('fr-FR');
  } catch {
    return date.toISOString();
  }
}
