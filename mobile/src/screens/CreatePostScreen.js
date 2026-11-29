import { useState } from 'react';
import { KeyboardAvoidingView, Platform, ScrollView, StyleSheet, Text } from 'react-native';
import { createPost } from '../api/postService';
import { getErrorMessage } from '../utils/errors';
import { colors } from '../theme';
import Button from '../components/Button';
import Input from '../components/Input';

export default function CreatePostScreen({ navigation }) {
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [category, setCategory] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  async function onSubmit() {
    if (!title.trim() || !content.trim() || !category.trim()) {
      setError('Le titre, le contenu et la catégorie sont obligatoires.');
      return;
    }
    setError('');
    setSubmitting(true);
    try {
      await createPost({
        title: title.trim(),
        content: content.trim(),
        category: category.trim(),
      });
      navigation.goBack();
    } catch (requestError) {
      setError(getErrorMessage(requestError));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <KeyboardAvoidingView style={styles.flex} behavior={Platform.OS === 'ios' ? 'padding' : undefined}>
      <ScrollView contentContainerStyle={styles.content} keyboardShouldPersistTaps="handled">
        <Input label="Titre" value={title} onChangeText={setTitle} placeholder="Titre de la publication" />
        <Input label="Catégorie" value={category} onChangeText={setCategory} placeholder="Ex. Services Web" />
        <Input label="Contenu" value={content} onChangeText={setContent} multiline placeholder="Votre message" />
        {error ? <Text style={styles.error}>{error}</Text> : null}
        <Button title="Publier" onPress={onSubmit} loading={submitting} />
      </ScrollView>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: colors.bg },
  content: { padding: 16, paddingBottom: 32 },
  error: { color: colors.danger, marginBottom: 12, lineHeight: 20 },
});
