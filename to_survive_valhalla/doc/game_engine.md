# Herný Engine a Render (Game Engine)

Dokumentácia hernej logiky, grafického štýlu, kamery, mriežky sveta, HUD, vyskakujúcich čísel poškodenia, pamäťového čistenia a modularizovanej architektúry vykresľovania v **To Survive Valhalla**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/game/GameEngine.kt`
* `com/example/tosurvivevalhalla/game/GameLoop.kt`
* `com/example/tosurvivevalhalla/game/GameRenderer.kt`
* `com/example/tosurvivevalhalla/game/GameState.kt`
* `com/example/tosurvivevalhalla/game/DamageText.kt`
* **Renderery v zložkách domén:**
  * `com/example/tosurvivevalhalla/player/PlayerRenderer.kt`
  * `com/example/tosurvivevalhalla/enemies/walkingtree/WalkingTreeRenderer.kt`
  * `com/example/tosurvivevalhalla/enemies/wildwolf/WildWolfRenderer.kt`
  * `com/example/tosurvivevalhalla/equipment/active/*/ *Renderer.kt`

---

## 🖌️ Grafický Štýl a Princípy Vykresľovania

V hre **To Survive Valhalla** sa využívá **2D Cel-Shaded Vektorová Grafika (Procedurálne Canvas Kreslenie s Obrysmi)**. Pôvodný 16x16 pixel-art bol nahradený moderným cel-shaded štýlom s vysokou úrovňou detailov.

### 1. Cel-Shading a Obrysy (Contour & Stroke Outlines)
* Všetky herné entity, postavy a zbrane sa kreslia procedurálne cez Android `Canvas` pomocou geometrických ciest a primitív (`Path`, `drawCircle`, `drawRoundRect`, `drawArc`, `drawOval`).
* **Výrazné obrysy:** Objekty využívajú tmavé kontúrové čiary s zaoblenými kĺbmi a koncovkami (`strokeJoin = Paint.Join.ROUND`, `strokeCap = Paint.Cap.ROUND`), čo vytvára komiksový cel-shaded vzhľad.

### 2. Vrstvenie Svetla a Tieňa (Multi-Tone Flat Shading)
* Každá časť spritu využíva trojstupňové vrstvenie farieb pre dosiahnutie 3D objemu na 2D ploche:
  - **Základná farba:** Hlavný odtieň plochy (napr. tunika, srsť, kôra).
  - **Tieňový tón:** Tmavší odtieň pre zatienené miesta (pod plášťom, vnútorná strana nôh, líca).
  - **Svetelný odlesk (Highlight):** Svetlý tón na záhyboch, kovových hranách prilby a ostriach zbraní.

### 3. Procedurálna a Kostrová Animácia (Procedural Animation & Physics)
* **Hrdina (`PlayerRenderer`):** Plynulé dýchanie, odpruženie trupu (`bodyBobY`), náklon pri chôdzi (`bodyLeanDeg`), vlnenie plášťa vo vetre (`cloakFlutter`), kmitanie brady a napínanie tisového luku.
* **Horský Vlk (`WildWolfRenderer`):** Reálny pohyb cvalu, nezávislé kmitanie hlavy, chvosta, uší, labiek a prachu od labiek.
* **Démonický Peň (`WalkingTreeRenderer`):** Ťažkopádny kolísavý krok, kývajúce sa haluze, sukovité korene a pulzujúce červené oči (`eyePulse`).

### 4. Elementárne a Časticové Efekty (FX)
* **Blesky (Chain Lightning, Thunderstrike, Mjolnir):** Štvorvrstvový plazmový efekt (tmavofialová aura $\rightarrow$ azúrový obal $\rightarrow$ elektrická žltá $\rightarrow$ bielo-žeravé jadro) doplnený o deterministický kmitajúci jitter (`electricHash`).
* **Oheň (Fireball, Flame Spheres, Burn DoT):** Kométové chvosty s vlniacimi sa bočnými plamennými jazykmi a prúdom odletujúcich žeravých iskier.
* **Seky a Vír (Sword, Throwing Axe, Falling Axe):** Zlaté a azúrové víry, zužujúce sa polmesiace (crescent slash path) a motion blur.

---

## 🎨 Modularizovaná Architektúra Vykresľovania (`GameRenderer`)

Hlavná vykresľovacia trieda `GameRenderer` riadi transformáciu kamery, svetové pozadie, HUD a modálne okná. Samotné vykresľovanie jednotlivých herných entít a útokov je delegované na samostatné renderery umiestnené priamo v zložkách danej domény:

1. **Hráč (`player/PlayerRenderer.kt`):** Vykresľovanie spritu hrdinu, vlajúceho plášťa, prilby, brady, nôh, luku a stôp prachu.
2. **Nepriatelia (`enemies/*/ *Renderer.kt`):**
   * `WalkingTreeRenderer`: Démonický peň, mach, rozštiepená koruna, koreňové nohy, haluzové ruky a svietiace oči.
   * `WildWolfRenderer`: Dravý horský vlk, vrstvená srsť, plynulý cval, vlnivý chvost a nadočnicové oblúky.
3. **Aktívne Útoky (`equipment/active/*/ *Renderer.kt`):** Každý útok (Bow, ThrowingAxe, Sword, FlameSpheres, Mjolnir, FallingAxe, Fireball, ChainLightning, Thunderstrike) obsahuje vlastný renderer pre projektily, špeciálne efekty a UI ikonky.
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

* **Despawn Radius:** Ak sa nezozobraný XP orb vzdiali od hrdinu o viac ako **2 500 px**, automaticky sa vymaže z aktívnej pamäte.
* **Počítadlo `accumulatedDespawnedXp`:** Hodnota vyčistených orbov sa nezahodí, ale pričítava sa do počítadla pre budúci **Magnet na XP**.
