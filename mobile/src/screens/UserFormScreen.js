import { useEffect, useState } from 'react';
import { Alert, KeyboardAvoidingView, Platform, Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { createUser, getUsers, updateUser } from '../api/adminService';
import { getErrorMessage, isAbort } from '../utils/errors';
import { colors } from '../theme';
import Button from '../components/Button';
import ErrorMessage from '../components/ErrorMessage';
import Input from '../components/Input';
import Loader from '../components/Loader';

const CREATABLE_ROLES = ['STUDENT', 'PROF'];

export default function UserFormScreen({ route, navigation }) {
  const userId = route.params?.userId;
  const [loading, setLoading] = useState(Boolean(userId));
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState('STUDENT');
  const [lockedAdmin, setLockedAdmin] = useState(false);

  useEffect(() => {
    if (!userId) return undefined;
    const controller = new AbortController();
    async function load() {
      setLoading(true);
      setError('');
      try {
        const users = await getUsers(controller.signal);
        if (controller.signal.aborted) return;
        const found = users.find((item) => String(item.id) === String(userId));
        if (!found) {
          setError('Compte introuvable.');
          return;
        }
        setFullName(found.fullName || '');
        setEmail(found.email || '');
        setRole(found.role || 'STUDENT');
        setLockedAdmin(found.role === 'ADMIN');
      } catch (requestError) {
        if (isAbort(requestError)) return;
        setError(getErrorMessage(requestError));
      } finally {
        if (!controller.signal.aborted) setLoading(false);
      }
    }
    load();
    return () => controller.abort();
  }, [userId]);

  async function onSubmit() {
    if (!fullName.trim() || !email.trim()) {
      setError('Le nom et l’email sont obligatoires.');
      return;
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) {
      setError('Format d’email invalide.');
      return;
    }
    if (!userId && password.trim().length < 6) {
      setError('Le mot de passe doit contenir au moins 6 caractères.');
      return;
    }
    if (userId && password.trim() && password.trim().length < 6) {
      setError('Le nouveau mot de passe doit contenir au moins 6 caractères.');
      return;
    }
    setError('');
    setSubmitting(true);
    try {
      if (userId) {
        const body = {
          fullName: fullName.trim(),
          email: email.trim(),
          role: lockedAdmin ? 'ADMIN' : role,
        };
        if (password.trim()) body.password = password.trim();
        await updateUser(userId, body);
      } else {
        await createUser({
          fullName: fullName.trim(),
          email: email.trim(),
          password: password.trim(),
          role,
        });
      }
      Alert.alert('Enregistré', 'Le compte a été enregistré.');
      navigation.goBack();
    } catch (requestError) {
      setError(getErrorMessage(requestError));
    } finally {
      setSubmitting(false);
    }
  }

  if (loading) return <Loader fullScreen />;

  const roleChoices = lockedAdmin ? ['ADMIN'] : CREATABLE_ROLES;

  return (
    <KeyboardAvoidingView style={styles.flex} behavior={Platform.OS === 'ios' ? 'padding' : undefined}>
      <ScrollView contentContainerStyle={styles.content} keyboardShouldPersistTaps="handled">
        <ErrorMessage message={error} onRetry={userId ? () => navigation.replace('UserForm', { userId }) : undefined} />
        <Input label="Nom complet" value={fullName} onChangeText={setFullName} />
        <Input label="Email" value={email} onChangeText={setEmail} autoCapitalize="none" keyboardType="email-address" />
        <Input
          label={userId ? 'Nouveau mot de passe (optionnel)' : 'Mot de passe'}
          value={password}
          onChangeText={setPassword}
          secureTextEntry
          autoCapitalize="none"
        />
        <Text style={styles.label}>Rôle</Text>
        <View style={styles.roles}>
          {roleChoices.map((choice) => {
            const selected = role === choice;
            return (
              <Pressable
                key={choice}
                disabled={lockedAdmin}
                onPress={() => setRole(choice)}
                style={[styles.role, selected && styles.roleSelected]}
              >
                <Text style={[styles.roleText, selected && styles.roleTextSelected]}>
                  {choice === 'STUDENT' ? 'Étudiant' : choice === 'PROF' ? 'Professeur' : 'Administrateur'}
                </Text>
              </Pressable>
            );
          })}
        </View>
        <Text style={styles.hint}>
          Le serveur refuse de créer un administrateur ou de promouvoir un compte vers ADMIN.
        </Text>
        <Button title="Enregistrer" onPress={onSubmit} loading={submitting} />
      </ScrollView>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: colors.bg },
  content: { padding: 16, paddingBottom: 32 },
  label: { color: colors.text, fontWeight: '600', marginBottom: 8 },
  roles: { flexDirection: 'row', gap: 8, marginBottom: 12 },
  role: {
    borderWidth: 1,
    borderColor: colors.line,
    backgroundColor: colors.card,
    borderRadius: 10,
    paddingVertical: 10,
    paddingHorizontal: 12,
  },
  roleSelected: { backgroundColor: colors.primary, borderColor: colors.primary },
  roleText: { color: colors.text, fontWeight: '600' },
  roleTextSelected: { color: colors.onPrimary },
  hint: { color: colors.muted, marginBottom: 16, lineHeight: 20 },
});
