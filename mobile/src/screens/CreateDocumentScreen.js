import { useState } from 'react';
import { KeyboardAvoidingView, Platform, ScrollView, StyleSheet, Text } from 'react-native';
import { createDocument } from '../api/documentService';
import { useAuth } from '../context/AuthContext';
import { getErrorMessage } from '../utils/errors';
import { colors } from '../theme';
import Button from '../components/Button';
import Input from '../components/Input';

export default function CreateDocumentScreen({ navigation }) {
  const { hasRole } = useAuth();
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [moduleName, setModuleName] = useState('');
  const [fileUrl, setFileUrl] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  if (!hasRole('PROF', 'ADMIN')) {
    return (
      <ScrollView contentContainerStyle={styles.content}>
        <Text style={styles.error}>Accès refusé. Seuls les professeurs et les administrateurs peuvent déposer un document.</Text>
      </ScrollView>
    );
  }

  async function onSubmit() {
    if (!title.trim() || !moduleName.trim() || !fileUrl.trim()) {
      setError('Le titre, le module et le lien sont obligatoires.');
      return;
    }
    if (!/^https?:\/\//i.test(fileUrl.trim())) {
      setError('Le lien doit commencer par http:// ou https://.');
      return;
    }
    setError('');
    setSubmitting(true);
    try {
      await createDocument({
        title: title.trim(),
        description: description.trim(),
        moduleName: moduleName.trim(),
        fileUrl: fileUrl.trim(),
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
        <Input label="Titre" value={title} onChangeText={setTitle} />
        <Input label="Module" value={moduleName} onChangeText={setModuleName} placeholder="Ex. Services Web" />
        <Input label="Lien du document" value={fileUrl} onChangeText={setFileUrl} autoCapitalize="none" placeholder="https://" />
        <Input label="Description" value={description} onChangeText={setDescription} multiline />
        {error ? <Text style={styles.error}>{error}</Text> : null}
        <Button title="Déposer" onPress={onSubmit} loading={submitting} />
      </ScrollView>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: colors.bg },
  content: { padding: 16, paddingBottom: 32 },
  error: { color: colors.danger, marginBottom: 12, lineHeight: 20 },
});
