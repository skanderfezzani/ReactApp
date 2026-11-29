import { useAuth } from '../context/AuthContext';

/**
 * Masque l'interface selon le rôle.
 * Ce n'est pas une sécurité : le backend répond 403 si le rôle est insuffisant.
 */
export default function RoleGate({ roles, children, fallback = null }) {
  const { hasRole } = useAuth();
  if (!hasRole(...roles)) return fallback;
  return children;
}

export function ProtectedView(props) {
  return <RoleGate {...props} />;
}
