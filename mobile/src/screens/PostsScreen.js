import { useCallback, useState } from 'react';
import { Alert, FlatList, Pressable, StyleSheet, Text, View } from 'react-native';
import { useFocusEffect } from '@react-navigation/native';
import { useAuth } from '../context/AuthContext';
import { deletePost, getPosts } from '../api/postService';
import { getErrorMessage, isAbort } from '../utils/errors';
import { formatDate, sameId } from '../utils/format';
import { colors } from '../theme';
import Button from '../components/Button';
import ErrorMessage from '../components/ErrorMessage';
import Loader from '../components/Loader';

export default function PostsScreen({ navigation }) {
  const { user, hasRole } = useAuth();
  const [posts, setPosts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState('');

  const load = useCallback(async (signal, mode) => {
    if (mode === 'refresh') setRefreshing(true);
    else setLoading(true);
    setError('');
    try {
      const data = await getPosts(signal);
      if (signal?.aborted) return;
      setPosts(data);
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

  function confirmDelete(post) {
    Alert.alert('Supprimer', 'Supprimer cette publication ?', [
      { text: 'Annuler', style: 'cancel' },
      {
        text: 'Supprimer',
        style: 'destructive',
        onPress: async () => {
          try {
            await deletePost(post.id);
            setPosts((current) => current.filter((item) => !sameId(item.id, post.id)));
          } catch (requestError) {
            Alert.alert('Suppression impossible', getErrorMessage(requestError));
          }
        },
      },
    ]);
  }

  function renderItem({ item }) {
    const canDelete = user?.role === 'ADMIN' || sameId(user?.id, item.author?.id);
    return (
      <Pressable
        style={styles.card}
        onPress={() => navigation.navigate('PostDetail', { postId: item.id })}
      >
        <Text style={styles.category}>{item.category}</Text>
        <Text style={styles.title}>{item.title}</Text>
        <Text style={styles.content} numberOfLines={3}>{item.content}</Text>
        <Text style={styles.meta}>
          {item.author?.fullName || 'Auteur'} · {formatDate(item.createdAt)}
        </Text>
        <Text style={styles.meta}>{(item.comments || []).length} commentaire(s)</Text>
        {canDelete ? (
          <View style={styles.deleteWrap}>
            <Button title="Supprimer" variant="danger" onPress={() => confirmDelete(item)} />
          </View>
        ) : null}
      </Pressable>
    );
  }

  return (
    <View style={styles.screen}>
      {hasRole('PROF', 'ADMIN') ? (
        <View style={styles.toolbar}>
          <Button title="Publier" onPress={() => navigation.navigate('CreatePost')} />
        </View>
      ) : null}
      {loading ? <Loader /> : null}
      <ErrorMessage message={!loading ? error : ''} onRetry={() => load()} />
      {!loading && !error ? (
        <FlatList
          data={posts}
          keyExtractor={(item) => String(item.id)}
          renderItem={renderItem}
          contentContainerStyle={posts.length === 0 ? styles.emptyWrap : styles.list}
          refreshing={refreshing}
          onRefresh={() => {
            const controller = new AbortController();
            load(controller.signal, 'refresh');
          }}
          ListEmptyComponent={<Text style={styles.empty}>Aucune publication pour le moment.</Text>}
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
  category: { color: colors.accent, fontWeight: '700', fontSize: 12, textTransform: 'uppercase' },
  title: { color: colors.text, fontSize: 18, fontWeight: '700', marginTop: 4 },
  content: { color: colors.text, marginTop: 8, lineHeight: 20 },
  meta: { color: colors.muted, marginTop: 8, fontSize: 13 },
  deleteWrap: { marginTop: 12 },
  empty: { textAlign: 'center', color: colors.muted },
});
