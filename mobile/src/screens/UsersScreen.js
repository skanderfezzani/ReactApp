import { useCallback, useState } from 'react';
import { Alert, FlatList, StyleSheet, Text, View } from 'react-native';
import { useFocusEffect } from '@react-navigation/native';
import { deleteUser, getUsers, toggleUserStatus } from '../api/adminService';
import { getErrorMessage, isAbort } from '../utils/errors';
import { roleLabel } from '../utils/format';
import { colors } from '../theme';
import Button from '../components/Button';
import ErrorMessage from '../components/ErrorMessage';
import Loader from '../components/Loader';

export default function UsersScreen({ navigation }) {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState(null);

  const load = useCallback(async (signal, mode) => {
    if (mode === 'refresh') setRefreshing(true);
    else setLoading(true);
    setError('');
    try {
      const data = await getUsers(signal);
      if (signal?.aborted) return;
      setUsers(data);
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
      load(controller.signal);
      return () => controller.abort();
    }, [load])
  );

  async function onToggle(user) {
    setBusyId(user.id);
    try {
      const updated = await toggleUserStatus(user.id);
      setUsers((current) => current.map((item) => (item.id === updated.id ? updated : item)));
    } catch (requestError) {
      Alert.alert('Modification impossible', getErrorMessage(requestError));
    } finally {
      setBusyId(null);
    }
  }

  function onDelete(user) {
    Alert.alert('Supprimer', `Supprimer le compte de ${user.fullName} ?`, [
      { text: 'Annuler', style: 'cancel' },
      {
        text: 'Supprimer',
        style: 'destructive',
        onPress: async () => {
          setBusyId(user.id);
          try {
            await deleteUser(user.id);
            setUsers((current) => current.filter((item) => item.id !== user.id));
          } catch (requestError) {
            Alert.alert('Suppression impossible', getErrorMessage(requestError));
          } finally {
            setBusyId(null);
          }
        },
      },
    ]);
  }

  function renderItem({ item }) {
    return (
      <View style={styles.card}>
        <Text style={styles.name}>{item.fullName}</Text>
        <Text style={styles.meta}>{item.email}</Text>
        <Text style={styles.meta}>
          {roleLabel(item.role)} · {item.enabled ? 'Actif' : 'Désactivé'}
        </Text>
        <View style={styles.actions}>
          <Button
            title="Modifier"
            variant="secondary"
            onPress={() => navigation.navigate('UserForm', { userId: item.id })}
          />
        </View>
        <View style={styles.actions}>
          <Button
            title={item.enabled ? 'Désactiver' : 'Activer'}
            variant="secondary"
            loading={busyId === item.id}
            onPress={() => onToggle(item)}
          />
        </View>
        <View style={styles.actions}>
          <Button title="Supprimer" variant="danger" onPress={() => onDelete(item)} />
        </View>
      </View>
    );
  }

  return (
    <View style={styles.screen}>
      <View style={styles.toolbar}>
        <Button title="Nouveau compte" onPress={() => navigation.navigate('UserForm')} />
      </View>
      {loading ? <Loader /> : null}
      <ErrorMessage message={!loading ? error : ''} onRetry={() => load()} />
      {!loading && !error ? (
        <FlatList
          data={users}
          keyExtractor={(item) => String(item.id)}
          renderItem={renderItem}
          contentContainerStyle={users.length === 0 ? styles.emptyWrap : styles.list}
          refreshing={refreshing}
          onRefresh={() => load(undefined, 'refresh')}
          ListEmptyComponent={<Text style={styles.empty}>Aucun compte.</Text>}
        />
      ) : null}
    </View>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.bg },
  toolbar: { padding: 16, paddingBottom: 0 },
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
  name: { color: colors.text, fontSize: 17, fontWeight: '700' },
  meta: { color: colors.muted, marginTop: 4 },
  actions: { marginTop: 10 },
  empty: { textAlign: 'center', color: colors.muted },
});
