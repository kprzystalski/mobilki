export function timeoutError() {
  return new Error('Przekroczono czas oczekiwania. Odśwież ulubione; zapis mógł zostać zakolejkowany.');
}

// Promise.race ogranicza oczekiwanie UI. Nie anuluje operacji Firebase;
// zapis rozpoczęty przed timeoutem może zostać wykonany później.
export async function withTimeout(promise, ms = 25000) {
  let timer;
  try {
    return await Promise.race([
      promise,
      new Promise((_, reject) => {
        timer = setTimeout(() => reject(timeoutError()), ms);
      }),
    ]);
  } finally {
    clearTimeout(timer);
  }
}

// Dzielimy limit 25 s między logowanie, zmianę danych i ponowny odczyt.
// Przyjmujemy funkcję zamiast Promise, by nie uruchomić kroku po terminie.
export function createDeadline(timeoutMs = 25000) {
  const end = Date.now() + timeoutMs;
  return async function step(operation) {
    const remaining = end - Date.now();
    if (remaining <= 0) throw timeoutError();
    return withTimeout(operation(), remaining);
  };
}
