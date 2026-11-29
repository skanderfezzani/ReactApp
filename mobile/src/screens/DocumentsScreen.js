import { useCallback, useState } from 'react';
import { Alert, FlatList, Linking, StyleSheet, Text, View } from 'react-native';
import { useFocusEffect } from '@react-navigation/native';
import { useAuth } from '../context/AuthContext';
import { getDocuments } from '../api/documentService';
import { getErrorMessage, isAbort } from '../utils/errors';
import { formatDate } from '../utils/format';
import { colors } from '../theme';
import Button from '../components/Button';
import ErrorMessage from '../components/ErrorMessage';
import Input from '../components/Input';
import Loader from '../components/Loader';
import RoleGate from '../components/RoleGate';

export default function DocumentsScreen({ navigation }) {
  const { hasRole } = useAuth();
  const [moduleName, setModuleName] = useState('');
  const [appliedModule, setAppliedModule] = useState('');
  const [documents, setDocuments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState('');

  const load = useCallback(async (signal, moduleFilter, mode) => {
    if (mode === 'refresh') setRefreshing(true);
    else setLoading(true);
    setError('');
    try {
      const data = await getDocuments(moduleFilter || undefined, signal);
      if (signal?.aborted) return;
      setDocuments(data);
    } catch (requestError) {
      if (isAbort(requestError) || signal?.aborted) return;
      setError(getErrorMessage(requestError));
    } finally {
      if (!signal?.aborted) {
        setLoading(false);
        setRefreshing(false);
      }
    }
  }, []);

  useFocusEffect(
    useCallback(() => {
      const controller = new AbortController();
      load(controller.signal, appliedModule);
      return () => controller.abort();
    }, [load, appliedModule])
  );

  function renderItem({ item }) {
    return (
      <View style={styles.card}>
        <Text style={styles.module}>{item.moduleName}</Text>
        <Text style={styles.title}>{item.title}</Text>
        {item.description ? <Text style={styles.body}>{item.description}</Text> : null}
        <Text style={styles.meta}>
          {item.uploadedBy?.fullName || 'Auteur'} · {formatDate(item.uploadedAt)}
        </Text>
        <View style={styles.action}>
          <Button
            title="Ouvrir le lien"
            variant="secondary"
            onPress={async () => {
              try {
                await Linking.openURL(item.fileUrl);
              } catch {
                Alert.alert('Lien impossible', 'Ce lien ne peut pas être ouvert sur cet appareil.');
              }
            }}
          />
        </View>
      </View>
    );
  }

  return (
    <View style={styles.screen}>
      <View style={styles.toolbar}>
        <Input
          label="Filtrer par module"
          value={moduleName}
          onChangeText={setModuleName}
          placeholder="Ex. Services Web"
          autoCapitalize="sentences"
        />
        <Button title="Appliquer le filtre" variant="secondary" onPress={() => setAppliedModule(moduleName.trim())} />
        {hasRole('PROF', 'ADMIN') ? (
          <View style={styles.gap}>
            <RoleGate roles={['PROF', 'ADMIN']}>
              <Button title="Déposer un document" onPress={() => navigation.navigate('CreateDocument')} />
            </RoleGate>
          </View>
        ) : (
          <Text style={styles.hint}>Le dépôt est réservé aux professeurs et aux administrateurs.</Text>
        )}
      </View>
      {loading ? <Loader /> : null}
      <ErrorMessage message={!loading ? error : ''} onRetry={() => load(undefined, appliedModule)} />
      {!loading && !error ? (
        <FlatList
          data={documents}
          keyExtractor={(item) => String(item.id)}
          renderItem={renderItem}
          contentContainerStyle={documents.length === 0 ? styles.emptyWrap : styles.list}
          refreshing={refreshing}
          onRefresh={() => load(undefined, appliedModule, 'refresh')}
          ListEmptyComponent={<Text style={styles.empty}>Aucun document{appliedModule ? ' pour ce module' : ''}.</Text>}
        />
      ) : null}
    </View>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.bg },
  toolbar: { padding: 16, paddingBottom: 0 },
  gap: { marginTop: 10 },
  hint: { color: colors.muted, marginTop: 8, lineHeight: 20 },
  list: { padding: 16 },
  emptyWrap: { flexGrow: 1, justifyContent: 'center', padding: 16 },
  card: {
    backgroundColor: colors.card,
    borderRadius: 14,
    padding: 14,
    marginBottom: 12,
    borderWidth: 1,
    borderColor: colors.line,
  },
  module: { color: colors.accent, fontWeight: '700', fontSize: 12, textTransform: 'uppercase' },
  title: { color: colors.text, fontSize: 17, fontWeight: '700', marginTop: 4 },
  body: { color: colors.text, marginTop: 8, lineHeight: 20 },
  meta: { color: colors.muted, marginTop: 8, fontSize: 13 },
  action: { marginTop: 12 },
  empty: { textAlign: 'center', color: colors.muted },
});
