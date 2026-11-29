import { StyleSheet, Text, View } from 'react-native';
import { colors } from '../theme';
import Button from './Button';

export default function ErrorMessage({ message, onRetry }) {
  if (!message) return null;
  const denied = message.toLowerCase().includes('accès refusé') || message.toLowerCase().includes('acces refuse');
  return (
    <View style={[styles.box, denied && styles.denied]}>
      <Text style={styles.title}>{denied ? 'Accès refusé' : 'Une erreur est survenue'}</Text>
      <Text style={styles.message}>{message}</Text>
      {onRetry ? <Button title="Réessayer" variant="secondary" onPress={onRetry} /> : null}
    </View>
  );
}

const styles = StyleSheet.create({
  box: {
    backgroundColor: colors.dangerBg,
    borderRadius: 12,
    padding: 16,
    marginBottom: 12,
  },
  denied: { backgroundColor: colors.warnBg },
  title: { color: colors.text, fontWeight: '700', marginBottom: 6, fontSize: 16 },
  message: { color: colors.text, marginBottom: 12, lineHeight: 20 },
});
