# Nepriateľ: WalkingTree (Chodiaci strom)

Dokumentácia pre základného nepriateľa **WalkingTree**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/walkingtree/WalkingTree.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/walkingtree/WalkingTreeRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **`baseHp`** | `2` | Základný počet životov (škáluje sa aditívne podľa levelu a 80 s intervalov). |
| **`speed`** | `140.0 px/s` | Rýchlosť chôdze nepriateľa (hrdina s 350 px/s mu dokáže poľahky ujsť). |
| **`radius`** | `36.0 px` | Kolízny polomer pre zásah zbraňami a kontaktné poškodenie hrdinu. |
| **Poškodenie hrdinovi** | `1.0 HP/útok` | Pri dotyku s hrdinom udeľuje kontaktné poškodenie 1 HP za útok (cooldown `1.0 s`). |

---

## 🌊 Konfigurácia Vĺn a Škálovania (`Config`)

Tento nepriateľ sa spawnuje od 0. sekundy hry s limitom maximálne 35 aktívnych kusov naraz.

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **Čas štartu (`startTimeSeconds`)** | `0 s` | Objavuje sa ihneď od začiatku hry. |
| **Frekvencia (`spawnIntervalSeconds`)** | `0.5 s` | Vytvára novú vlnu každých 0.5 sekundy. |
| **Fáza nábehu (`warmupDurationSeconds`)**| `20 s` | Prvých 20 sekúnd sa spawnuje menšie množstvo (2 ks za vlnu). |
| **Množstvo pri nábehu (`warmupSpawnQuantity`)**| `2 ks` | Množstvo počas fázy nábehu. |
| **Cieľové množstvo (`targetSpawnQuantity`)**| `5 ks` | Plné množstvo nepriateľov v každej vlne po nábehu. |
| **Max aktívnych na mape (`maxActiveCount`)** | `35` | Maximálny okamžitý počet živých kusov na bojisku. |
| **Koniec spawnu (`endTimeSeconds`...)** | `null` | Generuje sa donekonečna. |

---

## 🎨 Vykresľovanie (`WalkingTreeRenderer`)

WalkingTree je vykresľovaný pomocou dedikovanej triedy `WalkingTreeRenderer` v balíčku `nonplayercharacters/enemies/walkingtree/`:
* 2D cel-shaded vektorový dizajn pňa s rozštiepenou korunou, sukovitými koreňovými nohami, haluzovými rukami-pazúrmi, zeleným machom a žeravými červenými očami.
* Pre-alokované `Paint` a `Path` objekty pre nulovú záťaž pamäte.

---

## 💀 Smrť a Drop Skúseností (XP)

* Po klesnutí HP na `0` nepriateľ zhasne (`isAlive = false`) a vyvolá spätné volanie `onDied(x, y)`.
* Na presnom mieste jeho úmrtia vznikne gulička skúseností **XpOrb** s hodnotou **1 XP**.
