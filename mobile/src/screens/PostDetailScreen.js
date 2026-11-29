import { useCallback, useEffect, useState } from 'react';
import {
  Alert,
  KeyboardAvoidingView,
  Platform,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import { useAuth } from '../context/AuthContext';
import { addComment, deleteComment, deletePost, getPosts } from '../api/postService';
import { getErrorMessage, isAbort } from '../utils/errors';
import { formatDate, sameId } from '../utils/format';
import { colors } from '../theme';
import Button from '../components/Button';
import ErrorMessage from '../components/ErrorMessage';
import Input from '../components/Input';
import Loader from '../components/Loader';

export default function PostDetailScreen({ route, navigation }) {
  const { postId } = route.params || {};
  const { user } = useAuth();
  const [post, setPost] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [comment, setComment] = useState('');
  const [sending, setSending] = useState(false);

  const load = useCallback(async (signal) => {
    setLoading(true);
    setError('');
    try {
      const posts = await getPosts(signal);
      if (signal.aborted) return;
      const found = posts.find((item) => sameId(item.id, postId)) || null;
      setPost(found);
      if (!found) setError('Publication introuvable.');
    } catch (requestError) {
      if (isAbort(requestError) || signal.aborted) return;
      setError(getErrorMessage(requestError));
    } finally {
      if (!signal.aborted) setLoading(false);
    }
  }, [postId]);

  useEffect(() => {
    const controller = new AbortController();
    load(controller.signal);
    return () => controller.abort();
  }, [load]);

  async function onComment() {
    if (!comment.trim()) return;
    setSending(true);
    try {
      const created = await addComment(postId, comment.trim());
      setPost((current) =>
        current
          ? { ...current, comments: [...(current.comments || []), created] }
          : current
      );
      setComment('');
    } catch (requestError) {
      Alert.alert('Commentaire impossible', getErrorMessage(requestError));
    } finally {
      setSending(false);
    }
  }

  function onDeletePost() {
    Alert.alert('Supprimer', 'Supprimer cette publication ?', [
      { text: 'Annuler', style: 'cancel' },
      {
        text: 'Supprimer',
        style: 'destructive',
        onPress: async () => {
          try {
            await deletePost(postId);
            navigation.goBack();
          } catch (requestError) {
            Alert.alert('Suppression impossible', getErrorMessage(requestError));
          }
        },
      },
    ]);
  }

  function onDeleteComment(commentId) {
    Alert.alert('Supprimer', 'Supprimer ce commentaire ?', [
      { text: 'Annuler', style: 'cancel' },
      {
        text: 'Supprimer',
        style: 'destructive',
        onPress: async () => {
          try {
            await deleteComment(commentId);
            setPost((current) =>
              current
                ? {
                    ...current,
                    comments: (current.comments || []).filter((item) => !sameId(item.id, commentId)),
                  }
                : current
            );
          } catch (requestError) {
            Alert.alert('Suppression impossible', getErrorMessage(requestError));
          }
        },
      },
    ]);
  }

  if (loading) return <Loader fullScreen />;

  const canDeletePost = post && (user?.role === 'ADMIN' || sameId(user?.id, post.author?.id));

  return (
    <KeyboardAvoidingView style={styles.flex} behavior={Platform.OS === 'ios' ? 'padding' : undefined}>
      <ScrollView contentContainerStyle={styles.content} keyboardShouldPersistTaps="handled">
        <ErrorMessage message={error} onRetry={() => {
          const controller = new AbortController();
          load(controller.signal);
        }} />
        {post ? (
          <View>
            <Text style={styles.category}>{post.category}</Text>
            <Text style={styles.title}>{post.title}</Text>
            <Text style={styles.meta}>
              {post.author?.fullName || 'Auteur'} · {formatDate(post.createdAt)}
            </Text>
            <Text style={styles.body}>{post.content}</Text>
            {canDeletePost ? <Button title="Supprimer la publication" variant="danger" onPress={onDeletePost} /> : null}

            <Text style={styles.section}>Commentaires</Text>
            {(post.comments || []).length === 0 ? (
              <Text style={styles.empty}>Aucun commentaire.</Text>
            ) : (
              (post.comments || []).map((item) => {
                const canDelete = user?.role === 'ADMIN' || sameId(user?.id, item.author?.id);
                return (
                  <View key={String(item.id)} style={styles.comment}>
                    <Text style={styles.commentAuthor}>{item.author?.fullName || 'Auteur'}</Text>
                    <Text style={styles.commentBody}>{item.content}</Text>
                    <Text style={styles.meta}>{formatDate(item.createdAt)}</Text>
                    {canDelete ? (
                      <View style={styles.commentAction}>
                        <Button title="Supprimer" variant="secondary" onPress={() => onDeleteComment(item.id)} />
                      </View>
                    ) : null}
                  </View>
                );
              })
            )}

            <Input
              label="Ajouter un commentaire"
              value={comment}
              onChangeText={setComment}
              multiline
              placeholder="Votre message"
            />
            <Button title="Publier le commentaire" onPress={onComment} loading={sending} disabled={!comment.trim()} />
          </View>
        ) : null}
      </ScrollView>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: colors.bg },
  content: { padding: 16, paddingBottom: 32 },
  category: { color: colors.accent, fontWeight: '700', textTransform: 'uppercase', fontSize: 12 },
  title: { color: colors.text, fontSize: 24, fontWeight: '700', marginTop: 6 },
  meta: { color: colors.muted, marginTop: 8 },
  body: { color: colors.text, lineHeight: 22, marginVertical: 16 },
  section: { fontSize: 18, fontWeight: '700', color: colors.text, marginTop: 22, marginBottom: 8 },
  empty: { color: colors.muted, marginBottom: 12 },
  comment: {
    backgroundColor: colors.card,
    borderRadius: 12,
    padding: 12,
    marginBottom: 10,
    borderWidth: 1,
    borderColor: colors.line,
  },
  commentAuthor: { fontWeight: '700', color: colors.text },
  commentBody: { color: colors.text, marginTop: 4, lineHeight: 20 },
  commentAction: { marginTop: 8 },
});
