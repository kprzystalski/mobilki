import { ActivityIndicator, Pressable, StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useShop } from './ShopContext';
import { isFavorite, price } from './product';
import { colors } from './theme';

export function Button({ label, onPress, disabled = false, secondary = false, selected = false }) {
  return (
    <Pressable
      accessibilityRole="button"
      accessibilityState={{ disabled, ...(selected ? { selected: true } : {}) }}
      disabled={disabled}
      onPress={onPress}
      style={({ pressed }) => [
        styles.button,
        secondary && styles.secondary,
        selected && styles.selected,
        (pressed || disabled) && styles.dimmed,
      ]}
    >
      <Text style={[
        styles.buttonLabel,
        secondary && styles.secondaryLabel,
        selected && styles.selectedLabel,
      ]}>{label}</Text>
    </Pressable>
  );
}

export function Message({ children, error = false }) {
  return (
    <View style={[styles.message, error ? styles.error : styles.neutral]}>
      <Text accessibilityLiveRegion="polite" style={[styles.messageText, error && { color: colors.error }]}>
        {children}
      </Text>
    </View>
  );
}

export function Loading({ label }) {
  return (
    <View style={styles.loading}>
      <ActivityIndicator size="small" color={colors.accent} />
      <Text accessibilityLiveRegion="polite" style={styles.muted}>{label}</Text>
    </View>
  );
}

export function FirebaseStatus() {
  const {
    firebaseConfigured, firebaseConfigMessage,
    firebaseLoading, firebaseError, loadFavorites,
  } = useShop();
  if (!firebaseConfigured) return <Message>{firebaseConfigMessage}</Message>;
  if (firebaseLoading) return <Loading label="Synchronizacja ulubionych…" />;
  if (firebaseError) return (
    <View style={{ gap: 8 }}>
      <Message error>{firebaseError}</Message>
      <Button secondary label="Ponów połączenie z Firebase" onPress={loadFavorites} />
    </View>
  );
  return null;
}

export function FavoriteButton({ product }) {
  const { favorites, favoritesReady, firebaseConfigured, firebaseLoading, toggleFavorite } = useShop();
  const saved = isFavorite(favorites, product.id);
  return (
    <Button
      secondary
      selected={saved}
      disabled={!firebaseConfigured || firebaseLoading || !favoritesReady}
      label={saved ? '♥  Usuń z ulubionych' : '♡  Dodaj do ulubionych'}
      onPress={() => toggleFavorite(product)}
    />
  );
}

export function ProductCard({ product, fromFavorites = false }) {
  const router = useRouter();
  return (
    <View style={styles.card}>
      <Pressable
        accessibilityRole="button"
        accessibilityLabel={`${product.name}, ${price(product.priceGrosze)}, zobacz szczegóły`}
        onPress={() => router.push({
          pathname: '/product/[id]',
          params: { id: product.id, from: fromFavorites ? 'favorites' : 'catalog' },
        })}
        style={({ pressed }) => [styles.productLink, pressed && styles.dimmed]}
      >
        <View style={{ flex: 1, gap: 7 }}>
          <Text style={styles.productName}>{product.name}</Text>
          <Text style={styles.price}>{price(product.priceGrosze)}</Text>
          <Text style={styles.muted}>Zobacz szczegóły</Text>
        </View>
        <Text accessibilityElementsHidden importantForAccessibility="no" style={styles.chevron}>›</Text>
      </Pressable>
      <FavoriteButton product={product} />
    </View>
  );
}

const styles = StyleSheet.create({
  button: {
    minHeight: 46, justifyContent: 'center', alignItems: 'center',
    paddingVertical: 11, paddingHorizontal: 15, backgroundColor: colors.accent,
    borderRadius: 11, borderWidth: 1, borderColor: colors.accent,
  },
  secondary: { backgroundColor: colors.white, borderColor: '#B9C9E6' },
  selected: { backgroundColor: colors.savedBg, borderColor: '#E7B8C8' },
  dimmed: { opacity: 0.53 },
  buttonLabel: { fontSize: 15, fontWeight: '700', color: colors.white, textAlign: 'center' },
  secondaryLabel: { color: colors.accent },
  selectedLabel: { color: colors.saved },
  message: { padding: 13, borderRadius: 10 },
  neutral: { backgroundColor: colors.accentSoft },
  error: { backgroundColor: colors.errorBg },
  messageText: { color: colors.ink, fontSize: 14, lineHeight: 20 },
  loading: { flexDirection: 'row', alignItems: 'center', gap: 10, paddingVertical: 8 },
  muted: { fontSize: 14, color: colors.muted, flexShrink: 1 },
  card: {
    backgroundColor: colors.white, borderWidth: 1, borderColor: colors.line,
    borderRadius: 15, padding: 16, gap: 14,
  },
  productLink: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  productName: { fontSize: 20, fontWeight: '700', color: colors.ink },
  price: { fontSize: 19, fontWeight: '800', color: colors.accent },
  chevron: { fontSize: 30, color: colors.accent },
});
