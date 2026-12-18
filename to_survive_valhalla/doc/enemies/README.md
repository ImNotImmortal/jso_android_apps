# Nehráčske Postavy — Nepriatelia a Generátor (NPC / Enemies & Spawner)

Dokumentácia systému generovania, pohybu, separácie a vykresľovania nepriateľov a bossov v doméne nehráčskych postáv (`nonplayercharacters/enemies/`) v hre **To Survive Valhalla**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/Enemy.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/EnemyBaseConfig.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/EnemySpawner.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/walkingtree/WalkingTree.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/walkingtree/WalkingTreeRenderer.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/wildwolf/WildWolf.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/wildwolf/WildWolfRenderer.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/aurochs/TundraAurochs.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/aurochs/TundraAurochsRenderer.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/draugrraider/DraugrRaider.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/draugrraider/DraugrRaiderRenderer.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/draugrbonebow/DraugrBonebow.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/draugrbonebow/CursedArrowProjectile.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/draugrbonebow/CursedArrowFireTrail.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/draugrbonebow/DraugrBonebowRenderer.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/runestoneconstruct/RunestoneConstruct.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/runestoneconstruct/RunestoneConstructRenderer.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/walkingtreeboss/WalkingTreeBoss.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/walkingtreeboss/WalkingTreeBossRenderer.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/alphawildwolfboss/AlphaWildWolfBoss.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/alphawildwolfboss/AlphaWildWolfBossRenderer.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/jotunnaurochsboss/JotunnAurochsBoss.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/jotunnaurochsboss/JotunnAurochsBossRenderer.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/dreadjarlboss/DreadJarlBoss.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/dreadjarlboss/DreadJarlBossRenderer.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/dreadhuntsmanboss/DreadHuntsmanBoss.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/dreadhuntsmanboss/BoneArrowRainZone.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/dreadhuntsmanboss/DreadHuntsmanBossRenderer.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/runarokboss/RunarokBoss.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/runarokboss/SeismicRingWave.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/runarokboss/RunestoneMine.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/runarokboss/RunarokBossRenderer.kt`

---

## ⚙️ Správa a Generovanie Nepriateľov (`EnemySpawner`)

Generátor nepriateľov neustále dopĺňa herný svet o nových nepriateľov tak, aby bola hra napínavá, no zároveň plynulá.

### 1. Škálovanie a Riadenie podľa Levelu (`EnemyTypeConfig` & `LevelSpawnRule`)
Každý nepriateľ definuje svoju základnú konfiguráciu v `EnemyTypeConfig`, ktorú môžu jednotlivé levely (napr. [Level 1](../levels/level1.md) alebo [TestingLevel](../levels/README.md)) upraviť alebo rozdeliť do fáz cez `LevelSpawnRule` a `LevelEnemyModifiers`:
* **Fáza nábehu (Warm-up Phase):** V základnom `Config` začínajú všetci šiesti bežní nepriatelia (`WalkingTree`, `WildWolf`, `TundraAurochs`, `DraugrRaider`, `DraugrBonebow`, `RunestoneConstruct`) so zníženým počtom spawnov (`2 ks` za vlnu každých `0.5 s`) po dobu `warmupDurationSeconds` (`20 s`), kým prejdú na plný počet `targetSpawnQuantity` (`5 ks`). Jednotlivé levely si tieto parametre upravujú podľa fáz.
* **Aditívne škálovanie zdravia (HP):** Spawner dynamicky zvyšuje HP nepriateľa zo základného HP (`baseHp`, vždy zaokrúhlené nadol cez `floor`):
  * **+100 % zo základného HP** za prvých **5 získaných úrovní** hráča a potom za každé ďalšie **3 úrovne** od momentu odomknutia daného typu nepriateľa.
  * **+50 % zo základného HP** za každých odohraných **80 sekúnd** od prvého odomknutia daného `typeId` (pri viacfázových leveloch ako `Level 1` sa čas aj level odomknutia zdieľajú cez `firstStartTimeByType` a `unlockPlayerLevelByType`, takže HP rastie plynulo naprieč fázami).
* **Odvodené HP bossov (`hpScaleSourceTypeId`, `hpScaleMultiplier`):** Bossovia odvodzujú svoje HP ako násobok aktuálneho škálovaného HP zdrojového typu nepriateľa v momente spawnu (`WalkingTreeBoss` = `30× WalkingTree`, `AlphaWildWolfBoss` = `30× WildWolf`, `JotunnAurochsBoss` = `28× TundraAurochs`, `DreadJarlBoss` = `28× DraugrRaider`, `DreadHuntsmanBoss` = `28× DraugrBonebow`, `RunarokBoss` = `20× RunestoneConstruct`).
* **Odomknutie bossov a ochrana proti dvom bossom naraz:**
  * V základnej konfigurácii sa každý boss spawne presne **1× za hru** po zabití `100` ks prislúchajúceho typu nepriateľa.
  * V [Level 1](../levels/level1.md) majú bossovia hybridnú podmienku (**počet zabití ALEBO záložný čas** `orStartAtTimeSeconds`) a **ochranu proti dvom bossom naraz** (`allowMultipleBossesSimultaneously = false`, `bossCooldownAfterDeathSeconds = 5.0f`): ďalší boss sa nespawne, kým iný boss žije, a čaká minimálne `5.0 s` po smrti predchádzajúceho bossa.
  * V `TestingLevel` je `bypassKillRequirement = true` aj `allowMultipleBossesSimultaneously = true`; navyše po kliknutí na **POTVRDIŤ** v `TEST SETTINGS` (`refreshEnabledTestBossSpawns()`) sa každý zapnutý boss, ktorý už medzitým zomrel, znova spawne.
* **Zastavenie spawnovania pri cieli `SurviveAndClear`:** Ak aktívny level používa cieľ `LevelObjective.SurviveAndClear` (v `Level 1` v `13:00` = `780 s`), spawner od tohto času zastaví generovanie všetkých nových nepriateľov (začína Clean-up fáza).
* **Limit aktívnych kusov (`maxActiveCount`) a extra spawny nad rámec:** Základné limity sú `WalkingTree = 35`, `WildWolf = 15`, `TundraAurochs = 15`, `DraugrRaider = 15`, `DraugrBonebow = 15`, `RunestoneConstruct = 15` (v `Level 1` prispôsobené podľa fáz, vo finálnej vlne `20 / 10 / 8`). Extra privolaní vlci bossa (`countsTowardSpawnLimit = false`) sa do `maxActiveCount` ani `totalSpawnedCount` **nezapočítavajú**.

### 2. Časovač a Miesto Vzniku
* Interval spawnovania definuje nepriateľ (`spawnIntervalSeconds`) prípadne `LevelSpawnRule` a multiplikátor levelu (`spawnIntervalMultiplier`).
* **Miesto vzniku:** Náhodne vybraný okraj (hore, dole, vľavo, vpravo) s rezervou za viditeľným výrezom kamery.

### 3. Pohyb k Hráčovi a Relokácia (Recyklácia v nekonečnom svete)
* Nepriatelia kráčajú alebo bežia priamo k aktuálnej pozícii hrdinu (pokiaľ práve nevykonávajú špeciálny boss útok ako prípravu steny z chápadla, rozbeh, dupot alebo vzopnutie).
* **Relokácia:** Ak hráč rýchlo beží jedným smerom a nepriateľ zostane pozadu viac ako `relocateDist` (`maxOf(screenWidth, screenHeight) * 1.25f + 200f`), spawner ho presunie späť k okraju výhľadu hráča.

### 4. Separácia Nepriateľov (Anti-Stacking)
Aby sa nepriatelia nezbiehali do jedného bodu, v metóde `separateEnemies()` sa navzájom odtláčajú:
* Ak sa kolízne kruhy dvoch nepriateľov prekrývajú (`dist < radiusA + radiusB`), odtlačia sa od seba v smere vzájomného vektora (bossovia majú výrazne vyššiu váhu `0.15` vs `0.85`, takže ich bežní nepriatelia neodtláčajú).

---

## 📜 Zoznam Nepriateľov a Bossov

* 🌲 **[WalkingTree (Chodiaci strom / pník)](walking_tree.md):** Pomalý nemŕtvy pník so základným HP `3`, rýchlosťou `140 px/s`, kontaktným poškodením `1 HP/útok` a limitom `35` aktívnych kusov.
* 🐺 **[Wild wolf (Divoký vlk – Besný lovec)](wild_wolf.md):** Rýchly dravý lovec so základným HP `4`, rýchlosťou `210 px/s`, kontaktným poškodením `2 HP/útok`, `10 %` šancou na crit a limitom `15` aktívnych kusov.
* 🐃 **[Tundrový zubor (Tundra Aurochs)](tundra_aurochs.md):** Odolný praveký zubor so základným HP `7`, rýchlosťou `180 px/s` (každých `5 s` na `2 s` zrýchli na `220 px/s`), regeneráciou `0.5 HP/s`, kontaktným poškodením `2 HP/s` a limitom `15` aktívnych kusov.
* 🪓 **[Draugr Bojovník (Draugr Raider)](draugr_raider.md):** Nemŕtvy vikingský nájazdník s prasknutým štítom a zhrdzavenou bradatou sekerou, so základným HP `8`, rýchlosťou `175 px/s`, polomerom `38 px`, kontaktným poškodením `2 HP/útok`, `10 %` šancou na crit a limitom `15` aktívnych kusov.
* 🏹 **[Draugr Lukostrelec (Draugr Bonebow)](draugr_bonebow.md):** Vyziabnutý kostlivý strelec s rohovým lukom, základným HP `5`, rýchlosťou `155 px/s`, polomerom `34 px` a limitom `15` aktívnych kusov. Udržiava si odstup `380–520 px` a po `0.45 s` natiahnutí tetivy vystrelí *Prekliaty šíp* za `3.0 HP` (`440 px/s`).
* 🪨 **[Runový Golem (Runestone Construct)](runestone_construct.md):** Obrovské zoskupenie vznášajúcich sa machových žulových blokov držaných modrým runovým jadrom so základným HP `16`, rýchlosťou `95 px/s`, polomerom `50 px`, ťažkým úderom kamennou päsťou (`5 HP` / `1.5 s`) a limitom `15` aktívnych kusov.
* 🌳 **[Skorgmör (Walking Tree Boss)](walking_tree_boss.md):** 2,5× väčší boss s `30×` škálovaným HP `WalkingTree` (`90 HP` základ), `450 px` hnijúcou aurou, vrhaním hnijúceho dreva a nekonečnými stenami z chápadiel (spawne sa po 100 zabitiach `WalkingTree`).
* 🩸 **[Alfa Wild Wolf (Boss – Krvavý tesák)](alpha_wild_wolf_boss.md):** 2× väčší zjazvený alfa vlk s rýchlosťou `260 px/s`, `40 %` šancou na crit, `30×` škálovaným HP `WildWolf` (`120 HP` základ) a 3 špeciálnymi útokmi: rozbeh so šípkou (`10 dmg`), zavytie svorky (`10 s` buff každých `-25 % HP`) a privolanie `6` extra vlkov nad rámec limitu (pri `70 %` a `45 % HP`). Spawne sa po 100 zabitiach `WildWolf`.
* 👑 **[Jotunn Aurochs (Boss – Kráľ Tundry)](jotunn_aurochs_boss.md):** 2× väčší kráľovský zubor s `28×` škálovaným HP `TundraAurochs` (`196 HP` základ), kontaktným poškodením `5 HP/s`, regeneráciou `0.5 HP/s` a 3 HP-prahovými útokmi: *Aurochs Charge* (`75/50/25 %` HP — `10 dmg`, spomalenie o `50 px/s` na `3 s`, liečenie `+5 % maxHp`), *Drtivý dupot* (`90/60/40 %` HP — pauza `1 s`, vlny `130 px` a `200 px` po `5 HP`) a *Zemný otras prednými nohami* (`95/50/20 %` HP — `500 px`, `10 HP`). Spawne sa po 100 zabitiach `TundraAurochs`.
* ⚔️ **[Dread Jarl (Boss – Mŕtvy Jarl)](dread_jarl_boss.md):** 2× väčší korunovaný Draugr jarl s `28×` škálovaným HP `DraugrRaider` (`224 HP` základ), rýchlosťou `175 px/s`, `10 %` critom a 3 útokmi: *Sek bradatou sekerou* (`2 HP` oblúk pred sebou po krátkom náprahu), *Náraz štítom / Shield Bash* (`0.4 s` príprava → `140 px` výpad, `4 HP` + odhodenie hrdinu) a *Posmrtný zúfalý švih* (raz pri poklese pod `25 % HP`, `360°` otočkový sek za `6 HP` v polomere `115 px`). Spawne sa po 100 zabitiach `DraugrRaider`.
* 🎯 **[Dread Huntsman (Boss – Kostný Lovec)](dread_huntsman_boss.md):** 2× väčší parohami korunovaný strelecký boss s `28×` škálovaným HP `DraugrBonebow` (`140 HP` základ), rýchlosťou `155 px/s`, bojovým odstupom `380–520 px` a 3 kúzlami: *Prekliaty šíp* (`0.45 s` natiahnutie → nekonečný prierazný šíp za `3 HP` + `5 s` horiaca zem za `2 HP/s`), *Vejárová salva* (`3` šípy v `30°` rozptyle po `3 HP`) a *Dážď kostných šípov* (`3` kruhy po `110 px` naraz v okolí hráča, `1.0 s` varovanie → `6 HP`). Spawne sa po 100 zabitiach `DraugrBonebow`.
* 🔷 **[Runarok (Boss – Prastarý Runový Titán)](runarok_boss.md):** 2× väčší korunovaný runový titán (model B1 *Ancient Runestone Titan*) s `20×` škálovaným HP `RunestoneConstruct` (`320 HP` základ), rýchlosťou `95 px/s`, polomerom `100 px` a 3 útokmi: *Rotujúce runové lúče* (zastavenie `3.0 s`, `2` protiľahlé modré lúče dĺžky `340 px`, `3 HP / 0.4 s`), *Seizmický kruh* (úder päsťami → expandujúci prstenec `80 → 360 px`, `5 HP`) a *Runová mína* (kamenný znak uložený na zemi `10.0 s`, výbuch po `10.0 s` alebo pri stúpení hráča, polomer `100 px`, `6 HP` hráčovi aj nepriateľom; pri `≤ 50 % HP` položí `3` míny naraz). Spawne sa po 100 zabitiach `RunestoneConstruct`.
