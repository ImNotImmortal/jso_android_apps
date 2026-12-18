# Architektúra Hry (Architecture)

Detailný prehľad architektúry, systémového dizajnu, návrhových vzorov a dátových tokov v 2D survivor hre **To Survive Valhalla**.

---

## 🏛️ Prehľad Architektúry (Architecture Overview)

Aplikácia **To Survive Valhalla** využíva **Custom View / SurfaceView Vektorový Herný Engine** napísaný v jazyku Kotlin pre platformu Android. Architektúra hry je navrhnutá s dôrazom na **vysokú výkonnosť (60+ FPS)**, **nulovú nežiaducu alokáciu pamäte v renderovacej slučke (Zero-Allocation Loop)** a **čistú modularitu domén**.

```text
                               ┌───────────────────────────┐
                               │        Activity           │
                               │      (MainActivity)       │
                               └─────────────┬─────────────┘
                                             │
                               ┌─────────────▼─────────────┐
                               │         GameView          │
                               │      (SurfaceView)        │
                               └──────┬─────────────┬──────┘
                                      │             │
                    ┌─────────────────┘             └─────────────────┐
                    │                                                 │
      ┌─────────────▼─────────────┐                     ┌─────────────▼─────────────┐
      │         GameLoop          │                     │        GameEngine         │
      │   (Runnable Thread)       │                     │    (Logika a update)      │
      └─────────────┬─────────────┘                     └─────────────┬─────────────┘
                    │                                                 │
                    │ updates                                         │ updates state
                    ▼                                                 ▼
      ┌───────────────────────────┐                     ┌───────────────────────────┐
      │       GameRenderer        │◄────────────────────┤         GameState         │
      │  (Vykresľovanie Canvas)   │    čítanie stavu    │ (Single Source of Truth)  │
      └─────────────┬─────────────┘                     └───────────────────────────┐
                    │                                                 │
        ┌───────────┴───────────┐                                     │
        ▼                       ▼                                     ▼
 ┌──────────────┐       ┌──────────────┐                       ┌──────────────┐
 │ TopHudConfig │       │BottomBarConfig│                      │EnemySpawner  │
 └──────────────┘       └──────────────┘                       └──────────────┘
```

---

## 🧩 Hlavné Komponenty a Návrhové Vzory

### 1. Herná Smyčka a Engine Pattern (`GameLoop` & `GameEngine`)
* **`GameLoop`:** Beží na samostatnom vlákne (Thread). Riadi frekvenciu aktualizácií a synchrónne volá výpočet škôd a pohybov (`update`) spoločne s kreslením na `Canvas`.
* **`GameEngine`:** Zapuzdruje spracovanie vstupov (`MotionEvent`), spúšťanie herných levelov (`startLevel(level)`, `startLevel1()`, `startTestGame()`), pauzovanie, reštart, `TEST SETTINGS` (`confirmTestSettings()`), Victory obrazovku a delegovanie aktualizácií na herný stav (`GameState`).

### 2. Systém Levelov (`levels/`)
* Každý level žije vo vlastnom podpriečinku v balíku `levels/` a implementuje rozhranie `GameLevel` (`levels/GameLevel.kt`):
  * Definuje vlastné pravidlá spawnovania nepriateľov a bossov (`LevelSpawnRule`), prednastavené modifikátory štatistík a škálovania (`LevelEnemyModifiers`), ochranu proti dvom bossom naraz (`allowMultipleBossesSimultaneously`, `bossCooldownAfterDeathSeconds`), štartovacie zbrane (`startingWeapons`), biom (`LevelBiome`) a podmienku víťazstva (`LevelObjective`).
  * Centrálnym zoznamom je `LevelRegistry` (`levels/LevelRegistry.kt`).
  * `levels/testing/TestingLevel.kt` zapuzdruje režim **Test hra** (bez predvoleného spawnovania, s podporou `TEST SETTINGS` pre prepínanie nepriateľov, bossov vrátane opätovného spawnu po smrti a všetkých 9 útokov/kúziel).
  * `levels/level1/Level1.kt` definuje prvý 13-minútový level s postupnými vlnami (`WalkingTree`, `WildWolf`, `TundraAurochs`), 3 bossmi (vrátane 5 s ochrany proti dvom bossom naraz) a záverečnou fázou dočistenia s Victory obrazovkou (`LevelObjective.SurviveAndClear`).
  * `levels/defaultsurvival/DefaultSurvivalLevel.kt` definuje predvolený nekonečný survival level pre všetkých 12 nepriateľov a bossov.

### 3. Stav Hry ako Jediný Zdroj Pravdy (`GameState`)
* `GameState` drží kompletný stav herného sveta:
  * **Aktívny level (`currentLevel`):** Určuje pravidlá `EnemySpawner`, štartovacie zbrane a cieľ levelu (`isLevelCompleted`, `isInCleanUpPhase`).
  * **Hráč (`Player`):** Pozícia, HP (vrátane základnej regenerácie `0.1 HP/s`), rýchlosť, spomalenie (slow), odhodenie (knockback), získané XP, úroveň, aktívne zbrane.
  * **Zoznamy entít:** Zoznam nepriateľov a bossov (`nonplayercharacters/enemies/`), projektilov (`Projectile`), prekliatych šípov nepriateľov (`CursedArrowProjectile`), horiacich trás na zemi (`CursedArrowFireTrail`), zón dažďa kostných šípov (`BoneArrowRainZone`), seizmických prstencov (`SeismicRingWave`), runových mín (`RunestoneMine`), vrhnutého hnijúceho dreva (`RottingWoodAttack`), nekonečných stien z chápadiel (`TentacleWallBarrier`), vyskakujúcich čísel poškodenia (`DamageText`) a XP orbov (`XpOrb` vrátane červených boss level-up orbov).
  * **Herné príznaky (Flags):** `isMainMenuOpen`, `isPaused`, `isGameOver`, `isLevelCompleted`, `isInCleanUpPhase`, `isLevelUpModalOpen`, `isSettingsOpen`, `isTestSettingsOpen`, `survivalTimeSeconds`.

### 4. Modularizované Renderery (Domain Renderers)
Vykresľovanie neprebieha v jednom obrovskom súbore, ale je rozdelené do špecializovaných tried pre každú hernú doménu:
* `PlayerRenderer`: Kreslenie spritu postavy, animácií pohybu a vybavenia hrdinu.
* **NPC / Nepriatelia a Bossovia (`nonplayercharacters/enemies/`):** `WalkingTreeRenderer`, `WildWolfRenderer`, `TundraAurochsRenderer`, `DraugrRaiderRenderer`, `DraugrBonebowRenderer`, `RunestoneConstructRenderer`, `WalkingTreeBossRenderer`, `AlphaWildWolfBossRenderer`, `JotunnAurochsBossRenderer`, `DreadJarlBossRenderer`, `DreadHuntsmanBossRenderer` a `RunarokBossRenderer`.
* `*Renderer` (v `equipment/active/`): Samostatné renderery pre projektily a vizuálne efekty každej zbrane (Luk, Meč, Thorovo Kladivo, Ohnivá Guľa, Reťazový Blesk, Padajúca Sekera, atď.).

---

## 🎨 Zafixovaná Konfigurácia Užívateľského Rozhrania (HUD)

Pre garantovanie konzistentného vzhľadu pri rôznych rozlíšeniach obrazovky a zamedzenie nežiaducim zmenám rozvrhnutia boli vytvorené dva špecializované konfigurátory:

### 1. Horný HUD (`TopHudConfig`)
* **Umiestnenie:**
  * **Odohratý čas:** Presne v strede obrazovky (`screenWidth / 2f`).
  * **HP bar:** Naľavo od času.
  * **LVL (XP) bar:** Napravo od času (s rovnakou dĺžkou ako HP bar).
  * **Tlačidlo pauzy:** Napravo od LVL baru.
  * **Boss HP bar (`calculateBossBarLayout`):** Zobrazuje sa pod horným HUD vždy, keď je na bojisku aktívny boss (meno bossa + ukazovateľ HP).
  * **Clean-up banner (`renderCleanUpBanner`):** V leveloch s cieľom `SurviveAndClear` sa po zastavení spawnov (napr. od `13:00` v `Level 1`) zobrazí pod horným HUD / boss HP barom počet zvyšných nepriateľov.
* **Jediný zdroj pravdy pre rendering a dotyky:** Metóda `TopHudConfig.calculateLayout(screenWidth)` poskytuje presné obdĺžniky (`RectF`) pre kreslenie v `GameRenderer` aj pre detekciu dotyku v `GameEngine`.

### 2. Dolný Akčný Bar (`BottomBarConfig`)
* **Umiestnenie:** Dva riadky po 6 slotov pre aktívne zbrane a pasívnu výbavu umiestnené nad spodným okrajom obrazovky.
* **Jediný zdroj pravdy:** Metóda `BottomBarConfig.getSlotRect(row, col, width, height)` garantuje presné rozmery slotov, hrán a odpočtov cooldownu.

---

## 🔄 Dátový Tok a Životný Cyklus (Data Flow)

1. **Vstup Užívateľa (Input):**
   * Dotykový `Joystick` zapíše vektor pohybu (`vectorX`, `vectorY`) do objektu `Player`.
   * Stlačenie pauzového obdĺžnika z `TopHudConfig` prepne `gameState.togglePause()`.
2. **Aktualizácia Logiky (Update Phase):**
   * `Player.update()` posunie postavu na základe rýchlosti, aplikuje regeneráciu zdravia (`0.1 HP/s`) a udržuje ju v pohybe.
   * `EnemySpawner.update()` vygeneruje alebo relokuje nepriateľov podľa pravidiel aktívneho levelu.
   * Aktívne zbrane (`ActiveEquipment`) vypočítajú odpočet cooldownu a spustia automaty útokov.
   * `GameState.evaluateLevelObjective()` vyhodnocuje splnenie cieľa levelu (vrátane Clean-up a Victory).
3. **Kolízie a Škodový Systém (Physics & Damage):**
   * Vyhodnotenie zásahov projektilov a nepriateľov.
   * Vytvorenie čísel poškodenia `DamageText`.
   * Dropovanie `XpOrb` po smrti nepriateľov.
4. **Vykresľovací Krok (Render Phase):**
   * Kreslenie procedurálnej severskej krajiny.
   * Transformačný posun kamery podľa pozície hráča.
   * Vykreslenie nepriateľov, projektilov, orbov a postavy.
   * Vykreslenie vrstvy HUD (`TopHudConfig`, `BottomBarConfig`, Clean-up banner) a prípadných obrazoviek/modálov (`Main Menu`, `Pause`, `Settings`, `Test Settings`, `Level Up`, `Game Over`, `Victory`).

---

## ⚡ Správa Pamäte a Optimalizácia Výkonu

* **Zero-Allocation Render Loop:** Všetky objekty štýlov (`Paint`), gradientov (`RadialGradient`), ciest (`Path`) a obdĺžnikov (`RectF`) v rendereroch sú vytvorené iba raz pri inicializácii. Počas snímkovania sa nevytvárajú zbytočné objekty na heape.
* **Čistenie a Relokácia (Memory Cleanup):**
  * Nepriatelia vzdialení od hráča za hranicu `relocateDist` sú automaticky relokovaní bližšie k okraju obrazovky.
  * Bežné XP orby vzdialené viac ako **2 500 px** sú vyčistené do akumulátora `accumulatedDespawnedXp` bez straty hráčovho progresu; červené boss level-up orby (`XpOrbType.LEVEL_UP_RED`) sa nikdy nedespawnujú.
