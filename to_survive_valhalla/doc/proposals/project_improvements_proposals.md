# Návrhy na Technické a Projektové Zlepšenia (Project Improvements Proposals)

Konkrétny zoznam **architektonických, výkonnostných, UX, buildových a testovacích zlepšení** identifikovaných priamo v aktuálnom stave kódu projektu **To Survive Valhalla**. Zameriava sa na kvalitu aplikácie, udržateľnosť a pripravenosť na vydanie *(herné nápady ako nové zbrane či biómy sú samostatne v `doc/ideas.md`)*.

Každú položku je možné priebežne odškrtávať (`[x]`) a prioritizovať podľa štítkov **P1 (Vysoká)**, **P2 (Stredná)**, **P3 (Nízka / Budúcnosť)**.

---

## 📱 1. Android UX, Životný Cyklus a Systémová Integrácia

- [ ] **[P1] Zníženie `minSdk` z `36` na `26` alebo `28` (`app/build.gradle.kts`)**
  * **Problém:** Aktuálne `minSdk = 36` (Android 16) obmedzuje inštaláciu iba na najnovšie zariadenia. Hra pritom používa štandardný 2D `Canvas`, `Choreographer` a `ComponentActivity` bez nutnosti API 36.
  * **Zlepšenie:** Znížiť `minSdk` na `26` (Android 8.0) alebo `28` (Android 9) pri zachovaní `compileSdk = 37` / `targetSdk = 37`, čím sa aplikácia otvorí takmer všetkým reálnym Android telefónom.

- [ ] **[P1] Spracovanie systémového tlačidla / gesta Späť (`OnBackPressedDispatcher`)**
  * **Problém:** [MainActivity.kt](../../app/src/main/java/com/example/tosurvivevalhalla/MainActivity.kt) zatiaľ neinterceptuje gesto Späť — potiahnutie zo strany obrazovky počas hry alebo v modali okamžite ukončí aktivitu bez potvrdenia.
  * **Zlepšenie:** Napojiť `onBackPressedDispatcher` na hierarchiu `GameState.togglePause()` (zavrieť `TEST INFO` → `TEST SETTINGS` → `Settings` → otvoriť `Pause` modal; na hlavnom menu vyžiadať potvrdenie alebo ukončiť).

- [ ] **[P1] Automatická pauza pri odchode aplikácie do pozadia**
  * **Problém:** `MainActivity.onPause()` volá `gameView.pause()`, ktoré zastaví `GameLoop`, ale nenastaví `gameState.isPaused = true`. Po návrate z notifikácie alebo hovoru sa hra okamžite rozbehne uprostred hordy.
  * **Zlepšenie:** Ak hráč práve hrá (nie je v hlavnom menu, Game Over ani Victory), pri `onPause()` automaticky zapnúť `isPaused = true` a resetovať joystick.

- [ ] **[P1] Reálne `WindowInsets` (Display Cutout / Notch & Navigation Bar)**
  * **Problém:** `MainActivity` zapína `enableEdgeToEdge()`, no `TopHudConfig` a `BottomBarConfig` počítajú pevné odsadenia bez čítania skutočných `WindowInsetsCompat` (`statusBars`, `displayCutout`, `navigationBars`).
  * **Zlepšenie:** Odovzdávať `safeTopInset` a `safeBottomInset` z `ViewCompat.setOnApplyWindowInsetsListener` do `GameRenderer` a `MenuLayoutConfig`, prípadne pridať voliteľný plný *Immersive Fullscreen* mód.

- [ ] **[P2] Zabránenie zhasínaniu obrazovky (`FLAG_KEEP_SCREEN_ON`) a orientácia**
  * **Problém:** Pri dlhšom držaní joysticku na jednom mieste alebo pauze môže systém stlmiť/zhasnúť displej; pri neúmyselnom otočení obrazovky sa `GameView` rekreuje a aktuálna hra sa stratí.
  * **Zlepšenie:** Zapnúť `window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)` počas aktívnej hry a ukotviť orientáciu v `AndroidManifest.xml` (alebo zachovať stav cez `ViewModel`).

---

## ⚡ 2. Výkon, Plynulosť (60/120 FPS) a Pamäť (GC)

- [ ] **[P1] Odstránenie alokácií `Paint` a `RectF` v každom frame (`onDraw`)**
  * **Problém:** V `HudRenderer.kt`, `ModalRenderer.kt` a pri vykresľovaní ikon niektorých zbraní (`BowRenderer`, `SwordRenderer`, `MjolnirRenderer`, `FireballRenderer`, `FlameSpheresRenderer`) sa vytvárajú nové inštancie `Paint(...)` a `RectF(...)` pri každom prekreslení (`60–120× za sekundu`), čo zbytočne zaťažuje Garbage Collector a môže spôsobovať mikro-zaseknutia.
  * **Zlepšenie:** Predalokovať znovupoužiteľné `Paint` a `RectF` polia v renderer-och a v `onDraw()` meniť iba ich `textSize`, `color` alebo súradnice (`rect.set(...)`).

- [ ] **[P2] Presun `~16 000` riadkov `*ProposalsPreview.kt` z `src/main` do `src/debug`**
  * **Problém:** V `app/src/main/java/.../enemies/` leží 19 preview súborov (`DraugrRaiderProposalsPreview.kt`, `DraugrBonebowProposalsPreview.kt`, `TundraAurochsProposalsPreview.kt`, `EnemyConceptsShowcasePreview.kt` a ďalšie), ktoré sa zbytočne kompilujú do produkčného `release` buildu a predlžujú kompiláciu.
  * **Zlepšenie:** Presunúť všetky čisto návrhové `@Preview` súbory do `app/src/debug/java/...` — v Android Studiu budú naďalej plne fungovať v Debug variante, ale vôbec nezaťažia Release APK.

- [ ] **[P2] Object Pooling pre krátkodobé herné objekty**
  * **Problém:** Pri hustej vlne nepriateľov a viacnásobných zásahoch vzniká veľké množstvo krátkodobých objektov (`DamageText`, `Arrow`, `CursedArrowProjectile`, `XpOrb`).
  * **Zlepšenie:** Zaviesť jednoduchý `Pool` (alebo recyklovaný `ArrayList`) pre `DamageText` a časté projektily, aby sa v neskorých fázach hry udržal stabilný frametime.

- [ ] **[P3] Priestorové delenie kolízií (Spatial Hash Grid) a off-screen culling**
  * **Problém:** Pri raste počtu nepriateľov, projektilov a XP orbov majú niektoré kolízne kontroly a separácia zložitosť `O(N²)`.
  * **Zlepšenie:** Pridať jednoduchý `SpatialGrid` (bunky napr. `200×200 px`) pre vyhľadávanie najbližších nepriateľov a separáciu; zároveň preskakovať vykresľovanie objektov mimo kamery (*frustum culling*).

---

## 🏛️ 3. Architektúra a Udržateľnosť Kódu

- [ ] **[P1] Rozdelenie `ModalRenderer.kt` (`1150+` riadkov) na samostatné modaly**
  * **Problém:** Jedna trieda `ModalRenderer` aktuálne vykresľuje 9 rôznych obrazoviek (Main Menu, Pause, Settings, Restart Confirm, Main Menu Confirm, Test Settings, Test Info, Level Up, Game Over, Victory).
  * **Zlepšenie:** Rozdeliť podľa domén do balíka `game/renderer/modals/`:
    * `MainMenuModalRenderer.kt`
    * `PauseAndConfirmModalRenderer.kt`
    * `LevelUpModalRenderer.kt`
    * `TestModalsRenderer.kt` (`TEST SETTINGS` + `TEST INFO`)
    * `EndGameModalRenderer.kt` (`Game Over` + `Victory`)

- [ ] **[P2] Refaktoring `GameState.kt` (`780+` riadkov) na špecializované systémy**
  * **Problém:** `GameState` drží naraz stav 9 zbraní, všetkých bossových nebezpečných zón (`TentacleWallBarrier`, `BoneArrowRainZone`, `SeismicRingWave`, `RunestoneMine`, `CursedArrowFireTrail`), zber XP, modalové príznaky aj celú `update()` slučku.
  * **Zlepšenie:** Extrahovať:
    * `WeaponArsenal` — správa, reset a update všetkých 9 aktívnych zbraní (a budúcich pasív/evolúcií) bez opakovania `when`-blokov.
    * `BossHazardManager` — jednotný update, kolízie a render všetkých bossových projektilov a zón.
    * `ModalState` / `UiOverlayState` — sealed class alebo dedikovaný objekt namiesto 9 samostatných `Boolean` flagov (`isPaused`, `isSettingsOpen`, `isTestSettingsOpen`, `isTestInfoOpen`…), čím sa vylúčia nekonzistentné kombinácie stavov.

- [ ] **[P2] Zjednotenie `TestInfoProvider` a `EnemyTypeConfig` / boss popisov**
  * **Problém:** Niektoré popisné texty poškodenia bossov a zbraní sú v `TestInfoProvider` zostavované ručne mimo samotných tried zbraní/bossov.
  * **Zlepšenie:** Pridať rozhranie alebo metódu (napr. `fun getCombatSummary(): String`) priamo na `ActiveEquipment` a konfiguráciu nepriateľov, aby sa pri úprave parametra zbrane/bossa automaticky aktualizoval aj `TEST INFO`.

- [ ] **[P3] Vyčistenie nevyužitých Compose závislostí v produkčnom builde**
  * **Problém:** `app/build.gradle.kts` pribaľuje `compose-bom`, `material3`, `activity-compose` do produkčného APK, hoci celá hra beží v natívnom `GameView` (`Canvas`) a Compose sa používa len pre dizajnové `@Preview` súbory.
  * **Zlepšenie:** Rozhodnúť sa pre jednu z dvoch ciest:
    1. Postupne migrovať zložitejšie menu/modaly (`Settings`, `TEST INFO`, hlavné menu) na Jetpack Compose nad `GameView` (ľahší scroll, lepšia prístupnosť, menej ručných `RectF` výpočtov), **alebo**
    2. Ak má zostať všetko čisto v `Canvas`, presunúť Compose iba do debug preview modulu, čím sa zmenší veľkosť release APK.

---

## 💾 4. Perzistencia, Zvuk a „Game Feel“

- [ ] **[P1] Ukladanie nastavení a rekordov (`DataStore` / `SharedPreferences`)**
  * **Problém:** Zvolený jazyk (`LanguageManager.currentLanguage`) sa po zatvorení aplikácie neuloží a po reštarte sa vráti na predvolený stav. Neukladajú sa ani dokončené levely či najlepší čas prežitia.
  * **Zlepšenie:** Pridať `GamePreferencesRepository` (Preferences DataStore alebo SharedPreferences) na ukladanie:
    * zvoleného jazyka,
    * hlasitosti SFX / hudby a zapnutia vibrácií,
    * štatistík po leveloch (dokončené levely, najlepší čas, max level, počet zabití).

- [ ] **[P2] Audio manažér (`SoundPool` pre SFX + `MediaPlayer` pre BGM) a Haptika**
  * **Problém:** Hra je momentálne úplne tichá a bez haptickej spätnej väzby.
  * **Zlepšenie:** Vytvoriť `AudioManager` s throttlingom zvukov (max `N` zásahov za 100 ms, aby sa zvuky pri horde neprekrývali) a jemnú vibráciu (`HapticFeedbackConstants`) pri Level Up, zásahu hráča a zabití bossa.

- [ ] **[P2] Prehľad po konci hry (Post-Run Summary)**
  * **Problém:** Obrazovky *Game Over* a *Victory* zobrazujú len základný stav bez rozpadu výkonu jednotlivých útokov.
  * **Zlepšenie:** Zbierať počas behu ľahké metriky (`damageDealtByWeapon`, `killsByEnemyType`, `bossesDefeated`) a zobraziť ich na konci hry — extrémne užitočné aj na ďalšie vyvažovanie balansu.

---

## 🧪 5. Testovanie, CI/CD a Kvalita Kódu

- [ ] **[P1] Automatizované CI (GitHub Actions)**
  * **Problém:** Testy a build sa spúšťajú iba manuálne lokálne.
  * **Zlepšenie:** Pridať `.github/workflows/android-ci.yml`, ktorý pri každom `push` a `pull_request` spustí `:app:testDebugUnitTest`, `:app:lintDebug` a `:app:assembleDebug` (s Gradle cache).

- [ ] **[P2] Testy dotykového vstupu (`GameInputHandler`) a `RectF` cez Robolectric alebo `androidTest`**
  * **Problém:** Čisté JVM testy nemajú funkčné `android.graphics.RectF` ani `MotionEvent`, takže klikanie na tlačidlá v `GameInputHandler` a skutočné `Canvas` vykreslenie v `GameRenderer` / `ModalRenderer` nie sú automatizovane overené.
  * **Zlepšenie:**
    * Pridať **Robolectric** pre unit testy `GameInputHandler` (kliknutia na Pause, Level Up karty, `TEST SETTINGS`, `TEST INFO`, Confirm dialógy) a smoke-render test všetkých modalov bez výnimiek.
    * Prípadne pridať 2–3 inštrumentované smoke testy do `app/src/androidTest/` (spustenie `MainActivity`, spustenie `TEST HRA`, otvorenie pauzy).

- [ ] **[P2] Report pokrytia kódu (JaCoCo) a statická analýza (Detekt / Android Lint)**
  * **Problém:** Chýba prehľad, ktoré časti herného enginu majú nízke testovacie pokrytie, a kontrola potenciálnych bugov/anti-patternov.
  * **Zlepšenie:** Nakonfigurovať JaCoCo report nad `:app:testDebugUnitTest` a pridať `detekt` pre kontrolu dlhých metód, mŕtveho kódu a nepoužitých konštánt.

- [ ] **[P3] Deterministický RNG (`Random` injekcia) a simulačný balance benchmark**
  * **Problém:** Niektoré časti kódu používajú globálny `kotlin.random.Random`, čo sťažuje 100 % reprodukovateľné testovanie náhodných vĺn a Level-Up kariet.
  * **Zlepšenie:** Umožniť injektovať `Random(seed)` do `GameState` / `EnemySpawner` / `UpgradeManager` a napísať headless simulačný test (napr. 13-minútový beh `Level 1`), ktorý po každej balans úprave overí krivku HP, XP a času zabitia bossov.

---

## 📦 6. Build, Verzovanie a Príprava na Vydanie

- [ ] **[P2] Zosúladenie verzovania a release konfigurácia (`app/build.gradle.kts`)**
  * **Problém:** `versionCode` / `versionName` sa spravujú ručne a chýba konfigurácia pre release signing / ProGuard pravidlá pre prípadnú budúcu serializáciu či DataStore.
  * **Zlepšenie:** Zosúladiť verziu pri uzavretí `v0.0.3` (`versionCode = 3`, `versionName = "0.0.3"`), skontrolovať R8 optimalizáciu na reálnom release APK a pripraviť krátky release checklist (build, 169+ testov, lint, smoke test na zariadení).

- [ ] **[P3] Vyčistenie duplicitného `active_equipment_proposals.md`**
  * **Problém:** Súbor `active_equipment_proposals.md` sa nachádza na dvoch miestach (`doc/equipment/active/active_equipment_proposals.md` aj `doc/proposals/active_equipment_proposals.md`), čo môže viesť k rozídeniu obsahu.
  * **Zlepšenie:** Ponechať jeden zdroj pravdy v `doc/proposals/active_equipment_proposals.md` a z `doc/equipment/README.md` naň iba odkázať.

---

## 🗺️ Odporúčané Poradie Realizácie (Roadmap)

1. **Rýchle víťazstvá (1–2 hodiny):** `OnBackPressedDispatcher`, auto-pauza v `onPause()`, `FLAG_KEEP_SCREEN_ON`, `minSdk = 26/28`, odstránenie duplicity `active_equipment_proposals.md`.
2. **Stabilita a výkon:** Predalokácia `Paint`/`RectF` v `HudRenderer` a `ModalRenderer`, presun `*ProposalsPreview.kt` do `src/debug`, `WindowInsets` pre HUD.
3. **Kvalita a rozširovateľnosť:** GitHub Actions CI, `GamePreferencesRepository` (uloženie jazyka a rekordov), rozdelenie `ModalRenderer.kt` a zavedenie `ModalState` / `WeaponArsenal`.
4. **Hĺbka hry a polish:** Audio + haptika, Post-Run štatistiky, Robolectric testy pre dotykový vstup a simulátor balansu.
