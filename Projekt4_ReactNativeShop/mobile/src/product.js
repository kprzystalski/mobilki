// Odpowiednik Product.kt. Model jest wspólny dla Flask i Firestore.
// Walidacja JSON chroni UI przed nieoczekiwanym formatem odpowiedzi.
export function parseProduct(value) {
  if (
    !value || typeof value !== 'object' ||
    typeof value.id !== 'string' || value.id.trim() === '' ||
    value.id.includes('/') || value.id === '.' || value.id === '..' ||
    typeof value.name !== 'string' ||
    typeof value.description !== 'string' ||
    !Number.isSafeInteger(value.priceGrosze) || value.priceGrosze < 0
  ) {
    throw new Error('Niepoprawne dane produktu.');
  }
  return {
    id: value.id,
    name: value.name,
    description: value.description,
    priceGrosze: value.priceGrosze,
  };
}

export function parseProducts(value) {
  if (!Array.isArray(value)) throw new Error('Serwer nie zwrócił tablicy produktów.');
  const products = value.map(parseProduct);
  if (new Set(products.map(product => product.id)).size !== products.length) {
    throw new Error('Serwer zwrócił powtarzające się identyfikatory produktów.');
  }
  return products;
}

export function price(grosze) {
  return new Intl.NumberFormat('pl-PL', {
    style: 'currency', currency: 'PLN',
  }).format(grosze / 100);
}

// ID jest nazwą dokumentu, a nie polem w Firestore — zgodnie z regułami.
export function favoritePayload(product) {
  const { name, description, priceGrosze } = parseProduct(product);
  return { name, description, priceGrosze };
}

export function favoriteFromDocument(id, fields) {
  return parseProduct({ ...fields, id });
}

export function isFavorite(favorites, id) {
  return favorites.some(product => product.id === id);
}
