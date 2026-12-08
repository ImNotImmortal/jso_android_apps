# Level 1

Dokumentácia prvého plnohodnotného 13-minútového levelu v hre **To Survive Valhalla**.

Súbor v kóde: `com/example/tosurvivevalhalla/levels/level1/Level1.kt`

---

## 📋 Základné Nastavenia Levelu

| Vlastnosť | Hodnota |
| :--- | :--- |
| **ID / Názov** | `level_1` / `Level 1` |
| **Spustenie** | Hlavné menu → tlačidlo **`LEVEL 1`** (`GameEngine.startLevel1()`) |
| **Bióm** | `SCANDINAVIAN_MEADOW_FOREST` |
| **Štartovacia zbraň** | Luk (`UpgradeType.BOW_UPGRADE`) |
| **Modifikátory nepriateľov** | Štandardné (`1.0×` všetky multiplikátory) |
| **Ochrana proti dvom bossom** | Aktívna (`allowMultipleBossesSimultaneously = false`, odstup **`5.0 s`** po smrti predchádzajúceho bossa) |
| **Cieľ levelu** | `LevelObjective.SurviveAndClear(780f)` — spawny končia v **`13:00`**, výhra po zabití všetkých zvyšných nepriateľov |

---

## ⏱️ Časová Os a Fázy Levelu

| Fáza | Spustenie / Ukončenie | Aktívni nepriatelia | Interval | Kusov / vlna | Max na mape |
| :--- | :--- | :--- | :---: | :---: | :---: |
| **Fáza 1** | `0:00` – `2:30` (alebo smrť Boss 1) | **WalkingTree** | `1.0 s` | `2 → 4` (`20 s` warm-up) | `28` |
| **Fáza 2** | `2:30` (`150 s`) – smrť Boss 1 | **WalkingTree**<br>**WildWolf** (prekryv) | `0.8 s`<br>`2.2 s` | `4`<br>`2` | `25`<br>`6` |
| **Boss 1** | **`4:00` (`240 s`)** ALEBO **`100`** zabitých `WalkingTree` | **Skorgmör (`WalkingTreeBoss`)** | okamžite | `1` | `1` |
| **Fáza 3** | Po smrti Boss 1 – `6:30` (`390 s`) | *WalkingTree STOP*<br>**WildWolf** (naplno) | `0.9 s` | `3` | `15` |
| **Fáza 4** | `6:30` (`390 s`, po smrti Boss 1) – smrť Boss 2 | **WildWolf**<br>**TundraAurochs** (prekryv) | `1.0 s`<br>`2.5 s` | `3`<br>`2` | `14`<br>`5` |
| **Boss 2** | **`7:30` (`450 s`)** ALEBO **`80`** zabitých `WildWolf`<br>*(najskôr `5.0 s` po smrti Boss 1)* | **Alfa Wild Wolf (`AlphaWildWolfBoss`)** | okamžite | `1` | `1` |
| **Fáza 5** | Po smrti Boss 2 – smrť Boss 3 | *WildWolf STOP*<br>**TundraAurochs** (naplno) | `1.1 s` | `3` | `15` |
| **Boss 3** | **`10:30` (`630 s`)** ALEBO **`60`** zabitých `TundraAurochs`<br>*(najskôr `5.0 s` po smrti Boss 2)* | **Jotunn Aurochs (`JotunnAurochsBoss`)** | okamžite | `1` | `1` |
| **Fáza 6 (Finálna vlna)** | Po smrti Boss 3 – `13:00` (`780 s`) | **WalkingTree**<br>**WildWolf**<br>**TundraAurochs** | `0.9 s`<br>`1.3 s`<br>`1.8 s` | `3`<br>`2`<br>`2` | `20`<br>`10`<br>`8` *(spolu `38`)* |
| **Clean-up** | Od **`13:00` (`780 s`)** | Žiadne nové spawny — dočistenie zvyšku | — | — | zostávajúci |

---

## 🛡️ Kľúčové Mechaniky Levelu 1

1. **Plynulé spawnovanie počas súbojov s bossmi:** Počas súbojov s bossmi pokračujú spawny bežných nepriateľov v normálnom tempe danej fázy.
2. **Ochrana proti dvom bossom naraz (`5.0 s`):** Ak hráč zabije predchádzajúceho bossa neskoro (napr. až po záložnom čase ďalšieho bossa), nasledujúci boss sa nikdy nespawne počas života aktuálneho bossa — príde až po jeho smrti s minimálnym `5.0 s` odstupom na vydýchnutie.
3. **Plynulé škálovanie HP naprieč fázami:** Ak sa ten istý druh nepriateľa objaví vo viacerých fázach (napr. `WalkingTree` vo Fáze 1, 2 a 6), `EnemySpawner` pre neho zdieľa počiatočný čas a level odomknutia podľa `typeId`, takže jeho HP sa pri prechode fáz neresetuje.
4. **Fáza dočistenia (Clean-up) a Victory obrazovka:**
   * Od `13:00` (`780 s`) sa spawnovanie úplne zastaví a pod horným HUD (alebo pod boss HP lištou) sa zobrazí žltý banner s počtom zvyšných živých nepriateľov (`CLEANUP_BANNER`).
   * Akonáhle na bojisku nezostane žiadny živý nepriateľ, hra sa zastaví (`isLevelCompleted = true`, `isPaused = true`) a zobrazí sa **Victory** obrazovka s dosiahnutým časom, úrovňou a tlačidlami **`ZNOVA HRAŤ`** a **`HLAVNÉ MENU`**.
