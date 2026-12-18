# Runarok (Boss — Prastarý Runový Titán)

Dokumentácia boss nepriateľa **Runarok** (*vizuálny boss model B1: Ancient Runestone Titan*), vychádzajúceho z línie bežného [Runového Golema](runestone_construct.md).

Súbory v kóde:
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/runarokboss/RunarokBoss.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/runarokboss/SeismicRingWave.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/runarokboss/RunestoneMine.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/runarokboss/RunarokBossRenderer.kt`

---

## 📊 Základné Štatistiky a Spawn Pravidlá

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **Typ (`typeId`)** | `runarok_boss` | Jedinečný identifikátor bossa. |
| **Meno (`name`)** | `Runarok` | Zobrazené nad hornou boss HP lištou v HUD. |
| **Veľkosť / Polomer (`radius`)** | `100.0 px` (`2×` Runový Golem) | Dvojnásobné rozmery aj kolízny polomer oproti [Runovému Golemovi](runestone_construct.md) (`50 px`). |
| **Zdravie (`maxHp`)** | `15×` aktuálne HP Runového Golema | Dynamicky sa škáluje ako **15-násobok aktuálneho škálovaného HP** bežného [Runového Golema](runestone_construct.md) v momente spawnu (základ `360 HP` na Lvl 1 v `0 s`). |
| **Rýchlosť pohybu (`speed`)** | `95.0 px/s` | Ťažkopádny monolitický postup zhodný s bežným Runovým Golemom; pri zosielaní špeciálnych útokov stojí pevne na mieste. |
| **Kontaktný úder** | `5.0 HP` / `1.5 s` | Ťažký kontaktný úder kamennou päsťou (`critChance = 0 %`). |
| **Podmienka spawnu** | `100` zabití `RunestoneConstruct` | Spawne sa presne **1× za hru** (`maxTotalSpawns = 1`, `maxActiveCount = 1`). |
| **Odmena po smrti** | Červená XP gulička | `isBoss = true` → po smrti dropne `XpOrbType.LEVEL_UP_RED` (+1 celý level). |

---

## ⚡ 3 Špeciálne Útoky Bossa

### 1. Rotujúce runové lúče (`3.0 s` zastavenie, `2` protiľahlé lúče `340 px`, `3.0 HP / 0.4 s`)
* Boss sa zastaví na mieste na **`3.0 s`** a zo svojho hrudného zafírového jadra vysiela **2 protiľahlé modré energetické lúče** s dĺžkou **`340 px`** (polovičná šírka `16 px`), ktoré sa pomaly otáčajú okolo golema (`1.05 rad/s`).
* Pri zasiahnutí hrdinu lúčom udeľuje priebežné poškodenie **`3.0 HP` každých `0.4 s`** (cooldown `8.0 s`, úvodné oneskorenie `2.4 s`, dosah spustenia `440 px`).

### 2. Seizmický kruh (úder päsťami → expandujúci prstenec `80 → 360 px`, `5.0 HP`)
* Boss zdvihne obe masívne kamenné päste nad hlavu (`0.45 s` telegraf s výstražným `80 px` kruhom), udrie nimi do zeme a vypustí expandujúci prstenec runovej energie ([SeismicRingWave](../../app/src/main/java/com/example/tosurvivevalhalla/nonplayercharacters/enemies/runarokboss/SeismicRingWave.kt)).
* Prstenec sa šíri von z polomeru **`80 px` až na `360 px`** počas `1.15 s` (šírka prstenca `±22 px`). Ak prstenec prejde cez hrdinu, udelí jednorazovo **`5.0 HP`** (cooldown `6.0 s`, úvodné oneskorenie `1.1 s`, dosah spustenia `420 px`).

### 3. Runová mína (kamenný znak uložený `10.0 s` → výbuch po `10.0 s` alebo pri stúpení hráča, `100 px`, `6.0 HP` hráčovi aj nepriateľom; pri `≤ 50 % HP` 3 míny)
* Po krátkom zoslaní (`0.35 s`) položí boss na zem v blízkosti hráča (pred jeho smer pohybu, do max. `380 px` od bossa) svietiaci vyrytý kamenný znak ([RunestoneMine](../../app/src/main/java/com/example/tosurvivevalhalla/nonplayercharacters/enemies/runarokboss/RunestoneMine.kt)).
* Keď životy bossa klesnú na **`50 %` a menej**, položí namiesto jednej míny naraz **3 runové míny** rozostavené okolo hráča (hlavná pred hráčom + dve bočné v rozostupe `±115°` vo vzdialenosti `210 px`).
* Mína zostáva na zemi uložená **`10.0 s`** (zobrazuje sa zapĺňajúci sa `100 px` kruh výbuchu) a **vybuchne buď po uplynutí `10.0 s`, alebo okamžite, ak na ňu hráč stúpi** (`triggerRadius = 40 px`).
* Výbuch zasiahne oblasť s polomerom **`100 px`** a udelí **`6.0 HP` hráčovi aj všetkým živým nepriateľom** v dosahu explózie (cooldown `5.2 s`, úvodné oneskorenie `3.6 s`, dosah spustenia `520 px`).

---

## 🎨 Vizuál (*B1: Ancient Runestone Titan*, `RunarokBossRenderer`)

* **Model:** 2× väčší prastarý runový titán zložený z tmavej žuly a machových blokov (`#21262D`, `#525A66`, `#7E8794`, `#35522B`, `#4A6B3F`) držaných pulzujúcim zafírovým jadrom (`#3B82F6`, `#DBEAFE`). Má korunovaný hlavový monolit so svietiacimi runovými štrbinami, mohutné levitujúce päste s reaktívnou animáciou pri každom útoku, zadnú orbitálnu svätožiaru a 4 rotujúce mini runové obelisky.
* **Testovací level:** V `TestingLevel` (tlačidlo **TEST HRA** → Pauza → **TEST SETTINGS**) možno `Runarok` kedykoľvek zapnúť a vyvolať okamžite bez podmienky 100 zabití (po jeho smrti sa znova spawne po ďalšom potvrdení `POTVRDIŤ`).
