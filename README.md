# APLiKACJA MyAppProject (Package: com.example.mypets) 🐾
Aplikacja mobilna do zarządzania informacjami o zwierzętach, zintegrowana z Firebase.

# Plik APK (app-release.apk)
Gotowy plik instalacyjny znajduje się w folderze:
**app/release/app-release.apk**

# Instrukcja uruchomienia
1. Wymagania:
- Środowisko: Android Studio Ladybug (lub nowsze)
- Android SDK: compileSdk 36, minSdk 25.
2. Klonowanie/Pobranie: Pobierz archiwum ZIP z kodem źródłowym i rozpakuj.
3. Import: Otwórz Android Studio i wybierz **File > Open** (tu otwierasz rozpakowany folder).
4. Synchronizacja: Poczekaj na zakończenie synchronizacji Gradle (może to potrwać kilka minut).
5. Uruchomienie: Podłącz telefon z włączonym trybem debugowania USB lub uruchom emulator, a następnie kliknij zieloną ikonę "Run" (Play).
6. Konfiguracja API: Projekt do poprawnego działania wymaga klucza API. Ze względów bezpieczeństwa klucz nie jest dołączony do repozytorium.
    ### Instrukcja:
    1. Uzyskaj własny klucz API u dostawcy.
    2. W głównym folderze projektu otwórz/stwórz plik `local.properties`. Uzupełnij nim linię 11: MAPS_API_KEY="twój_klucz_tutaj".
    3. W pliku ANdroidManifest.xml uzupełnij linię 22: android:value="twoj_klucz_tutaj" />

# Konfiguracja Firebase
Aplikacja korzysta z usług Firebase Auth oraz Realtime Database. Aby skonfigurować własną instancję:

### 1. Projekt w Firebase
- Wejdź na [Firebase Console](https://console.firebase.google.com/).
- Utwórz nowy projekt o nazwie **MyPets**.
- Dodaj aplikację Android, używając nazwy pakietu: **com.example.mypets**.
- Podczas konfiguracji dodaj swój certyfikat **SHA-1**.

### 2. Plik konfiguracyjny
- Pobierz plik **google-services.json** z ustawień projektu Firebase.
- Wklej go do folderu **app/** w projekcie Android Studio.

### 3. Usługi
- Authentication: Włącz metodę logowania "Email/Password".
- Realtime Database:
    - Utwórz bazę danych w lokalizacji (np. Belgia).
    - Skonfiguruj Security Rules (reguły dostępu), np.:
      
      {
        "rules": {
          ".read": "auth != null",
          ".write": "auth != null"
        }
      }
      

# Bezpieczeństwo
Aplikacja posiada włączoną obfuskację kodu (R8/ProGuard) oraz wymuszone bezpieczne połączenia HTTPS.