# Dokumentacja projektu TurniejMobilny

## 1. Wprowadzenie

### 1.1. Cel projektu

Celem projektu było zaprojektowanie i wykonanie natywnej aplikacji mobilnej na system Android, służącej do zarządzania turniejami sportowymi.

Aplikacja umożliwia organizatorowi utworzenie turnieju, zarządzanie uczestniczącymi drużynami, planowanie spotkań, przypisywanie meczom terminów i boisk, wprowadzanie wyników oraz automatyczne generowanie tabeli klasyfikacyjnej.

Projekt został wykonany w języku Kotlin z wykorzystaniem Android SDK oraz biblioteki Room do lokalnego przechowywania danych.

### 1.2. Odbiorcy aplikacji

Głównymi odbiorcami aplikacji są:
- organizatorzy amatorskich turniejów sportowych,
- osoby zarządzające rozgrywkami lokalnymi,
- trenerzy i opiekunowie drużyn,
- osoby potrzebujące prostego narzędzia do prowadzenia klasyfikacji turniejowej.

Aplikacja jest przeznaczona przede wszystkim do obsługi niewielkich turniejów, w których organizator samodzielnie zarządza drużynami, meczami i wynikami.

### 1.3. Zakres projektu

Aplikacja realizuje następujące funkcje:
- tworzenie i edycję turniejów,
- dodawanie drużyn do turnieju,
- tworzenie i edycję meczów,
- przypisywanie meczom rezerwacji boisk,
- kontrolę konfliktów terminów na tym samym boisku,
- prezentowanie terminarza chronologicznego,
- wyświetlanie meczów wybranej drużyny,
- zapisywanie wyników spotkań,
- automatyczne obliczanie tabeli klasyfikacyjnej.

## 2. Wymagania funkcjonalne

| ID | Wymaganie |
|---|---|
| F01 | Użytkownik może tworzyć i edytować turnieje. |
| F02 | Turniej posiada nazwę, dyscyplinę oraz datę rozpoczęcia i zakończenia. |
| F03 | Użytkownik może dodawać drużyny do turnieju. |
| F04 | Użytkownik może tworzyć mecze pomiędzy drużynami uczestniczącymi w turnieju. |
| F05 | Mecz posiada określony czas trwania oraz status. |
| F06 | Użytkownik może przypisać meczowi termin i boisko. |
| F07 | Aplikacja wykrywa konflikty rezerwacji tego samego boiska. |
| F08 | Aplikacja prezentuje chronologiczny terminarz turnieju. |
| F09 | Aplikacja umożliwia wyświetlenie meczów wybranej drużyny. |
| F10 | Użytkownik może wprowadzać i poprawiać wyniki rozegranych meczów. |
| F11 | Aplikacja automatycznie oblicza tabelę klasyfikacyjną. |
| F12 | Dane są przechowywane lokalnie i zachowywane po ponownym uruchomieniu aplikacji. |

## 3. Wymagania niefunkcjonalne

- Aplikacja działa na systemie Android.
- Interfejs użytkownika został wykonany z wykorzystaniem natywnych widoków Androida i plików XML.
- Dane są przechowywane lokalnie w bazie SQLite obsługiwanej przez Room.
- Aplikacja nie wymaga połączenia z Internetem do realizacji podstawowych funkcji.
- Interfejs dostosowuje się do orientacji pionowej i poziomej urządzenia.
- Aplikacja waliduje dane wprowadzane przez użytkownika, aby zapobiegać niepoprawnym operacjom.

## 4. Architektura aplikacji

### 4.1. Zastosowane technologie

W projekcie wykorzystano następujące technologie:

| Technologia | Zastosowanie |
|---|---|
| Kotlin | Główny język programowania |
| Android SDK | Platforma i API systemu Android |
| XML Layouts | Definiowanie interfejsu użytkownika |
| Activity i Fragment | Organizacja ekranów aplikacji |
| RecyclerView | Wyświetlanie list drużyn, meczów i innych elementów |
| Room | Obsługa lokalnej bazy danych SQLite |
| Kotlin Coroutines | Asynchroniczne wykonywanie operacji bazodanowych |
| JUnit | Testowanie logiki aplikacji |

### 4.2. Organizacja aplikacji

Aplikacja została podzielona na elementy odpowiedzialne za poszczególne obszary działania:

- **UI (interfejs użytkownika)** – fragmenty, widoki XML, adaptery list oraz obsługa interakcji użytkownika.
- **Data (dane)** – encje reprezentujące dane turnieju, interfejsy DAO oraz konfiguracja bazy danych.
- **Logika aplikacji** – operacje związane z zarządzaniem turniejami, meczami, rezerwacjami i klasyfikacją.

Interfejs użytkownika korzysta z metod DAO do odczytu i zapisu danych. Operacje bazodanowe wykonywane są z użyciem Kotlin Coroutines, aby nie blokować głównego wątku aplikacji.

### 4.3. Nawigacja

Głównym punktem wejścia do aplikacji jest `MainActivity`.

Użytkownik może przechodzić pomiędzy listą turniejów, formularzami edycji oraz szczegółami wybranego turnieju.

Ekran szczegółów turnieju zawiera cztery zakładki:

1\. **Drużyny** – lista drużyn uczestniczących w turnieju.
2\. **Mecze** – lista wszystkich spotkań turnieju.
3\. **Terminarz** – chronologiczny widok zaplanowanych spotkań.
4\. **Tabela** – aktualna klasyfikacja drużyn.

Kliknięcie drużyny w zakładce Drużyny otwiera dodatkowy ekran prezentujący mecze tej drużyny.

Kliknięcie meczu umożliwia przejście do formularza jego edycji.

Nawigacja pomiędzy fragmentami wykorzystuje transakcje `FragmentManager` oraz stos powrotu.

### 4.4. Model danych

Dane aplikacji przechowywane są w relacyjnej bazie SQLite obsługiwanej przez bibliotekę Room.

Model składa się z następujących encji:

| Encja | Przeznaczenie |
|---|---|
| Tournament | Dane turnieju: nazwa, dyscyplina i daty |
| Team | Dane drużyny: nazwa i dyscyplina |
| TeamsInTournament | Powiązanie drużyn z turniejami |
| Match | Mecz: turniej, drużyny, czas trwania, status i wynik |
| Field | Dane boiska |
| Reservation | Rezerwacja boiska dla konkretnego meczu |

Drużyny i boiska są niezależnymi encjami. Drużyna może uczestniczyć w wielu turniejach, a boisko może być wykorzystywane w różnych turniejach.

Powiązanie drużyn z turniejami realizuje encja `TeamsInTournament`.

Rezerwacja jest powiązana z meczem i boiskem. Każdy mecz może posiadać najwyżej jedną rezerwację.

### 4.5. Relacje i integralność danych

W bazie zastosowano klucze obce zapewniające spójność danych:

- usunięcie turnieju powoduje usunięcie jego meczów,
- usunięcie meczu powoduje usunięcie jego rezerwacji,
- usunięcie drużyny lub boiska jest ograniczone, jeżeli istnieją odwołujące się do nich rekordy,
- powiązania drużyn z turniejami są przechowywane w osobnej tabeli.

Dodatkowo zastosowano indeksy dla wybranych kluczy obcych, aby usprawnić wyszukiwanie danych.

## 5. Logika działania aplikacji

### 5.1. Zarządzanie meczami

Mecz jest przypisany do konkretnego turnieju i dwóch drużyn uczestniczących w tym turnieju.

Podczas tworzenia meczu użytkownik wybiera drużynę gospodarzy, drużynę gości oraz czas trwania spotkania. Aplikacja nie przypisuje automatycznie terminu ani boiska. Rezerwacja jest osobną czynnością wykonywaną podczas edycji meczu.

Aplikacja kontroluje poprawność wyboru drużyn. Ta sama drużyna nie może występować jednocześnie jako gospodarz i gość.

### 5.2. Statusy meczów

Każdy mecz posiada jeden z trzech statusów:

| Status | Znaczenie |
|---|---|
| SCHEDULED | Mecz zaplanowany |
| PLAYED | Mecz rozegrany |
| CANCELLED | Mecz odwołany |

Status wpływa na dostępne operacje:
- mecz zaplanowany może być edytowany,
- w meczu rozegranym można zmieniać wynik, ale nie można go anulować,
- mecz odwołany ma zablokowaną dalszą edycję.

Do tabeli klasyfikacyjnej uwzględniane są wyłącznie mecze o statusie `PLAYED`, posiadające kompletny wynik.

### 5.3. Rezerwacje boisk

Przypisanie boiska do meczu odbywa się za pomocą rezerwacji.

Rezerwacja zawiera:
- identyfikator meczu,
- identyfikator boiska,
- datę i godzinę rozpoczęcia spotkania.

Czas zakończenia meczu jest wyznaczany na podstawie godziny rozpoczęcia oraz czasu trwania zapisanego w meczu.

Przed zapisaniem rezerwacji aplikacja sprawdza, czy na wybranym boisku nie istnieje inna rezerwacja, której przedział czasowy nakłada się na planowany termin.

Jeżeli występuje konflikt, zapis zostaje zablokowany, a użytkownik otrzymuje informację o kolidującej rezerwacji.

Rezerwacje na różnych boiskach mogą odbywać się równocześnie.

### 5.4. Terminarz

Terminarz prezentuje mecze posiadające rezerwacje, uporządkowane chronologicznie według daty i godziny rozpoczęcia.

Spotkania są grupowane według dni. Każdy dzień posiada osobny nagłówek.

W terminarzu:
- mecze zaplanowane prezentują drużyny, godzinę i boisko,
- mecze rozegrane prezentują również wynik,
- mecze odwołane pozostają widoczne i są odpowiednio oznaczone,
- mecze bez rezerwacji nie są wyświetlane.

### 5.5. Tabela klasyfikacyjna

Tabela klasyfikacyjna jest obliczana na podstawie wyników rozegranych spotkań.

Uwzględniane są wyłącznie mecze o statusie `PLAYED`, w których oba pola wyniku są uzupełnione.

Punktacja:
- zwycięstwo – 3 punkty,
- remis – 1 punkt,
- porażka – 0 punktów.

Dla każdej drużyny obliczane są:
- liczba rozegranych meczów,
- liczba zwycięstw, remisów i porażek,
- liczba zdobytych i straconych bramek,
- różnica bramek,
- liczba punktów klasyfikacyjnych.

Drużyny są sortowane według następujących kryteriów:
1. liczba punktów klasyfikacyjnych – malejąco,
2. różnica bramek – malejąco,
3. liczba zdobytych bramek – malejąco.

Drużyny, które nie rozegrały jeszcze żadnego meczu, również są prezentowane w tabeli z zerowymi statystykami.

Tabela jest pobierana z bazy danych na podstawie aktualnych wyników. Po zmianie wyniku spotkania klasyfikacja jest ponownie obliczana, dzięki czemu nie wymaga ręcznego aktualizowania.

### 5.6. Trwałość danych

Dane aplikacji przechowywane są lokalnie w relacyjnej bazie SQLite obsługiwanej przez Room.

Dzięki temu turnieje, drużyny, mecze, rezerwacje i wyniki pozostają zapisane po zamknięciu i ponownym uruchomieniu aplikacji.

Aplikacja nie wymaga połączenia z Internetem do obsługi zapisanych turniejów.

## 6. Interfejs użytkownika

### 6.1. Założenia projektowe

Interfejs aplikacji został zaprojektowany z myślą o prostocie obsługi i czytelnej prezentacji informacji o turnieju.

Zastosowano natywne komponenty interfejsu Androida, układy XML oraz listy oparte na `RecyclerView`.

Najważniejsze funkcje są dostępne bezpośrednio z poziomu ekranu szczegółów turnieju.

### 6.2. Lista turniejów

Ekran główny prezentuje zapisane turnieje. Użytkownik może przejść do szczegółów wybranego turnieju, edytować jego dane lub usunąć go po potwierdzeniu operacji.

### 6.3. Szczegóły turnieju

Ekran szczegółów zawiera podstawowe informacje o turnieju oraz cztery zakładki:
- Drużyny,
- Mecze,
- Terminarz,
- Tabela.

Rozwiązanie pozwala na szybkie przełączanie się pomiędzy najważniejszymi obszarami zarządzania rozgrywkami.

### 6.4. Widok drużyn i meczów

Zakładka Drużyny prezentuje zespoły uczestniczące w turnieju. Użytkownik może przejść do listy meczów wybranej drużyny.

Zakładka Mecze prezentuje wszystkie spotkania turnieju, również te, które nie posiadają jeszcze rezerwacji.

### 6.5. Terminarz i tabela

Terminarz prezentuje zaplanowane spotkania w kolejności chronologicznej, z podziałem na dni.

Tabela klasyfikacyjna prezentuje aktualne statystyki drużyn, wyniki oraz liczbę zdobytych punktów.

### 6.6. Formularze edycji

Formularze umożliwiają tworzenie i edycję turniejów oraz meczów.

Podczas tworzenia nowego meczu użytkownik wybiera drużyny i czas trwania. Dane rezerwacji, status oraz wynik są dostępne w trybie edycji istniejącego spotkania.

Interfejs formularzy zawiera mechanizmy walidacji ograniczające możliwość wprowadzenia niepoprawnych danych.

### 6.7. Orientacja ekranu

Interfejs został dostosowany do orientacji pionowej i poziomej urządzenia.

W orientacji poziomej ekran szczegółów turnieju wykorzystuje układ z bocznym panelem nawigacyjnym oraz obszarem roboczym przeznaczonym na zawartość wybranej zakładki.

### 6.8. Zrzuty ekranu

Poniższe zrzuty ekranu przedstawiają najważniejsze widoki aplikacji:

| Zrzut ekranu | Prezentowany element |
|---|---|
| `T01_1_utworzenie_turnieju.png` | Ekran tworzenia turnieju |
| `T01_2_turniej_na_liscie.png` | Turniej na liście turniejów |
| `T01_3_turniej_po_edycji.png` | Ekran edycji turnieju |
| `T02_1_dodawanie_druzyn.png` | Ekran dodawania drużyn |
| `T02_2_druzyny_po_dodaniu.png` | Drużyna na liście drużyn |
| `T03_1_tworzenie_meczu.png` | Ekran tworzenia meczu |
| `T03_2_mecze_po_dodaniu.png` | Mecze na liście meczy |
| `T03_3_edycja_meczu_wybor_boiska.png` | Ekran edycji meczu - wybór boiska |
| `T03_4_mecze_po_rezerwacji.png` | Mecze po wprowadzeniu rezerwacji |
| `T04_1_sprawdzenie_konfliktu.png` | Wybór drużyny przeciwnika - wybrana drużyna znika z listy |
| `T05_1_tylko_dodatnie_w_wyniku.png` | Wprowadzenie wyniku - interfejs uniemożliwia wprowadzenie ujemnego wyniku |
| `T06_1_wprowadzeni_wyniku.png` | Mecze z wprowadzonymi wynikami |
| `T06_2_tabela_po_rozegraniu.png` | Ekran tabeli |
| `T06_3_wyniki_po_edycji.png` | Mecze po edycji wyników |
| `T06_4_tabela_po_edycji_wynikow.png` | Ekran tabeli ze zaktualizowaną punktacją |
| `T08_1_konflikt_rezerwacji.png` | Konflikt rezerwacji uniemożliwia zapis rezerwacji |
| `T10_1_orientacja_pozioma_druzyny.png` | Orientacja poziomia - ekran drużyn |
| `T10_2_orientacja_pozioma_mecze.png` | Orientacja pozioma - ekran meczy |
| `T10_3_orientacja_pozioma_terminarz.png` | Orientacja pozioma - ekran terminarza |
| `T10_4_orientacja_pozioma_tabela.png` | Orientacja pozioma - ekran tabeli |

Pełny zestaw zrzutów ekranu znajduje się w katalogu `dokumentacja/screenshots/`.

## 7. Porównanie z aplikacją Tournify

### 7.1. Charakterystyka rozwiązania referencyjnego

Tournify jest rozbudowaną platformą służącą do organizowania turniejów i lig sportowych. Umożliwia zarządzanie drużynami i zawodnikami, tworzenie różnych formatów rozgrywek, planowanie terminarza, przypisywanie sędziów oraz aktualizowanie wyników.

Platforma oferuje również publiczne strony turniejów, aplikację mobilną oraz prezentacje wyników i terminarzy na dużych ekranach.

### 7.2. Porównanie funkcjonalności

| Funkcjonalność | Tournify | TurniejMobilny |
|---|---|---|
| Tworzenie turniejów | TAK | TAK |
| Zarządzanie drużynami | TAK | TAK |
| Tworzenie meczów | TAK | TAK |
| Planowanie terminarza | TAK | TAK |
| Przypisywanie boisk | TAK | TAK |
| Kontrola konfliktów rezerwacji | TAK | TAK |
| Wprowadzanie wyników | TAK | TAK |
| Automatyczna tabela klasyfikacyjna | TAK | TAK |
| Widok meczów wybranej drużyny | TAK | TAK |
| Obsługa wielu formatów rozgrywek | TAK | NIE |
| Automatyczne generowanie terminarza | TAK | NIE |
| Zarządzanie sędziami | TAK | NIE |
| Rejestracja uczestników online | TAK | NIE |
| Publiczna strona turnieju | TAK | NIE |
| Aktualizacje przez Internet | TAK | NIE |

### 7.3. Podobieństwa

Oba rozwiązania wspierają podstawowe procesy związane z organizacją rozgrywek sportowych. Umożliwiają zarządzanie drużynami, planowanie spotkań, wprowadzanie wyników oraz prezentowanie klasyfikacji.

W obu aplikacjach terminarz i tabela klasyfikacyjna stanowią istotne elementy zarządzania turniejem.

### 7.4. Różnice

Tournify jest rozwiązaniem znacznie bardziej rozbudowanym, przeznaczonym również do obsługi dużych wydarzeń sportowych, wielu kategorii i różnych formatów rozgrywek. Oferuje funkcje internetowe, współpracę organizatorów oraz udostępnianie informacji uczestnikom i kibicom.

TurniejMobilny koncentruje się na podstawowych funkcjach zarządzania turniejem. Jest aplikacją natywną na Androida, przechowującą dane lokalnie na urządzeniu. Nie wymaga połączenia z Internetem i nie korzysta z zewnętrznego serwera.

### 7.5. Podsumowanie porównania

TurniejMobilny nie ma na celu zastąpienia wszystkich funkcji profesjonalnej platformy Tournify. Jego założeniem jest dostarczenie prostego i samodzielnego narzędzia do zarządzania lokalnymi rozgrywkami sportowymi.

Projekt realizuje najważniejsze funkcje wymagane do prowadzenia niewielkiego turnieju, jednocześnie demonstrując wykorzystanie natywnych technologii Androida, relacyjnej bazy danych oraz mechanizmów walidacji i przetwarzania danych.

## 8. Budowanie i uruchamianie aplikacji

### 8.1. Wymagane środowisko

Do otwarcia, kompilacji i uruchomienia projektu wymagane są:

- Android Studio,
- Android SDK,
- JDK zgodne z konfiguracją Gradle projektu,
- emulator Androida lub fizyczne urządzenie z systemem Android.

Projekt wykorzystuje Gradle jako system budowania aplikacji.

### 8.2. Konfiguracja projektu

Podstawowe parametry aplikacji:

| Parametr | Wartość |
|---|---|
| Nazwa projektu | TurniejMobilny |
| Application ID | `pl.turniejmobilny.app` |
| Język | Kotlin |
| Minimalna wersja Androida | API 24 |
| Compile SDK | API 37 |
| Target SDK | API 37 |
| System budowania | Gradle |

### 8.3. Otwarcie projektu

Aby uruchomić projekt:

1. Otworzyć Android Studio.
2. Wybrać opcję otwarcia istniejącego projektu.
3. Wskazać katalog główny `TurniejMobilny`.
4. Poczekać na synchronizację Gradle.
5. Wybrać konfigurację uruchomieniową `app`.
6. Wybrać emulator lub podłączone urządzenie Android.

### 8.4. Kompilacja i uruchomienie

Aplikację można uruchomić bezpośrednio z Android Studio za pomocą przycisku Run.

Możliwe jest również zbudowanie wersji debug z poziomu terminala, wykorzystując Gradle Wrapper:

```powershell
.\\gradlew.bat assembleDebug
```

Wygenerowany plik APK znajduje się w katalogu:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### 8.5. Przechowywanie danych

Aplikacja wykorzystuje lokalną bazę danych Room. Dane są przechowywane na urządzeniu użytkownika i nie są przesyłane do zewnętrznego serwera.

Ponowne uruchomienie aplikacji nie powoduje utraty zapisanych danych. Usunięcie aplikacji lub wyczyszczenie jej danych może spowodować usunięcie lokalnej bazy.
