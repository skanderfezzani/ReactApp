import { Alert, ScrollView, StyleSheet, Text, View } from 'react-native';
import { useAuth } from '../context/AuthContext';
import { roleLabel } from '../utils/format';
import { colors } from '../theme';
import Button from '../components/Button';
import RoleGate from '../components/RoleGate';

export default function ProfileScreen({ navigation }) {
  const { user, logout } = useAuth();

  function onLogout() {
    Alert.alert('Déconnexion', 'Fermer la session sur cet appareil ?', [
      { text: 'Annuler', style: 'cancel' },
      { text: 'Se déconnecter', style: 'destructive', onPress: () => logout() },
    ]);
  }

  return (
    <ScrollView contentContainerStyle={styles.content}>
      <View style={styles.card}>
        <Text style={styles.name}>{user?.fullName || 'Profil'}</Text>
        <Text style={styles.meta}>{user?.email || 'Email indisponible hors ligne'}</Text>
        <Text style={styles.role}>{roleLabel(user?.role)}</Text>
        {user?.profileIncomplete ? (
          <Text style={styles.warn}>Profil incomplet : le serveur était injoignable. La session n’a pas été effacée.</Text>
        ) : null}
      </View>

      <RoleGate roles={['ADMIN']}>
        <Button title="Changer le mot de passe" onPress={() => navigation.navigate('ChangePassword')} />
        <View style={styles.gap} />
      </RoleGate>
      <Button title="Se déconnecter" variant="danger" onPress={onLogout} />
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  content: { padding: 16, paddingBottom: 32 },
  card: {
    backgroundColor: colors.card,
    borderRadius: 16,
    padding: 16,
    borderWidth: 1,
    borderColor: colors.line,
    marginBottom: 16,
  },
  name: { fontSize: 22, fontWeight: '700', color: colors.text },
  meta: { color: colors.muted, marginTop: 6 },
  role: { color: colors.accent, fontWeight: '700', marginTop: 8 },
  warn: { color: colors.text, marginTop: 12, lineHeight: 20 },
  gap: { height: 10 },
});
