# Herný Engine a Render (Game Engine)

Dokumentácia hernej logiky, kamery, mriežky sveta, HUD, vyskakujúcich čísel poškodenia a pamäťového čistenia v **To Survive Valhalla**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/game/GameEngine.kt`
* `com/example/tosurvivevalhalla/game/GameLoop.kt`
* `com/example/tosurvivevalhalla/game/GameRenderer.kt`
* `com/example/tosurvivevalhalla/game/GameState.kt`
* `com/example/tosurvivevalhalla/game/DamageText.kt`

---

## 🎥 Kamera a Kvázi Nekonečný Svet

* **Kamera:** Dynamicky zarovnaná do stredu na pozíciu hrdinu:
  ```kotlin
  val cameraX = player.x - screenWidth / 2f
  val cameraY = player.y - screenHeight / 2f
  ```
* **Nekonečná mriežka:** Vykresľuje sa procedurálne podľa dlaždíc (`tileSize = 120 px`) so šachovnicovým vzorom, severskými kamienkami a machom pre jasný pocit pohybu v priestore.

---

## 💥 Vyskakujúce Čísla Poškodenia (`DamageText`)

Pri každom zásahu nepriateľa šípom vznikne na jeho pozícii vyskakujúce číslo poškodenia:

* **Pohyb:** Stúpa nahor (`y -= 110f * deltaTime`) a počas `0.7 s` postupne vybledne (fade out).
* **Bežný Zásah:** Čisté biele číslo (`"1"`, `"2"`).
* **Kritický Zásah (Crit):** Väčšie **sýtozlaté číslo s červeno-oranžovým tieňom** a vykričníkom (`"2!"`, `"4!"`, `"10!"`).

---

## 🧹 Čistenie Pamäte a XP Orbov

* **Despawn Radius:** Ak sa nezozobraný XP orb vzdiali od hrdinu o viac ako **2 500 px**, automaticky sa vymaže z aktívnej pamäte.
* **Počítadlo `accumulatedDespawnedXp`:** Hodnota vyčistených orbov sa nezahodí, ale pričítava sa do počítadla pre budúci **Magnet na XP**.
