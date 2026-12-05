# Nepriateľ: WalkingTree (Chodiaci strom)

Dokumentácia pre základného nepriateľa **WalkingTree**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/enemies/walkingtree/WalkingTree.kt`
* `com/example/tosurvivevalhalla/enemies/walkingtree/WalkingTreeRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **`baseHp`** | `10` | Základný počet životov (škáluje sa podľa levelu a času od štartu). |
| **`speed`** | `140.0 px/s` | Rýchlosť chôdze nepriateľa (hrdina s 520 px/s mu dokáže poľahky ujsť). |
| **`radius`** | `36.0 px` | Kolízny polomer pre zásah zbraňami a kontaktné poškodenie hrdinu. |
| **Poškodenie hrdinovi** | `1.0 HP/s` | Pri dotyku s hrdinom udeľuje kontaktné poškodenie 1 HP za sekundu. |

---

## 🌊 Konfigurácia Vĺn a Škálovania (`Config`)

Tento nepriateľ sa spawnuje od 0. sekundy hry a jeho spawn nie je ničím limitovaný.

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **Čas štartu (`startTimeSeconds`)** | `0 s` | Objavuje sa ihneď od začiatku hry. |
| **Frekvencia (`spawnIntervalSeconds`)** | `1.0 s` | Vytvára novú vlnu každú 1 sekundu. |
| **Fáza nábehu (`warmupDurationSeconds`)**| `0 s` | Žiadny pomalý nábeh, rovno ide na plný výkon. |
| **Množstvo pri nábehu (`warmupSpawnQuantity`)**| `1 ks` | Množstvo počas fázy nábehu. |
| **Cieľové množstvo (`targetSpawnQuantity`)**| `1 ks` | Plné množstvo nepriateľov v každej vlne. |
| **Koniec spawnu (`endTimeSeconds`...)** | `null` | Generuje sa donekonečna. |

---

## 🎨 Vykresľovanie (`WalkingTreeRenderer`)

WalkingTree je vykresľovaný pomocou dedikovanej triedy `WalkingTreeRenderer` v balíčku `enemies/walkingtree/`:
* 2D cel-shaded vektorový dizajn pňa s rozštiepenou korunou, sukovitými koreňovými nohami, haluzovými rukami-pazúrmi, zeleným machom a žeravými červenými očami.
* Pre-alokované `Paint` a `Path` objekty pre nulovú záťaž pamäte.

---

## 💀 Smrť a Drop Skúseností (XP)

* Po klesnutí HP na `0` nepriateľ zhasne (`isAlive = false`) a vyvolá spätné volanie `onDied(x, y)`.
* Na presnom mieste jeho úmrtia vznikne gulička skúseností **XpOrb** s hodnotou **1 XP**.
