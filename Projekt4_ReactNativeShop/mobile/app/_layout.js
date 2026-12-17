import { Stack } from 'expo-router';
import { StatusBar } from 'expo-status-bar';
import { ShopProvider } from '../src/ShopContext';
import { colors } from '../src/theme';

export default function RootLayout() {
  return (
    <ShopProvider>
      <StatusBar style="dark" />
      <Stack screenOptions={{
        headerStyle: { backgroundColor: colors.white },
        headerTintColor: colors.ink,
        headerTitleStyle: { fontWeight: '700' },
        headerTransparent: false,
        contentStyle: { backgroundColor: colors.background },
      }}>
        <Stack.Screen name="(tabs)" options={{ headerShown: false }} />
        <Stack.Screen name="product/[id]" options={{ title: 'Szczegóły produktu' }} />
      </Stack>
    </ShopProvider>
  );
}
