\# Protokół testów aplikacji TurniejMobilny



\## 1. Informacje ogólne



\*\*Nazwa aplikacji:\*\* TurniejMobilny  

\*\*Platforma:\*\* Android  

\*\*Język programowania:\*\* Kotlin  

\*\*Technologie:\*\* Android SDK, AndroidX, Room, XML Layouts  

\*\*Środowisko testowe:\*\* Emulator Android Studio – Pixel 10 Pro XL  

\*\*Wersja systemu:\*\* Android 17 (API 37)  

\*\*Data testów:\*\* 20–21.12.2026



\## 2. Cel testów



Celem testów było sprawdzenie poprawności działania najważniejszych funkcji aplikacji, w szczególności:

\- tworzenia i edycji turniejów,

\- zarządzania drużynami,

\- tworzenia i edycji meczów,

\- walidacji danych,

\- zarządzania rezerwacjami boisk,

\- generowania terminarza,

\- obliczania tabeli klasyfikacyjnej,

\- trwałości danych,

\- poprawności interfejsu w różnych orientacjach ekranu.



\## 3. Testy manualne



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



\## 4. Testy automatyczne



Testy automatyczne wykonano z wykorzystaniem JUnit oraz biblioteki Room Testing. Baza danych była tworzona w pamięci, dzięki czemu testy nie modyfikowały danych aplikacji.



| Test | Zakres | Wynik |

|---|---|---|

| `tableCalculatesWinDrawAndLossCorrectly` | Sprawdzenie naliczania punktów za zwycięstwo, remis i porażkę | ZALICZONY |

| `tableRecalculatesAfterMatchResultUpdate` | Sprawdzenie ponownego przeliczenia tabeli po zmianie wyniku meczu | ZALICZONY |



\*\*Wynik:\*\* 2 z 2 testów automatycznych zakończyły się powodzeniem.



\## 5. Zrzuty ekranu



Zrzuty ekranu dokumentujące działanie aplikacji znajdują się w katalogu `dokumentacja/screenshots/`.



| Plik | Opis |

|---|---|

| `T01\_1\_utworzenie\_turnieju.png` | Formularz tworzenia turnieju |

| `T01\_2\_edycja\_turnieju.png` | Edycja danych turnieju |

| `T03\_1\_lista\_meczow.png` | Lista meczów turnieju |

| `T03\_2\_terminarz.png` | Terminarz turnieju |

| `T10\_1\_orientacja\_pozioma.png` | Interfejs w orientacji poziomej |



Pozostałe zrzuty można uzupełnić w miarę potrzeby.



\## 6. Podsumowanie



Wszystkie zaplanowane testy manualne zakończyły się powodzeniem. Dwa testy automatyczne dotyczące logiki tabeli klasyfikacyjnej również zakończyły się powodzeniem.



Testy potwierdziły poprawność podstawowych funkcji aplikacji, walidacji danych, obsługi rezerwacji, aktualizacji wyników, trwałości danych oraz dostosowania interfejsu do orientacji poziomej.



Na podstawie przeprowadzonych testów stwierdzono, że aplikacja spełnia założenia funkcjonalne objęte zakresem testów.

