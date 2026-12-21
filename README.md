# TurniejMobilny

Natywna aplikacja mobilna na system Android służąca do zarządzania turniejami sportowymi. Umożliwia organizowanie rozgrywek, zarządzanie drużynami i meczami, planowanie rezerwacji boisk, wprowadzanie wyników oraz automatyczne generowanie tabeli klasyfikacyjnej.

Projekt został wykonany w ramach zaliczenia przedmiotu Systemy Urządzeń Mobilnych.

## Funkcjonalności

### Zarządzanie turniejami
- Tworzenie i edycja turniejów.
- Określanie nazwy, dyscypliny sportowej oraz dat rozpoczęcia i zakończenia.
- Zarządzanie drużynami uczestniczącymi w turnieju.

### Zarządzanie meczami
- Tworzenie meczów pomiędzy drużynami.
- Konfigurowanie czasu trwania spotkania.
- Edycja terminów i rezerwacji boisk.
- Obsługa statusów: zaplanowany, rozegrany i odwołany.
- Wprowadzanie oraz poprawianie wyników.

### Terminarz i rezerwacje
- Chronologiczny terminarz spotkań z podziałem na dni.
- Wyświetlanie meczów wybranej drużyny.
- Kontrola nakładających się rezerwacji tego samego boiska.
- Informowanie użytkownika o wykrytych konfliktach terminów.

### Tabela klasyfikacyjna
- Automatyczne obliczanie statystyk drużyn.
- 3 punkty za zwycięstwo, 1 za remis i 0 za porażkę.
- Uwzględnianie bilansu bramkowego oraz liczby zdobytych bramek przy rozstrzyganiu remisów punktowych.
- Automatyczne przeliczanie klasyfikacji po zmianie wyniku meczu.

## Technologie

- Kotlin
- Android SDK
- Android Views (XML)
- AndroidX Fragments
- RecyclerView
- Room Persistence Library
- SQLite
- Kotlin Coroutines
- Gradle

## Wymagania środowiskowe

| Parametr | Wartość |
|---|---|
| System | Android |
| Minimalna wersja Androida | Android 7.0 (API 24) |
| Compile SDK | API 37 |
| Target SDK | API 37 |
| Język programowania | Kotlin |
| System budowania | Gradle |

Do kompilacji projektu wymagane jest środowisko Android Studio oraz odpowiedni Android SDK.

## Uruchomienie projektu

1. Sklonuj repozytorium:

   ```bash
   git clone https://github.com/qrchackPL/TurniejMobilny.git
   ```

2. Otwórz katalog projektu w Android Studio.
3. Poczekaj na synchronizację Gradle.
4. Uruchom emulator Androida lub podłącz urządzenie.
5. Wybierz konfigurację `app` i uruchom projekt przyciskiem Run.

Projekt można również skompilować z terminala:

```powershell
.\gradlew.bat assembleDebug
```

Gotowy plik APK zostanie wygenerowany w:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Baza danych

Aplikacja wykorzystuje lokalną bazę SQLite obsługiwaną przez Room.

Dane turniejów, drużyn, meczów, boisk i rezerwacji są przechowywane na urządzeniu. Podstawowe funkcje aplikacji nie wymagają połączenia z Internetem.

## Testowanie

Projekt zawiera testy automatyczne sprawdzające logikę tabeli klasyfikacyjnej:

- `tableCalculatesWinDrawAndLossCorrectly` – sprawdzenie naliczania punktów za zwycięstwa, remisy i porażki.
- `tableRecalculatesAfterMatchResultUpdate` – sprawdzenie aktualizacji klasyfikacji po zmianie wyniku.

Testy wykorzystują JUnit oraz bazę Room działającą w pamięci.

## Dokumentacja

Szczegółowa dokumentacja projektu oraz protokół testów znajdują się w katalogu:

```text
dokumentacja/
├── dokumentacja_projektu.md
├── protokol_testow.md
└── screenshots/
```

## Autorstwo

Projekt wykonany w ramach przedmiotu Systemy Urządzeń Mobilnych.