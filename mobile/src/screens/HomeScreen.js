import { useCallback, useState } from 'react';
import { ScrollView, StyleSheet, Text, View } from 'react-native';
import { useFocusEffect } from '@react-navigation/native';
import { useAuth } from '../context/AuthContext';
import { getPosts } from '../api/postService';
import { getDocuments } from '../api/documentService';
import { getErrorMessage, isAbort } from '../utils/errors';
import { roleLabel } from '../utils/format';
import { colors } from '../theme';
import Button from '../components/Button';
import ErrorMessage from '../components/ErrorMessage';
import Loader from '../components/Loader';

export default function HomeScreen({ navigation }) {
  const { user, refreshProfile } = useAuth();
  const [counts, setCounts] = useState({ posts: 0, documents: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [profileError, setProfileError] = useState('');

  const load = useCallback(async (signal) => {
    setError('');
    try {
      const [posts, documents] = await Promise.all([
        getPosts(signal),
        getDocuments(undefined, signal),
      ]);
      if (signal.aborted) return;
      setCounts({ posts: posts.length, documents: documents.length });
    } catch (requestError) {
      if (isAbort(requestError) || signal.aborted) return;
      setError(getErrorMessage(requestError));
    } finally {
      if (!signal.aborted) setLoading(false);
    }
  }, []);

  useFocusEffect(
    useCallback(() => {
      const controller = new AbortController();
      setLoading(true);
      load(controller.signal);
      return () => controller.abort();
    }, [load])
  );

  async function onRefreshProfile() {
    setProfileError('');
    try {
      await refreshProfile();
    } catch (requestError) {
      setProfileError(getErrorMessage(requestError));
    }
  }

  return (
    <ScrollView contentContainerStyle={styles.content}>
      <Text style={styles.hello}>Bonjour{user?.fullName ? `, ${user.fullName}` : ''}</Text>
      <Text style={styles.role}>{roleLabel(user?.role)}</Text>
      {user?.profileIncomplete ? (
        <View style={styles.note}>
          <Text style={styles.noteText}>
            Le serveur n’a pas répondu au démarrage. La session locale est conservée.
          </Text>
          <Button title="Actualiser le profil" variant="secondary" onPress={onRefreshProfile} />
          {profileError ? <Text style={styles.profileError}>{profileError}</Text> : null}
        </View>
      ) : null}

      {loading ? <Loader text="Chargement du tableau de bord…" /> : null}
      <ErrorMessage message={error} onRetry={() => {
        const controller = new AbortController();
        setLoading(true);
        load(controller.signal);
      }} />

      {!loading && !error ? (
        <View style={styles.row}>
          <View style={styles.stat}>
            <Text style={styles.statValue}>{counts.posts}</Text>
            <Text style={styles.statLabel}>Publications</Text>
          </View>
          <View style={styles.stat}>
            <Text style={styles.statValue}>{counts.documents}</Text>
            <Text style={styles.statLabel}>Documents</Text>
          </View>
        </View>
      ) : null}

      <Text style={styles.section}>Accès selon votre rôle</Text>
      <Text style={styles.body}>Tout le monde peut lire le fil, publier, commenter et consulter les documents.</Text>
      <Text style={styles.body}>Les professeurs et les administrateurs déposent les documents de cours.</Text>
      <Text style={styles.body}>L’administrateur gère les comptes étudiants et professeurs.</Text>

      <Button title="Ouvrir le fil" onPress={() => navigation.navigate('Fil')} />
      <View style={styles.gap} />
      <Button title="Voir les documents" variant="secondary" onPress={() => navigation.navigate('Cours')} />
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  content: { padding: 16, paddingBottom: 32 },
  hello: { fontSize: 26, fontWeight: '700', color: colors.text },
  role: { color: colors.accent, fontWeight: '700', marginTop: 4, marginBottom: 16 },
  note: { backgroundColor: colors.warnBg, borderRadius: 12, padding: 12, marginBottom: 16 },
  noteText: { color: colors.text, marginBottom: 10, lineHeight: 20 },
  profileError: { color: colors.danger, marginTop: 8 },
  row: { flexDirection: 'row', gap: 12, marginBottom: 16 },
  stat: {
    flex: 1,
    backgroundColor: colors.card,
    borderRadius: 14,
    padding: 16,
    borderWidth: 1,
    borderColor: colors.line,
  },
  statValue: { fontSize: 28, fontWeight: '700', color: colors.primary },
  statLabel: { color: colors.muted, marginTop: 4 },
  section: { fontSize: 18, fontWeight: '700', color: colors.text, marginBottom: 8 },
  body: { color: colors.muted, lineHeight: 20, marginBottom: 8 },
  gap: { height: 10 },
});
