# Nepriatelia a Generátor (Enemies & Spawner)

Dokumentácia systému generovania, pohybu, separácie a vykresľovania nepriateľov v hre **To Survive Valhalla**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/enemies/Enemy.kt`
* `com/example/tosurvivevalhalla/enemies/EnemySpawner.kt`
* `com/example/tosurvivevalhalla/enemies/walkingtree/WalkingTree.kt`
* `com/example/tosurvivevalhalla/enemies/walkingtree/WalkingTreeRenderer.kt`
* `com/example/tosurvivevalhalla/enemies/wildwolf/WildWolf.kt`
* `com/example/tosurvivevalhalla/enemies/wildwolf/WildWolfRenderer.kt`

---

## ⚙️ Správa a Generovanie Nepriateľov (`EnemySpawner`)

Generátor nepriateľov neustále dopĺňa herný svet o nových nepriateľov tak, aby bola hra napínavá, no zároveň plynulá.

### 1. Škálovanie podľa Konfigurácie (`EnemyTypeConfig`)
Každý nepriateľ si definuje svoju vlastnú konfiguráciu v podobe `EnemyTypeConfig`:
* **Fáza nábehu (Warm-up Phase):** Nepriateľ môže začať so zníženým počtom spawnov (napr. 2 kusy za vlnu pri vlkovi) po dobu `warmupDurationSeconds` (20s), kým prejde na finálny počet `targetSpawnQuantity` (5 kusov).
* **Škálovanie zdravia (HP):** Spawner dynamicky zvyšuje HP nepriateľa. Pridáva **+100% HP** za každý dosiahnutý level hráča a **+50% HP** za každých ubehnutých 40 sekúnd *od momentu, kedy sa daný nepriateľ začal spawnovať*.
* **Limit Aktívnych Kusov (`maxActiveCount`):** Vlk disponuje limitom max 15 aktívnych kusov naraz na bojisku pre vyváženú náročnosť.

### 2. Časovač a Miesto Vzniku
* Interval spawnovania definuje nepriateľ (`spawnIntervalSeconds`).
* **Miesto vzniku:** Náhodne vybraný okraj (hore, dole, vľavo, vpravo) s rezervou za viditeľným výrezom kamery.

### 3. Pohyb k Hráčovi a Relokácia (Recyklácia v nekonečnom svete)
* Nepriatelia kráčajú priamo k aktuálnej pozícii hrdinu.
* **Relokácia:** Ak hráč rýchlo beží jedným smerom a nepriateľ zostane pozadu viac ako `relocateDist` (cca 2 000 px od hráča), spawner nepriateľa zoberie a **teleportuje ho k prednému okraju kamery hráča**.
* Vďaka relokácii sa nepriatelia nekumulujú v prázdnote a pamäť zostáva stabilná.

### 4. Separácia Nepriateľov (Anti-Stacking)
Aby sa nepriatelia nezbiehali do jedného jediného bodu, v metóde `separateEnemies()` sa navzájom odtláčajú:
* Ak sa kolízne kruhy dvoch nepriateľov prekrývajú (`dist < radiusA + radiusB`), odtlačia sa od seba v smere vzájomného vektora.

---

## 📜 Zoznam Nepriateľov

* 🌲 **[WalkingTree (Chodiaci strom / pník)](walking_tree.md):** Pomalý nemŕtvy pník so základným HP 10, rýchlosťou 140 px/s a kontaktným poškodením 1 HP/s.
* 🐺 **[Wild wolf (Divoký vlk)](wild_wolf.md):** Rýchly dravý lovec so základným HP 3, rýchlosťou 210 px/s, kontaktným poškodením 2 HP/s a 10% šancou na crit.
