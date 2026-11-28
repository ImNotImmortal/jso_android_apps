# Analytická dokumentácia aplikácie Block Puzzle

> **Verzia aplikácie:** v1.2.0-dev (In Development)

## 1. Úvod a prehľad projektu

**Block Puzzle** je moderná mobilná hra typu puzzle vyvíjaná pre platformu Android pomocou najnovších technológií **Jetpack Compose** a architektúry **MVVM (Model-View-ViewModel)**. 

Cieľom hry je ukladať náhodne generované bloky rôznych tvarov a farieb na hraciu plochu s mriežkou **8x8**. Hráč získava body za umiestňovanie blokov a čistenie plných riadkov alebo stĺpcov. Hra končí v momente, keď už na hraciu plochu nie je možné umiestniť ani jeden z dostupných blokov v ponuke.

---

## 2. Architektúra aplikácie

Aplikácia dodržiava oficiálne odporúčané architektonické vzory pre vývoj Android aplikácií:

```
┌────────────────────────────────────────────────────────┐
│                   UI vrstva (View)                     │
│  MainActivity / MainMenuScreen / BlockPuzzleGameScreen │
└───────────────────────────┬────────────────────────────┘
                            │  Pozoruje StateFlow (GameState)
                            │  Odosiela akcie používateľa
                            ▼
┌────────────────────────────────────────────────────────┐
│                ViewModel vrstva (Logic)                │
│                     GameViewModel                      │
└───────────────────────────┬────────────────────────────┘
                            │  Spravuje hernú logiku & Ukladanie
                            ▼
┌────────────────────────────────────────────────────────┐
│                 Dátová vrstva (Model)                  │
│       GameState / BlockPiece / GameStorage (Prefs)     │
└───────────────────────────┴────────────────────────────┘
```

### Kľúčové vrstvy:
1. **UI Vrstva (`com.example.blockpuzzle.ui`)**:
   - Plne deklaratívne rozhranie napísané v Jetpack Compose.
   - `MainMenuScreen`: Hlavné menu hry s voľbami pokračovania v hre a novej hry.
   - `BlockPuzzleGameScreen`: Hlavná obrazovka hry s mriežkou 8x8, dokom a gestami.
   - Reaktívne reaguje na zmeny v `GameState`.
   - Obsahuje pokročilú gestovú logiku pre okamžité uchopenie a ťahanie dielcov na hraciu plochu.

2. **ViewModel Vrstva (`com.example.blockpuzzle.viewmodel`)**:
   - `GameViewModel`: Držiteľ stavu a výpočtovej logiky.
   - Zabezpečuje overovanie platnosti ťahov (`canPlacePiece`), čistenie línií (`checkAndClearLines`), pripočítavanie skóre a detekciu konca hry (`checkGameOver`).

3. **Model & Perzistencia (`com.example.blockpuzzle.model` & `storage`)**:
   - Neutečiteľné dátové triedy `GameState` a `BlockPiece`.
   - `GameStorage`: Objekt zabezpečujúci ukladanie a načítavanie stavu z lokálneho úložiska `SharedPreferences`.

---

## 3. Hlavné Menu a Lokalizácia (v1.1.0-dev)

### 3.1 Hlavné Menu (`MainMenuScreen`)
Pri spustení aplikácie sa hráčovi zobrazí hlavné menu s nasledujúcimi možnosťami:
- **Pokračovať v hre (`btn_continue`)**:
  - Dynamické tlačidlo, ktoré sa zobrazuje iba vtedy, ak existuje rozočítaná nezatvorená hra (`hasSavedGame == true`).
  - Umožňuje hráči plynule nadviazať na rozohranú hru so zachovaným skóre a rozložením blokov.
- **Nová hra (`btn_new_game`)**:
  - Reštartuje hernú plochu, vygeneruje nové bloky a vynuluje aktuálne skóre.
- **Zobrazenie najvyššieho skóre (`highScore`)**:
  - Karta s ikonou trofeje zobrazujúca aktuálne historické maximum.
- **Navigácia z hry**:
  - V hlavičke hry aj v dialógu Koniec Hry sa nachádza tlačidlo pre návrat do hlavného menu.

### 3.2 Lokalizácia (System Locale)
- Všetky texty rozhrania sú vyčlenené do systémových zdrojov Androidu:
  - Default / English: `res/values/strings.xml`
  - Slovak: `res/values-sk/strings.xml`
- Aplikácia automaticky vyberá jazykovú verziu podľa aktuálnych systémových nastavení zariadenia.

---

## 4. Dátové modely a stav hernej plochy

### 4.1 `GameState`
Reprezentuje kompletný snímok herného stavu v ľubovoľnom čase:
- `board`: Dvojrozmerný zoznam `List<List<Color?>>` s rozmerom **8x8**. Hodnota `null` predstavuje prázdne políčko.
- `availablePieces`: Zoznam troch dostupných blokov v doku (`List<BlockPiece?>`).
- `score`: Aktuálne dosiahnuté skóre.
- `highScore`: Najvyššie dosiahnuté skóre.
- `isGameOver`: Príznak označujúci koniec hry.
- `hasSavedGame`: Vypočítaná vlastnosť preverujúca, či existuje aktívna rozohraná hra.
- `selectedPieceIndex`: Index vybraného bloku z doku (0, 1 alebo 2).
- `hoverRow` / `hoverCol`: Riadok a stĺpec hracej plochy, nad ktorým sa momentálne nachádza ťahaný dielik pre účely náhľadu.

### 4.2 `BlockPiece`
Predstavuje konkrétny blok s vlastnou maticou tvaru a farbou:
- `shape`: Dvojrozmerné pole `List<List<Boolean>>` vyjadrujúce tvar bloku.
- `color`: `Color` priradená blokom z vopred definovanej farebnej palety (8 žiarivých odtieňov).
- Generátor tvarov obsahuje širokú škálu tvarov:
  - Jednotlivé kocky (1x1), línie (1x2 až 1x5, 2x1 až 5x1).
  - Štvorce (2x2, 3x3).
  - Tvary L, J, T, Z, S a rohy rôznych veľkostí.

---

## 5. Herná logika a algoritmy

### 5.1 Validácia umiestnenia (`canPlacePiece`)
Algoritmus overuje:
1. Či sa dielik svojimi rozmermi zmestí do hraníc mriežky 8x8 na zadanej pozícii `(startRow, startCol)`.
2. Či políčka mriežky, ktoré má dielik obsadiť, nie sú už zaplnené iným blokom (`board[r][c] != null`).

### 5.2 Čistenie línií a skórovanie (`checkAndClearLines`)
- Po úspešnom umiestnení dielika na hraciu plochu sa skontrolujú všetky riadky a stĺpce.
- Ak je riadok alebo stĺpec kompletne zaplnený (ani jedno políčko nie je `null`), línia sa vyčistí.
- **Skórovanie**:
  - Za umiestnenie bloku sa pripočíta počet políčok tvoriacich blok.
  - Za každý vyčistený riadok alebo stĺpec sa pripočíta bonus **100 bodov**.
  - Pri vyčistení viacerých línií naraz sa uplatňuje násobiaci bonus za combo.

### 5.3 Detekcia konca hry (`checkGameOver`)
Po každom ťahu a vyčistení línií ViewModel preverí, či aspoň jeden zo zostávajúcich dostupných blokov v doku možno umiestniť kdekoľvek na hraciu plochu. Ak nie je možné umiestniť žiadny dielik, nastáva `isGameOver = true`.

---

## 6. UI Architektúra a Interaktívne Gestá (Drag and Drop UX)

Interakcia s dielikmi prešla precíznym vývojom a poskytuje bezkonkurenčný zážitok z hrania (UX):

```
┌──────────────────────────────────────────────────────────┐
│                 Interakčný cyklus dielika                │
├──────────────────────────────────────────────────────────┤
│ 1. Touch-down (Dotyk):                                   │
│    `awaitFirstDown()` okamžite vyberie a zdvihne dielik. │
│ 2. Zobrazenie na Baseline:                               │
│    Dielik okamžite vyskočí na spodný okraj plochy.       │
│ 3. Smerové sledovanie (Directional Tracking):            │
│    - Pri ťahu NAHOR sa sleduje horná hrana (`renderY`).   │
│    - Pri ťahu NADOL sa sleduje spodná hrana.             │
│    - Aplikuje sa presný offset `+ 1.5f * cellSizePx`.    │
│ 4. Pustenie (Release):                                   │
│    - Nad hraciou plochou -> Umiestnenie a skóre.          │
│    - Mimo plochy -> Návrat do doku.                      │
└──────────────────────────────────────────────────────────┘
```

### Kľúčové vlastnosti gestového systému:
1. **Okamžitá reakcia na dotyk (`awaitFirstDown`)**:
   - Namiesto čakacieho prahu (touch slop) pri ťahaní reaguje `PiecePreviewCard` ihneď na dotyk prsta, čo eliminuje akékoľvek kašlanie alebo meškanie.

2. **Neviditeľná baseline línia (`baselineY`)**:
   - Vybraný dielik sa okamžite po dotyku objaví zarovnaný priamo na spodnom okraji hracej plochy (`bounds.bottom`), čo drží objekt a náhľad mriežky veľmi blízko seba.

3. **Smerovo citlivé sledovanie hrán s offsetom**:
   - Vertikálne sledovanie rozlišuje smer pohybu prsta.
   - Pri pohybe nahor sa vyhodnocuje pozícia od **hornej hrany** dielika s pridaným offsetom `+ 1.5f * cellSizePx`, čo zabezpečuje dokonalý vizuálny zákryt náhľadu pod ťahaným objektom bez vertikálneho posunu.

4. **Vizuálny náhľad na doske (Ghost Preview)**:
   - Mriežka hracej plochy dynamicky zvýrazňuje políčka farbou dielika, ak je pozícia platná.
   - Ak je na danej pozícii umiestnenie neplatné, políčka sa nezvýrazňujú (alebo sa zobrazujú červeno).

---

## 7. Trvalé ukladanie dát (Persistence)

Trieda `GameStorage` zabezpečuje zachovanie progresu aj pri zatvorení aplikácie alebo reštarte zariadenia:
- **Technológia**: `Android SharedPreferences`.
- **Ukladané entity**:
  - `highScore` (Int)
  - `score` (Int)
  - `isGameOver` (Boolean)
  - `board_matrix` (String): Serializovaná matica 8x8 reprezentovaná ako čiarkou oddelené ARGB odtiene farieb alebo `-1` pre prázdne políčka.
  - `availablePieces` (String): Serializované vlastnosti a tvary aktuálne dostupných blokov v doku.

---

## 8. Výkon, Animácie a Haptická odozva

1. **Efektívny rendering (Jetpack Compose)**:
   - Náhľad ťahaného bloku je vykresľovaný pomocou `.graphicsLayer { translationX = ...; translationY = ... }`, čo obchádza re-layout celého stromu UI a zabezpečuje plynulých 60/120 FPS.
2. **Haptika (Haptic Feedback)**:
   - Pri uchopení dielika sa aktivuje dlhá vibrácia (`HapticFeedbackType.LongPress`).
   - Pri presune ponad nové platné políčka sa aktivuje jemná haptická odozva (`HapticFeedbackType.TextHandleMove`).
   - Pri úspešnom umiestnení na plochu sa opäť potvrdí haptický signál.

---

## 9. Odporúčania pre budúci rozvoj (Roadmap)

1. **Animácie čistenia línií**: Pridať častice (particles) alebo plynulý fade-out efekt pri vyčistení plných riadkov/stĺpcov.
2. **Zvukové efekty (Audio Effects)**: Integrácia zvukových efektov pre uchopenie, položený blok, combo vyčistenie a koniec hry.
3. **Herné režimy**:
   - *Time Attack*: Hráč má obmedzený čas na čistenie mriežky.
   - *Bomb Mode*: Bloky obsahujú časované bomby, ktoré treba zničiť do určitého počtu ťahov.
