# Boss: Alfa Wild Wolf (Krvavý tesák)

Dokumentácia pre bossa **Alfa Wild Wolf** (`AlphaWildWolfBoss`), ktorý vychádza z nepriateľa **Wild wolf** a používa 2× zväčšený bojmi zjazvený model **Krvavý tesák (Battle-Scarred Alpha)**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/alphawildwolfboss/AlphaWildWolfBoss.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/alphawildwolfboss/AlphaWildWolfBossRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **`isBoss`** | `true` | Explicitný príznak bossa (horný Boss HP bar v HUD aj nad hlavou). |
| **Veľkosť (`SIZE_MULTIPLIER`)** | `2.0×` | 2× väčší vizuál aj kolízny polomer oproti `WildWolf`. |
| **`radius`** | `72.0 px` | `36.0 × 2.0` kolízny polomer. |
| **`speed`** | `260.0 px/s` | Zvýšená rýchlosť cvalu bossa oproti bežnému `WildWolf` (`210.0 px/s`). |
| **Životy (`hp`)** | `15× WildWolf HP` | 15-násobok aktuálnych škálovaných životov bežného `WildWolf` v momente spawnu (základne `45 HP`, obdobne ako `WalkingTreeBoss`). |
| **Poškodenie hrdinovi (melee)** | `2.0 HP/útok` | Rovnaké kontaktné poškodenie ako `WildWolf`. |
| **Šanca na Crit** | `0.40` (40 %) | 40 % základná šanca na dvojnásobný kritický zásah (`4.0 HP`; počas zavytia `70 %`). |
| **Špeciálny útok (Rozbeh / Charge)** | každých `5.0 s` (prvý po `2.5 s`) | Najprv sa zastaví na `0.8 s` a zobrazí výstražnú šípku smeru behu, potom sa rozbehne rýchlosťou `780 px/s`. |
| **Poškodenie pri zásahu rozbehom** | `10.0 HP` | Ak hráča trafí počas rozbehu, udelí presne `10 HP` a rozbeh ukončí. |
| **Prebehnutie pri minutí** | `+400 px` za hráča (`480–1350 px` celkovo) | Ak hráč uhne, vlk prebehne ešte kus za jeho pôvodnú pozíciu a krátko dobrzdí (`0.35 s`). |
| **Špeciálny útok 2 (Zavytie svorky / Pack Howl)** | každých `-25 % HP` (`75 %`, `50 %`, `25 %`), trvanie buffu `10.0 s` | Boss sa nezastaví – pri strate každých 25 % HP počas pohybu zakloní hlavu k oblohe a zavije (`1.4 s` animácia so zvukovými vlnami). Na `10 s` zvýši sebe aj všetkým ostatným živým vlkom v hre rýchlosť o `+10`, poškodenie o `+5` a šancu na crit o `+30 %`. |
| **Špeciálny útok 3 (Privolanie extra vlkov / Summon Pack)** | 2× za súboj: pri `70 % HP` a `45 % HP` | Okolo bossa sa spawne `6` extra vlkov (`WildWolf`) s rovnakým modelom aj aktuálnymi škálovanými atribútmi (HP, rýchlosť, poškodenie, crit) ako má v danej chvíli bežný `WildWolf`. Títo extra vlci sa nepočítajú do maximálneho limitu `maxActiveCount` ani `totalSpawnedCount` (sú nad rámec). |

---

## 🐺 Vizuál (`AlphaWildWolfBossRenderer`)

* 2× zväčšený 2D cel-shaded vektorový model **Krvavý tesák (Battle-Scarred Alpha)** bez alokácií v render slučke:
  * Železito-hnedá až sadzová srsť (`#201A17` – `#85776B`) s mesačným rim-lightom (`#998778`).
  * Natrhnuté ucho s ostrým bojovým zásekom, výrazná červená jazva cez oko a ňufák, žeravé oranžovo-červené predátorské oko (`#FF5A1F`).
  * Krvavé fŕkance na pysku, špičkách tesákov a predných labách (`#A81414`), dynamické chňapnutie čeľusťou pri útoku.
  * Výstražná červeno-zlatá šípka (`drawChargeTelegraph`) s animovanými šípkami `>>>` a plniacim sa odpočtom ukazujúca trasu rozbehu a prebehnutia za hráča.
  * Animácia zavytia (zaklonená hlava k oblohe, šíriace sa oranžovo-zlaté zvukové vlny z papule aj po zemi) a mäkká červená radiálna žiara pulzujúca zvnútra von pod bossom (škálovaná cez `u` = 2× väčšia než u bežného vlka) aj pod ostatnými posilnenými vlkmi počas celých `10 s` buffu (bez tvrdých obvodových kruhov).
  * Krátka rozširujúca sa červeno-jantárová vlna po zemi pri privolaní `6` extra vlkov na `70 %` a `45 % HP`.
  * Boss HP bar a zlaté meno `Alfa Wild Wolf` nad hlavou bossa aj v hornom Boss HUD.

---

## 🌊 Podmienky Spawnu (`Config` a Levely)

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **Základná podmienka (`Config`)** | `100` zabití `wild_wolf` | Spawne sa okamžite po zabití 100 ks bežných `WildWolf`. |
| **V [Level 1](../levels/level1.md)** | `7:30` (`450 s`) **ALEBO** `80` zabití `WildWolf` *(min. `5 s` po smrti Skorgmöra)* | Druhý boss levelu; po jeho smrti sa `WildWolf` prestanú spawnovať a `TundraAurochs` prejde na plný režim. |
| **V `TestingLevel`** | Okamžite po zapnutí | Obchádza podmienku zabití; po smrti sa znova spawne pri ďalšom kliknutí na **POTVRDIŤ** v `TEST SETTINGS`. |
| **Maximálny počet za hru (`maxTotalSpawns`)** | `1` | Spawne sa presne 1× za hru (resetuje sa pri novej hre). |
| **Max aktívnych naraz (`maxActiveCount`)** | `1` | Maximálne 1 boss na bojisku. |

---

## 💀 Smrť a Drop Červenej XP Guličky

* Po smrti bossa vypadne **červená XP gulička** (`XpOrbType.LEVEL_UP_RED`).
* Červená gulička sa nedespawnuje pri odbehnutí hráča a po zozbieraní okamžite pridá **+1 celý level**.
