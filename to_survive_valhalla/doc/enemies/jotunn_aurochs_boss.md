# Jotunn Aurochs (Boss — Kráľ Tundry)

Dokumentácia boss nepriateľa **Jotunn Aurochs** (*vizuálny model Kráľ Tundry*), vychádzajúceho z línie [Tundrového zubra](tundra_aurochs.md).

Súbory v kóde:
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/jotunnaurochsboss/JotunnAurochsBoss.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/jotunnaurochsboss/JotunnAurochsBossRenderer.kt`

---

## 📊 Základné Štatistiky a Spawn Pravidlá

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **Typ (`typeId`)** | `jotunn_aurochs_boss` | Jedinečný identifikátor bossa. |
| **Meno (`name`)** | `Jotunn Aurochs` | Zobrazené nad hornou boss HP lištou v HUD. |
| **Veľkosť / Polomer (`radius`)** | `88.0 px` (`2×` zubor) | Dvojnásobné rozmery aj kolízny polomer oproti [Tundrovému zubru](tundra_aurochs.md) (`44 px`). |
| **Zdravie (`maxHp`)** | `15×` aktuálne HP zubra | Dynamicky sa škáluje ako **15-násobok aktuálneho škálovaného HP** bežného [Tundrového zubra](tundra_aurochs.md) v momente spawnu (základ `75 HP` na Lvl 1 v `0 s`). |
| **Rýchlosť pohybu (`speed`)** | `180.0 px/s` | Zhodná základná rýchlosť s bežným Tundrovým zubrom. |
| **Kontaktné poškodenie** | `5.0 HP` / `1.0 s` | Každú `1.0 s` kontaktu udelí `5 HP`. |
| **Regenerácia HP** | `0.5 HP/s` | Priebežne si dopĺňa `+1 HP` každé `2.0 s` (nepresiahne `maxHp`, zastaví sa po smrti). |
| **Podmienka spawnu** | `100` zabití `TundraAurochs` | Spawne sa presne **1× za hru** (`maxTotalSpawns = 1`, `maxActiveCount = 1`). |
| **Odmena po smrti** | Červená XP gulička | `isBoss = true` → po smrti dropne `XpOrbType.LEVEL_UP_RED` (+1 celý level). |

---

## ⚔️ Špeciálne Útoky Bossa

Všetky tri špeciálne útoky sa spúšťajú pri prekročení stanovených prahov maximálneho HP. Ak sa viac prahov prekryje naraz (napr. pri `50 % HP`, kde sa stretáva Útok 1 a Útok 3), útoky sa zaradia do fronty a vykonajú sa plynulo za sebou bez preskočenia.

### 1. Aurochs Charge (`75 %`, `50 %`, `25 %` HP)
* **Príprava (`0.75 s`):** Boss sa zastaví, skloní kráľovskú hlavu a zobrazí na zemi zlatú výstražnú šípku smeru rozbehu smerom k zamknutej pozícii hráča.
* **Rozbeh (`760 px/s`):** Vysokou rýchlosťou vyrazí pozdĺž zamknutej osi (pri minutí prebehne `+360 px` za cieľ a `0.35 s` dobrzdí).
* **Zásah hráča:**
  * Udelí **`10 HP`** poškodenia (bez zdvojeného kontaktného zásahu).
  * Spomalí hráča o **`50 px/s`** (`350 → 300 px/s`) na **`3.0 s`**.
  * Obnoví bossovi **`5 %` z jeho maximálneho HP** (s vizuálnym liečivým kruhom; už minutý prah HP sa tým znova nespustí).

### 2. Drtivý dupot (`90 %`, `60 %`, `40 %` HP)
* **Pauza (`1.0 s`):** Boss sa na `1.0 s` zastaví na mieste a zadupe všetkými štyrmi nohami, potom pokračuje v naháňaní hráča.
* **2 po sebe idúce kruhové vlny:**
  1. **1. vlna (v `0.45 s`):** Polomer **`130 px`**, poškodenie **`5 HP`**.
  2. **2. vlna (v `0.80 s`):** Polomer **`200 px`**, poškodenie **`5 HP`**.
* Na zemi sa zobrazia výstražné kruhy a po údere dve rozširujúce sa zlatisté rázové vlny.

### 3. Zemný otras prednými nohami (`95 %`, `50 %`, `20 %` HP)
* **Náprah (`0.75 s`) a dopad (`0.25 s`):** Boss sa vzopne vysoko na zadné nohy a na zemi vykreslí rozširujúcu sa výstražnú zónu s polomerom **`500 px`**.
* **Úder prednými nohami:** Tvrdý dopad predných kopýt spustí seizmickú rázovú vlnu s trhlinami v okruhu **`500 px`** a udelí **`10 HP`** poškodenia.

---

## 🎨 Vizuál (*Kráľ Tundry*, `JotunnAurochsBossRenderer`)

* **Model:** Dvojhrbý alfa býk v 2× veľkosti, tmavá kráľovská hriva, ťažká zlatá reťaz cez plece, zlaté kmeňové pruhy na boku, zlatý krúžok v nose, vojnová runa na čele a mohutné korunné rohy so zlatými obrúčkami.
* **Efekty:** Zlatá radiálna aura pod kopytami, prúd pary z nozdier, dynamické vzopnutie pri 3. útoku, zelený `+` pulz pri regenerácii a liečivý kruh pri 5 % obnove z *Aurochs Charge*.
* **Level 1:** V [Level 1](../levels/level1.md) prichádza ako 3. boss v `10:30` (`630 s`) **ALEBO** po zabití `60` ks `TundraAurochs` (najskôr `5.0 s` po smrti bossa `AlphaWildWolfBoss`). Po jeho smrti sa spúšťa finálna vlna všetkých 3 základných nepriateľov až do `13:00`.
* **Testovací level:** V `TestingLevel` (tlačidlo **TEST HRA** → Pauza → **TEST SETTINGS**) možno `Jotunn Aurochs` kedykoľvek zapnúť a vyvolať okamžite bez podmienky 100 zabití (po jeho smrti sa znova spawne po ďalšom potvrdení `POTVRDIŤ`).
