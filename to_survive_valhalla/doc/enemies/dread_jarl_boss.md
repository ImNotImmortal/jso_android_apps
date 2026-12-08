# Dread Jarl (Boss — Mŕtvy Jarl)

Dokumentácia boss nepriateľa **Dread Jarl** (*vizuálny model Mŕtvy Jarl / Dread Jarl*), vychádzajúceho z línie klasického [Draugr Bojovníka](draugr_raider.md).

Súbory v kóde:
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/dreadjarlboss/DreadJarlBoss.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/dreadjarlboss/DreadJarlBossRenderer.kt`

---

## 📊 Základné Štatistiky a Spawn Pravidlá

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **Typ (`typeId`)** | `dread_jarl_boss` | Jedinečný identifikátor bossa. |
| **Meno (`name`)** | `Dread Jarl` | Zobrazené nad hornou boss HP lištou v HUD. |
| **Veľkosť / Polomer (`radius`)** | `76.0 px` (`2×` Draugr Bojovník) | Dvojnásobné rozmery aj kolízny polomer oproti [Draugr Bojovníkovi](draugr_raider.md) (`38 px`). |
| **Zdravie (`maxHp`)** | `15×` aktuálne HP Draugr Bojovníka | Dynamicky sa škáluje ako **15-násobok aktuálneho škálovaného HP** bežného [Draugr Bojovníka](draugr_raider.md) v momente spawnu (základ `90 HP` na Lvl 1 v `0 s`). |
| **Rýchlosť pohybu (`speed`)** | `175.0 px/s` | Zhodná základná rýchlosť s klasickým Draugr Bojovníkom. |
| **Šanca na Crit (`critChance`)** | `0.10` (10 %) | 10 % šanca na kritický zásah pri seku sekerou. |
| **Podmienka spawnu** | `100` zabití `DraugrRaider` | Spawne sa presne **1× za hru** (`maxTotalSpawns = 1`, `maxActiveCount = 1`). |
| **Odmena po smrti** | Červená XP gulička | `isBoss = true` → po smrti dropne `XpOrbType.LEVEL_UP_RED` (+1 celý level). |

---

## ⚔️ Útoky Bossa

### 1. Sek bradatou sekerou (`2 HP`)
* Klasický kontaktný úder s krátkym náprahom (`0.22 s`) a malým výstražným oblúkom pred sebou (`130°`, dosah `128 px`).
* Pri zásahu hrdinu v prednom oblúku udelí **`2.0 HP`** (s `10 %` šancou na kritický zásah `4.0 HP`). Ak sa hrdina počas krátkeho náprahu presunie za chrbát bossa, úderu sa vyhne.

### 2. Náraz štítom — Shield Bash (`4 HP` + odhodenie)
* Periodický špeciálny útok (úvodné oneskorenie `2.2 s`, cooldown `4.5 s`, aktivačný dosah `420 px`).
* **Príprava (`0.4 s`):** Boss sa zastaví, zaprie masívny runový štít vpred a na zemi zobrazí výstražný koridor smeru výpadu.
* **Výpad dopredu (`140 px`):** Rýchly výpad štítom (`700 px/s`) po zamknutej osi.
* **Zásah hráča:** Udelí **`4.0 HP`** poškodenia a mierne odhodí hrdinu smerom výpadu (`110 px` plynulým impulzom počas `0.18 s`).

### 3. Posmrtný zúfalý švih (`6 HP`, polomer `115 px`, `360°`)
* Spustí sa presne **1× za súboj** pri poklese zdravia bossa **pod `25 %` maxHp**.
* **Náprah (`0.35 s`):** Zobrazí sa pulzujúci červený výstražný kruh s polomerom **`115 px`**.
* **Otočkový sek (`360°`):** Boss vykoná jeden široký `360°` otočkový sek obrou runovou sekerou okolo celého tela (`0.40 s`), ktorý zasiahne hrdinu prekrývajúceho `115 px` kruh za **`6.0 HP`**.

---

## 🎨 Vizuál (*Mŕtvy Jarl / Dread Jarl*, `DreadJarlBossRenderer`)

* **Model:** 2× väčší nemŕtvy vikingský jarl s kráľovskou zlatou korunou a zahnutými rohmi, okuliarovou prilbou *Gjermundbu*, žiarivým bledomodrým okom so svetelnou stopou, karmínovým roztrhaným plášťom so zlatým lemom, krúžkovou zbrojou, vojnovým rohom pri opasku, nýtovanými ramenícami a nákolenníkmi.
* **Výzbroj:** Štvrtený karmínovo-bridlicový runový štít so zlatým okrajom, žiariacim runovým kruhom a vyštiepeným okrajom; obria dvojsečná runová dánska sekera.
* **Testovací level:** V `TestingLevel` (tlačidlo **TEST HRA** → Pauza → **TEST SETTINGS**) možno `Dread Jarl` kedykoľvek zapnúť a vyvolať okamžite bez podmienky 100 zabití (po jeho smrti sa znova spawne po ďalšom potvrdení `POTVRDIŤ`).
