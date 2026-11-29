import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { Ionicons } from '@expo/vector-icons';
import { useAuth } from '../context/AuthContext';
import { colors } from '../theme';
import HomeScreen from '../screens/HomeScreen';
import PostsScreen from '../screens/PostsScreen';
import DocumentsScreen from '../screens/DocumentsScreen';
import UsersScreen from '../screens/UsersScreen';
import ProfileScreen from '../screens/ProfileScreen';

const Tab = createBottomTabNavigator();

function tabIcon(name) {
  return function Icon({ color, size }) {
    return <Ionicons name={name} size={size} color={color} />;
  };
}

export default function MainTabs() {
  const { hasRole } = useAuth();

  return (
    <Tab.Navigator
      screenOptions={{
        headerStyle: { backgroundColor: colors.primary },
        headerTintColor: colors.onPrimary,
        headerTitleStyle: { fontWeight: '600' },
        tabBarActiveTintColor: colors.primary,
        tabBarInactiveTintColor: colors.muted,
        tabBarStyle: { backgroundColor: colors.card, borderTopColor: colors.line },
        sceneStyle: { backgroundColor: colors.bg },
      }}
    >
      <Tab.Screen
        name="Accueil"
        component={HomeScreen}
        options={{ tabBarIcon: tabIcon('home-outline') }}
      />
      <Tab.Screen
        name="Fil"
        component={PostsScreen}
        options={{ title: 'Fil d’actualité', tabBarIcon: tabIcon('newspaper-outline') }}
      />
      <Tab.Screen
        name="Cours"
        component={DocumentsScreen}
        options={{ title: 'Documents', tabBarIcon: tabIcon('library-outline') }}
      />
      {hasRole('ADMIN') ? (
        <Tab.Screen
          name="Comptes"
          component={UsersScreen}
          options={{ title: 'Comptes', tabBarIcon: tabIcon('people-outline') }}
        />
      ) : null}
      <Tab.Screen
        name="Profil"
        component={ProfileScreen}
        options={{ tabBarIcon: tabIcon('person-outline') }}
      />
    </Tab.Navigator>
  );
}
