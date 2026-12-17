import { createContext, useCallback, useContext, useEffect, useRef, useState } from 'react';
import { API_URL, firebaseConfigMessage, firebaseConfigured } from './config';
import { getFavoritesSession } from './favoritesRepository';
import { isFavorite } from './product';
import { createProductApi } from './productApi';
import { createDeadline } from './timeout';

const ShopContext = createContext(null);
const api = createProductApi(API_URL);

// Odpowiednik ShopViewModel.kt: stan i operacje asynchroniczne są współdzielone
// pomiędzy zakładkami katalog/ulubione a ekranem szczegółów.
export function ShopProvider({ children }) {
  const [products, setProducts] = useState([]);
  const [favorites, setFavorites] = useState([]);
  const [apiLoading, setApiLoading] = useState(true);
  const [apiError, setApiError] = useState(null);
  const [firebaseLoading, setFirebaseLoading] = useState(firebaseConfigured);
  const [firebaseError, setFirebaseError] = useState(null);
  // Nie zmieniaj ulubionych, jeśli nie wiemy, jaki jest stan na serwerze.
  const [favoritesReady, setFavoritesReady] = useState(false);

  const activeRequest = useRef(null);
  const mounted = useRef(false);
  const firebaseBusy = useRef(false);

  const loadProducts = useCallback(async () => {
    // Nowe odświeżenie zastępuje poprzednie żądanie.
    activeRequest.current?.abort();
    const controller = new AbortController();
    activeRequest.current = controller;
    setApiLoading(true);
    setApiError(null);
    try {
      const data = await api.getProducts(controller.signal);
      if (mounted.current && !controller.signal.aborted) setProducts(data);
    } catch (error) {
      if (mounted.current && !controller.signal.aborted) {
        setApiError(`Nie udało się pobrać katalogu: ${error.message}`);
      }
    } finally {
      if (mounted.current && activeRequest.current === controller) {
        activeRequest.current = null;
        setApiLoading(false);
      }
    }
  }, []);

  const runFirebaseOperation = useCallback(async (action) => {
    if (!firebaseConfigured || firebaseBusy.current) return;
    firebaseBusy.current = true;
    setFirebaseLoading(true);
    setFirebaseError(null);
    try {
      // Jeden limit 25 s obejmuje logowanie, zapis oraz ponowny odczyt.
      // Żaden kolejny krok nie rozpocznie się po przekroczeniu limitu.
      const step = createDeadline();
      const session = await step(getFavoritesSession);
      await action(session, step);
      const refreshed = await step(() => session.getFavorites());
      if (mounted.current) {
        setFavorites(refreshed);
        setFavoritesReady(true);
      }
    } catch (error) {
      if (mounted.current) {
        setFirebaseError(`Błąd Firebase: ${error.message}`);
        setFavoritesReady(false);
      }
    } finally {
      firebaseBusy.current = false;
      if (mounted.current) setFirebaseLoading(false);
    }
  }, []);

  const loadFavorites = useCallback(
    () => runFirebaseOperation(async () => {}),
    [runFirebaseOperation]
  );

  const toggleFavorite = useCallback(async (product) => {
    if (!favoritesReady || firebaseBusy.current) return;
    const saved = isFavorite(favorites, product.id);
    // Stan aktualizujemy po potwierdzonym zapisie i ponownym odczycie bazy.
    await runFirebaseOperation((session, step) =>
      step(() => saved ? session.remove(product.id) : session.save(product)));
  }, [favorites, favoritesReady, runFirebaseOperation]);

  useEffect(() => {
    mounted.current = true;
    loadProducts();
    if (firebaseConfigured) loadFavorites();
    return () => {
      mounted.current = false;
      activeRequest.current?.abort();
    };
  }, [loadProducts, loadFavorites]);

  return (
    <ShopContext.Provider value={{
      products, favorites, apiLoading, apiError, firebaseConfigured,
      firebaseConfigMessage, firebaseLoading, firebaseError, favoritesReady,
      loadProducts, loadFavorites, toggleFavorite,
    }}>
      {children}
    </ShopContext.Provider>
  );
}

export function useShop() {
  const context = useContext(ShopContext);
  if (!context) throw new Error('useShop musi być użyte wewnątrz ShopProvider.');
  return context;
}
