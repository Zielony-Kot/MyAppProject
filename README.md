# MyPets – aplikacja dla opiekunów zwierząt (pacjentów przychodni weterynaryjnej)

Aplikacja na Androida (Kotlin + Jetpack Compose + Material Design 3), która pozwala opiekunowi
prowadzić kartotekę swoich zwierząt, planować szczepienia i wizyty, odnaleźć przychodnię
na mapie i skontaktować się z nią jednym kliknięciem.

---

## 1. Instrukcja uruchomienia

### Wymagania
- Android Studio (aktualna stabilna wersja), JDK 17
- Android SDK 36 (compileSdk/targetSdk 36), urządzenie lub emulator z Androidem 8.0+ (API 26)
- Emulator **z Google Play / Google APIs** (potrzebne do mapy)
- Konto w Firebase

### Kroki
1. Sklonuj repozytorium i otwórz katalog w Android Studio.
2. **Firebase**
   - W konsoli Firebase utwórz projekt i dodaj aplikację Android o pakiecie `com.example.mypets`.
   - Pobierz `google-services.json` i umieść go w katalogu `app/`.
   - Włącz **Authentication → E-mail/hasło**.
   - Utwórz **Firestore Database** i wklej reguły z pliku [`firestore.rules`](firestore.rules).
3. **Google Maps**
   - W Google Cloud Console włącz *Maps SDK for Android* i utwórz klucz API
     (ogranicz go do aplikacji Android: pakiet + SHA-1).
   - W pliku `local.properties` (w katalogu głównym, nie trafia do Gita) dopisz:
     ```properties
     MAPS_API_KEY=twój_klucz
     ```
4. Zsynchronizuj Gradle (*Sync Project with Gradle Files*) i uruchom konfigurację `app`.
5. Zarejestruj konto w aplikacji i dodaj pierwsze zwierzę.

### Dane przychodni
Nazwa, adres, telefon, e-mail i współrzędne są w jednym pliku:
`app/src/main/java/com/example/mypets/config/ClinicConfig.kt`.

### Testy
```bash
./gradlew testDebugUnitTest          # testy jednostkowe (JVM)
./gradlew connectedDebugAndroidTest  # testy interfejsu (wymaga emulatora/urządzenia)
```

---

## 2. Opis architektury

Aplikacja stosuje wzorzec **MVVM** z warstwą repozytoriów (podział zbliżony do Clean Architecture):

```
 UI (Compose)                 ViewModel                   Repozytorium            Źródło danych
 ───────────                  ─────────                   ────────────            ─────────────
 HomeScreen        ─────▶     PetListViewModel   ─────▶   PetRepository   ─────▶  Cloud Firestore
 PetFormScreen     ◀─────     PetFormViewModel   ◀─────   (interfejs)              (+ cache offline)
 PetDetailScreen   StateFlow  PetDetailViewModel   Flow   ReminderRepository ───▶  Room (SQLite)
 CalendarScreen               CalendarViewModel           PhotoRepository  ─────▶  Room + pliki prywatne
 ContactScreen                ContactViewModel            SettingsRepository ───▶  DataStore
 SettingsScreen               SettingsViewModel           AuthRepository  ─────▶  Firebase Auth
 ClinicMapScreen  (bez VM – wyłącznie dane stałe)
```

- **Widok (Compose)** – tylko wyświetla `UiState` i przekazuje zdarzenia do ViewModelu.
  Stan zbierany przez `collectAsStateWithLifecycle()`.
- **ViewModel** – logika ekranu, walidacja, obsługa błędów. Stan jako `StateFlow` (przeżywa obrót
  ekranu), zdarzenia jednorazowe przez `Channel` (np. otwarcie aplikacji pocztowej).
- **Repozytoria** – interfejsy + implementacje. ViewModele zależą od interfejsów, dzięki czemu
  w testach podstawiamy atrapy (`app/src/test/.../fakes/Fakes.kt`).
- **Wstrzykiwanie zależności** – ręczne (`di/AppContainer.kt`), fabryka ViewModeli
  w `ui/AppViewModelProvider.kt`.
- **Asynchroniczność** – Kotlin Coroutines i Flow; operacje na plikach na `Dispatchers.IO`,
  Room i Firestore same wykonują pracę poza wątkiem głównym.
- **Przypomnienia w tle** – WorkManager (`notifications/ReminderWorker.kt`) – działa także
  po zamknięciu aplikacji i restarcie telefonu.

### Struktura pakietów
```
com.example.mypets
├── config/          dane przychodni
├── data/            encje i DAO Room, baza AppDatabase
│   └── repository/  repozytoria (Auth, Pet, Reminder, Photo, Settings)
├── di/              AppContainer
├── domain/          modele (Pet, ReminderType) i walidacja (Validators)
├── notifications/   kanał powiadomień, WorkManager
├── ui/              nawigacja (NavGraph.kt), ekrany pogrupowane wg funkcji
│   ├── auth/ pets/ calendar/ map/ contact/ settings/ common/ theme/
├── util/            formatowanie dat, komunikaty błędów, intencje (telefon, e-mail, mapa)
├── MainActivity.kt
└── MyPetsApplication.kt
```

### Przechowywanie danych
| Dane | Gdzie | Dlaczego |
|---|---|---|
| Zwierzęta | Cloud Firestore (`pets`) | synchronizacja między urządzeniami, cache offline |
| Przypomnienia, album, notatki | Room (SQLite) | dane lokalne, szybki dostęp, działanie offline |
| Pliki zdjęć | prywatny katalog aplikacji (`filesDir`) | niedostępne dla innych aplikacji |
| Ustawienia | Jetpack DataStore | następca SharedPreferences, asynchroniczny |

---

## 3. Dokumentacja funkcjonalna

| Ekran | Funkcje |
|---|---|
| **Logowanie / Rejestracja** | konto e-mail + hasło (Firebase Auth), walidacja pól, komunikaty błędów (złe hasło, brak sieci, zajęty e-mail) |
| **Zwierzęta** | lista zwierząt (adaptacyjna siatka), baner i **wyskakujące okienko z dzisiejszymi przypomnieniami** |
| **Formularz zwierzęcia** | dodawanie i edycja: imię, gatunek, rasa, data urodzenia; walidacja |
| **Szczegóły zwierzęcia** | dane, najbliższe terminy, **album zdjęć** (Photo Picker, podgląd, usuwanie), usuwanie zwierzęcia |
| **Kalendarz** | widok miesiąca z oznaczonymi dniami, lista działań wybranego dnia, dodawanie/edycja/usuwanie/odhaczanie przypomnień (szczepienie, badanie, karma, leki, inne); **powiadomienie typu heads-up** w terminie |
| **Mapa** | Google Maps z pinezką przychodni, Twoja lokalizacja (po zgodzie), przycisk **Nawiguj** (Google Maps / przeglądarka) |
| **Kontakt** | **połączenie jednym kliknięciem** z rejestracją, **formularz e-mail** z walidacją (otwiera aplikację pocztową z wypełnioną wiadomością) |
| **Ustawienia** | motyw (systemowy/jasny/ciemny), włączanie przypomnień i okienka „Na dziś”, wylogowanie |

### Spełnienie wymagań
- **CRUD** – zwierzęta (Firestore), przypomnienia i zdjęcia (Room).
- **Walidacja** – `domain/validation/Validators.kt`, błędy pod polami formularzy.
- **≥ 4 ekrany** – 9 ekranów, nawigacja Navigation Compose z zachowaniem stanu zakładek.
- **Trwałość danych** – Firestore (z cache offline), Room, DataStore.
- **Obsługa błędów** – `util/ErrorMessages.kt` tłumaczy wyjątki (sieć, uprawnienia, baza, pliki) na komunikaty; Snackbar / ekran błędu z „Spróbuj ponownie”.
- **Odporność na zmianę konfiguracji** – stan w ViewModelach i `rememberSaveable`.
- **Responsywność** – `GridCells.Adaptive`, układ dwukolumnowy kalendarza na szerokich ekranach, ograniczenie szerokości formularzy.
- **Dostępność** – opisy ikon (`contentDescription`), nagłówki sekcji (`heading()`), komunikaty błędów w semantyce, duże obszary dotyku, kolory z motywu M3 (kontrast).
- **Bezpieczeństwo** – reguły Firestore (dostęp tylko do własnych danych + walidacja po stronie serwera), zdjęcia w prywatnym katalogu, `allowBackup=false`, `usesCleartextTraffic=false`, klucz Maps poza repozytorium, kontrola właściciela przed wyświetleniem powiadomienia, `ACTION_DIAL` zamiast uprawnienia `CALL_PHONE`.
- **Testy** – jednostkowe: walidatory, ViewModele (formularz zwierzęcia, kalendarz, kontakt, logowanie); UI: formularz kontaktowy, kalendarz.

### Możliwa rozbudowa
- Hilt zamiast ręcznego DI, type-safe navigation.
- Wysyłanie e-maili bez aplikacji pocztowej (np. Firebase Extension „Trigger Email” lub własne REST API + Retrofit).
- Zdjęcia z aparatu (`TakePicture` + `FileProvider`), synchronizacja albumu w Firebase Storage.
- Notatki o zdrowiu zwierzęcia (encja `PetNote` jest już w bazie).
