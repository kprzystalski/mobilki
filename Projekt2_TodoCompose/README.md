# Lista TODO — Android, Kotlin i Jetpack Compose (2 aktywności)

Kompletny przykład na zajęcia z programowania mobilnego. Kod źródłowy został
obficie skomentowany po polsku i celowo nie używa MVVM ani bazy Room,
aby studenci mogli skupić się na **Activity, Intent, Compose i stanie UI**.

## Funkcjonalności

1. Przeglądanie listy zadań w `MainActivity`.
2. Dodawanie nowego zadania w `AddTaskActivity`.
3. Przekazywanie wyniku drugiej aktywności przez `setResult(...)` i Activity Result API.
4. Oznaczanie zadań jako wykonanych i cofanie tego oznaczenia.
5. Usuwanie zadań i licznik zadań wykonanych.
6. Lokalny zapis i odczyt po ponownym uruchomieniu aplikacji (`SharedPreferences` + JSON).
7. Obsługa pustej listy i walidacja pola tekstowego.

## Otwarcie w Android Studio

1. Rozpakuj projekt i wybierz **File → Open**, wskazując folder `TodoComposeDwieAktywnosci`.
2. Zainstaluj **Android SDK Platform 37** w **SDK Manager** (jeśli brak).
3. Ustaw **Gradle JDK 17 lub 21** w **Settings → Build, Execution, Deployment → Build Tools → Gradle**.
4. Uruchom **Sync Project with Gradle Files** — przy pierwszym otwarciu Gradle pobierze zależności.
5. Wybierz emulator (Android 8.0+) lub telefon z włączonym debugowaniem USB.
6. Kliknij **Run 'app'**.

Stos technologiczny: AGP 9.4.0, Gradle 9.6.0, Kotlin/Compose Compiler 2.4.20,
Compose BOM 2026.09.00, Activity Compose 1.13.0, Java target 17, API 37.
Potrzebny jest dostęp do internetu podczas pierwszego pobierania Gradle i bibliotek.

**Uwaga o wrapperze:** w archiwum umieszczono niewielki edukacyjny program
startowy Gradle (zamiast standardowego pliku `gradle-wrapper.jar`), ponieważ
standardowy plik nie był dostępny w środowisku przygotowania projektu.
Program pobiera Gradle 9.6.0 z `services.gradle.org`. Po pierwszej synchronizacji
można zastąpić go oficjalnym wrapperem poleceniem
`gradle wrapper --gradle-version 9.6.0` (na komputerze z Gradle).

## Struktura projektu

```text
TodoComposeDwieAktywnosci/
├── settings.gradle.kts                rejestracja modułu app
├── build.gradle.kts                   wersje wtyczek Gradle
├── app/build.gradle.kts               konfiguracja Android / Compose
└── app/src/
    ├── main/
    │   ├── AndroidManifest.xml        deklaracja OBU Activity
    │   ├── java/pl/edu/todocompose/
    │   │   ├── MainActivity.kt        lista + mechanizm otrzymania wyniku
    │   │   ├── AddTaskActivity.kt     formularz + zwrócenie wyniku
    │   │   ├── Task.kt                model danych
    │   │   └── TaskStorage.kt         zapis i odczyt JSON
    │   └── res/values/strings.xml
    └── test/java/pl/edu/todocompose/
        └── TaskTest.kt               dwa przykładowe testy
```

## Przepływ między dwiema aktywnościami

```text
MainActivity                        AddTaskActivity
┌────────────────────────┐         ┌────────────────────────┐
│ Lista zadań            │         │ Pole tekstowe          │
│ + Dodaj ───────────────┼────────>│ Zapisz / Anuluj        │
│                        │         │                        │
│ Activity Result API <──┼─────────┤ setResult(RESULT_OK)   │
│ tasks.add(...)         │  Intent │ EXTRA_TASK_TITLE       │
│ storage.saveTasks(...) │         └────────────────────────┘
└────────────────────────┘
```

**Ważne rozróżnienie:** `startActivity` / `launcher.launch()` otwiera ekran,
`putExtra()` zapisuje wartość w `Intent`, `setResult()` zwraca ją do poprzedniego
ekranu, a `finish()` zamyka bieżący ekran.

## Kluczowe zagadnienia dydaktyczne

- `onCreate()` i cykl życia aktywności.
- `@Composable` oraz kompozycja interfejsu w funkcjach Kotlina.
- `rememberSaveable` i `mutableStateOf` dla formularza.
- `mutableStateListOf` i rekompozycja po zmianie listy.
- `Scaffold`, `Column`, `Row`, `LazyColumn`, `Card`, `Checkbox`, `OutlinedTextField`.
- `Intent`, `ActivityResultContracts.StartActivityForResult` i `setResult`.
- `data class`, `copy`, lambdy i operacje na kolekcjach (`count`, `removeAll`).
- `SharedPreferences`, `JSONArray`, `JSONObject`.

## Scenariusz testowy

1. Uruchom aplikację, sprawdź komunikat pustej listy.
2. Kliknij **+ Dodaj**: otworzy się *inna aktywność*.
3. Spróbuj zapisać same spacje: przycisk powinien być nieaktywny.
4. Dodaj zadanie i sprawdź, czy wróciło na listę.
5. Dodaj drugie zadanie, zaznacz pierwsze jako ukończone.
6. Obróć telefon: dane powinny pozostać.
7. Zamknij aplikację, uruchom ponownie: lista nadal powinna być widoczna.
8. Usuń zadanie i ponownie uruchom aplikację: usunięcie powinno pozostać.

## Zadania dodatkowe

1. Dodaj przycisk „Usuń wykonane”.
2. Dodaj filtrowanie: wszystkie / aktywne / wykonane.
3. Wprowadź priorytet zadania (niski, średni, wysoki).
4. Zaimplementuj edycję istniejącego zadania w dodatkowym trybie `AddTaskActivity`.
5. Zastąp `SharedPreferences` biblioteką DataStore lub bazą Room.

## Testy

W Android Studio kliknij prawym przyciskiem myszy na `TaskTest.kt`
i wybierz **Run 'TaskTest'**. To przykłady testów JVM bez uruchamiania emulatora.

## Uwagi

- **Dwie aktywności są zamierzone** na potrzeby zajęć. W wielu aplikacjach produkcyjnych używa się jednej Activity i nawigacji Compose.
- `SharedPreferences` i zapis całej listy w JSON to rozwiązanie dla małego projektu.
  Przy dużej liczbie zadań należy zastosować Room / DataStore, repozytorium oraz ViewModel.
- Projekt nie został zbudowany w tym środowisku (brak Android SDK); pierwszą synchronizację
  i kompilację należy wykonać w Android Studio.