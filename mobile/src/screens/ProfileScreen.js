import { useState } from 'react';
import { Alert, ScrollView, StyleSheet, Text, View } from 'react-native';
import { getUsers } from '../api/adminService';
import { useAuth } from '../context/AuthContext';
import { getErrorMessage } from '../utils/errors';
import { roleLabel } from '../utils/format';
import { colors } from '../theme';
import Button from '../components/Button';
import RoleGate from '../components/RoleGate';

export default function ProfileScreen({ navigation }) {
  const { user, logout, refreshProfile } = useAuth();
  const [probe, setProbe] = useState('');
  const [probing, setProbing] = useState(false);
  const [refreshing, setRefreshing] = useState(false);

  function onLogout() {
    Alert.alert('Déconnexion', 'Fermer la session sur cet appareil ?', [
      { text: 'Annuler', style: 'cancel' },
      { text: 'Se déconnecter', style: 'destructive', onPress: () => logout() },
    ]);
  }

  async function onRefresh() {
    setRefreshing(true);
    setProbe('');
    try {
      await refreshProfile();
    } catch (error) {
      setProbe(getErrorMessage(error));
    } finally {
      setRefreshing(false);
    }
  }

  async function onProbeAdmin() {
    setProbing(true);
    setProbe('');
    try {
      await getUsers();
      setProbe('Accès administration autorisé.');
    } catch (error) {
      setProbe(getErrorMessage(error));
    } finally {
      setProbing(false);
    }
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

      <Button title="Actualiser le profil" variant="secondary" onPress={onRefresh} loading={refreshing} />
      <View style={styles.gap} />
      <Button title="Changer le mot de passe" onPress={() => navigation.navigate('ChangePassword')} />
      <View style={styles.gap} />
      <RoleGate roles={['STUDENT', 'PROF']}>
        <Button title="Essayer l’accès administration" variant="secondary" onPress={onProbeAdmin} loading={probing} />
        <Text style={styles.hint}>
          Un étudiant ou un professeur reçoit 403 sur /admin/users. L’application reste connectée.
        </Text>
      </RoleGate>
      {probe ? <Text style={styles.probe}>{probe}</Text> : null}
      <View style={styles.gap} />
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
  hint: { color: colors.muted, marginTop: 8, lineHeight: 20 },
  probe: { marginTop: 12, color: colors.text, lineHeight: 20 },
});
