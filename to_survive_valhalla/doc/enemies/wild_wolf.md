# Nepriateľ: Wild wolf (Divoký horský vlk)

Dokumentácia pre rýchleho dravého nepriateľa **Wild wolf (Divoký vlk)**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/wildwolf/WildWolf.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/wildwolf/WildWolfRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **`baseHp`** | `3` | Základný počet životov (škáluje sa podľa levelu a času od štartu). |
| **`speed`** | `210.0 px/s` | Rýchlosť cvalu vlka (rýchlejší ako WalkingTree s 140 px/s). |
| **`radius`** | `36.0 px` | Kolízny polomer pre zranenie a kontaktné poškodenie hrdinu. |
| **Poškodenie hrdinovi** | `2.0 HP/s` | Pri dotyku s hrdinom udeľuje poškodenie 2 HP za sekundu. |
| **Šanca na Crit** | `0.10` (10%) | 10% šanca na udelenie dvojnásobného kritického zásahu hrdinovi. |

---

## 🌊 Konfigurácia Vĺn a Škálovania (`Config`)

Tento nepriateľ sa spawnuje od 0. sekundy hry s limitom maximálne 15 aktívnych kusov naraz.

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **Čas štartu (`startTimeSeconds`)** | `0 s` | Objavuje sa ihneď od začiatku hry. |
| **Frekvencia (`spawnIntervalSeconds`)** | `0.5 s` | Vytvára novú vlnu každých 0.5 sekundy. |
| **Fáza nábehu (`warmupDurationSeconds`)**| `20 s` | Prvých 20 sekúnd sa spawnuje menšie množstvo (2 ks per wave). |
| **Množstvo pri nábehu (`warmupSpawnQuantity`)**| `2 ks` | Množstvo počas fázy nábehu. |
| **Cieľové množstvo (`targetSpawnQuantity`)**| `5 ks` | Plné množstvo nepriateľov v každej vlne po nábehu. |
| **Max aktívnych na mape (`maxActiveCount`)** | `15` | Maximálny okamžitý počet bežne spawnutých živých vlkov na bojisku (extra vlci privolaní bossom `AlphaWildWolfBoss` sú nad rámec). |
| **Koniec spawnu (`endTimeSeconds`...)** | `null` | Generuje sa donekonečna. |

---

## 🎨 Vykresľovanie (`WildWolfRenderer`)

Vlky sú vykresľované pomocou dedikovanej triedy `WildWolfRenderer` v balíčku `nonplayercharacters/enemies/wildwolf/` podľa agresívneho modelu **Besný lovec (Feral Timber Alpha)**:
* 2D cel-shaded vektorový dizajn s prikrčeným loveckým cvalom, hlavou vysunutou v línii chrbtice, sklopenými ušami, zubatou naježenou srsťou, ostrými pazúrmi a rozďavenou vrčiacou papuľou s hornými aj spodnými tesákmi a slinami.
* Tmavá studená lesná paleta (`#181B20` – `#777E87`) s mesačným rim-lightom (`#9AB0C4`) a jantárovými predátorskými očami pre výrazný kontrast na tmavom pozadí bojiska.
* Dynamická animácia cvalu s prášením od labiek a chňapnutie čeľusťou s výpadom pri boji zblízka synchronizované s `attackCooldownTimer`.
* Pri aktívnom buffe zo zavytia bossa `AlphaWildWolfBoss` (`isHowlBuffActive`) pulzuje pod vlkom zvnútra von mäkká červená radiálna žiara bez obvodových kruhov (škálovaná cez `u`, polovičná oproti 2× väčšiemu bossovi).
* Pre-alokované `Paint`, `Path`, `RadialGradient` a `RectF` objekty pre nulovú záťaž pamäte (zero-allocation render loop).

---

## 💀 Smrť a Drop Skúseností (XP)

* Po klesnutí HP na `0` vlk zhasne (`isAlive = false`) a vyvolá spätné volanie `onDied(x, y)`.
* Na mieste úmrtia vznikne gulička skúseností **XpOrb** s hodnotou **1 XP**.
