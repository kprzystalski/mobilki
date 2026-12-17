import { Platform } from 'react-native';

// Adres localhost w emulatorze Android oznacza emulator, a nie komputer.
export const API_URL =
  process.env.EXPO_PUBLIC_API_URL?.trim() ||
  (Platform.OS === 'android' ? 'http://10.0.2.2:5000' : 'http://127.0.0.1:5000');

// Expo podmienia wyłącznie statyczne odwołania process.env.EXPO_PUBLIC_...
const rawConfig = {
  apiKey: process.env.EXPO_PUBLIC_FIREBASE_API_KEY,
  authDomain: process.env.EXPO_PUBLIC_FIREBASE_AUTH_DOMAIN,
  projectId: process.env.EXPO_PUBLIC_FIREBASE_PROJECT_ID,
  storageBucket: process.env.EXPO_PUBLIC_FIREBASE_STORAGE_BUCKET,
  messagingSenderId: process.env.EXPO_PUBLIC_FIREBASE_MESSAGING_SENDER_ID,
  appId: process.env.EXPO_PUBLIC_FIREBASE_APP_ID,
};

export const firebaseConfig = Object.fromEntries(
  Object.entries(rawConfig).filter(([, value]) => value?.trim())
    .map(([key, value]) => [key, value.trim()])
);

export const firebaseConfigured = Boolean(
  firebaseConfig.apiKey && firebaseConfig.projectId && firebaseConfig.appId
);

export const firebaseConfigMessage = firebaseConfigured ? null :
  Object.keys(firebaseConfig).length > 0
    ? 'Niepełna konfiguracja Firebase. Sprawdź API key, projectId i appId w pliku .env.'
    : 'Firebase nie jest skonfigurowany. Katalog działa niezależnie.';
