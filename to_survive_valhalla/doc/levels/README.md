# Systém Levelov (Levels)

Dokumentácia modulárnej architektúry herných levelov, pravidiel spawnovania, ochrany proti viacerým bossom naraz, cieľov víťazstva a testovacieho režimu v hre **To Survive Valhalla**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/levels/GameLevel.kt`
* `com/example/tosurvivevalhalla/levels/LevelRegistry.kt`
* `com/example/tosurvivevalhalla/levels/level1/Level1.kt`
* `com/example/tosurvivevalhalla/levels/testing/TestingLevel.kt`
* `com/example/tosurvivevalhalla/levels/defaultsurvival/DefaultSurvivalLevel.kt`

---

## 🏛️ Architektúra Levelov (`GameLevel` & `LevelRegistry`)

Každý level žije vo vlastnom podpriečinku v balíku `levels/` a implementuje rozhranie `GameLevel`. Centrálnym katalógom všetkých levelov je `LevelRegistry`.

### Hlavné súčasti rozhrania `GameLevel`

| Vlastnosť | Popis |
| :--- | :--- |
| **`id`, `name`, `description`** | Identifikátor, názov a stručný popis levelu. |
| **`biome` (`LevelBiome`)** | Vizuálny bióm mapy (aktuálne `SCANDINAVIAN_MEADOW_FOREST`). |
| **`objective` (`LevelObjective`)** | Podmienka splnenia levelu (viď nižšie). |
| **`enemyModifiers` (`LevelEnemyModifiers`)** | Prednastavené multiplikátory HP, poškodenia, rýchlosti, intervalu spawnu a škálovania nepriateľov pre daný level. |
| **`startingWeapons`** | Zoznam štartovacích zbraní hráča (predvolene `UpgradeType.BOW_UPGRADE` — Luk). |
| **`spawnRules` (`List<LevelSpawnRule>`)** | Zoznam pravidiel spawnovania bežných nepriateľov, prekryvov, fázových prechodov a bossov. |
| **`allowMultipleBossesSimultaneously`** | Ak je `false` (predvolené pre bežné levely), ďalší boss sa nespawne, kým je na bojisku iný živý boss. |
| **`bossCooldownAfterDeathSeconds`** | Minimálny časový odstup po smrti bossa pred spawnom ďalšieho bossa (predvolene `5.0 s`). |
| **`supportsTestSettings` / `useManualSpawnFilter`** | Určuje, či je v pauze dostupný modal **TEST SETTINGS** s manuálnym filtrovaním spawnov (zapnuté v `TestingLevel`). |

---

## 🎯 Podmienky Víťazstva (`LevelObjective`)

* **`Endless`:** Nekonečný survival režim bez automatického ukončenia (`TestingLevel`, `DefaultSurvivalLevel`).
* **`SurviveForDuration(targetDurationSeconds)`:** Level sa splní po prežití určeného času.
* **`DefeatBoss(bossTypeId, requiredCount)`:** Level sa splní po porazení určeného počtu konkrétneho bossa.
* **`SurviveAndClear(spawnStopTimeSeconds)`:** Použité v **[Level 1](level1.md)** (`780 s` = `13:00`). Po dosiahnutí času sa zastaví všetko nové spawnovanie, spustí sa fáza dočistenia (**Clean-up**, zobrazí sa banner so zvyšným počtom nepriateľov) a po zabití posledného nepriateľa sa zobrazí **Victory** obrazovka (`isLevelCompleted = true`, `isPaused = true`).

---

## 🌊 Pravidlá Spawnovania (`LevelSpawnRule`)

Každé pravidlo v `spawnRules` obaľuje `EnemyTypeConfig` a pridáva levelové riadenie fáz:

* **`enabledByDefault` / `bypassKillRequirement`:** Predvolená aktivácia pravidla a prípadné obídenie požiadavky na počet zabití (využíva `TestingLevel`).
* **`startAfterDefeatedTypeId` / `delayAfterDefeatedSeconds`:** Spustí pravidlo až po porazení vybraného typu nepriateľa/bossa (prípadne s odstupom, napr. `5.0 s`).
* **`stopAfterDefeatedTypeId`:** Definitívne zastaví danú vlnu hneď po smrti určeného bossa.
* **`orStartAtTimeSeconds`:** Hybridný spúšťač (napr. pre bossov v `Level 1` — boss sa spawne pri dosiahnutí požadovaného počtu zabití **ALEBO** v záložnom čase, podľa toho, čo nastane skôr).

---

## 🗺️ Dostupné Levely v Hre

1. 🌲 **[Level 1 (`levels/level1/Level1.kt`)](level1.md):**
   * Spúšťa sa z hlavného menu tlačidlom **`LEVEL 1`**.
   * 13-minútový scenár s postupným striedaním 3 základných nepriateľov, 3 bossmi, 5-sekundovou ochranou proti dvom bossom naraz, finálnou vlnou a fázou dočistenia → **Victory**.
2. 🧪 **Test Level (`levels/testing/TestingLevel.kt`):**
   * Spúšťa sa z hlavného menu tlačidlom **`TEST HRA`**.
   * Začína bez automatického spawnovania nepriateľov, povoľuje viacerých bossov naraz (`allowMultipleBossesSimultaneously = true`, `bossCooldownAfterDeathSeconds = 0f`) a obchádza požiadavky na zabitia (`bypassKillRequirement = true`).
   * V pauzovom menu sprístupňuje dve testovacie okná:
     * **TEST SETTINGS:** 2 sekcie prepínačov:
       * **Nepriatelia a bossovia (12 prepínačov, 6 + 6):** `WalkingTree`, `WildWolf`, `TundraAurochs`, `DraugrRaider`, `DraugrBonebow`, `RunestoneConstruct`, `WalkingTreeBoss`, `AlphaWildWolfBoss`, `JotunnAurochsBoss`, `DreadJarlBoss`, `DreadHuntsmanBoss`, `RunarokBoss`. Po kliknutí na **POTVRDIŤ** (`confirmTestSettings()`) sa každý zapnutý boss, ktorý už medzitým v hre zomrel, znova spawne bez duplikovania živých bossov (`refreshEnabledTestBossSpawns()`).
       * **Aktívne útoky / kúzla (9 prepínačov):** `Bow`, `Throwing Axe`, `Sword`, `Flame Spheres`, `Mjolnir`, `Falling Axe`, `Fireball`, `Chain Lightning`, `Thunderstrike`.
     * **TEST INFO:** Živý prehľad aktuálnych bojových hodnôt (`TestInfoProvider` + `ModalRenderer.renderTestInfoModal`):
       * Stav hráča (`HP / maxHP`, regenerácia `HP/s`, level a čas prežitia).
       * Všetkých 6 bežných nepriateľov a 6 bossov s aktuálnym škálovaným HP (pre živých bossov aj presné zvyšné `current/max HP`), počtom aktívnych kusov a prehľadom ich kontaktného aj špeciálneho poškodenia.
       * Všetkých 9 útokov hráča so stavom odomknutia (`L{lvl} (u/7)` / `OFF`), aktuálnym poškodením, kadenciou/cooldownom a všetkými vylepšenými parametrami.
3. ♾️ **Valhalla Survival (`levels/defaultsurvival/DefaultSurvivalLevel.kt`):**
   * Predvolený nekonečný survival level so základnými pravidlami pre všetkých 12 nepriateľov/bossov (pripravený pre tlačidlo `ZAČAŤ NOVÚ HRU`, ktoré je v hlavnom menu momentálne neaktívne).
