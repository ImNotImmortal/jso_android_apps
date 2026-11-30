# Projektová analytická dokumentácia: My Weather (Aplikácia na predpoveď počasia)

---

## 1. Úvod a prehľad projektu
Aplikácia **My Weather** je moderná Android aplikácia vyvinutá v jazyku Kotlin a frameworku Jetpack Compose. Jej primárnym účelom je poskytovať presnú, aktuálnu a prehľadnú predpoveď počasia na základe bezplatného a otvoreného **Open-Meteo API**. 

Aplikácia kladie dôraz na čistý moderný dizajn (Glassmorphism, dynamické pozadie meniace sa podľa počasia), vysoký výkon, reaktívnu architektúru a užívateľský komfort (história vyhľadávania, trvalé ukladanie vybraného miesta, hodinová predpoveď s garanciou minimálne 16 hodín).

---

## 2. Architektúra a technologický stack
Aplikácia dodržiava štandardné vzory Android vývoja (MVVM - Model-View-ViewModel):
- **UI Vrstva**: Jetpack Compose (Material 3), LazyColumn, LazyRow, Custom composables.
- **Architektonický vzor**: MVVM s reaktívnym tokom dát pomocou Kotlin Coroutines a `StateFlow`.
- **Sieťová vrstva (Network)**: Retrofit 2 s Gson konvertorom pre komunikáciu s Open-Meteo REST API (Geocoding a Weather Forecast).
- **Trvalé úložisko (Persistence)**: `SharedPreferences` s Gson serializáciou pre ukladanie naposledy zvolenej polohy a histórie vyhľadávania (do 20 miest).

---

## 3. Dátový model a API integrácia
Aplikácia využíva dva koncové body Open-Meteo API:
1. **Geocoding API (`v1/search`)**:
   - Vyhľadávanie miest a dedín podľa názvu s podporou slovenskej lokalizácie (`language=sk`).
   - Vracia geografické súradnice (latitude, longitude), krajinu a región (`admin1`).
2. **Weather Forecast API (`v1/forecast`)**:
   - Poskytuje denné (`daily`) a hodinové (`hourly`) údaje.
   - **Denné dáta (10 dní)**: Kód počasia (`weather_code`), maximálna teplota, minimálna teplota, úhrn zrážok, maximálna sila vetra a dominantný smer vetra.
   - **Hodinové dáta**: Teplota v 2m, zrážky, kód počasia a sila vetra.

---

## 4. Užívateľské rozhranie (UI/UX) a kľúčové funkcie
- **Dynamické pozadie**: Pozadie aplikácie sa mení plynulým vertikálnym prechodom (gradientom) podľa aktuálneho stavu počasia (slnečno, zamračené, dážď, sneh, búrka).
- **Karta aktuálneho dňa**: Zobrazuje názov mesta, ikonu a slovenský popis počasia, aktuálnu teplotu vypočítanú z hodinovej predpovede, dennú maximálnu teplotu a detailné metriky (zrážky, sila vetra a smer vetra reprezentovaný výraznou šípkou).
- **Hodinová predpoveď pre dnešok**: Vždy viditeľná, filtruje minulé hodiny (zobrazuje sa od aktuálnej hodiny) a automaticky dopĺňa chýbajúce hodiny z nasledujúceho dňa tak, aby mala vždy garanciu minimálne 16 hodín.
- **Predpoveď na 10 dní**: Zoznam nasledujúcich dní s možnosťou rozbalenia hodinovej predpovede pre konkrétny deň.
- **História vyhľadávania**: Pamätá si posledných 20 vyhľadaných miest priamo v lokálnom úložisku.

---

## 5. Potenciálne zlepšenia (10 návrhov na vylepšenie)

1. **GPS Geolokácia (Fused Location Provider)**
   - Automatické detekovanie aktuálnej polohy používateľa pri spustení aplikácie a načítanie počasia pre jeho presnú pozíciu.
2. **Obľúbené miesta a záložky (Bookmarks)**
   - Možnosť označiť vybrané mestá ikonou hviezdičky a mať ich pripnuté na začiatku zoznamu pre okamžitý prístup.
3. **Domovský widget (Jetpack Glance)**
   - Vytvorenie widgetu pre domovskú obrazovku telefónu s aktuálnou teplotou a stavom počasia bez nutnosti otvárania aplikácie.
4. **Push notifikácie a upozornenia na nepriaznivé počasie**
   - Včasné varovania pred blížiacim sa dažďom, búrkou alebo snežením na základe hodinovej predpovedi.
5. **Interaktívne grafy vývoja teplôt a zrážok**
   - Vizuálne grafické znázornenie (krivky vývoja teploty a stĺpcový graf zrážok) pomocou Compose Canvas alebo grafových knižníc.
6. **Offline režim a Room databáza**
   - Ukladanie predpovedí do lokálnej SQLite databázy (Room), aby aplikácia fungovala plnohodnotne aj bez pripojenia na internet.
7. **Rozšírené meteorologické ukazovatele**
   - Pridanie údajov ako UV index, relatívna vlhkosť vzduchu, viditeľnosť, rosný bod a atmosférický tlak.
8. **Podpora viacerých jednotiek a jazykov**
   - Možnosť prepínania medzi stupňami Celzia (°C) / Fahrenheita (°F) a jednotkami rýchlosti vetra (km/h, mph, m/s).
9. **Animované ikony počasia (Lottie / Compose Animations)**
   - Nahradenie statických emotikonov plynulými vektorovými alebo Lottie animáciami pre slnko, dážď či padajúci sneh.
10. **Podpora Wear OS (Inteligentné hodinky)**
    - Vytvorenie sprievodnej aplikácie pre hodinky so systémom Wear OS pre rýchly náhľad počasia na zápästí.
