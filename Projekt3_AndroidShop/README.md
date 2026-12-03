# Android Shop — Kotlin, Compose, REST API i Firebase

Przykład na zajęcia z podstaw programowania aplikacji mobilnych. Wszystkie główne pliki zawierają komentarze po polsku. Celem nie jest stworzenie produkcyjnego sklepu, lecz poznanie przepływu danych, stanu UI i komunikacji sieciowej.

## 1. Architektura

```text
                  Android (Kotlin + Compose)
                       /             \
             HTTP GET /               \ Firebase SDK
                     /                 \
          Python / Flask            Cloud Firestore
          katalog produktów          ulubione użytkownika
```

Flask i Firebase są niezależne. Flask ma pięć produktów w pamięci, a Firestore zapisuje kopie produktów w prywatnej kolekcji ulubionych. Nie ma płatności, zamówień ani synchronizacji katalogu z Firestore. Widok szczegółów korzysta z już pobranych danych.

## 2. Wymagania

- Android Studio z obsługą AGP 8.9.2, Android SDK Platform 35, emulator z obrazem Google APIs (zalecany API 35).
- JDK 17 (ustaw jako Gradle JDK; można użyć kompatybilnego JDK 21, jeśli już zainstalowany).
- Python 3.10+ i dostęp do Internetu w celu pobrania zależności oraz połączenia z Firebase.
- Konto Google i oddzielny projekt Firebase na potrzeby ćwiczenia (dopiero w etapie 2).

Przypięte wersje: Gradle 8.11.1, AGP 8.9.2, Kotlin 2.1.20, Compose BoM 2025.04.01, Firebase BoM 33.13.0. Nie są to deklarowane najnowsze wersje, tylko zestaw dobrany do SDK 35. Nie aktualizuj wszystkich zależności podczas pierwszych zajęć.

## 3. Etap 1 — REST API

### A. Backend

W terminalu przejdź do katalogu `backend`:

```bash
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
python -m unittest -v
python app.py
```

Windows PowerShell: użyj `py -m venv .venv`, następnie `\.venv\Scripts\Activate.ps1` z kropką przed ukośnikiem (`.\.venv\Scripts\Activate.ps1`). Jeśli polityka PowerShell blokuje aktywację, wykonaj bez aktywowania: `.\.venv\Scripts\python.exe -m pip install -r requirements.txt` oraz `.\.venv\Scripts\python.exe app.py`.

Sprawdź w przeglądarce adres http://127.0.0.1:5000/api/products. Możesz także użyć `curl http://127.0.0.1:5000/api/products`.

| Metoda | Endpoint | Wynik |
|---|---|---|
| GET | `/` | Status serwera |
| GET | `/api/products` | Tablica produktów (200) |
| GET | `/api/products/p1` | Jeden produkt (200) |
| GET | `/api/products/unknown` | Błąd (404) |

Przykładowy JSON jednego produktu:

```json
{"id":"p1","name":"Klawiatura","description":"Klawiatura mechaniczna USB.","priceGrosze":15999}
```

Pozostaw backend uruchomiony w osobnym terminalu. Cena 15999 oznacza 159,99 zł.

### B. Android

1. Z katalogu głównego projektu wykonaj `cd android` oraz `python3 setup_gradle.py` (Windows: `py setup_gradle.py`). Skrypt pobierze brakujące oficjalne pliki Gradle Wrapper z GitHub i sprawdzi sumę SHA-256 pliku JAR. W paczce nie ma pliku binarnego JAR, bo środowisko przygotowujące projekt nie mogło go pobrać. Alternatywa: jeśli masz Gradle 8.11.1, wykonaj `gradle wrapper --gradle-version 8.11.1` w katalogu `android`.
2. W Android Studio wybierz **File → Open** i wskaż folder `android` (nie `app` i nie cały katalog AndroidShop). Poczekaj na Gradle Sync.
3. W **Settings → Build, Execution, Deployment → Build Tools → Gradle** wybierz Gradle JDK 17. Jeśli Studio nie znajdzie SDK, wybierz prawidłowy katalog Android SDK lub utwórz `android/local.properties` z `sdk.dir=/pełna/ścieżka/do/Android/Sdk` (Windows stosuje zapis z ukośnikami `/` albo podwójnymi backslashami).
4. W **Tools → SDK Manager** zainstaluj Android SDK Platform 35. W **Tools → Device Manager** utwórz urządzenie wirtualne (np. Pixel, API 35, Google APIs). Uruchom emulator.
5. Wybierz konfigurację `app` i emulator. Kliknij Run. Domyślna konfiguracja debug pozwala na lokalne HTTP.
6. Powinno pojawić się pięć produktów. Kliknij nazwę, otwórz szczegóły i wróć. Funkcje Firebase będą nieaktywne do etapu 2.

W terminalu z folderu `android` można również wykonać `./gradlew assembleDebug` (Windows `gradlew.bat assembleDebug`).

**Dlaczego 10.0.2.2?** W standardowym emulatorze Androida adres ten oznacza pętlę zwrotną komputera gospodarza. `localhost` wewnątrz emulatora oznacza sam emulator. Serwer Flask nasłuchuje domyślnie na 127.0.0.1:5000. Dla fizycznego telefonu w tej samej zaufanej sieci Wi-Fi uruchom `flask --app app run --host=0.0.0.0 --port=5000`, podmień `BASE_URL` w `ProductApi.kt` na IP komputera i ewentualnie dopuść port 5000 w lokalnej zaporze. Nie wystawiaj serwera deweloperskiego do Internetu. Możesz też użyć `adb reverse tcp:5000 tcp:5000` i ustawić adres API `http://127.0.0.1:5000` na telefonie po USB.

## 4. Etap 2 — Firebase

1. Otwórz https://console.firebase.google.com/ i utwórz projekt (Analytics nie jest potrzebne).
2. Dodaj aplikację Android z nazwą pakietu dokładnie `pl.edu.androidshop`.
3. Pobierz `google-services.json`, umieść w `android/app/google-services.json` (nie w `android/` ani w `src/`). Wtyczka Google Services jest automatycznie aktywowana, gdy plik istnieje. Nie kopiuj dodatkowych fragmentów Gradle z konsoli: zależności są już w projekcie.
4. W sekcji **Authentication → Sign-in method** włącz metodę **Anonymous**. Nie trzeba dodawać formularza logowania.
5. W sekcji **Firestore Database** utwórz bazę domyślną `(default)` w edycji Standard, w trybie produkcyjnym. Wybierz lokalizację zgodną z potrzebami (np. UE). Nie używaj Realtime Database — to inna usługa.
6. W zakładce **Rules** wklej zawartość `firebase/firestore.rules` i opublikuj. Reguły pozwalają zalogowanej osobie czytać i modyfikować tylko jej własne ulubione. Nie ustawiaj `allow read, write: if true`.
7. Ponownie wykonaj Gradle Sync i uruchom aplikację. Jeżeli nadal widzisz komunikat o braku konfiguracji, wykonaj `Build → Clean Project` i ponownie uruchom.
8. Dodaj produkt do ulubionych, przejdź do zakładki Ulubione, zamknij i uruchom aplikację ponownie. W konsoli Firebase sprawdź dokument `users/{uid}/favorites/p1`. Usuń produkt i sprawdź, czy dokument zniknął.

Struktura dokumentów:

```text
users                     (kolekcja)
  └── UID użytkownika      (dokument; może nie mieć własnych pól)
      └── favorites       (podkolekcja)
          └── p1          (dokument)
              ├── name: "Klawiatura"
              ├── description: "Klawiatura mechaniczna USB."
              └── priceGrosze: 15999
```

Anonimowe UID jest zachowywane w instalacji aplikacji. Po wyczyszczeniu danych aplikacji lub odinstalowaniu dostęp do wcześniejszego anonimowego konta może zostać utracony. Nie przechowujemy prawdziwych danych osobowych. `google-services.json` nie jest dołączony, ponieważ każdy student używa własnego projektu. Nie dodawaj go do publicznego repozytorium ćwiczeniowego.

## 5. Kod — kolejność omawiania

| Plik | Czego uczy? |
|---|---|
| `Product.kt` | `data class`, typy, model danych |
| `MainActivity.kt` | Activity, `onCreate`, `setContent`, composable, Row, Column, LazyColumn, Button, Text, stan i nawigacja |
| `ProductApi.kt` | GET, kody HTTP, JSON, `suspend`, `Dispatchers.IO`, timeout |
| `ShopViewModel.kt` | ViewModel, stan, `viewModelScope`, obsługa błędów |
| `FavoritesRepository.kt` | anonimowe logowanie, kolekcje, dokumenty, operacje CRUD, `await()` |
| `AndroidManifest.xml` | deklarowanie komponentów i uprawnienie INTERNET |
| `backend/app.py` | Flask, routing, JSON, kody 200 i 404 |
| `firebase/firestore.rules` | autoryzacja dostępu i walidacja danych |

Przepływ REST: `MainActivity → ShopViewModel → ProductApi → Flask → JSON → List<Product> → stan → Compose`.

Przepływ Firebase: `Button → ShopViewModel → FavoritesRepository → Firebase Auth → Firestore → odczyt kolekcji → Compose`.

## 6. Scenariusze testowe

- Uruchom bez konfiguracji Firebase: katalog ma działać, ulubione są nieaktywne.
- Wyłącz Flask i kliknij Odśwież: pojawia się komunikat błędu; wznów serwer i ponów próbę.
- Otwórz szczegóły, obróć ekran: stan powinien pozostać zachowany.
- Dodaj produkt, odczytaj ulubione, usuń produkt. Sprawdź operacje w konsoli Firestore.
- Uruchom ponownie aplikację: zapisane ulubione powinny być widoczne po połączeniu z bazą.
- Wyłącz Internet, pozostawiając w miarę możliwości lokalną sieć: sprawdź komunikaty. Firestore może zakolejkować zapis offline nawet po timeout; po odzyskaniu połączenia odśwież stan.

## 7. Zadania dla studentów

1. Dodaj dwa produkty do backendu i sprawdź, czy aplikacja je pobiera. Zmień oczekiwaną liczbę w teście.
2. Dodaj `OutlinedTextField` i filtruj katalog po nazwie. Nie zmieniaj backendu.
3. Dodaj pole `category` w JSON i Kotlinie, wyświetl je na ekranie szczegółów. Dostosuj testy.
4. Dodaj w `ProductApi.kt` metodę pobierającą szczegóły z `/api/products/{id}` i wyświetl je po kliknięciu; obsłuż 404.
5. Dodaj notatkę do ulubionego produktu i możliwość jej edycji w Firestore. Zaktualizuj reguły bezpieczeństwa i kod zapisu/odczytu. Zastanów się, jak zachować notatkę przy aktualizacji innych pól.

## 8. Najczęstsze problemy

| Objaw | Rozwiązanie |
|---|---|
| SDK location not found | Ustaw SDK w Android Studio lub local.properties. |
| Brak konfiguracji Run | Otwórz katalog android i zakończ Gradle Sync. |
| Nie ma urządzenia do uruchomienia | Tools → Device Manager → Create Device. |
| Connection refused / timeout | Sprawdź Flask, adres 10.0.2.2, port i zaporę. |
| Cleartext HTTP not permitted | Uruchom wariant debug; manifest debug pozwala na HTTP. |
| Firebase nie jest skonfigurowany | Sprawdź nazwę i położenie google-services.json, zrób Sync i przebuduj. |
| PERMISSION_DENIED | Sprawdź anonimowe logowanie, publikację reguł i właściwy projekt. |
| OPERATION_NOT_ALLOWED | Włącz Anonymous w Firebase Authentication. |

## 9. Dokumentacja

- Compose: https://developer.android.com/develop/ui/compose
- Kotlin coroutines: https://kotlinlang.org/docs/coroutines-overview.html
- Emulator: https://developer.android.com/studio/run/emulator-networking-address
- Firebase Android: https://firebase.google.com/docs/android/setup
- Firestore: https://firebase.google.com/docs/firestore/quickstart
- Anonymous Auth: https://firebase.google.com/docs/auth/android/anonymous-auth
- Flask: https://flask.palletsprojects.com/
- Sumy Gradle: https://gradle.org/release-checksums/
