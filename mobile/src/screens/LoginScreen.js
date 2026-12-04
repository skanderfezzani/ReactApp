import { useState } from 'react';
import {
  KeyboardAvoidingView,
  Platform,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { useAuth } from '../context/AuthContext';
import { getErrorMessage } from '../utils/errors';
import { colors } from '../theme';
import Button from '../components/Button';
import Input from '../components/Input';

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function validate(email, password) {
  if (!email.trim() || !password) return 'Email et mot de passe sont obligatoires.';
  if (!EMAIL_PATTERN.test(email.trim())) return 'Format d’email invalide.';
  return '';
}

export default function LoginScreen() {
  const { login } = useAuth();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [fieldError, setFieldError] = useState('');
  const [formError, setFormError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  async function onSubmit() {
    const message = validate(email, password);
    setFieldError(message);
    setFormError('');
    if (message) return;
    setSubmitting(true);
    try {
      await login(email.trim(), password);
    } catch (error) {
      setFormError(getErrorMessage(error));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <SafeAreaView style={styles.safe}>
      <KeyboardAvoidingView
        style={styles.flex}
        behavior={Platform.OS === 'ios' ? 'padding' : undefined}
      >
        <ScrollView contentContainerStyle={styles.content} keyboardShouldPersistTaps="handled">
          <Text style={styles.kicker}>ISET</Text>
          <Text style={styles.title}>Espace pédagogique</Text>
          <Text style={styles.subtitle}>Connexion avec le compte fourni par l’établissement.</Text>

          <View style={styles.card}>
            <Input
              label="Email"
              value={email}
              onChangeText={setEmail}
              keyboardType="email-address"
              autoCapitalize="none"
              placeholder="prenom@iset.tn"
            />
            <Input
              label="Mot de passe"
              value={password}
              onChangeText={setPassword}
              secureTextEntry
              autoCapitalize="none"
              placeholder="Mot de passe"
            />
            {fieldError ? <Text style={styles.error}>{fieldError}</Text> : null}
            {formError ? <Text style={styles.error}>{formError}</Text> : null}
            <Button title="Se connecter" onPress={onSubmit} loading={submitting} />
          </View>
        </ScrollView>
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safe: { flex: 1, backgroundColor: colors.bg },
  flex: { flex: 1 },
  content: { padding: 20, paddingBottom: 40 },
  kicker: { color: colors.accent, fontWeight: '700', letterSpacing: 1, marginTop: 12 },
  title: { color: colors.primary, fontSize: 28, fontWeight: '700', marginTop: 4 },
  subtitle: { color: colors.muted, marginTop: 8, marginBottom: 20, lineHeight: 20 },
  card: {
    backgroundColor: colors.card,
    borderRadius: 16,
    padding: 16,
    borderWidth: 1,
    borderColor: colors.line,
  },
  error: { color: colors.danger, marginBottom: 12, lineHeight: 20 },
});
