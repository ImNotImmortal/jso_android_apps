# Dread Huntsman (Boss — Kostný Lovec)

Dokumentácia boss nepriateľa **Dread Huntsman** (*vizuálny boss model B1: Kostný Lovec / Dread Huntsman*), vychádzajúceho z línie klasického [Draugr Lukostrelca](draugr_bonebow.md).

Súbory v kóde:
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/dreadhuntsmanboss/DreadHuntsmanBoss.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/dreadhuntsmanboss/BoneArrowRainZone.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/dreadhuntsmanboss/DreadHuntsmanBossRenderer.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/draugrbonebow/CursedArrowFireTrail.kt`

---

## 📊 Základné Štatistiky a Spawn Pravidlá

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **Typ (`typeId`)** | `dread_huntsman_boss` | Jedinečný identifikátor bossa. |
| **Meno (`name`)** | `Dread Huntsman` | Zobrazené nad hornou boss HP lištou v HUD. |
| **Veľkosť / Polomer (`radius`)** | `68.0 px` (`2×` Draugr Lukostrelec) | Dvojnásobné rozmery aj kolízny polomer oproti [Draugr Lukostrelcovi](draugr_bonebow.md) (`34 px`). |
| **Zdravie (`maxHp`)** | `15×` aktuálne HP Draugr Lukostrelca | Dynamicky sa škáluje ako **15-násobok aktuálneho škálovaného HP** bežného [Draugr Lukostrelca](draugr_bonebow.md) v momente spawnu (základ `60 HP` na Lvl 1 v `0 s`). |
| **Rýchlosť pohybu (`speed`)** | `155.0 px/s` | Zhodná základná rýchlosť s klasickým Draugr Lukostrelcom (`0.90×` pri ústupe). |
| **Bojový odstup** | `380–520 px` | Udržiava si od hrdinu bezpečný strelecký odstup; počas prípravy a zoslania kúziel stojí pevne na mieste. |
| **Podmienka spawnu** | `100` zabití `DraugrBonebow` | Spawne sa presne **1× za hru** (`maxTotalSpawns = 1`, `maxActiveCount = 1`). |
| **Odmena po smrti** | Červená XP gulička | `isBoss = true` → po smrti dropne `XpOrbType.LEVEL_UP_RED` (+1 celý level). |

---

## 🏹 3 Kúzla / Útoky Bossa

### 1. Prekliaty šíp (`3 HP` + nekonečný let + `5 s` horiaca zem)
* Priamy výstrel rýchleho prierazného boss šípu (`500 px/s`, `isBossProjectile = true`, `piercesPlayer = true`, `maxRange = +∞`) smerom na aktuálnu pozíciu hrdinu.
* Pred výstrelom natiahne tetivu na **`0.45 s`**, pričom hrot šípu aj oči zreteľne zosilnia žiaru.
* Šíp preletí do nekonečna (nezastaví sa ani po zásahu hrdinu, pri priamom zásahu udelí **`3.0 HP`** raz) a v celej svojej trajektórii zanecháva na **`5.0 s`** horiacu zem ([CursedArrowFireTrail](../../app/src/main/java/com/example/tosurvivevalhalla/nonplayercharacters/enemies/draugrbonebow/CursedArrowFireTrail.kt), polovičná šírka `26 px`).
* Ak hrdina stojí v aktívnom ohni, utrpí pravidelné ohnivé poškodenie **`1.0 HP` každých `0.5 s`** (`2.0 HP/s`; cooldown `1.90 s`, úvodné oneskorenie `0.80 s`).

### 2. Vejárová salva — 3 šípy (`3 HP` za šíp)
* Po `0.55 s` natiahnutí 3 šípov naraz (so zemným `30°` výstražným vejárovým telegrafom) vystrelí **3 šípy v rozptyle `30°`** (`-15°`, `0°`, `+15°`, rýchlosť `460 px/s`).
* Každý šíp udelí pri zásahu **`3.0 HP`**, čím výrazne sťažuje uhýbanie do strany (cooldown `4.40 s`, úvodné oneskorenie `2.60 s`).

### 3. Dážď kostných šípov (`6 HP`, 3 kruhy po `110 px` naraz, varovanie `1.0 s`)
* Boss zdvihne veľký rohový luk k oblohe (`0.40 s` zoslanie) a vystrelí salvu do vzduchu.
* Na zemi sa naraz vyznačia **3 pulzujúce výstražné kruhy** ([BoneArrowRainZone](../../app/src/main/java/com/example/tosurvivevalhalla/nonplayercharacters/enemies/dreadhuntsmanboss/BoneArrowRainZone.kt)), každý s polomerom **`110 px`**: jeden priamo pod hrdinom a dva po stranách v smere pohybu / mierenia (odstup `305 px`, `±65°`), čím obmedzujú únikové smery.
* Po **`1.0 s`** dopadnú do všetkých 3 kruhov salvy kostných šípov naraz; ak sa hrdina nachádza v zasiahnutom kruhu, utrpí **`6.0 HP`** (cooldown `6.50 s`, úvodné oneskorenie `4.50 s`).

---

## 🎨 Vizuál (*Kostný Lovec / Dread Huntsman*, `DreadHuntsmanBossRenderer`)

* **Model:** 2× väčší prastarý kostlivý majster lovu s rozvetvenými jeleními parohmi, zlatou korunkou nad špicatou tmavozelenou kapucňou, vybielenou lebkou s azúrovou svetelnou stopou oka, zotletým plášťom so zlatým lemom a sponou, kosteným ramenným chráničom, veľkým 5-šípovým tulcom a obrovským rohovým lukom s trofejnou lebkou.
* **Testovací level:** V `TestingLevel` (tlačidlo **TEST HRA** → Pauza → **TEST SETTINGS**) možno `Dread Huntsman` kedykoľvek zapnúť a vyvolať okamžite bez podmienky 100 zabití (po jeho smrti sa znova spawne po ďalšom potvrdení `POTVRDIŤ`).
