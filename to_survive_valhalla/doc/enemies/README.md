# Nepriatelia a Generátor (Enemies & Spawner)

Dokumentácia systému generovania, pohybu, separácie a vykresľovania nepriateľov v hre **To Survive Valhalla**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/enemies/Enemy.kt`
* `com/example/tosurvivevalhalla/enemies/EnemySpawner.kt`
* `com/example/tosurvivevalhalla/enemies/walkingtree/WalkingTree.kt`
* `com/example/tosurvivevalhalla/enemies/walkingtree/WalkingTreeRenderer.kt`
* `com/example/tosurvivevalhalla/enemies/wildwolf/WildWolf.kt`
* `com/example/tosurvivevalhalla/enemies/wildwolf/WildWolfRenderer.kt`
* `com/example/tosurvivevalhalla/enemies/aurochs/TundraAurochs.kt`
* `com/example/tosurvivevalhalla/enemies/aurochs/TundraAurochsRenderer.kt`
* `com/example/tosurvivevalhalla/enemies/walkingtreeboss/WalkingTreeBoss.kt`
* `com/example/tosurvivevalhalla/enemies/walkingtreeboss/WalkingTreeBossRenderer.kt`
* `com/example/tosurvivevalhalla/enemies/alphawildwolfboss/AlphaWildWolfBoss.kt`
* `com/example/tosurvivevalhalla/enemies/alphawildwolfboss/AlphaWildWolfBossRenderer.kt`
* `com/example/tosurvivevalhalla/enemies/jotunnaurochsboss/JotunnAurochsBoss.kt`
* `com/example/tosurvivevalhalla/enemies/jotunnaurochsboss/JotunnAurochsBossRenderer.kt`

---

## ⚙️ Správa a Generovanie Nepriateľov (`EnemySpawner`)

Generátor nepriateľov neustále dopĺňa herný svet o nových nepriateľov tak, aby bola hra napínavá, no zároveň plynulá.

### 1. Škálovanie podľa Konfigurácie (`EnemyTypeConfig`)
Každý nepriateľ si definuje svoju vlastnú konfiguráciu v podobe `EnemyTypeConfig`:
* **Fáza nábehu (Warm-up Phase):** Bežní nepriatelia (`WalkingTree`, `WildWolf`) začínajú so zníženým počtom spawnov (2 kusy za vlnu každých `0.5 s`) po dobu `warmupDurationSeconds` (`20 s`), kým prejdú na plný počet `targetSpawnQuantity` (`5` kusov).
* **Aditívne škálovanie zdravia (HP):** Spawner dynamicky zvyšuje HP nepriateľa zo základného HP (`baseHp`, vždy zaokrúhlené nadol cez `floor`):
  * **+100 % zo základného HP** za prvých **5 získaných úrovní** hráča a potom za každé ďalšie **3 úrovne** od momentu odomknutia daného typu nepriateľa.
  * **+50 % zo základného HP** za každých odohraných **80 sekúnd** od `startTimeSeconds`.
* **Odvodené HP bossov (`hpScaleSourceTypeId`, `hpScaleMultiplier`):** Bossovia odvodzujú svoje HP ako násobok aktuálneho škálovaného HP zdrojového typu nepriateľa v momente spawnu (`WalkingTreeBoss` = `15× WalkingTree`, `AlphaWildWolfBoss` = `15× WildWolf`, `JotunnAurochsBoss` = `10× TundraAurochs`).
* **Odomknutie bossov počtom zabití (`requiredKillsTypeId`, `requiredKillsCount`):** Každý boss sa spawne presne **1× za hru** po zabití `100` ks prislúchajúceho typu nepriateľa (pravidlo levelu s `bypassKillRequirement = true`, ako napr. v `TestingLevel`, túto podmienku preskakuje).
* **Limit aktívnych kusov (`maxActiveCount`) a extra spawny nad rámec:** `WalkingTree` má limit `35`, `WildWolf` limit `15` a `TundraAurochs` limit `15` aktívnych kusov naraz. Extra privolaní vlci bossa (`countsTowardSpawnLimit = false`) sa do `maxActiveCount` ani `totalSpawnedCount` **nezapočítavajú**.

### 2. Časovač a Miesto Vzniku
* Interval spawnovania definuje nepriateľ (`spawnIntervalSeconds`).
* **Miesto vzniku:** Náhodne vybraný okraj (hore, dole, vľavo, vpravo) s rezervou za viditeľným výrezom kamery.

### 3. Pohyb k Hráčovi a Relokácia (Recyklácia v nekonečnom svete)
* Nepriatelia kráčajú alebo bežia priamo k aktuálnej pozícii hrdinu (pokiaľ práve nevykonávajú špeciálny boss útok ako prípravu steny z chápadla alebo rozbeh).
* **Relokácia:** Ak hráč rýchlo beží jedným smerom a nepriateľ zostane pozadu viac ako `relocateDist` (`maxOf(screenWidth, screenHeight) * 1.25f + 200f`), spawner ho presunie späť k okraju výhľadu hráča.

### 4. Separácia Nepriateľov (Anti-Stacking)
Aby sa nepriatelia nezbiehali do jedného bodu, v metóde `separateEnemies()` sa navzájom odtláčajú:
* Ak sa kolízne kruhy dvoch nepriateľov prekrývajú (`dist < radiusA + radiusB`), odtlačia sa od seba v smere vzájomného vektora (bossovia majú výrazne vyššiu váhu `0.15` vs `0.85`, takže ich bežní nepriatelia neodtláčajú).

---

## 📜 Zoznam Nepriateľov a Bossov

* 🌲 **[WalkingTree (Chodiaci strom / pník)](walking_tree.md):** Pomalý nemŕtvy pník so základným HP `2`, rýchlosťou `140 px/s`, kontaktným poškodením `1 HP/útok` a limitom `35` aktívnych kusov.
* 🐺 **[Wild wolf (Divoký vlk – Besný lovec)](wild_wolf.md):** Rýchly dravý lovec so základným HP `3`, rýchlosťou `210 px/s`, kontaktným poškodením `2 HP/útok`, `10 %` šancou na crit a limitom `15` aktívnych kusov.
* 🐃 **[Tundrový zubor (Tundra Aurochs)](tundra_aurochs.md):** Odolný praveký zubor so základným HP `20`, rýchlosťou `180 px/s` (každých `5 s` na `2 s` zrýchli na `220 px/s`), regeneráciou `0.5 HP/s`, kontaktným poškodením `2 HP/s` a limitom `15` aktívnych kusov.
* 🌳 **[Skorgmör (Walking Tree Boss)](walking_tree_boss.md):** 2,5× väčší boss s `15×` škálovaným HP `WalkingTree`, `450 px` hnijúcou aurou, vrhaním hnijúceho dreva a nekonečnými stenami z chápadiel (spawne sa po 100 zabitiach `WalkingTree`).
* 🩸 **[Alfa Wild Wolf (Boss – Krvavý tesák)](alpha_wild_wolf_boss.md):** 2× väčší zjazvený alfa vlk s rýchlosťou `260 px/s`, `40 %` šancou na crit, `15×` škálovaným HP `WildWolf` a 3 špeciálnymi útokmi: rozbeh so šípkou (`10 dmg`), zavytie svorky (`10 s` buff každých `-25 % HP`) a privolanie `6` extra vlkov nad rámec limitu (pri `70 %` a `45 % HP`). Spawne sa po 100 zabitiach `WildWolf`.
* 👑 **[Jotunn Aurochs (Boss – Kráľ Tundry)](jotunn_aurochs_boss.md):** 2× väčší kráľovský zubor s `10×` škálovaným HP `TundraAurochs`, kontaktným poškodením `5 HP/s`, regeneráciou `0.5 HP/s` a 3 HP-prahovými útokmi: *Aurochs Charge* (`75/50/25 %` HP — `10 dmg`, spomalenie o `50 px/s` na `3 s`, liečenie `+5 % maxHp`), *Drtivý dupot* (`90/60/40 %` HP — pauza `1 s`, vlny `130 px` a `200 px` po `5 HP`) a *Zemný otras prednými nohami* (`95/50/20 %` HP — `500 px`, `10 HP`). Spawne sa po 100 zabitiach `TundraAurochs`.
