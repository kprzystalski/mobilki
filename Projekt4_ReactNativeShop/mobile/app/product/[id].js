import { ScrollView, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { useLocalSearchParams, useRouter } from 'expo-router';
import { Button, FavoriteButton, FirebaseStatus, Loading, Message } from '../../src/components';
import { useShop } from '../../src/ShopContext';
import { price } from '../../src/product';
import { colors } from '../../src/theme';

export default function ProductDetailsScreen() {
  const { id, from } = useLocalSearchParams();
  const router = useRouter();
  const shop = useShop();

  // Tak jak w oryginale: używamy już pobranego rekordu (najpierw katalog,
  // potem ulubione). Dodatkowe GET /api/products/:id jest zadaniem nr 4.
  const product = [...shop.products, ...shop.favorites].find(item => item.id === id);

  function goBack() {
    if (router.canGoBack()) router.back();
    else router.replace(from === 'favorites' ? '/favorites' : '/');
  }

  return (
    <SafeAreaView style={styles.screen} edges={['left', 'right', 'bottom']}>
      <ScrollView contentContainerStyle={styles.content}>
        {product ? (
          <>
            <View style={styles.card}>
              <Text accessibilityRole="header" style={styles.name}>{product.name}</Text>
              <Text style={styles.price}>{price(product.priceGrosze)}</Text>
              <View style={styles.divider} />
              <Text accessibilityRole="header" style={styles.section}>Opis produktu</Text>
              <Text style={styles.description}>{product.description}</Text>
              <FavoriteButton product={product} />
            </View>
            <FirebaseStatus />
          </>
        ) : shop.apiLoading || shop.firebaseLoading ? (
          <Loading label="Pobieranie produktów…" />
        ) : (
          <Message>Produkt nie znajduje się w pobranych danych. Wróć do listy i odśwież katalog.</Message>
        )}
        <Button secondary label="‹  Wróć do listy" onPress={goBack} />
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.background },
  content: { padding: 18, gap: 16 },
  card: {
    padding: 22, gap: 17, backgroundColor: colors.white, borderRadius: 17,
    borderWidth: 1, borderColor: colors.line,
  },
  name: { fontSize: 32, color: colors.ink, fontWeight: '800' },
  price: { fontSize: 27, fontWeight: '800', color: colors.accent },
  section: { fontSize: 19, fontWeight: '700', color: colors.ink },
  description: { fontSize: 17, color: colors.muted, lineHeight: 26 },
  divider: { height: 1, backgroundColor: colors.line },
});
