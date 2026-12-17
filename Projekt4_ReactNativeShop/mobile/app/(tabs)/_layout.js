import { Tabs } from 'expo-router';
import { Text } from 'react-native';
import { colors } from '../../src/theme';

export default function TabLayout() {
  return (
    <Tabs screenOptions={{
      headerStyle: { backgroundColor: colors.white },
      headerTitleStyle: { fontWeight: '700', color: colors.ink },
      headerTitle: 'React Native Shop',
      tabBarActiveTintColor: colors.accent,
      tabBarInactiveTintColor: colors.muted,
      tabBarStyle: { backgroundColor: colors.white, borderTopColor: colors.line },
      tabBarLabelStyle: { fontWeight: '600' },
    }} backBehavior="initialRoute">
      <Tabs.Screen name="index" options={{
        title: 'Katalog',
        tabBarIcon: ({ color, size }) => <Text style={{ color, fontSize: size }} accessible={false}>▤</Text>,
      }} />
      <Tabs.Screen name="favorites" options={{
        title: 'Ulubione',
        tabBarIcon: ({ color, size }) => <Text style={{ color, fontSize: size }} accessible={false}>♡</Text>,
      }} />
    </Tabs>
  );
}
