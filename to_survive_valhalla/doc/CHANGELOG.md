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
* **Nový bežný nepriateľ — Runový Golem (`RunestoneConstruct`):**
  * Ťažký obrnený konštrukt z levitujúcich machových žulových blokov a modrého runového jadra (*Classic Runestone Construct* v `RunestoneConstructRenderer`) so základnými `24 HP`, rýchlosťou `95 px/s`, polomerom `50 px`, ťažkým úderom kamennou päsťou (`5.0 HP` každých `1.5 s`) a limitom `maxActiveCount = 15`.
* **Nový boss — Runarok (`RunarokBoss`):**
  * 2× väčší prastarý runový titán (model B1 *Ancient Runestone Titan* v `RunarokBossRenderer`) s `15×` škálovaným HP `RunestoneConstruct` (`360 HP` základ), rýchlosťou `95 px/s`, polomerom `100 px`, `4` orbitujúcimi mini obeliskami a 3 útokmi:
    1. **Rotujúce runové lúče:** Zastaví sa na `3.0 s` a vysiela `2` protiľahlé modré energetické lúče (`dĺžka 340 px`), ktoré sa pomaly otáčajú okolo golema (`3.0 HP / 0.4 s`).
    2. **Seizmický kruh:** Udrie päsťami do zeme a vytvorí expandujúci prstenec energie (`SeismicRingWave`, polomer `80 → 360 px`, `5.0 HP`), ktorý sa šíri von.
    3. **Runová mína:** Položí na zem svietiaci kamenný znak (`RunestoneMine`), ktorý zostane uložený `10.0 s` a vybuchne po `10.0 s` alebo pri stúpení hráča (`polomer 100 px`, `6.0 HP` hráčovi aj nepriateľom v dosahu); pri `≤ 50 % HP` bossa položí naraz **3 míny**.
* **Nový systém vylepšení útokov (max 7×, 3 zlepšenia na kartu):**
  * Každý z 9 aktívnych útokov hráča je možné vylepšiť maximálne **7-krát** (`MAX_WEAPON_UPGRADES = 7`, odznaky `(%d/7)` v EN/SK/CS).
  * Každá karta vylepšenia odomknutej zbrane (`WeaponUpgradeBundleBuilder`) aplikuje **3 zlepšenia naraz**: 1. vždy poškodenie `+1` až `+3` HP, 2. náhodné zo všetkých dostupných atribútov vrátane poškodenia (`+1` až `+3` HP) a 3. vždy iné ako poškodenie (poškodenie teda max 2× za kartu, pri rešpektovaní limitov atribútov).
  * V jednej Level Up ponuke sa tá istá zbraň môže objaviť aj viackrát s garantovane odlišnými kombináciami (`bundleSignature`); `ModalRenderer` zalamuje odrážky (`\n`) na samostatné riadky.
* **Vyváženie hráča, HP nepriateľov a bossov (Variant A):**
  * **Hráč a štart:** Zvýšená pasívna regenerácia na `0.25 HP/s` (`15 HP/min`), okamžité vyliečenie **`+25 HP`** po zabití ľubovoľného bossa (`GameState.BOSS_KILL_HEAL_AMOUNT`), oneskorenie prvého kontaktného zásahu nepriateľa `initialAttackDelay = 0.25 s` a základné poškodenie Luku (`Bow`) zvýšené z `1` na **`2 HP`**.
  * **3 tiery základného HP nepriateľov:** `WalkingTree = 3`, `WildWolf = 4`, `DraugrBonebow = 5`, `TundraAurochs = 7`, `DraugrRaider = 8`, `RunestoneConstruct = 16`.
  * **HP násobky bossov:** `Skorgmör = 30×` (`90` základ), `Alfa Wild Wolf = 30×` (`120`), `Dread Huntsman = 28×` (`140`), `Jotunn Aurochs = 28×` (`196`), `Dread Jarl = 28×` (`224`), `Runarok = 20×` (`320`).
* **Hráč (`Player`):** Pridaná podpora plynulého odhodenia (`applyKnockback`), rešpektujúca kolízie so stenami.
* **Testovací režim (`TEST INFO`) a testy:**
  * Pridané nové tlačidlo **`TEST INFO`** do pauzového modalu v testovacom leveli (`TestingLevel`), ktoré zobrazuje aktuálne škálované aj živé HP a poškodenia všetkých 12 nepriateľov/bossov, stav hráča (`HP`, regenerácia, level, čas) a aktuálne štatistiky všetkých 9 útokov hráča (`TestInfoProvider`).
  * Rozšírenie `TestingLevel`, `DefaultSurvivalLevel` a `TEST SETTINGS` na symetrickú mriežku 12 prepínačov (6 bežných nepriateľov + 6 bossov); rozšírená sada unit testov na **169 testov**.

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
