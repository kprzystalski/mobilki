import { test } from 'node:test';
import assert from 'node:assert/strict';
import {
  parseProduct, parseProducts, price, favoritePayload,
  favoriteFromDocument, isFavorite,
} from '../src/product.js';
import { createProductApi } from '../src/productApi.js';
import { createDeadline, withTimeout } from '../src/timeout.js';

const p1 = {
  id: 'p1', name: 'Klawiatura', description: 'Klawiatura mechaniczna USB.',
  priceGrosze: 15999,
};
const p2 = {
  id: 'p2', name: 'Mysz', description: 'Bezprzewodowa mysz optyczna.',
  priceGrosze: 7999,
};

test('Model zachowuje kontrakt danych Flask', () => {
  assert.deepEqual(parseProduct(p1), p1);
  assert.deepEqual(parseProducts([p1, p2]), [p1, p2]);
});

test('Model odrzuca złą cenę, brak identyfikatora oraz tablicę z duplikatami', () => {
  for (const priceGrosze of [-1, 0.1, '15999', Infinity]) {
    assert.throws(() => parseProduct({ ...p1, priceGrosze }), /Niepoprawne/);
  }
  assert.throws(() => parseProduct({ ...p1, id: '' }), /Niepoprawne/);
  assert.throws(() => parseProducts([p1, p1]), /powtarzające/);
  assert.throws(() => parseProducts({ products: [] }), /tablicy/);
});

test('Ceny w groszach są prezentowane w PLN', () => {
  assert.equal(price(15999).replace(/\s/g, ' '), '159,99 zł');
  assert.equal(price(54900).replace(/\s/g, ' '), '549,00 zł');
});

test('Dokument Firestore ma tylko trzy dozwolone pola, ID jest nazwą dokumentu', () => {
  const payload = favoritePayload(p1);
  assert.deepEqual(payload, { name: p1.name, description: p1.description, priceGrosze: p1.priceGrosze });
  assert.deepEqual(favoriteFromDocument('p1', payload), p1);
});

test('Wykrywanie ulubionego odbywa się po ID', () => {
  assert.equal(isFavorite([p1], 'p1'), true);
  assert.equal(isFavorite([p1], 'p2'), false);
  assert.equal(isFavorite([], 'p1'), false);
});

test('GET używa oryginalnego endpointu i pobiera produkty przez JSON', async () => {
  const client = createProductApi('http://127.0.0.1:5000/', async (url, options) => {
    assert.equal(url, 'http://127.0.0.1:5000/api/products');
    assert.equal(options.method, 'GET');
    assert.equal(options.headers.Accept, 'application/json');
    return Response.json([p1, p2]);
  });
  assert.deepEqual(await client.getProducts(), [p1, p2]);
});

test('Nieudane HTTP nie jest traktowane jako sukces', async () => {
  const client = createProductApi('http://localhost', async () => new Response('', { status: 500 }));
  await assert.rejects(client.getProducts(), /HTTP: 500/);
});

test('Obsługa błędu sieci', async () => {
  const client = createProductApi('http://localhost', async () => { throw new TypeError('Network error'); });
  await assert.rejects(client.getProducts(), /Nie można połączyć/);
});

test('Obsługa niepoprawnego JSON', async () => {
  const client = createProductApi('http://localhost', async () => new Response('not json'));
  await assert.rejects(client.getProducts(), /poprawnego JSON/);
});

test('Obsługa niepoprawnego modelu zwróconego przez API', async () => {
  const client = createProductApi('http://localhost', async () => Response.json([{ ...p1, priceGrosze: 'bad' }]));
  await assert.rejects(client.getProducts(), /Niepoprawne dane produktu/);
});

function pendingFetch(_url, { signal }) {
  return new Promise((resolve, reject) => {
    if (signal.aborted) reject(new DOMException('Aborted', 'AbortError'));
    else signal.addEventListener('abort', () => reject(new DOMException('Aborted', 'AbortError')), { once: true });
  });
}

test('Przekroczenie limitu czasu HTTP', async () => {
  const client = createProductApi('http://localhost', pendingFetch, 10);
  await assert.rejects(client.getProducts(), /Przekroczono czas/);
});

test('Anulowanie żądania HTTP przez UI', async () => {
  const client = createProductApi('http://localhost', pendingFetch);
  const controller = new AbortController();
  const pending = client.getProducts(controller.signal);
  controller.abort();
  await assert.rejects(pending, { name: 'AbortError' });
});

test('Timeout operacji Firebase nie zmienia udanego wyniku ani błędu', async () => {
  assert.equal(await withTimeout(Promise.resolve('OK'), 50), 'OK');
  await assert.rejects(withTimeout(Promise.reject(new Error('permission-denied')), 50), /permission-denied/);
});

test('Timeout kończy oczekiwanie UI na niedokończoną operację Firebase', async () => {
  await assert.rejects(withTimeout(new Promise(() => {}), 10), /Przekroczono czas/);
});

test('Po wygaśnięciu limitu nie rozpoczyna się następny krok Firebase', async () => {
  const step = createDeadline(0);
  let started = false;
  await assert.rejects(step(() => { started = true; return Promise.resolve(); }), /Przekroczono czas/);
  assert.equal(started, false);
});
