// Odpowiednik FavoritesRepository.kt: Firebase JS SDK zamiast Android SDK.
import AsyncStorage from '@react-native-async-storage/async-storage';
import { getApps, initializeApp } from 'firebase/app';
import { getAuth, getReactNativePersistence, initializeAuth, signInAnonymously } from 'firebase/auth';
import { collection, deleteDoc, doc, getDocsFromServer, getFirestore, setDoc } from 'firebase/firestore';
import { firebaseConfig, firebaseConfigured } from './config';
import { favoriteFromDocument, favoritePayload } from './product';

const APP_NAME = 'ReactNativeShop';
let services;
let pendingSignIn;

// Lazy initialization: nieaktywne Firebase nie blokuje katalogu.
function getServices() {
  if (!firebaseConfigured) {
    throw new Error('Brak konfiguracji Firebase.');
  }
  if (services) return services;

  const existing = getApps().find(app => app.name === APP_NAME);
  const app = existing || initializeApp(firebaseConfig, APP_NAME);
  let auth;
  try {
    auth = initializeAuth(app, {
      persistence: getReactNativePersistence(AsyncStorage),
    });
  } catch (error) {
    // Fast Refresh może zostawić zainicjalizowaną instancję Auth.
    if (error.code !== 'auth/already-initialized') throw error;
    auth = getAuth(app);
  }
  services = { auth, db: getFirestore(app) };
  return services;
}

async function currentUser(auth) {
  // Poczekaj na odtworzenie poprzedniego anonimowego konta z AsyncStorage.
  await auth.authStateReady();
  if (auth.currentUser) return auth.currentUser;

  // Zapobiegamy równoczesnemu tworzeniu dwóch anonimowych kont.
  if (!pendingSignIn) {
    pendingSignIn = signInAnonymously(auth)
      .then(result => result.user)
      .finally(() => { pendingSignIn = undefined; });
  }
  return pendingSignIn;
}

// Ścieżka identyczna jak w natywnej aplikacji Android:
// users/{uid}/favorites/{productId}.
export async function getFavoritesSession() {
  const { auth, db } = getServices();
  const user = await currentUser(auth);
  const ref = collection(db, 'users', user.uid, 'favorites');

  return {
    async getFavorites() {
      // Odczyt serwerowy, nie tylko odczyt z lokalnego cache.
      const snapshot = await getDocsFromServer(ref);
      return snapshot.docs
        .map(item => favoriteFromDocument(item.id, item.data()))
        .sort((a, b) => a.name.localeCompare(b.name, 'pl'));
    },

    async save(product) {
      // setDoc: utworzenie lub zastąpienie dokumentu danego produktu.
      await setDoc(doc(ref, product.id), favoritePayload(product));
    },

    async remove(id) {
      // Usuwamy ulubiony dokument, NIE produkt z katalogu Flask.
      await deleteDoc(doc(ref, id));
    },
  };
}
