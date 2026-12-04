import { StatusBar } from 'expo-status-bar';
import { NavigationContainer, DefaultTheme } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { useAuth } from '../context/AuthContext';
import { colors } from '../theme';
import Loader from '../components/Loader';
import LoginScreen from '../screens/LoginScreen';
import MainTabs from './MainTabs';
import PostDetailScreen from '../screens/PostDetailScreen';
import CreatePostScreen from '../screens/CreatePostScreen';
import CreateDocumentScreen from '../screens/CreateDocumentScreen';
import UserFormScreen from '../screens/UserFormScreen';
import ChangePasswordScreen from '../screens/ChangePasswordScreen';

const Stack = createNativeStackNavigator();

const navTheme = {
  ...DefaultTheme,
  colors: {
    ...DefaultTheme.colors,
    background: colors.bg,
    primary: colors.primary,
    card: colors.card,
    text: colors.text,
    border: colors.line,
  },
};

const stackScreenOptions = {
  headerStyle: { backgroundColor: colors.primary },
  headerTintColor: colors.onPrimary,
  headerTitleStyle: { fontWeight: '600' },
  contentStyle: { backgroundColor: colors.bg },
};

export default function RootNavigator() {
  const { loading, isAuthenticated, hasRole } = useAuth();

  if (loading) {
    return (
      <>
        <StatusBar style="dark" />
        <Loader fullScreen text="Restauration de la session…" />
      </>
    );
  }

  return (
    <>
    <NavigationContainer theme={navTheme}>
      {isAuthenticated ? (
        <Stack.Navigator screenOptions={stackScreenOptions}>
          <Stack.Screen name="Tabs" component={MainTabs} options={{ headerShown: false }} />
          <Stack.Screen name="PostDetail" component={PostDetailScreen} options={{ title: 'Publication' }} />
          {hasRole('PROF', 'ADMIN') ? (
            <Stack.Screen name="CreatePost" component={CreatePostScreen} options={{ title: 'Nouvelle publication' }} />
          ) : null}
          <Stack.Screen name="CreateDocument" component={CreateDocumentScreen} options={{ title: 'Déposer un document' }} />
          <Stack.Screen
            name="UserForm"
            component={UserFormScreen}
            options={({ route }) => ({
              title: route.params?.userId ? 'Modifier le compte' : 'Nouveau compte',
            })}
          />
          {hasRole('ADMIN') ? (
            <Stack.Screen name="ChangePassword" component={ChangePasswordScreen} options={{ title: 'Mot de passe' }} />
          ) : null}
        </Stack.Navigator>
      ) : (
        <Stack.Navigator screenOptions={{ headerShown: false }}>
          <Stack.Screen name="Login" component={LoginScreen} />
        </Stack.Navigator>
      )}
    </NavigationContainer>
    <StatusBar style={isAuthenticated ? 'light' : 'dark'} />
    </>
  );
}
