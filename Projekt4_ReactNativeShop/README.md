# Projekt 3 — React Native Shop

**Wersja wieloplatformowa projektu Android Shop (Kotlin + Jetpack Compose).**
Materiał na zajęcia z programowania aplikacji mobilnych dla Androida i iOS.

Aplikacja ma ten sam zakres funkcjonalny co przekazany projekt: pobiera katalog
pięciu produktów z REST API we Flasku, pozwala otworzyć szczegóły i obsługuje
zapisywanie ulubionych produktów w Cloud Firestore po anonimowym logowaniu.

Nie jest to produkcyjny sklep: aplikacja nie obsługuje koszyka, zamówień ani
płatności. Dane katalogu są fikcyjne. Wersja startowa jest zgodna z pięcioma
zadaniami rozbudowy opisanymi w ZADANIA.md.

## 1. Architektura

```text
                  React Native + Expo (Android / iOS)
                  ┌─────────────────────────────────┐
                  │ Katalog │ Ulubione │ Szczegóły  │
                  └───────────────┬─────────────────┘
                          ShopProvider (Context)
                           /                   \
             HTTP GET / fetch                   Firebase JS SDK
                         /                       \
              Python / Flask                 Firebase Authentication
              katalog produktów               (logowanie anonimowe)
                                                      │
                                              Cloud Firestore
                                          users/{uid}/favorites/{id}
```

Flask i Firebase są niezależne. Flask ma pięć produktów w pamięci, a Firestore
zapisuje kopie rekordów w prywatnej kolekcji ulubionych. W szczegółach używamy
już pobranego rekordu, tak samo jak w oryginale. Endpoint szczegółów istnieje
na serwerze, ale jego wywołanie przez aplikację jest zadaniem nr 4.

| Warstwa | Technologia |
|---|---|
| Aplikacja | React Native 0.88.2, React 19.3.0, JavaScript |
| Środowisko | Expo SDK 58 |
| Nawigacja | Expo Router — Tabs oraz Stack |
| Stan | React Context API, useState, useEffect, useRef |
| REST | fetch, Promise, async/await, AbortController |
| Backend | Python / Flask 3.1.2 (oryginalny plik) |
| Baza ulubionych | Firebase JS SDK 12.19.0, Cloud Firestore |
| Uwierzytelnianie | Firebase Anonymous Auth, AsyncStorage |
| Testy | Python unittest oraz Node.js node:test |

Wersje bibliotek zapisano w package.json i package-lock.json. Projekt korzysta
z Expo Go; nie trzeba generować natywnych katalogów android/ i ios/ do pierwszych zajęć.

## 2. Struktura projektu

```text
Projekt3_ReactNativeShop/
├── README.md
├── ZADANIA.md
├── backend/
│   ├── app.py                     # ten sam Flask co w poprzednim projekcie
│   ├── requirements.txt
│   └── test_app.py
├── firebase/
│   └── firestore.rules            # oryginalne reguły bezpieczeństwa
└── mobile/
    ├── .env.example               # wzór konfiguracji API oraz Firebase
    ├── package.json
    ├── package-lock.json
    ├── app.json
    ├── app/
    │   ├── _layout.js              # ShopProvider + Stack
    │   ├── (tabs)/
    │   │   ├── _layout.js          # nawigacja między zakładkami
    │   │   ├── index.js            # katalog
    │   │   └── favorites.js        # ulubione
    │   └── product/
    │       └── [id].js             # szczegóły produktu
    ├── src/
    │   ├── product.js              # model, walidacja, cena
    │   ├── productApi.js           # pobieranie REST API
    │   ├── config.js               # adres Flask, konfiguracja Firebase
    │   ├── favoritesRepository.js  # Firebase Auth i Firestore
    │   ├── ShopContext.js          # stan aplikacji i operacje
    │   ├── ProductListScreen.js    # wspólny widok listy
    │   ├── components.js           # karty, przyciski, statusy
    │   ├── timeout.js              # ograniczenie oczekiwania na Firebase
    │   └── theme.js                # kolory
    └── tests/
        └── shop.test.mjs           # automatyczne testy modelu i HTTP
```

## 3. Wymagania

- Python 3.10+ oraz Node.js minimum 22.13 (zalecany Node.js 24 LTS).
- Android Studio i standardowy emulator Androida **lub** fizyczne urządzenie
  z aplikacją Expo Go kompatybilną z SDK 58.
- Na macOS można użyć Xcode (symulator iOS), alternatywnie fizycznego iPhone'a
  z kompatybilnym Expo Go. Na Windowsie/Linuxie nie uruchomisz lokalnego
  symulatora iOS, ale możesz testować na iPhonie.
- Dostęp do Internetu w celu instalacji zależności oraz połączenia z Firebase.
- Oddzielny projekt Firebase na potrzeby drugiego etapu zajęć.

## 4. Etap 1 — REST API, bez Firebase

### Krok 1 — uruchom backend

Rozpakuj ZIP. Z terminala w katalogu Projekt3_ReactNativeShop:

macOS / Linux:

```bash
cd backend
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
python -m unittest -v
python app.py
```

Windows (PowerShell):

```powershell
cd backend
py -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe -m unittest -v
.\.venv\Scripts\python.exe app.py
```

Pozostaw serwer włączony. Flask z oryginalnego projektu nasłuchuje na
127.0.0.1:5000. Sprawdź w przeglądarce adres
http://127.0.0.1:5000/api/products. Powinno pojawić się pięć produktów.

| Metoda | Endpoint | Wynik |
|---|---|---|
| GET | / | Status serwera |
| GET | /api/products | Tablica produktów (200) |
| GET | /api/products/p1 | Jeden produkt (200) |
| GET | /api/products/unknown | Błąd (404) |

Przykład JSON:

```json
{
  "id": "p1",
  "name": "Klawiatura",
  "description": "Klawiatura mechaniczna USB.",
  "priceGrosze": 15999
}
```

Ceny są liczbami całkowitymi zapisanymi w groszach. 15999 oznacza 159,99 zł.
Backend oraz cztery jego testy zostały przeniesione bez zmiany kontraktu.

### Krok 2 — zainstaluj aplikację

W drugim terminalu:

```bash
cd mobile
npm ci
```

Pamiętaj, że instalacja zależności musi odbywać się w katalogu mobile.
Nie używaj instalacji globalnej Expo CLI. Polecenia npm korzystają z lokalnego Expo.

### Krok 3 — wybierz właściwy adres serwera

| Środowisko | Adres API |
|---|---|
| Emulator Android Studio | http://10.0.2.2:5000 |
| Symulator iOS na komputerze z Flaskiem | http://127.0.0.1:5000 |
| Fizyczny telefon | http://ADRES_IP_KOMPUTERA:5000 |

Dwa pierwsze adresy są wybierane automatycznie w src/config.js. Dla fizycznego
telefonu potrzebna jest dodatkowa konfiguracja:

1. Zatrzymaj Flask uruchomiony przez python app.py.
2. Uruchom serwer na interfejsie sieci lokalnej (z katalogu backend,
   w aktywnym środowisku Python):

```bash
python -m flask --app app run --host=0.0.0.0 --port=5000
```

Na Windows bez aktywowania venv użyj .\.venv\Scripts\python.exe zamiast python.

3. W katalogu mobile skopiuj .env.example do .env i odkomentuj linię adresu.
   Wpisz rzeczywiste IP komputera (to NIE musi być 192.168.1.100):
   
```dotenv
EXPO_PUBLIC_API_URL=http://192.168.1.100:5000
```

4. Połącz telefon i komputer z tą samą zaufaną siecią Wi-Fi. Sprawdź w
   przeglądarce telefonu adres http://ADRES_IP_KOMPUTERA:5000/api/products.
   W razie problemu sprawdź zaporę, VPN, izolację urządzeń w sieci Wi-Fi.
   Na iOS przyznaj Expo Go dostęp do sieci lokalnej, jeżeli system poprosi.

10.0.2.2 w standardowym emulatorze Androida oznacza komputer gospodarza
(127.0.0.1 komputera). localhost w emulatorze oznacza sam emulator.

### Krok 4 — uruchom Expo

W katalogu mobile:

```bash
npm start
```

- Naciśnij a w terminalu Expo, aby otworzyć projekt w uruchomionym emulatorze Androida.
- Naciśnij i, aby otworzyć symulator iOS na macOS.
- Na fizycznym telefonie zainstaluj kompatybilne Expo Go i zeskanuj kod QR
  (Android przez Expo Go, iPhone przez Aparat).

Możesz również użyć npm run android lub npm run ios.

Na ekranie Katalog powinny pojawić się Klawiatura, Mysz, Monitor, Słuchawki i Kamera.
Kliknij produkt, wróć z jego szczegółów, otwórz zakładkę Ulubione. Bez konfiguracji
Firebase katalog działa normalnie, a przyciski ulubionych są nieaktywne.

## 5. Etap 2 — Cloud Firestore i Firebase Authentication

W oryginale używano natywnych SDK dla Androida i pliku google-services.json.
Tutaj używamy modularnego Firebase JS SDK, dzięki czemu konfiguracja jest
taka sama dla Androida i iOS oraz nie jest konieczny osobny natywny build.

1. Otwórz https://console.firebase.google.com/ i utwórz nowy projekt na zajęcia.
   Możesz również użyć istniejącego projektu dydaktycznego, którym zarządzasz.
2. W ustawieniach projektu dodaj **aplikację Web** (symbol kodu </>). Nazwa
   aplikacji jest dowolna. Hosting nie jest potrzebny.
3. Skopiuj konfigurację firebaseConfig wygenerowaną przez konsolę do mobile/.env
   (nazwy po lewej stronie odpowiadają nazwom pól po prawej):

| Zmienna w .env | Pole firebaseConfig |
|---|---|
| EXPO_PUBLIC_FIREBASE_API_KEY | apiKey |
| EXPO_PUBLIC_FIREBASE_AUTH_DOMAIN | authDomain |
| EXPO_PUBLIC_FIREBASE_PROJECT_ID | projectId |
| EXPO_PUBLIC_FIREBASE_STORAGE_BUCKET | storageBucket |
| EXPO_PUBLIC_FIREBASE_MESSAGING_SENDER_ID | messagingSenderId |
| EXPO_PUBLIC_FIREBASE_APP_ID | appId |

apiKey, projectId i appId muszą być uzupełnione. Uzupełnij także pozostałe
pola dostępne w firebaseConfig. W .env.example są wyłącznie puste wartości;
projekt nie zawiera konfiguracji konkretnego konta ani pliku google-services.json.

4. W Firebase Console otwórz **Authentication → Sign-in method** i włącz
   metodę **Anonymous**.
5. Otwórz **Firestore Database**, utwórz domyślną bazę (default) w edycji
   Standard i trybie produkcyjnym. Nie wybieraj Realtime Database.
6. W zakładce Rules wklej oryginalny plik firebase/firestore.rules i opublikuj
   reguły. Rób to w projekcie dydaktycznym — nie zastępuj niepowiązanych reguł
   w używanej bazie produkcyjnej.
7. Zatrzymaj Expo (Ctrl+C) i uruchom ponownie npm start, a następnie przeładuj
   aplikację.
8. W katalogu kliknij „Dodaj do ulubionych”. Po zapisie przejdź do zakładki
   Ulubione. Tam powinien pojawić się zapisany produkt.
9. Sprawdź strukturę dokumentów w konsoli Firestore:

```text
users
  └── UID użytkownika
       └── favorites
            └── p1
                 ├── name: "Klawiatura"
                 ├── description: "Klawiatura mechaniczna USB."
                 └── priceGrosze: 15999
```

10. Usuń produkt z ulubionych i sprawdź, czy dokument znika. Katalog Flask
    nadal zawiera ten produkt.

Anonimowe logowanie nadaje UID bez formularza. Firebase Auth czeka na odtworzenie
stanu uwierzytelniania i zapisuje sesję w AsyncStorage. Zamknięcie i ponowne
uruchomienie aplikacji na tej samej instalacji powinno zachować UID. Po
odinstalowaniu aplikacji lub wyczyszczeniu jej danych dostęp do anonimowego
konta może zostać utracony.

**Uwaga dotycząca migracji:** konfiguracja tego samego projektu Firebase nie
przenosi automatycznie anonimowego UID z poprzedniej aplikacji Kotlin.
Nowa instalacja React Native otrzyma odrębne anonimowe konto. Nie ma mechanizmu
migracji starych ulubionych.

### Bezpieczeństwo Firebase

Reguły dostępu są takie same jak w oryginale: użytkownik może czytać i modyfikować
tylko dokumenty w swojej podkolekcji favorites. Dozwolone są dokładnie trzy pola
(name, description, priceGrosze), a cena musi być nieujemną liczbą całkowitą.
Wartości EXPO_PUBLIC_ są częścią kodu klienta. Klucza konta usługi Admin SDK,
prywatnych kluczy i haseł nie wolno umieszczać w .env klienta ani w repozytorium.

Nie ustawiaj publicznych reguł allow read, write: if true. App Check i mechanizmy
przeciwdziałania nadużyciom byłyby dodatkowym elementem wersji produkcyjnej.

## 6. Porównanie z wersją Kotlin + Compose

| Wersja Kotlin | Wersja React Native | Pojęcie |
|---|---|---|
| Product.kt | src/product.js | model produktu i walidacja |
| MainActivity.kt | app/_layout.js, app/(tabs)/, app/product/[id].js | kompozycja widoków, nawigacja |
| @Composable | komponent funkcyjny React | deklaratywne UI |
| Column, Row | View, Flexbox | układ elementów |
| LazyColumn | FlatList | wydajne listy |
| mutableStateOf | useState | stan reaktywny |
| ViewModel | ShopProvider + useShop | stan wspólny ekranów |
| viewModelScope | useEffect + AbortController | cykl życia i operacje asynchroniczne |
| suspend, await() | async/await, Promise | kod asynchroniczny |
| ProductApi.kt | src/productApi.js | HTTP GET i JSON |
| FavoritesRepository.kt | src/favoritesRepository.js | Auth i Firestore |
| google-services.json | .env, konfiguracja aplikacji Web | ustawienia Firebase |

### Przykład 1 — komponent React Native

```jsx
function ProductName({ product }) {
  return <Text>{product.name}</Text>;
}
```

Komponent otrzymuje dane w props. Nowa wartość stanu powoduje ponowne
renderowanie zależnych komponentów.

### Przykład 2 — HTTP GET

```javascript
const response = await fetch(API_URL + '/api/products');
if (!response.ok) throw new Error('Błąd HTTP: ' + response.status);
const products = await response.json();
```

W pełnym src/productApi.js dodatkowo weryfikujemy strukturę danych, obsługujemy
limit czasu i anulujemy żądanie po opuszczeniu głównego układu aplikacji.

### Przykład 3 — nawigacja z parametrem

```javascript
router.push({
  pathname: '/product/[id]',
  params: { id: product.id },
});
```

W app/product/[id].js parametr odczytujemy z useLocalSearchParams.
Domyślnie szczegóły odczytują rekord wcześniej pobrany przez ShopProvider.
Natywny Stack obsługuje przycisk Wstecz, gesty i nagłówek.

### Przykład 4 — zapisywanie ulubionych

```javascript
const ref = collection(db, 'users', user.uid, 'favorites');
await setDoc(doc(ref, product.id), {
  name: product.name,
  description: product.description,
  priceGrosze: product.priceGrosze
});
```

setDoc tworzy dokument lub go zastępuje. ID rekordu staje się nazwą dokumentu.
getDocsFromServer zwraca ulubione z serwera, a deleteDoc usuwa dokument.
Po operacji zapisania lub usunięcia ShopProvider ponownie odczytuje listę.

Firebase JS SDK w tej wersji nie korzysta z trwałego cache Firestore na urządzeniu;
AsyncStorage służy wyłącznie do odtwarzania sesji Auth. Jeżeli zapis trwa za długo,
UI kończy oczekiwanie (limit 25 s na całą operację), pokazuje komunikat i blokuje kolejne zmiany do momentu
odświeżenia ulubionych. Timeout nie gwarantuje anulowania rozpoczętego zapisu.

## 7. Testowanie

Backend:

```bash
cd backend
python -m unittest -v
```

Aplikacja (testy JS, bez uruchamiania emulatora):

```bash
cd mobile
npm test
npx expo install --check
npx expo-doctor@latest
npm run check:bundle
```

npm run check:bundle eksportuje kod JavaScript dla Androida i iOS, a nie
natywne pliki instalacyjne APK/IPA.

Testy automatyczne weryfikują kontrakt serwera, model, grosze/PLN,
format dokumentu Firestore, wyszukiwanie ulubionego po ID, klienta HTTP
oraz obsługę błędu i timeoutu. Nie łączą się z projektem Firebase w chmurze.

**Weryfikacja dostarczonego projektu:** 4/4 testy Flask i 15/15 testów JS
przeszło pomyślnie. Zweryfikowano rzeczywiste pobieranie pięciu produktów
przez klienta HTTP z uruchomionego oryginalnego Flask API. npm ci,
sprawdzenie wersji zależności, Expo Doctor (20/20) oraz eksport paczek
JavaScript dla Androida i iOS zakończyły się bez błędów. Nie uruchomiono
natywnych ekranów na urządzeniach/emulatorach ani nie wykonywano operacji
na rzeczywistym projekcie Firebase; do tego potrzebna jest lokalna
konfiguracja i scenariusze manualne opisane poniżej.

### Scenariusze manualne

1. Bez .env Firebase: uruchom Flask oraz Expo. W katalogu jest 5 produktów.
2. Otwórz Klawiaturę, zweryfikuj opis i cenę 159,99 zł, wróć do katalogu.
3. Zatrzymaj Flask, kliknij Odśwież dane, sprawdź błąd. Uruchom ponownie i odśwież.
4. Po konfiguracji Firebase: dodaj produkt, przejdź do zakładki Ulubione,
   otwórz jego szczegóły i usuń go. Sprawdź bazę danych w konsoli.
5. Dodaj produkt, zamknij aplikację, uruchom ponownie. Zweryfikuj ulubione i UID.
6. Przetestuj oba systemy platformowe oraz obrót ekranu.
7. Wyłącz dostęp do Internetu (jeżeli możliwe, pozostaw działającą lokalną
   sieć dla Flask). Sprawdź, że problem Firebase nie blokuje katalogu.
   Po przywróceniu połączenia odśwież ulubione.

## 8. Zadania

Pięć ćwiczeń z pierwotnego projektu zostało przeniesionych do ZADANIA.md
i dostosowanych do JavaScript, React Native, Expo Router oraz Firebase JS SDK.
Nie zawierają gotowych rozwiązań.

## 9. Typowe problemy

| Objaw | Rozwiązanie |
|---|---|
| Nie ma urządzenia do uruchomienia | Uruchom emulator Android Studio lub symulator iOS; albo zeskanuj kod QR telefonem. |
| Connection refused / Network request failed | Sprawdź Flask, adres API, port i zaporę; dla telefonu uruchom Flask na 0.0.0.0. |
| Port 5000 zajęty (np. AirPlay na macOS) | Uruchom flask na innym porcie i dostosuj EXPO_PUBLIC_API_URL. |
| Expo Go: niezgodność SDK | Zainstaluj wersję Expo Go kompatybilną z SDK 58 lub zastosuj zgodny development build. |
| Firebase nie jest skonfigurowany | Uzupełnij mobile/.env i zrestartuj Expo. |
| auth/operation-not-allowed | Włącz Anonymous w Firebase Authentication. |
| permission-denied | Sprawdź projekt, anonimowe logowanie i opublikowane reguły Firestore. |
| Wciąż stary projekt Firebase po zmianie .env | Zamknij aplikację i Expo, uruchom ponownie, przeładuj projekt. |
| Cleartext HTTP not permitted | Użyj środowiska deweloperskiego Expo Go; własny build może wymagać konfiguracji HTTP. W produkcji używaj HTTPS. |

Nie wystawiaj serwera deweloperskiego Flask do Internetu. Z tunelu Expo nie
wynika automatyczne udostępnienie Flask. Aplikacja jest przeznaczona na Androida
i iOS (nie na przeglądarkę), więc nie dodajemy CORS.

## 10. Dokumentacja

- React Native: https://reactnative.dev/docs/getting-started
- Expo Router: https://docs.expo.dev/router/introduction/
- Expo SDK 58: https://docs.expo.dev/versions/v58.0.0/
- Expo Go: https://expo.dev/go
- Konfiguracja Firebase w Expo: https://docs.expo.dev/guides/using-firebase/
- Firebase Auth (anonimowe logowanie): https://firebase.google.com/docs/auth/web/anonymous-auth
- Firebase Auth (getReactNativePersistence): https://firebase.google.com/docs/reference/js/auth
- Cloud Firestore: https://firebase.google.com/docs/firestore/quickstart
- Android Emulator: https://developer.android.com/studio/run/emulator-networking-address
- Flask: https://flask.palletsprojects.com/
