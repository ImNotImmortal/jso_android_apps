# História Verzií a Verzovanie (Changelog)

Dokumentácia pravidiel verzovania a prehľad zmien medzi jednotlivými verziami hry **To Survive Valhalla**.

---

## 📌 Pravidlá Verzovania

* Hra používa inkrementálne verzovanie v tvare **`0.0.X`** počas raného vývoja (`0.0.1 → 0.0.2 → 0.0.3`).
* Pri vydaní alebo uzavretí novej verzie sa aktualizuje:
  1. `app/build.gradle.kts` — zvýšenie `versionCode` o `+1` a nastavenie `versionName` (napr. `"0.0.2"`).
  2. `doc/README.md` — hlavička `**Aktuálna stabilná verzia:**`.
  3. `doc/CHANGELOG.md` — presun zmien z časti **V príprave** pod príslušné číslo verzie.

---

## 🚧 `v0.0.3` *(V príprave)*

* **Architektúra NPC (`nonplayercharacters/`):** Vytvorenie doménového balíka `nonplayercharacters/` a presun všetkých nepriateľov, bossov a spawnera do `nonplayercharacters/enemies/`.
* **Nový bežný nepriateľ — Draugr Bojovník (`DraugrRaider`):**
  * Nemŕtvy vikingský nájazdník (*Classic Draugr Raider* v `DraugrRaiderRenderer`) so základnými `6 HP`, rýchlosťou `175 px/s`, polomerom `38 px`, kontaktným sekom za `2 HP` a `10 %` šancou na kritický zásah (`maxActiveCount = 15`).
* **Nový boss — Dread Jarl (`DreadJarlBoss`):**
  * 2× väčší korunovaný Draugr jarl (model *Dread Jarl* v `DreadJarlBossRenderer`) s `15×` škálovaným HP `DraugrRaider` (`90 HP` základ), rýchlosťou `175 px/s`, `10 %` critom a 3 útokmi:
    1. **Sek bradatou sekerou:** Kontaktný úder s krátkym náprahom (`0.22 s`) a malým čelným oblúkom (`2 HP`).
    2. **Náraz štítom (Shield Bash):** `0.4 s` príprava → krátky výpad dopredu (`140 px`), pri zásahu udelí `4 HP` a mierne odhodí hrdinu.
    3. **Posmrtný zúfalý švih:** Raz pri poklese pod `25 % HP` vykoná široký `360°` otočkový sek okolo seba (`6 HP`, polomer `115 px`).
* **Nový bežný nepriateľ — Draugr Lukostrelec (`DraugrBonebow`):**
  * Vyziabnutý kostlivý strelec (*Classic Draugr Bonebow* v `DraugrBonebowRenderer`) so základnými `4 HP`, rýchlosťou `155 px/s`, polomerom `34 px` a `maxActiveCount = 15`.
  * Udržiava si bojový odstup `380–520 px` a útočí na diaľku **Prekliatym šípom** (`CursedArrowProjectile`): po `0.45 s` natiahnutí tetivy vystrelí viditeľný jedovato modrý šíp (`440 px/s`) za `3.0 HP`.
* **Nový boss — Dread Huntsman (`DreadHuntsmanBoss`):**
  * 2× väčší parohami korunovaný strelecký boss (model B1 *Kostný Lovec / Dread Huntsman* v `DreadHuntsmanBossRenderer`) s `15×` škálovaným HP `DraugrBonebow` (`60 HP` základ), rýchlosťou `155 px/s`, bojovým odstupom `380–520 px` a 3 kúzlami:
    1. **Prekliaty šíp:** Priamy výstrel rýchleho prierazného šípu smerom na hráča po `0.45 s` natiahnutí tetivy (`3.0 HP`), ktorý letí do nekonečna a v celej svojej trajektórii zanecháva na `5.0 s` horiacu zem (`CursedArrowFireTrail`, `1.0 HP` každých `0.5 s` = `2.0 HP/s`).
    2. **Vejárová salva (3 šípy):** Vystrelí naraz 3 šípy v rozptyle `30°` (`-15°`, `0°`, `+15°`) za `3.0 HP` každý.
    3. **Dážď kostných šípov:** Vystrelí do vzduchu, vyznačí na zemi **3 kruhy naraz** (`polomer 110 px`) v okolí hráča (`BoneArrowRainZone`) a po `1.0 s` dopadne salva šípov za `6.0 HP`.
* **Hráč (`Player`):** Pridaná podpora plynulého odhodenia (`applyKnockback`), rešpektujúca kolízie so stenami.
* **Testovací režim a testy:** Rozšírenie `TestingLevel`, `DefaultSurvivalLevel` a `TEST SETTINGS` na symetrickú 5×2 mriežku 10 prepínačov (5 bežných nepriateľov + 5 bossov); rozšírená sada unit testov na **150 testov**.

---

## ✅ `v0.0.2` (`versionCode = 2`)

* **Nový vizuál a architektúra rendererov:** Prechod na 2D cel-shaded vektorovú grafiku s detailnými animáciami a presun rendererov priamo do doménových priečinkov (`player/`, `enemies/*/`, `equipment/active/*/`).
* **Nový bežný nepriateľ a 3 bossovia:**
  * **Tundrový zubor (`TundraAurochs`)** — základné `5 HP`, 2 s zrýchlený nájazd každých `5 s` a regenerácia `0.5 HP/s`.
  * **Skorgmör (`WalkingTreeBoss`)** — `15×` HP `WalkingTree`, `450 px` hnijúca aura, vrhanie hnijúceho dreva a nekonečné steny z chápadiel.
  * **Alfa Wild Wolf (`AlphaWildWolfBoss`)** — `15×` HP `WildWolf`, rozbeh so šípkou, zavytie svorky (`10 s` buff) a privolanie `6` extra vlkov.
  * **Jotunn Aurochs (`JotunnAurochsBoss`)** — `15×` HP `TundraAurochs`, *Aurochs Charge* (spomalenie hráča + liečenie), *Drtivý dupot* a `500 px` *Zemný otras prednými nohami*.
  * Horný Boss HP bar v HUD a červené boss XP orby (`+1 celý level` bez despawnu).
* **Modulárny systém levelov (`levels/`):**
  * Rozhranie `GameLevel`, `LevelRegistry`, `LevelSpawnRule`, `LevelEnemyModifiers`, `LevelObjective` (`Endless`, `SurviveForDuration`, `DefeatBoss`, `SurviveAndClear`) a 5-sekundová ochrana proti dvom bossom naraz.
* **Level 1 (`levels/level1/Level1.kt`):**
  * Nové tlačidlo **`LEVEL 1`** v hlavnom menu.
  * 13-minútový scenár s postupným striedaním fáz a prekryvov, 3 bossmi (čas ALEBO počet zabití + 5 s ochrana), finálnou vlnou všetkých 3 základných nepriateľov (`20 / 10 / 8`), fázou dočistenia od `13:00` (**Clean-up banner**) a novou **Victory obrazovkou**.
* **Testovací režim (`TestingLevel` & `TEST SETTINGS`):**
  * Tlačidlo **`TEST HRA`** v hlavnom menu, prepínanie všetkých 6 nepriateľov/bossov (vrátane opätovného spawnu mŕtvych bossov po potvrdení `POTVRDIŤ`) a všetkých 9 aktívnych zbraní/kúziel.
* **Hráč a vyváženie:** Pridaná základná pasívna regenerácia zdravia hráča **`0.1 HP/s`**.
* **Testy a dokumentácia:** Rozšírené unit testy (125 testov) a aktualizovaná dokumentácia vrátane `doc/levels/`.

---

## ✅ `v0.0.1` (`versionCode = 1`)

* Prvá stabilná verzia hry **To Survive Valhalla**.
* Základný 2D herný engine (`GameLoop`, `GameEngine`, `GameState`, `GameRenderer`), dotykový joystick, kamera vycentrovaná na hrdinu a procedurálna severská krajina.
* Hrdina (`Player`), zbieranie XP orbov, Level Up modal s 3 kartami vylepšení a `DamageText`.
* 9 aktívnych zbraní a kúziel: Luk, Vrhacia sekera, Meč, Plamenné sféry, Mjolnir, Padajúca sekera, Ohnivá guľa, Reťazový blesk a Thunderstrike.
* Základní nepriatelia (`WalkingTree`, `WildWolf`), škálovanie HP, relokácia a separácia.
* Zafixované rozloženie HUD (`TopHudConfig`, `BottomBarConfig`) a lokalizácia (`SYSTEM`, `SLOVAK`, `CZECH`, `ENGLISH`).
