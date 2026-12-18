# Herný Engine a Render (Game Engine)

Dokumentácia hernej logiky, grafického štýlu, kamery, mriežky sveta, HUD, vyskakujúcich čísel poškodenia, pamäťového čistenia a modularizovanej architektúry vykresľovania v **To Survive Valhalla**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/game/GameEngine.kt`
* `com/example/tosurvivevalhalla/game/GameLoop.kt`
* `com/example/tosurvivevalhalla/game/GameRenderer.kt`
* `com/example/tosurvivevalhalla/game/GameState.kt`
* `com/example/tosurvivevalhalla/game/TopHudConfig.kt`
* `com/example/tosurvivevalhalla/game/BottomBarConfig.kt`
* `com/example/tosurvivevalhalla/game/DamageText.kt`
* **Renderery v zložkách domén:**
  * `com/example/tosurvivevalhalla/player/PlayerRenderer.kt`
  * `com/example/tosurvivevalhalla/nonplayercharacters/enemies/walkingtree/WalkingTreeRenderer.kt`
  * `com/example/tosurvivevalhalla/nonplayercharacters/enemies/wildwolf/WildWolfRenderer.kt`
  * `com/example/tosurvivevalhalla/nonplayercharacters/enemies/aurochs/TundraAurochsRenderer.kt`
  * `com/example/tosurvivevalhalla/nonplayercharacters/enemies/draugrraider/DraugrRaiderRenderer.kt`
  * `com/example/tosurvivevalhalla/nonplayercharacters/enemies/draugrbonebow/DraugrBonebowRenderer.kt`
  * `com/example/tosurvivevalhalla/nonplayercharacters/enemies/runestoneconstruct/RunestoneConstructRenderer.kt`
  * `com/example/tosurvivevalhalla/nonplayercharacters/enemies/walkingtreeboss/WalkingTreeBossRenderer.kt`
  * `com/example/tosurvivevalhalla/nonplayercharacters/enemies/alphawildwolfboss/AlphaWildWolfBossRenderer.kt`
  * `com/example/tosurvivevalhalla/nonplayercharacters/enemies/jotunnaurochsboss/JotunnAurochsBossRenderer.kt`
  * `com/example/tosurvivevalhalla/nonplayercharacters/enemies/dreadjarlboss/DreadJarlBossRenderer.kt`
  * `com/example/tosurvivevalhalla/nonplayercharacters/enemies/dreadhuntsmanboss/DreadHuntsmanBossRenderer.kt`
  * `com/example/tosurvivevalhalla/nonplayercharacters/enemies/runarokboss/RunarokBossRenderer.kt`
  * `com/example/tosurvivevalhalla/equipment/active/*/*Renderer.kt`

---

## 🖥️ Obrazovky, Menu a Modálne Okná (`GameRenderer` & `GameEngine`)

1. **Hlavné Menu (Main Menu):**
   * **`ZAČAŤ NOVÚ HRU`** — ponechané v rozhraní, aktuálne vizuálne aj funkčne neaktívne (`isStartNewGameEnabled = false`).
   * **`LEVEL 1`** — spustí prvý plnohodnotný 13-minútový [Level 1](levels/level1.md) (`GameEngine.startLevel1()`).
   * **`TEST HRA`** — spustí testovací [TestingLevel](levels/README.md) bez automatického spawnovania nepriateľov (`GameEngine.startTestGame()`).
   * **`UKONČIŤ`** — ukončí aplikáciu (`onExitApp`).
2. **Pauza a Nastavenia (`Pause` / `Settings` / `Test Settings`):**
   * V pauzovom menu sú tlačidlá **Pokračovať**, **Reštart**, **Nastavenia (jazyk)**, **Hlavné menu** a v `TestingLevel` navyše **TEST SETTINGS**.
   * **TEST SETTINGS:** Umožňuje jednotlivo zapínať/vypínať všetkých 12 nepriateľov a bossov (6 bežných + 6 bossov) aj všetkých 9 aktívnych útokov/kúziel. Kliknutie na **POTVRDIŤ** (`confirmTestSettings()`) navyše automaticky znova spawne zapnutých bossov, ktorí už v aktuálnej hre zomreli.
3. **Clean-up Banner a Victory Obrazovka (`SurviveAndClear`):**
   * V leveloch s cieľom `SurviveAndClear` (napr. `Level 1` od `13:00`) sa po zastavení spawnov pod horným HUD zobrazuje žltý banner s počtom zvyšných nepriateľov (`renderCleanUpBanner`).
   * Po zabití posledného nepriateľa sa zobrazí zlaté **Victory** modálne okno (`renderVictoryModal`) s prežitým časom, dosiahnutou úrovňou a tlačidlami **`ZNOVA HRAŤ`** a **`HLAVNÉ MENU`**.
4. **Level Up a Game Over:**
   * **Level Up Modal:** 3 vertikálne karty vylepšení vedľa seba.
   * **Game Over Modal:** Zobrazí prežitý čas, úroveň a tlačidlo **ZNOVA HRAŤ**.

---

## 🖌️ Grafický Štýl a Princípy Vykresľovania

V hre **To Survive Valhalla** sa využíva **2D Cel-Shaded Vektorová Grafika (Procedurálne Canvas Kreslenie s Obrysmi)**. Pôvodný 16x16 pixel-art bol nahradený moderným cel-shaded štýlom s vysokou úrovňou detailov.

### 1. Cel-Shading a Obrysy (Contour & Stroke Outlines)
* Všetky herné entity, postavy a zbrane sa kreslia procedurálne cez Android `Canvas` pomocou geometrických ciest a primitív (`Path`, `drawCircle`, `drawRoundRect`, `drawArc`, `drawOval`).
* **Výrazné obrysy:** Objekty využívajú tmavé kontúrové čiary so zaoblenými kĺbmi a koncovkami (`strokeJoin = Paint.Join.ROUND`, `strokeCap = Paint.Cap.ROUND`), čo vytvára komiksový cel-shaded vzhľad.

### 2. Vrstvenie Svetla a Tieňa (Multi-Tone Flat Shading)
* Každá časť spritu využíva trojstupňové vrstvenie farieb pre dosiahnutie 3D objemu na 2D ploche:
  - **Základná farba:** Hlavný odtieň plochy (napr. tunika, srsť, kôra).
  - **Tieňový tón:** Tmavší odtieň pre zatienené miesta (pod plášťom, vnútorná strana nôh, líca).
  - **Svetelný odlesk (Highlight):** Svetlý tón na záhyboch, kovových hranách prilby a ostriach zbraní.

### 3. Procedurálna a Kostrová Animácia (Procedural Animation & Physics)
* **Hrdina (`PlayerRenderer`):** Plynulé dýchanie, odpruženie trupu (`bodyBobY`), náklon pri chôdzi (`bodyLeanDeg`), vlnenie plášťa vo vetre (`cloakFlutter`), kmitanie brady a napínanie tisového luku.
* **Divoký Vlk (`WildWolfRenderer`):** Model *Besný lovec* s prikrčeným cvalom, chňapnutím čeľusťou, prášením od labiek a mäkkým červeným pulzovaním pod labami počas bossovho buffu.
* **Démonický Peň (`WalkingTreeRenderer`):** Ťažkopádny kolísavý krok, kývajúce sa haluze, sukovité korene a pulzujúce červené oči (`eyePulse`).
* **Tundrový Zubor (`TundraAurochsRenderer`):** Praveký zubor so sklonením hlavy, parou z nozdier pri 2 s zrýchlenom nájazde a zeleným zábleskom regenerácie HP.
* **Draugr Bojovník (`DraugrRaiderRenderer`):** Nemŕtvy vikingský nájazdník (*Classic Draugr Raider*) s vlajúcim plášťom, prasknutým štítom so šípom, bledomodrými očami a sekovou animáciou zhrdzavenej bradatej sekery.
* **Draugr Lukostrelec (`DraugrBonebowRenderer`):** Vyziabnutý kostlivý strelec (*Classic Draugr Bonebow*) v zotletom tmavozelenom plášti s rohovým lukom, animáciou `0.45 s` napínania tetivy a vykresľovaním letiacich prekliatych šípov (`CursedArrowProjectile`).
* **Runový Golem (`RunestoneConstructRenderer`):** Obrovské zoskupenie levitujúcich machových žulových blokov (*Classic Runestone Construct*) držaných pulzujúcim modrým runovým jadrom, s prasklinami plnými modrej energie, vyrytými staroseverskými runami, orbitujúcimi kamennými úlomkami a úderovou animáciou kamennej päste.
* **Bossovia (`WalkingTreeBossRenderer`, `AlphaWildWolfBossRenderer`, `JotunnAurochsBossRenderer`, `DreadJarlBossRenderer`, `DreadHuntsmanBossRenderer`, `RunarokBossRenderer`):** 2,5× hnijúci Skorgmör s dymovou aurou, parabolickým vrhaním dreva a stenami z chápadiel; 2× zjazvený Alfa Wild Wolf (*Krvavý tesák*) s výstražnou šípkou rozbehu, animáciou zavytia k oblohe, pulzujúcou červenou aurou zvnútra von a vlnou privolania svorky; 2× kráľovský Jotunn Aurochs (*Kráľ Tundry*) so zlatou aurou, šípkou *Aurochs Charge*, dvojitými vlnami *Drtivého dupotu* a `500 px` zemným otrasom; 2× korunovaný **Dread Jarl** (*Mŕtvy Jarl*) s oblúkovým sekom dánskou sekerou, `140 px` výpadom štítom a `360°` posmrtným otočkovým švihom; 2× parohami korunovaný **Dread Huntsman** (*Kostný Lovec*) s `30°` vejárovou salvou 3 šípov a `110 px` dažďom kostných šípov z oblohy; 2× korunovaný **Runarok** (*Prastarý Runový Titán*, B1 *Ancient Runestone Titan*) s orbitálnymi obeliskami, `340 px` dvojicou rotujúcich modrých lúčov, expandujúcim seizmickým prstencom (`80 → 360 px`) a svietiacimi runovými mínami (`100 px`).

### 4. Elementárne a Časticové Efekty (FX)
* **Blesky (Chain Lightning, Thunderstrike, Mjolnir):** Štvorvrstvový plazmový efekt (tmavofialová aura → azúrový obal → elektrická žltá → bielo-žeravé jadro) doplnený o deterministický kmitajúci jitter (`electricHash`).
* **Oheň (Fireball, Flame Spheres, Burn DoT):** Kométové chvosty s vlniacimi sa bočnými plamennými jazykmi a prúdom odletujúcich žeravých iskier.
* **Seky a Vír (Sword, Throwing Axe, Falling Axe):** Zlaté a azúrové víry, zužujúce sa polmesiace (crescent slash path) a motion blur.

---

## 🎨 Modularizovaná Architektúra Vykresľovania (`GameRenderer`)

Hlavná vykresľovacia trieda `GameRenderer` riadi transformáciu kamery, svetové pozadie, HUD a modálne okná. Samotné vykresľovanie jednotlivých herných entít a útokov je delegované na samostatné renderery umiestnené priamo v zložkách danej domény:

1. **Hráč (`player/PlayerRenderer.kt`):** Vykresľovanie spritu hrdinu, vlajúceho plášťa, prilby, brady, nôh, luku a stôp prachu.
2. **Nepriatelia a Bossovia (`nonplayercharacters/enemies/*/*Renderer.kt`):**
   * `WalkingTreeRenderer`: Démonický peň, mach, rozštiepená koruna, koreňové nohy, haluzové ruky a svietiace oči.
   * `WildWolfRenderer`: Divoký vlk (*Besný lovec*), vrstvená lesná srsť, prikrčený cval, chňapnutie papuľou a červená pulzujúca žiara pri buffe.
   * `TundraAurochsRenderer`: Praveký Tundrový zubor s huňatou hrivou, zahnutými rohmi, nájazdovým sklopením hlavy a parou pri 2 s zrýchlení a vizuálnym zábleskom regenerácie HP.
   * `DraugrRaiderRenderer`: Nemŕtvy vikingský Draugr Bojovník (*Classic Draugr Raider*) s hrdzavou prilbou spangenhelm, vyštiepeným okrúhlym štítom so zabodnutým šípom, sekovou animáciou bradatej sekery a bledomodrými očami.
   * `DraugrBonebowRenderer`: Kostlivý Draugr Lukostrelec (*Classic Draugr Bonebow*) v zotletom tmavozelenom plášti s tulcom, rohovým lukom a vykresľovaním letiacich jedovato modrých prekliatych šípov.
   * `RunestoneConstructRenderer`: Ťažký Runový Golem (*Classic Runestone Construct*) z levitujúcich machových žulových blokov s modrým runovým jadrom, žiariacimi prasklinami, vyrytými staroseverskými runami a úderom kamennou päsťou.
   * `WalkingTreeBossRenderer`: 2,5× zotletý boss Skorgmör, `450 px` hnijúca dymová aura, vrhnuté hnijúce drevo a nekonečné steny z chápadiel.
   * `AlphaWildWolfBossRenderer`: 2× zjazvený boss Alfa Wild Wolf (*Krvavý tesák*), výstražná šípka rozbehu, zvukové vlny zavytia, pulzujúca červená radiálna žiara buffu a vlna privolania extra vlkov.
   * `JotunnAurochsBossRenderer`: 2× kráľovský boss Jotunn Aurochs (*Kráľ Tundry*), zlatá zemná aura, telegraf šípky rozbehu (*Aurochs Charge*), dvojité kruhové vlny (*Drtivý dupot* `130`/`200 px`) a vzopnutie s `500 px` seizmickým otrasom predných nôh.
   * `DreadJarlBossRenderer`: 2× korunovaný boss Dread Jarl (*Mŕtvy Jarl*), karmínový kráľovský plášť so zlatým lemom, runový štít, obria dánska sekera a telegrafy/efekty pre *Sek bradatou sekerou*, *Náraz štítom* (`140 px`) a *Posmrtný zúfalý švih* (`360°`, `115 px`).
   * `DreadHuntsmanBossRenderer`: 2× parohami korunovaný boss Dread Huntsman (*Kostný Lovec*), zlatá korunka a lem plášťa, veľký rohový luk s trofejnou lebkou, `30°` výstražný vejárový telegraf a `110 px` zóna dažďa kostných šípov s padajúcou salvou.
   * `RunarokBossRenderer`: 2× korunovaný boss Runarok (*Prastarý Runový Titán*, model B1 *Ancient Runestone Titan*) s 4 orbitujúcimi mini obeliskami, zadnou runovou svätožiarou, dvojicou `340 px` rotujúcich energetických lúčov, expandujúcim `80 → 360 px` seizmickým kruhom a `100 px` runovými mínami.
3. **Aktívne Útoky (`equipment/active/*/*Renderer.kt`):** Každý útok (Bow, ThrowingAxe, Sword, FlameSpheres, Mjolnir, FallingAxe, Fireball, ChainLightning, Thunderstrike) obsahuje vlastný renderer pre projektily, špeciálne efekty a UI ikonky.
4. **Nulová Alokácia Pamäte (Zero-Allocation Render Loop):** Všetky renderery udržiavajú vlastné predalokované `Paint`, `Path` a `RectF` objekty pre vysoký počet snímok za sekundu (60+ FPS) bez vyvolávania Garbage Collectora.

---

## 🎥 Kamera a Škandinávska Krajina

* **Kamera:** Dynamicky zarovnaná do stredu na pozíciu hrdinu:
  ```kotlin
  val cameraX = player.x - screenWidth / 2f
  val cameraY = player.y - screenHeight / 2f
  ```
* **Procedurálna Severská Krajina (`drawScandinavianLandscape`):** Procedurálne lúky, ihličnaté lesy so smrekmi, machovými balvanmi, padnutými kmeňmi a starobylými runovými kameňmi so žiarivou runou na základe biómového šumu (`scandiNoise`).

---

## 💥 Vyskakujúce Čísla Poškodenia (`DamageText`)

Pri každom zásahu nepriateľa vznikne na jeho pozícii vyskakujúce číslo poškodenia:

* **Pohyb:** Stúpa nahor (`y -= 110f * deltaTime`) a počas `0.7 s` postupne vybledne (fade out).
* **Bežný Zásah:** Čisté biele číslo (`"1"`, `"2"`).
* **Kritický Zásah (Crit):** Väčšie **sýtozlaté číslo s červeno-oranžovým tieňom** a vykričníkom (`"2!"`, `"4!"`, `"10!"`).

---

## 🧹 Čistenie Pamäte a XP Orbov

* **Despawn Radius:** Ak sa bežný nezozobraný XP orb vzdiali od hrdinu o viac ako **2 500 px**, automaticky sa vymaže z aktívnej pamäte. **Červené boss level-up orby (`XpOrbType.LEVEL_UP_RED`) sa nikdy nedespawnujú.**
* **Počítadlo `accumulatedDespawnedXp`:** Hodnota vyčistených bežných orbov sa nezahodí, ale pričítava sa do počítadla pre budúci **Magnet na XP**.
