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
└────────────────────────────────────────────────────────┘
```

### Kľúčové vrstvy:
1. **UI Vrstva (`com.example.blockpuzzle.ui`)**:
   - Plne deklaratívne rozhranie napísané v Jetpack Compose.
   - `MainMenuScreen`: Hlavné menu hry s voľbami pokračovania v hre („Continue“ vpravo), novej hry („New Game“ vľavo), zobrazením najvyššieho skóre a tlačidlom Ukončiť / Exit (červené vyplnené tlačidlo `finish()`) umiestneným úplne dole.
   - `BlockPuzzleGameScreen`: Hlavná obrazovka hry s mriežkou 8x8, dokom, gestami, tlačidlom Domov pre návrat do menu a reštart.
   - Reaktívne reaguje na zmeny v `GameState`.
   - Obsahuje pokročilú gestovú logiku pre okamžité uchopenie a ťahanie dielcov na hraciu plochu.

2. **ViewModel Vrstva (`com.example.blockpuzzle.viewmodel`)**:
   - `GameViewModel`: Držiteľ stavu a výpočtovej logiky.
   - Zabezpečuje overovanie platnosti ťahov (`canPlacePiece`), čistenie línií (`checkAndClearLines`), pripočítavanie skóre (základ **24 bodov** za riadok/stĺpec), správu 5-sekundového combo časovača a detekciu konca hry (`checkGameOver`).

3. **Model & Perzistencia (`com.example.blockpuzzle.model` & `storage`)**:
   - Neutečiteľné dátové triedy `GameState` a `BlockPiece`.
   - `GameStorage`: Objekt zabezpečujúci ukladanie a načítavanie stavu z lokálneho úložiska `SharedPreferences`.

---

## 3. Hlavné Menu a Lokalizácia (v1.2.0-dev)

### 3.1 Hlavné Menu (`MainMenuScreen`)
Pri spustení aplikácie sa hráčovi zobrazí hlavné menu s nasledujúcimi možnosťami:
- **Nová hra (`btn_new_game`)** (vľavo) a **Pokračovať (`btn_continue`)** (vpravo):
  - Tlačidlo „Pokračovať“ sa zobrazuje podmienene iba vtedy, ak existuje rozočítaná nezatvorená hra (`hasSavedGame == true`).
- **Zobrazenie najvyššieho skóre (`highScore`)**:
  - Karta s ikonou trofeje zobrazující aktuálne historické maximum hneď nad tlačidlami.
- **Ukončiť / Exit (`btn_exit`)**:
  - Červené vyplnené tlačidlo umiestnené úplne dole pre zatvorenie aplikácie.
- **Navigácia z hry**:
  - V hlavičke hry (tlačidlo Domov) aj v dialógu Koniec Hry sa nachádza možnosť pre návrat do hlavného menu.

### 3.2 Lokalizácia (System Locale)
- Všetky texty rozhrania (vrátane menu, tlačidiel, skóre a Game Over správ) sú vyčlenené do systémových zdrojov Androidu (`res/values/strings.xml` pre angličtinu a `res/values-sk/strings.xml` pre slovenčinu), pričom sa aplikácia automaticky prispôsobuje jazyku zariadenia.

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
- `screenShakeTrigger`: Čítač pre spustenie outrasu hracej plochy a doku.
- `lastAddedScore` / `scorePopupTrigger`: Údaje pre animáciu plávajúceho skóre.
- `comboMultiplier`, `comboTimeRemainingMs`, `isComboActive`: Stav combo násobiča a 5-sekundového odpočtu.

### 4.2 `BlockPiece`
Predstavuje konkrétny blok s vlastnou maticou tvaru a farbou:
- `shape`: Dvojrozmerné pole `List<List<Boolean>>` vyjadrujúce tvar bloku.
- `color`: `Color` priradená blokom z vopred definovanej farebnej palety (8 žiarivých odtieňov).

---

## 5. Herná logika a algoritmy

### 5.1 Validácia umiestnenia (`canPlacePiece`)
Algoritmus overuje:
1. Či sa dielik svojimi rozmermi zmestí do hraníc mriežky 8x8 na zadanej pozícii `(startRow, startCol)`.
2. Či políčka mriežky, ktoré má dielik obsadiť, nie sú už zaplnené iným blokom (`board[r][c] != null`).

### 5.2 Čistenie línií a skórovanie (`checkAndClearLines`)
- **Základné skóre**: Za každý vyčistený riadok alebo stĺpec je základ **24 bodov** (s proporcionálnym násobkom pri viacerých líniách naraz: 2 línie = 52b, 3 línie = 80b).
- **Combo Násobič (`ComboTimerBadge`)**:
  - Pri vyčistení línií sa aktivuje násobič (`2x`, `3x`...) a spustí sa 5-sekundový kruhový odpočet umiestnený kompaktne v pravom hornom rohu karty skóre.
  - Každé ďalšie vyčistenie v priebehu 5 sekúnd zvýši násobič a resetuje časovač na plných 5.0 sekúnd.

---

## 6. UI Architektúra a Interaktívne Gestá (Drag and Drop UX)

1. **Okamžitá reakcia na dotyk (`awaitFirstDown`)**: Uchopenie dielika bez čakania na posun.
2. **Neviditeľná baseline línia (`baselineY`)**: Umiestnená na spodnom okraji hracej plochy (`bounds.bottom`), odkiaľ ťahaný dielik štartuje.
3. **Smerovo citlivé sledovanie hrán s offsetom**: Sleduje hornú/dolnú hranu s presným offsetom `+ 1.5f * cellSizePx`.
4. **Adaptívna veľkosť v doku (`useAdaptiveSize = true`)**: Väčšie bloky (5x1) sa automaticky zmenšujú v ponuke doku, ale pri ťahaní a na doske majú plnú veľkosť.

---

## 7. Vizuálne Efekty a Špeciálne Animácie

1. **Efekt otrasu (Screen Shake)**: Limitovaný výhradne na hraciu plochu a dok pri vyčistení línií.
2. **Plávajúce skóre (Floating Score Popup)**: Animovaný nápis (napr. `+24`) štartujúci odspodu karty skóre, ktorý stúpa nahor, nakláňa sa a mizne.

---

## 8. Návrhy vylepšení a nových funkcií (Roadmap)

Nasledujúcich 10 návrhov predstavuje potenciálne rozšírenia pre budúce verzie aplikácie:

1. **Zvukové efekty a hudba (SFX & BGM)**:
   - Integrácia audio enginu pre uspokojivé zvuky pri uchopení, položení bloku, výbuchu/vyčistení línií a pri dosiahnutí nového rekordu (s možnosťou zapnúť/vypnúť v nastaveniach).
2. **Vizuálne témy (Color Themes & Skins)**:
   - Pridanie viacerých vzhľadov (napr. *Neon Cyberpunk*, *Classic Wood*, *Pastel Minimal*, *Retro Arcade*), ktoré si hráč môže zvoliť v hlavnom menu.
3. **Denné výzvy a odmeny (Daily Challenges)**:
   - Špeciálne denné hlavolamy s predpripravenou hracou plochou, za ktorých splnenie hráč získava špeciálne odznaky alebo bonusové body.
4. **Špeciálne bonusové nástroje (Power-ups)**:
   - Zavedenie obmedzených nástrojov: *Kladivo* (zničenie jedného vybraného políčka), *Zamiešanie ponuky* (výmena aktuálnych 3 blokov za nové) alebo *Bomba* (vyčistenie okolia 3x3).
5. **Globálny rebríček (Leaderboards)**:
   - Integrácia Google Play Games Services na porovnávanie najvyššieho skóre s priateľmi a hráčmi z celého sveta.
6. **Štatistiky hráča (Player Statistics Dashboard)**:
   - Prehľadná obrazovka so štatistikami: celkový čas hrania, počet umiestnených blokov, najvyššie combo, priemerné skóre a obľúbené farby.
7. **Nové herné režimy (Game Modes)**:
   - Rozšírenie o *Time Attack* (časový limit na každý ťah) alebo *Advanced Grid* (väčšia mriežka 10x10 s pokročilými tvarmi).
8. **Mechanika Späť (Undo Move)**:
   - Možnosť vrátiť späť posledný ťah (napr. 1-krát za hru alebo za sledovanie reklamy/splnenie podmienky), čo zvyšuje prístupnosť pre začiatočníkov.
9. **Interaktívny tutoriál (Onboarding Guide)**:
   - Krátka animovaná nápoveda pri prvom spustení hry pre vysvetlenie mechaniky ukladania blokov a čistenia línií.
10. **Cloudové ukladanie (Cloud Save Sync)**:
    - Synchronizácia postupu a rebríčkov cez Google účet, aby hráč neprišiel o skóre pri zmene alebo reinštalácii zariadenia.
