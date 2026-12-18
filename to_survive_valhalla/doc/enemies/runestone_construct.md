# Nepriateľ: Runový Golem (Runestone Construct)

Dokumentácia pre ťažkého obrneného konštrukta **Runový Golem** (`RunestoneConstruct`), vychádzajúceho z vizuálneho návrhu č. 1 (*Classic Runestone Construct*).

Súbory v kóde:
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/runestoneconstruct/RunestoneConstruct.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/runestoneconstruct/RunestoneConstructRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **`baseHp`** | `24` | Vysoký základný počet životov (škáluje sa aditívne podľa levelu a 80 s intervalov). |
| **`speed`** | `95.0 px/s` | Pomalý, ťažkopádny pohyb masívneho kamenného konštrukta. |
| **`radius`** | `50.0 px` | Veľký kolízny polomer kamenného tela golema. |
| **Poškodenie hrdinovi** | `5.0 HP / útok` | Pri dotyku s hrdinom udrie ťažkou kamennou päsťou za `5.0 HP` každých `1.5 s`. |
| **Šanca na Crit** | `0 %` (`0.0`) | Stabilný ťažký zásah bez kritického násobiteľa. |

---

## 🌊 Konfigurácia Vĺn a Škálovania (`Config`)

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **Čas štartu (`startTimeSeconds`)** | `0 s` | Objavuje sa od začiatku hry (v `DefaultSurvivalLevel`; v `TestingLevel` manuálne cez `TEST SETTINGS`). |
| **Frekvencia (`spawnIntervalSeconds`)** | `0.5 s` | Vytvára novú vlnu každých `0.5 s`. |
| **Fáza nábehu (`warmupDurationSeconds`)** | `20 s` | Prvých 20 sekúnd sa spawnuje `2 ks` za vlnu. |
| **Cieľové množstvo (`targetSpawnQuantity`)** | `5 ks` | Plné množstvo po nábehu. |
| **Max aktívnych na mape (`maxActiveCount`)** | `15` | Maximálny okamžitý počet živých Runových Golemov na bojisku. |
| **Koniec spawnu (`endTimeSeconds`...)** | `null` | Generuje sa donekonečna. |

---

## 🎨 Vykresľovanie (`RunestoneConstructRenderer`)

* 2D cel-shaded vektorový model **Classic Runestone Construct**:
  * Obrovské zoskupenie levitujúcich blokov machovej žuly (`#26292E`, `#525861`, `#7D8590`) s machovými plochami (`#35522B`, `#5A8245`) a tmavým obrysom (`#101318`).
  * Pulzujúce centrálne modré runové jadro, energetické väzby držiace bloky pokope, praskliny plné svietiacej modrej energie a vyryté staroseverské runy (`#3B82F6`, `#93C5FD`, `#EFF6FF`).
  * Levitujúca monolitická hlava so žiariacim modrým priezorom, ťažké kamenné päste so sekovou/úderovou animáciou pri kontakte a orbitujúce kamenné úlomky.
  * Žiariaci runový kruh na zemi pod golemom a podpora červenej pulzujúcej aury pri buffe zo zavytia bossa `AlphaWildWolfBoss`.
  * Pre-alokované `Paint`, `Path`, `RectF` a `RadialGradient` objekty pre nulovú alokáciu v render slučke.

---

## 💀 Smrť a Drop Skúseností (XP)

* Po klesnutí HP na `0` Runový Golem zomrie (`isAlive = false`) a na mieste smrti vypadne **XpOrb** s hodnotou **1 XP**.
