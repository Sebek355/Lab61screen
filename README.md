# Strefy Czasowe (Android / Jetpack Compose)

Aplikacja mobilna wyświetlająca aktualny czas lokalny oraz czas w wybranych strefach czasowych IANA z odświeżaniem co sekundę bez dryfu oraz zatrzymywaniem odświeżania w tle.

Repozytorium zawiera dwa warianty architektoniczne aplikacji:
1. **Wariant 1 (gałąź `main`)**: Dwie osobne aktywności (`MainActivity` oraz `MainActivity2`), komunikacja za pomocą jawnej intencji (`Intent` + `extras`).
2. **Wariant 2 (gałąź `navigation3`)**: Jedna aktywność (`MainActivity`) z nawigacją opartą o bibliotekę **AndroidX Navigation 3** (`NavDisplay` oraz `rememberNavBackStack`).

---

## Zrzuty ekranu

### Wariant 1: Dwie aktywności (`MainActivity` + `MainActivity2`)
| Ekran wyboru stref | Ekran zegarów |
| :---: | :---: |
| <img src="screenshots/wybor.png" width="280" alt="Ekran wyboru stref - dwie aktywności"> | <img src="screenshots/powyborze.png" width="280" alt="Ekran zegarów - dwie aktywności"> |

### Wariant 2: Jedna aktywność (`MainActivity` + Navigation 3)
| Ekran wyboru stref | Ekran zegarów |
| :---: | :---: |
| <img src="screenshots/wybor1main.png" width="280" alt="Ekran wyboru stref - Navigation 3"> | <img src="screenshots/powyborze1main.png" width="280" alt="Ekran zegarów - Navigation 3"> |

---

## Odpowiedzi do sprawozdania

### 1. Uzasadnienie wyboru rozwiązania konfliktu `java.time` a `minSdk`
Wybrano **podniesienie `minSdk` z 24 do 26** w konfiguracji modułu `app` (`build.gradle.kts`). Pakiet `java.time` został wprowadzony natywnie w Androidzie 8.0 (API 26). W 2026 roku udział urządzeń z systemem starszym niż Android 8.0 jest marginalny, dzięki czemu aplikacja korzysta z nowoczesnego i bezpiecznego wątkowo API czasu bez konieczności doklejania dodatkowych bibliotek i narzutu związanego z mechanizmem *core library desugaring*.

### 2. Zachowanie cyklu życia po przejściu na drugi ekran i obrocie telefonu
> *Pytanie: Po przejściu na drugi ekran i obróceniu telefonu – ile aktywności zostało zniszczonych i odtworzonych? Odpowiedź widać w dzienniku i bywa zaskakująca.*

**Odpowiedź:** Zniszczona i odtworzona została **tylko jedna aktywność** – aktualnie widoczna na ekranie `MainActivity2` (`onPause` → `onStop` → `onDestroy`, a następnie `onCreate` → `onStart` → `onResume`). Pierwsza aktywność (`MainActivity`), która znajdowała się pod spodem na stosie zadań (*Task Back Stack*) w stanie zatrzymanym (`onStop`), **nie została w tym momencie zniszczona ani odtworzona**. System Android niszczy ją dopiero po naciśnięciu przycisku wstecz i powrocie do pierwszego ekranu, gdy wykryje, że w międzyczasie zmieniła się konfiguracja (orientacja ekranu).

### 3. Zmienna różnica czasu między Warszawą a Nowym Jorkiem
> *Pytanie: Różnica czasu między Warszawą a Nowym Jorkiem wynosi zwykle sześć godzin, ale przez kilka tygodni w roku – pięć albo siedem. Dlaczego?*

**Odpowiedź:** Wynika to z **różnych dat zmiany czasu z zimowego na letni (DST) i odwrotnie** w Europie oraz w Stanach Zjednoczonych:
* **Wiosną (marzec):** USA przechodzi na czas letni o 2–3 tygodnie wcześniej niż Europa. W tym okresie różnica czasu maleje z 6 do **5 godzin**.
* **Jesienią (przełom października i listopada):** Europa wraca na czas zimowy tydzień wcześniej niż USA. W tym tygodniu różnica czasu rośnie z 6 do **7 godzin**.

Z tego powodu w kodzie nie zapisuje się stref czasowych jako sztywnych przesunięć (np. `GMT+1` lub `UTC-5`), lecz używa identyfikatorów regionów z bazy IANA (`Europe/Warsaw`, `America/New_York`), które przechowują pełną historię i reguły zmian czasu.

### 4. Kiedy druga aktywność nadal jest potrzebna mimo stosowania Navigation 3?
Druga aktywność jest niezbędna wtedy, gdy dany ekran musi stanowić **niezależny punkt wejścia do aplikacji z zewnątrz** (z innego procesu lub komponentu systemowego) – na przykład:
* po kliknięciu w powiadomienie systemowe,
* po uruchomieniu ze skrótu na ekranie głównym (launcher shortcut),
* po wywołaniu z menu **„Udostępnij”** (*Share sheet*) w innej aplikacji (wymaga ustawienia `android:exported="true"` i zdefiniowania `<intent-filter>` w `AndroidManifest.xml`).

---

## Porównanie podejść: Dwie aktywności vs Jedna aktywność (Navigation 3)

| Kryterium | Dwie aktywności (`Intent` + `extras`) | Jedna aktywność (`androidx.navigation3`) |
| :--- | :--- | :--- |
| **Przekazywanie danych (wyboru stref)** | Serializacja danych do obiektu `Intent` jako pary klucz–wartość (`putStringArrayListExtra`). Wymaga pilnowania stałych nazw kluczy i rzutowania typów w czasie wykonania (brak pełnego bezpieczeństwa typów). | Przekazywanie bezpośrednio jako pola silnie typowanych obiektów/klas danych Kotlina (np. `TimeDisplayKey(val zoneIds: List<String>)`). Błędy typów wyłapywane są już na etapie kompilacji. |
| **Zachowanie przycisku wstecz** | Obsługiwane przez systemowy stos aktywności (*Task Back Stack*). Naciśnięcie „Wstecz” zamyka i niszczy `MainActivity2`, wznawiając `MainActivity`. | Obsługiwane przez lokalny stos kluczy zarządzany w Compose (`rememberNavBackStack` + `onBack = { backStack.removeLastOrNull() }`). Nie przełącza procesów/okien systemowych, tylko podmienia zawartość kompozycji. |
| **Zachowanie przy obrocie ekranu** | System niszczy i odtwarza bieżącą aktywność (`onDestroy` → `onCreate`), a dane wejściowe odtwarza z oryginalnego obiektu `Intent` przekazanego przy uruchomieniu ekranu. | Aktywność główna przechodzi rekonstrukcję, ale stan stosu nawigacji wraz z przekazanymi argumentami jest automatycznie serializowany i zachowywany przez `rememberNavBackStack` (dzięki adnotacji `@Serializable` na kluczach `NavKey`). |
| **Koszt dodania trzeciego ekranu** | Wysoki – wymaga utworzenia nowej klasy dziedziczącej po `ComponentActivity`, dopisania jej do pliku `AndroidManifest.xml` (z ustawieniem `android:exported="false"`), zdefiniowania nowych stałych `EXTRA_*` oraz napisania kolejnego wywołania `Intent` i `startActivity`. | Minimalny – ogranicza się do zdefiniowania nowej klasy/obiektu klucza (`@Serializable data class ... : NavKey`), dodania jednej gałęzi `is ... -> NavEntry(key) { ... }` w `NavDisplay` oraz wywołania `backStack.add(...)`. |
