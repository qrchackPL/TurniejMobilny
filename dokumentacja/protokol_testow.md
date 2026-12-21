# Protokół testów aplikacji TurniejMobilny

## 1. Informacje ogólne

**Nazwa aplikacji:** TurniejMobilny  
**Platforma:** Android  
**Język programowania:** Kotlin  
**Technologie:** Android SDK, AndroidX, Room, XML Layouts  
**Środowisko testowe:** Emulator Android Studio – Pixel 10 Pro XL  
**Wersja systemu:** Android 17 (API 37)  
**Data testów:** 20–21.12.2026

## 2. Cel testów

Celem testów było sprawdzenie poprawności działania najważniejszych funkcji aplikacji, w szczególności:
- tworzenia i edycji turniejów,
- zarządzania drużynami,
- tworzenia i edycji meczów,
- walidacji danych,
- zarządzania rezerwacjami boisk,
- generowania terminarza,
- obliczania tabeli klasyfikacyjnej,
- trwałości danych,
- poprawności interfejsu w różnych orientacjach ekranu.

## 3. Testy manualne

| ID | Nazwa testu | Oczekiwany rezultat | Wynik |
|---|---|---|---|
| T01 | Tworzenie i edycja turnieju | Możliwość utworzenia i zmiany danych turnieju | ZALICZONY |
| T02 | Zarządzanie drużynami | Możliwość dodania co najmniej czterech drużyn | ZALICZONY |
| T03 | Tworzenie meczów i terminarza | Możliwość utworzenia sześciu meczów i przypisania im rezerwacji | ZALICZONY |
| T04 | Walidacja drużyn | Uniemożliwienie wyboru tej samej drużyny jako gospodarza i gościa | ZALICZONY |
| T05 | Walidacja wyniku | Uniemożliwienie wpisania ujemnego wyniku | ZALICZONY |
| T06 | Wprowadzanie i poprawianie wyników | Poprawne zapisanie oraz aktualizacja wyniku i tabeli | ZALICZONY |
| T07 | Tabela klasyfikacyjna | Poprawne naliczanie punktów i rozstrzyganie remisów | ZALICZONY |
| T08 | Konflikt rezerwacji | Zablokowanie nakładających się rezerwacji tego samego boiska | ZALICZONY |
| T09 | Trwałość danych | Zachowanie danych po ponownym uruchomieniu aplikacji | ZALICZONY |
| T10 | Orientacja ekranu | Poprawne wyświetlanie interfejsu w orientacji poziomej | ZALICZONY |

## 4. Testy automatyczne

Testy automatyczne wykonano z wykorzystaniem JUnit oraz biblioteki Room Testing. Baza danych była tworzona w pamięci, dzięki czemu testy nie modyfikowały danych aplikacji.

| Test | Zakres | Wynik |
|---|---|---|
| `tableCalculatesWinDrawAndLossCorrectly` | Sprawdzenie naliczania punktów za zwycięstwo, remis i porażkę | ZALICZONY |
| `tableRecalculatesAfterMatchResultUpdate` | Sprawdzenie ponownego przeliczenia tabeli po zmianie wyniku meczu | ZALICZONY |

**Wynik:** 2 z 2 testów automatycznych zakończyły się powodzeniem.

## 5. Zrzuty ekranu

Zrzuty ekranu dokumentujące działanie aplikacji znajdują się w katalogu `dokumentacja/screenshots/`.

| Plik | Opis |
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

Pozostałe zrzuty można uzupełnić w miarę potrzeby.

## 6. Podsumowanie

Wszystkie zaplanowane testy manualne zakończyły się powodzeniem. Dwa testy automatyczne dotyczące logiki tabeli klasyfikacyjnej również zakończyły się powodzeniem.

Testy potwierdziły poprawność podstawowych funkcji aplikacji, walidacji danych, obsługi rezerwacji, aktualizacji wyników, trwałości danych oraz dostosowania interfejsu do orientacji poziomej.

Na podstawie przeprowadzonych testów stwierdzono, że aplikacja spełnia założenia funkcjonalne objęte zakresem testów.
