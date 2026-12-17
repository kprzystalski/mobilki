import { FlatList, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Button, FirebaseStatus, Loading, Message, ProductCard } from './components';
import { useShop } from './ShopContext';
import { colors } from './theme';

// Wspólny widok listy dla obu zakładek. Dane pochodzą z różnych źródeł.
export function ProductListScreen({ showFavorites = false }) {
  const shop = useShop();
  const list = showFavorites ? shop.favorites : shop.products;
  const loading = showFavorites ? shop.firebaseLoading : shop.apiLoading;
  const reload = showFavorites ? shop.loadFavorites : shop.loadProducts;
  const canRefresh = !showFavorites || shop.firebaseConfigured;
  const heading = showFavorites ? 'Ulubione' : 'Katalog produktów';

  return (
    <SafeAreaView style={styles.screen} edges={['left', 'right']}>
      <FlatList
        data={list}
        keyExtractor={item => item.id}
        renderItem={({ item }) => <ProductCard product={item} fromFavorites={showFavorites} />}
        contentContainerStyle={styles.content}
        ItemSeparatorComponent={() => <View style={{ height: 12 }} />}
        refreshing={loading && canRefresh}
        onRefresh={canRefresh ? reload : undefined}
        ListHeaderComponent={
          <View style={styles.header}>
            <View>
              <Text accessibilityRole="header" style={styles.heading}>{heading}</Text>
              <Text style={styles.subtitle}>
                {showFavorites ? 'Produkty zapisane na Twoim anonimowym koncie Firebase.'
                  : 'Wybierz produkt, aby zobaczyć jego opis i cenę.'}
              </Text>
            </View>
            <Button secondary label="Odśwież dane" onPress={reload} disabled={!canRefresh || loading} />
            {!showFavorites && shop.apiLoading && <Loading label="Pobieranie katalogu z Flask…" />}
            {!showFavorites && shop.apiError && <Message error>{shop.apiError}</Message>}
            <FirebaseStatus />
            {!loading && list.length > 0 && <Text style={styles.count}>Produkty: {list.length}</Text>}
          </View>
        }
        ListEmptyComponent={
          !loading && (showFavorites
            ? shop.firebaseConfigured && shop.favoritesReady && !shop.firebaseError
            : !shop.apiError)
          ? <Message>{showFavorites ? 'Brak ulubionych produktów.' : 'Brak produktów do wyświetlenia.'}</Message>
          : null
        }
      />
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.background },
  content: { padding: 18, paddingBottom: 24, flexGrow: 1 },
  header: { gap: 14, marginBottom: 14 },
  heading: { color: colors.ink, fontSize: 30, fontWeight: '800', letterSpacing: -0.5 },
  subtitle: { marginTop: 6, color: colors.muted, fontSize: 15, lineHeight: 22 },
  count: { color: colors.muted, fontWeight: '700', fontSize: 14 },
});
