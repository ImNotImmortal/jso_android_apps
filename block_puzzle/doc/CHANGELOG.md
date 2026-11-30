# Seznam Zmien / Changelog - Block Puzzle

## [1.2.0-dev] - Vývojová verzia (In Development)

### Pridané vlastnosti a Funkcionalita
- **Combo Násobič Skóre s 5-sekundovým Odpočtom (`ComboTimerBadge`)**:
  - Pri každom vyčistení riadku alebo stĺpca sa aktivuje alebo zvýši násobič skóre (`2x`, `3x`, `4x`...).
  - Všetky pripočítané body za vyčistenie sú násobené aktuálnym násobičom.
  - Pod kartami skóre sa zobrazí elegantný 5-sekundový odpočet s kruhovým indikátorom (`CircularProgressIndicator`), ktorý zobrazuje zostávajúci čas v sekundách a aktuálny násobič.
  - Každé ďalšie vyčistenie línie v priebehu 5 sekúnd zvýši násobič a obnoví časovač znova na plných 5,0 sekúnd.
  - Ak časovač vyprší bez vyčistenia línie, násobič sa zresetuje na `1x` a odpočet sa skryje.

## [1.1.0-dev] - Vydaná verzia (Released) - 2025-02-23

### Pridané vlastnosti a Funkcionalita
- **Hlavné Menu Hry (`MainMenuScreen`)**:
  - Usporiadanie tlačidiel **vedľa seba** v jednom rade: **Nová hra** vľavo, **Pokračovať** vpravo.
  - Logo a karta s najvyšším skóre umiestnené priamo v strede nad tlačidlami.
  - Tlačidlo **Ukončiť / Exit** (vyplnené červenou farbou) umiestnené úplne dole v hlavnom menu pre zatvorenie aplikácie (`finish()`).
  - Tlačidlo „Pokračovať“ sa zobrazuje podmienene iba vtedy, ak existuje uložená rozohraná hra.
  - Tlačidlo Domov / Späť v hlavičke hracej plochy a v Game Over dialógu pre návrat do hlavného menu.
- **Lokalizácia a Jazyková podpora (System Locale)**:
  - Všetky texty rozhrania (vrátane Game Over správy) boli vyčlenené do Android retazcových zdrojov (`res/values/strings.xml` pre angličtinu a `res/values-sk/strings.xml` pre slovenčinu).
  - Aplikácia sa automaticky prispôsobuje systémovému jazyku zariadenia.
- **Ikona aplikácie (App Launcher Icon)**:
  - Nastavená oficiálna adaptívna ikona na základe zvoleného Návrhu 1 („Neon Grid & Tetromino“) s tmavým pozadím `#12121E` a farebnými zaoblenými blokmi.
- **Efekt otrasu obrazovky (Screen Shake / Explosion Effect)**:
  - Pridaná animácia otrasu len pre hraciu plochu a dok pri každom úspešnom odstránení riadku alebo stĺpca.
- **Plávajúca animácia prirátaných bodov (Floating Score Popup)**:
  - Pri vyčistení línií sa vedľa celkového skóre (štartujúc odspodu karty skóre) zobrazí animovaný prírastok bodov (napr. `+24`), ktorý sa mierne nakláňa (rotácia) a plynule mizne smerom nahor.
- **Upravený bodovací systém**:
  - Základné skóre za jeden vyčistený riadok alebo stĺpec je **24 bodov**, s proporcionálnym škálovaním pre viaceré línie naraz (komba).
- **Adaptívna veľkosť blokov v doku**:
  - Väčšie bloky (napr. 5x1 vertikálna čiara) sa automaticky zmenšujú v náhľade doku (`useAdaptiveSize = true`), zatiaľ čo pri ťahaní a na hracej ploche majú plnú veľkosť.

## [1.0.0] - Stable Baseline (Stabilná Verzia) - 2025-02-23

### Pridané vlastnosti a Funkcionalita
- **Herný Engine a Mriežka 8x8**:
  - Implementácia mriežky 8x8 pre ukladanie polyomino blokov.
  - Automatická detekcia a čistenie kompletne zaplnených riadkov a stĺpcov so skórovaním.
  - Detekcia stavu *Game Over* v momente, keď nie je možné umiestniť žiadny zo zostávajúcich blokov.
- **Gestá a Dotykové ovládanie (Touch & Drag UX)**:
  - Okamžité uchopenie dielika pri priložení prsta (`awaitFirstDown`) bez nutnosti spúšťacieho posunu (0ms latency).
  - Skrytie vybraného dielika v doku počas ťahania a plynulý plávajúci náhľad (`graphicsLayer`).
  - Umiestnenie neviditeľnej východiskovej línie (`baselineY`) priamo na spodnom okraji hracej plochy (`bounds.bottom`).
  - Smerovo citlivé sledovanie hrán pri ťahaní:
    - Pohyb nahor sleduje hornú hrana (`renderY`).
    - Pohyb nadol sleduje spodnú hranu (`renderY + pieceHeightPx`).
  - Aplikovaný jemný offset `+ 1.5f * cellSizePx` pre dokonalé vertikálne zrovnanie náhľadu s ťahaným objektom.
  - Automatický návrat dielika do doku pri uvoľnení prsta mimo hracej plochy.
- **Trvalé ukladanie stavu (Game Storage)**:
  - Ukladanie a načítavanie aktuálneho stavu hracieho poľa, dostupných blokov, skóre a najvyššieho skóre (`highScore`) cez `SharedPreferences`.
- **UI a Vizuál**:
  - Tmavá estetická téma v štýle Material 3.
  - Haptická odozva pri uchopení, presune po mriežke a umiestnení bloku.
  - Reštart dialóg pre novú hru a Game Over dialog.
