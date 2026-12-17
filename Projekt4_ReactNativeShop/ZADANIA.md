# Projekt 4 — React Native Shop — zadania

Poniższe pięć zadań odpowiada zadaniom w oryginalnym projekcie Kotlin + Compose.
Rozszerzenia realizuj w kolejności; w szczególności nie zmieniaj kontraktu
zapisanych ulubionych bez dostosowania Firestore i aplikacji.

## Zadanie 1. Rozbudowa katalogu

Dodaj dwa nowe produkty do backend/app.py. Każdy ma mieć unikalny id, nazwę,
opis i cenę w groszach. Sprawdź, czy lista w React Native odświeża się po
restarcie Flask bez zmian po stronie aplikacji.

- Dodanie dwóch poprawnych rekordów
- Zmiana oczekiwanej liczby rekordów w backend/test_app.py.

**Testy akceptacyjne:** GET /api/products zwraca 7 produktów, wszystkie ceny są
całkowite, a aplikacja po odświeżeniu pokazuje nowe dane i umożliwia przejście
do szczegółów.

## Zadanie 2. Wyszukiwanie produktów

Dodaj TextInput do ekranu katalogu. Zapisuj tekst w useState i filtruj dane
według nazwy produktu. Nie zmieniaj backendu ani listy ulubionych.

- Pole wyszukiwania i przycisk wyczyszczenia.
- Filtrowanie przez Array.filter z pominięciem wielkości liter i skrajnych spacji.
- Komunikat przy braku wyników oraz prawidłowe otwieranie szczegółów.

**Wskazówka:** app/(tabs)/index.js lub src/ProductListScreen.js, TextInput,
useState, filter, includes, trim, toLocaleLowerCase('pl-PL').
Nie nadpisuj tablicy produktów pobranej z API. Tekst wyszukiwania to odrębny stan.

**Testy akceptacyjne:** wpisanie "  MYSZ " wyświetla Mysz; nieistniejąca nazwa
daje czytelny komunikat; wyczyszczenie pola przywraca pełny katalog.

## Zadanie 3. Kategoria produktu

Dodaj pole category do modelu danych. Wyświetl kategorię w szczegółach.

- Dodaj category (string) do wszystkich produktów w Flasku i dostosuj testy.
- Zaktualizuj parseProduct i testy JS w src/product.js.
- Wyświetl kategorię w app/product/[id].js .
- Zachowaj działanie ulubionych: dostosuj format dokumentu i firestore.rules,
  albo zastosuj świadomie opcjonalną kategorię dla rekordów bez tego pola.
  Obsłuż wcześniej zapisane dokumenty bez category.

**Wskazówka:** reguły aktualnie dopuszczają tylko name, description i priceGrosze.
Jeśli zapisujesz category w Firebase, dodaj je do dozwolonych pól i waliduj typ.
Stare dokumenty bez kategorii nie powinny powodować awarii aplikacji.

**Testy akceptacyjne:** każdy produkt katalogu ma kategorię, szczegóły ją
pokazują, starszy ulubiony produkt bez kategorii nie powoduje błędu.

## Zadanie 4. Pobieranie szczegółów przez REST API

W wersji startowej szczegóły korzystają z danych wcześniej pobranych z listy.
Zastąp to osobnym żądaniem GET /api/products/{id}.

- Rozszerz src/productApi.js o metodę getProduct(id, signal) i sprawdzanie JSON (8 pkt).
- W app/product/[id].js użyj useEffect i stanu do pobrania rekordu na podstawie parametru id.
- Obsłuż oczekiwanie, HTTP 404, błąd sieci, ponowienie i anulowanie żądania.
- Dodaj testy klienta HTTP z odpowiedzią poprawną oraz kodem 404.

**Wskazówka:** useLocalSearchParams, fetch, encodeURIComponent,
AbortController. Gdy wchodzisz w ulubiony produkt, który nie istnieje już
w katalogu, pokaż czytelny błąd 404; pozostaw możliwość usunięcia ulubionego
rekordu z Firestore.

**Testy akceptacyjne:** po wejściu w szczegóły Flask odnotowuje osobne żądanie,
wyłączony serwer powoduje błąd i umożliwia ponowienie, nieznane ID daje 404,
a szybkie cofnięcie nie aktualizuje nieaktywnego ekranu.

## Zadanie 5. Notatka do ulubionego produktu

Rozszerz ulubione o opcjonalną prywatną notatkę użytkownika.

- Dodaj TextInput oraz przycisk Zapisz notatkę na ekranie szczegółów
  dla produktu zapisanego w ulubionych.
- Zaktualizuj model ulubionego dokumentu i repozytorium: odczyt oraz
  aktualizacja note przez updateDoc.
- Zaktualizuj firestore.rules: dozwól opcjonalne pole note typu string,
  maksymalnie 500 znaków. Zachowaj ograniczenie dostępu do właściciela.
- Zachowaj notatkę podczas aktualizacji pozostałych pól dokumentu, obsłuż
  brak note w starszych dokumentach, błąd zapisu i odświeżenie.

**Wskazówka:** setDoc bez merge zastępuje cały dokument, natomiast
updateDoc zmienia wybrane pola. Zaktualizuj też favoriteFromDocument, ponieważ
wersja początkowa zachowuje jedynie trzy oryginalne pola i ID. Notatka jest
częścią dokumentu ulubionego, a nie katalogu Flask.

**Testy akceptacyjne:** po zapisaniu i restarcie aplikacji notatka jest widoczna;
edycja notatki nie zmienia ceny ani nazwy; dokument bez notatki działa normalnie;
reguły odrzucają notatkę dłuższą niż 500 znaków i niedozwolony typ (np. tablicę);
użytkownik nie może czytać ani zmieniać dokumentów innego UID.