# Nepriateľ: Draugr Bojovník (Draugr Raider)

Dokumentácia pre nemŕtveho vikingského nepriateľa **Draugr Bojovník** (`DraugrRaider`), vychádzajúceho z vizuálneho návrhu č. 1 (*Classic Draugr Raider*).

Súbory v kóde:
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/draugrraider/DraugrRaider.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/draugrraider/DraugrRaiderRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **`baseHp`** | `6` | Základný počet životov (škáluje sa aditívne podľa levelu a 80 s intervalov). |
| **`speed`** | `175.0 px/s` | Rýchlosť pochodu nemŕtveho bojovníka. |
| **`radius`** | `38.0 px` | Kolízny polomer tela bojovníka. |
| **Poškodenie hrdinovi** | `2.0 HP / útok` | Pri dotyku s hrdinom sekne zhrdzavenou bradatou sekerou za `2.0 HP` každú `1.0 s`. |
| **Šanca na Crit** | `0.10` (10 %) | 10 % šanca na kritický zásah za `2×` poškodenie (`4.0 HP`). |

---

## 🌊 Konfigurácia Vĺn a Škálovania (`Config`)

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **Čas štartu (`startTimeSeconds`)** | `0 s` | Objavuje sa od začiatku hry (v `DefaultSurvivalLevel`; v `TestingLevel` manuálne cez `TEST SETTINGS`). |
| **Frekvencia (`spawnIntervalSeconds`)** | `0.5 s` | Vytvára novú vlnu každých `0.5 s`. |
| **Fáza nábehu (`warmupDurationSeconds`)** | `20 s` | Prvých 20 sekúnd sa spawnuje `2 ks` za vlnu. |
| **Cieľové množstvo (`targetSpawnQuantity`)** | `5 ks` | Plné množstvo po nábehu. |
| **Max aktívnych na mape (`maxActiveCount`)** | `15` | Maximálny okamžitý počet živých Draugr Bojovníkov na bojisku. |
| **Koniec spawnu (`endTimeSeconds`...)** | `null` | Generuje sa donekonečna. |

---

## 🎨 Vykresľovanie (`DraugrRaiderRenderer`)

* 2D cel-shaded vektorový model **Classic Draugr Raider**:
  * Zvetraná modrosivá koža (`#5B7082` / `#3B4B59`), tmavá tunika (`#1E262E` – `#3E4E5E`), potrhaný kožušinový golier (`#6D6860`) a vlajúci roztrhaný plášť.
  * Hrdzavá železná prilba *spangenhelm* s prasklinou a nánosníkom (`#5C6C7A` / `#8B5A3C`) a žiarivé bledomodré nemŕtve oči (`#67E8F9` / `#ECFEFF`) s jemným pulzovaním.
  * Prasknutý okrúhly vikingský štít s reálne vyštiepeným okrajom (presvitá herné pozadie) a zabodnutým zlomeným šípom.
  * Zhrdzavená bradatá sekera so sekovou animáciou a chladným oblúkom švihu pri útoku na hrdinu.
  * Podpora červenej pulzujúcej aury pri buffe zo zavytia bossa `AlphaWildWolfBoss`.
  * Pre-alokované `Paint`, `Path`, `RectF` a `RadialGradient` objekty pre nulovú alokáciu v render slučke.

---

## 💀 Smrť a Drop Skúseností (XP)

* Po klesnutí HP na `0` Draugr Bojovník zomrie (`isAlive = false`) a na mieste smrti vypadne **XpOrb** s hodnotou **1 XP**.
