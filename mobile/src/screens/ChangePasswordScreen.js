import { useState } from 'react';
import { KeyboardAvoidingView, Platform, ScrollView, StyleSheet, Text } from 'react-native';
import { useAuth } from '../context/AuthContext';
import { getErrorMessage } from '../utils/errors';
import { colors } from '../theme';
import Button from '../components/Button';
import Input from '../components/Input';

const MIN_LENGTH = 6;

export default function ChangePasswordScreen() {
  const { changePassword, user } = useAuth();
  const [currentPassword, setCurrentPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [submitting, setSubmitting] = useState(false);

  async function onSubmit() {
    setSuccess('');
    if (!currentPassword || !newPassword || !confirmPassword) {
      setError('Tous les champs sont obligatoires.');
      return;
    }
    if (newPassword.length < MIN_LENGTH) {
      setError(`Le nouveau mot de passe doit contenir au moins ${MIN_LENGTH} caractères.`);
      return;
    }
    if (newPassword !== confirmPassword) {
      setError('La confirmation ne correspond pas au nouveau mot de passe.');
      return;
    }
    if (newPassword === currentPassword) {
      setError('Le nouveau mot de passe doit être différent de l’actuel.');
      return;
    }
    setError('');
    setSubmitting(true);
    try {
      await changePassword({ currentPassword, newPassword });
      setCurrentPassword('');
      setNewPassword('');
      setConfirmPassword('');
      setSuccess(
        'Mot de passe mis à jour pour ce compte administrateur. Le serveur ne révoque pas les jetons déjà émis : cette session reste ouverte.'
      );
    } catch (requestError) {
      setError(getErrorMessage(requestError));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <KeyboardAvoidingView style={styles.flex} behavior={Platform.OS === 'ios' ? 'padding' : undefined}>
      <ScrollView contentContainerStyle={styles.content} keyboardShouldPersistTaps="handled">
        <Text style={styles.notice}>
          Le backend n’a pas de route /auth/change-password. Le mot de passe actuel est vérifié avec POST /auth/login.
          L’enregistrement n’est possible que pour un administrateur, via PUT /admin/users/{'{id}'}.
        </Text>
        {user?.profileIncomplete ? (
          <Text style={styles.error}>Actualisez d’abord le profil : l’identifiant du compte est inconnu hors ligne.</Text>
        ) : null}
        <Input label="Mot de passe actuel" value={currentPassword} onChangeText={setCurrentPassword} secureTextEntry autoCapitalize="none" />
        <Input label="Nouveau mot de passe" value={newPassword} onChangeText={setNewPassword} secureTextEntry autoCapitalize="none" />
        <Input label="Confirmation" value={confirmPassword} onChangeText={setConfirmPassword} secureTextEntry autoCapitalize="none" />
        {error ? <Text style={styles.error}>{error}</Text> : null}
        {success ? <Text style={styles.success}>{success}</Text> : null}
        <Button title="Enregistrer" onPress={onSubmit} loading={submitting} disabled={user?.profileIncomplete} />
      </ScrollView>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: colors.bg },
  content: { padding: 16, paddingBottom: 32 },
  notice: {
    backgroundColor: colors.warnBg,
    color: colors.text,
    padding: 12,
    borderRadius: 12,
    lineHeight: 20,
    marginBottom: 16,
  },
  error: { color: colors.danger, marginBottom: 12, lineHeight: 20 },
  success: {
    color: colors.ok,
    backgroundColor: colors.okBg,
    padding: 12,
    borderRadius: 12,
    marginBottom: 12,
    lineHeight: 20,
  },
});
