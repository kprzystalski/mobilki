import { parseProducts } from './product.js';

// Zależność fetch można podmienić w testach. Komunikacja HTTP jest niezależna od UI.
export function createProductApi(baseUrl, fetchImpl = fetch, timeoutMs = 5000) {
  const root = baseUrl.replace(/\/+$/, '');

  async function getProducts(signal) {
    const controller = new AbortController();
    const cancel = () => controller.abort();
    signal?.addEventListener('abort', cancel, { once: true });
    if (signal?.aborted) cancel();

    let timedOut = false;
    const timeout = setTimeout(() => {
      timedOut = true;
      controller.abort();
    }, timeoutMs);

    try {
      const response = await fetchImpl(root + '/api/products', {
        method: 'GET',
        headers: { Accept: 'application/json' },
        signal: controller.signal,
      });
      // fetch nie zgłasza samodzielnie wyjątku dla HTTP 404 i 500.
      if (!response.ok) throw new Error(`Błąd HTTP: ${response.status}.`);
      const json = await response.json();
      return parseProducts(json);
    } catch (error) {
      if (timedOut) throw new Error('Przekroczono czas oczekiwania na Flask.');
      if (signal?.aborted) throw error;
      if (error instanceof TypeError) throw new Error('Nie można połączyć się z serwerem Flask.');
      if (error instanceof SyntaxError) throw new Error('Serwer nie zwrócił poprawnego JSON.');
      throw error;
    } finally {
      clearTimeout(timeout);
      signal?.removeEventListener('abort', cancel);
    }
  }

  return { getProducts };
}
