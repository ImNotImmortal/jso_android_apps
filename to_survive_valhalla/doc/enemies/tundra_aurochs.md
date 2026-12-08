# Nepriateľ: Tundrový zubor (Tundra Aurochs)

Dokumentácia pre odolného bežného nepriateľa **Tundrový zubor** (`TundraAurochs`), vychádzajúceho z vizuálneho návrhu č. 1 (*Tundrový Zubor / Tundra Aurochs*).

Súbory v kóde:
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/aurochs/TundraAurochs.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/aurochs/TundraAurochsRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **`baseHp`** | `5` | Základný počet životov (škáluje sa aditívne podľa levelu a 80 s intervalov). |
| **`speed`** | `180.0 px/s` | Základná rýchlosť behu zubra. |
| **Útok – Zrýchlený nájazd** | každých `5.0 s` na `2.0 s` → `220.0 px/s` | Každých 5 sekúnd na 2 sekundy zrýchli zo `180` na `220 px/s` (`+40 px/s`) so zníženým nájazdovým postojom a prúdom pary. |
| **Regenerácia životov** | `0.5 HP / s` | Priebežne si obnovuje `0.5 HP` každú sekundu (`+1 HP` každé 2 sekundy), nikdy nepresiahne `maxHp`. |
| **`radius`** | `44.0 px` | Kolízny polomer mohutnejšieho tela zubra. |
| **Poškodenie hrdinovi** | `2.0 HP / s` | Pri dotyku s hrdinom udeľuje základné poškodenie `2.0 HP` každú `1.0 s`. |
| **Šanca na Crit** | `0.0` (0 %) | Bez kritických zásahov. |

---

## 🌊 Konfigurácia Vĺn a Škálovania (`Config`)

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **Čas štartu (`startTimeSeconds`)** | `0 s` | Objavuje sa od začiatku hry. |
| **Frekvencia (`spawnIntervalSeconds`)** | `0.5 s` | Vytvára novú vlnu každých `0.5 s`. |
| **Fáza nábehu (`warmupDurationSeconds`)** | `20 s` | Prvých 20 sekúnd sa spawnuje `2 ks` za vlnu. |
| **Cieľové množstvo (`targetSpawnQuantity`)** | `5 ks` | Plné množstvo po nábehu. |
| **Max aktívnych na mape (`maxActiveCount`)** | `15` | Maximálny okamžitý počet živých tundrových zubrov na bojisku. |
| **Koniec spawnu (`endTimeSeconds`...)** | `null` | Generuje sa donekonečna. |

---

## 🎨 Vykresľovanie (`TundraAurochsRenderer`)

* 2D cel-shaded vektorový model **Tundrový Zubor**:
  * Mohutný svalnatý predný hrb s huňatou tmavohnedou hrivou (`#1A120E` – `#5C3D2B`), svetlejšie zadné telo (`#6E4C36`) a mesačný rim-light (`#B89878`).
  * Zahnuté slonovinové rohy s tmavými hrotmi, fŕkajúca para z nozdier a jantárové oči, ktoré sa počas `2 s` zrýchlenia rozžiaria do oranžovo-červena (`#FF5A1F`) spolu s rýchlostnými prúžkami a hustejším prachom od kopýt.
  * Jemný zelený vizuálny záblesk (`+`) nad hrbom pri každom doplnení `+1 HP` regeneráciou.
  * Pre-alokované `Paint`, `Path` a `RectF` objekty pre nulovú alokáciu v render slučke.

---

## 💀 Smrť a Drop Skúseností (XP)

* Po klesnutí HP na `0` zubor zomrie (`isAlive = false`), regenerácia sa zastaví a na mieste smrti vypadne **XpOrb** s hodnotou **1 XP**.
