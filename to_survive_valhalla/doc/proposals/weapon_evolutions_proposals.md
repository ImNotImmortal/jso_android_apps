# Návrh Evolúcií Aktívnych Útokov (Weapon Evolutions Proposals)

Dokumentácia konceptu a návrhov **evolúcií pre všetkých 9 aktuálne implementovaných aktívnych útokov** v hre **To Survive Valhalla**. Každá evolúcia prepája maximálne vylepšenú zbraň (`7/7` vylepšení) s konkrétnou pasívnou schopnosťou z [passive_abilities_proposals.md](passive_abilities_proposals.md) a mení ju na legendárnu severskú podobu s novou mechanikou aj vizuálom.

---

## ⚙️ Systém a Pravidlá Evolúcie

### Podmienky odomknutia
1. **Aktívny útok** dosiahol maximálny počet vylepšení (**`7/7`**, t. j. `totalUpgrades == MAX_WEAPON_UPGRADES`).
2. Hráč vlastní príslušnú **synergickú pasívnu schopnosť** (odporúčané minimum **`Lv 1`**, voliteľne pre náročnejší progres `Lv 3` alebo `Lv 5`).
3. Pri najbližšom **Level Up** (alebo pri zbere červeného boss orbu / budúcej truhly z bossa) sa jedna z 3 kariet garantovane zmení na **zlatú evolučnú kartu** s označením **`EVOLÚCIA`**.

### Čo sa stane po evolúcii
* Zbraň si **ponechá všetky doteraz získané vylepšenia** (poškodenie, počet projektilov, cooldown, crit, burn…) a pridá k nim **unikátnu evolučnú mechaniku + bonusové škálovanie + nový vizuálny efekt**.
* Zbraň sa po evolúcii vyradí z bežného poolu vylepšení v `UpgradeManager`.
* Ikona zbrane v spodnej akčnej lište (`BottomBarConfig`) získa **zlatý runový rámik** a v okne `TEST INFO` sa zobrazí s odznakom **`EVO`**.

---

## 🌟 9 Evolúcií pre Implementované Aktívne Útoky

### 1. 🏹 Luk *(Bow)* + 👁️ Oko Huginna *(Eye of Huginn)*
#### → **Hviezdny Luk Skadi *(Skadi's Starbow)***
* **Vizuálna premena:** Šípy sa zmenia na žiarivé ľadovo-biele runové šípy so zlatým hrotom a svetelnou chvostovou stopou.
* **Nová mechanika:**
  * **Nekonečný prieraz + navádzané odrazy:** Každý šíp prerazí všetkých nepriateľov v línii; ak má zbraň odrazy (`ricochetCount`), po zásahu sa automaticky stočí na najbližšieho živého nepriateľa.
  * **Hviezdne črepiny pri crite:** Každý kritický zásah roztriešti šíp na **2 menšie ľadové úlomky** (`60 %` DMG) letiace do strán.
  * **Každý 5. výstrel:** Vystrelí širokú `60°` polárnu salvu s `+2` šípmi navyše.
* **Stat bonus pri evolúcii:** `+25 %` rýchlosť šípov, `+2` základné poškodenie.

---

### 2. 🪓 Vrhacia Sekera *(Throwing Axe)* + 🩸 Zúrivosť Berserkra *(Berserker's Fury)*
#### → **Krvavý Rozorvač *(Bloodstorm Reaver)***
* **Vizuálna premena:** Masívne temno-červené obojstranné sekery obklopené víriacou krvavou runovou špirálou.
* **Nová mechanika:**
  * **Pílová zastávka na vrchole dráhy:** Keď sekera doletí do maximálnej vzdialenosti, namiesto okamžitého návratu sa na **`0.6 s` roztočí na mieste**, pričom zasiahne okolitých nepriateľov každých `0.15 s` (`65 %` DMG).
  * **Krvavý návrat:** Pri návrate k hrdinovi automaticky zoberie XP orby pozdĺž svojej trajektórie a udelí **garantovaný kritický zásah** všetkým cieľom pod `40 % HP`.
* **Stat bonus pri evolúcii:** `+25 %` veľkosť sekery, `+2` základné poškodenie.

---

### 3. ⚔️ Meč *(Sword)* + 🛡️ Štít Einherjarov *(Einherjar Aegis)*
#### → **Tyrfing — Čepeľ Valhally *(Valhalla Greatsword)***
* **Vizuálna premena:** Široký zlato-tyrkysový runový oblúk svetla prechádzajúci okolo celého hrdinu s iskriacou vlnou.
* **Nová mechanika:**
  * **Plný `360°` kruhový sek:** Namiesto `85°` výseku zasiahne každý švih všetkých nepriateľov okolo hrdinu.
  * **Energetická vlna seku:** Každý sek navyše vyšle v smere pohybu hrdinu letiaci svetelný polmesiac (`dolet 420 px`, `80 %` DMG, prieraz cez celú líniu).
  * **Obranné odhodenie:** Zasiahnutí bežní nepriatelia v blízkom kruhu sú mierne odhodení od hrdinu (`45 px`).
* **Stat bonus pri evolúcii:** `+20 %` základný rádius seku, `+3` základné poškodenie.

---

### 4. 🔥 Plamenné Sféry *(Flame Spheres)* + 🔥 Výheň Brokka a Sindriho *(Brokkr's Forge)*
#### → **Koróna Muspelheimu *(Muspelheim Solar Corona)***
* **Vizuálna premena:** Biele-žeravé solárne jadrá prepojené súvislou praskajúcou ohnivou reťazou okolo hrdinu.
* **Nová mechanika:**
  * **Permanentný orbit (`0 s` prestávka):** Odstráni sa cyklus `5 s aktívne / 10 s cooldown` — sféry krúžia okolo hrdinu nepretržite.
  * **Dýchajúci prstenec:** Polomer orbitu plynule pulzuje medzi vnútorným (`110 px`) a vonkajším (`215 px`) pásmom, čím pokrýva blízky aj stredný dosah.
  * **Ohnivá reťaz a popálenie:** Aj lúče medzi sférami zraňujú (`50 %` DMG) a každý zásah automaticky aplikuje silný **Burn DoT** (`75 %` DMG počas `4.0 s`).
* **Stat bonus pri evolúcii:** `+1` sféra navyše, `+25 %` rýchlosť rotácie.

---

### 5. 🔨 Thorovo Kladivo *(Mjolnir)* + ⚡ Odplata Thora *(Thor's Retaliation)*
#### → **Búrkový Mjolnir *(Stormbreaker Mjolnir)***
* **Vizuálna premena:** Modrobiely elektrifikovaný Mjolnir obklopený sústavnými výbojmi a bleskovou stopou.
* **Nová mechanika:**
  * **Priebežné výboje počas letu:** Pri každom pretnutom nepriateľovi vystrelí kladivo bočný elektrický blesk na najbližšieho ďalšieho nepriateľa v `220 px` (`60 %` DMG).
  * **Hromový náraz na konci dráhy:** Po dosiahnutí max doletu vybuchne do elektrickej tlakovej vlny (`polomer 180 px`, `140 %` DMG), ktorá na `0.8 s` spomalí zasiahnutých nepriateľov o `40 %`.
  * **Návrat do ruky:** Po výbuchu sa kladivo oblúkom vráti späť k hrdinovi a opäť presekne ciele v ceste.
* **Stat bonus pri evolúcii:** `+3` základné poškodenie, `-15 %` cooldown.

---

### 6. 🪓 Padajúca Sekera *(Falling Axe)* + 👑 Prísaha Lovca Obrov *(Jötunn Slayer's Oath)*
#### → **Gilotína Ragnaröku *(Ragnarök Cleaver)***
* **Vizuálna premena:** Obrovská čierno-zlatá runová popravčia sekera s ohnivým ostrím a temným prachovým závojom.
* **Nová mechanika:**
  * **Dopadová trhlina zeme:** Po prelete nadol sekera na úrovni zeme rozbije povrch do šíriacej sa tlakovej rázovej vlny (`polomer 170 px`, `90 %` DMG).
  * **Poprava (Execute):** Nepriateľom s `≤ 30 % HP` udelí **`2.0×` poškodenie** (proti bossom stabilných **`+40 %` bonusového poškodenia**).
  * **Širšia trajektória:** Sekera má o `40 %` väčšiu zásahovú plochu a prechádza cez všetkých nepriateľov bez straty rýchlosti.
* **Stat bonus pri evolúcii:** `+4` základné poškodenie, `+1` sekera navyše pri každom vrhu.

---

### 7. 🔥 Ohnivá Guľa *(Fireball)* + 🐺 Hostina Fenrira *(Fenrir's Feast)*
#### → **Plameň Fenrira *(Fenrir's Hellfire)***
* **Vizuálna premena:** Veľká karmínovo-zlatá kométa v tvare vlčej hlavy z plameňa so stopou žeravých uhlíkov.
* **Nová mechanika:**
  * **Horiaca lávová stopa:** Po celej dráhe letu zanecháva na `3.5 s` pás horiacej zeme (`35 %` DMG každých `0.5 s`).
  * **Reťazové výbuchy pri smrti:** Každý nepriateľ, ktorý zomrie pod vplyvom popálenia z *Plameňa Fenrira*, okamžite **vybuchne** (`polomer 130 px`, `70 %` DMG) a zapáli susedných nepriateľov.
  * **Garantovaný Burn:** Zapálenie je po evolúcii vždy aktívne a jeho poškodenie sa zvýši z `50 %` na `80 %` DMG.
* **Stat bonus pri evolúcii:** `+3` základné poškodenie, `+30 %` veľkosť gule.

---

### 8. ⚡ Reťazový Blesk *(Chain Lightning)* + ⚡ Rýchlosť Valkýry *(Valkyrie Haste)*
#### → **Búrková Sieť Bifröstu *(Bifröst Stormweb)***
* **Vizuálna premena:** Dúhovo-azúrové praskajúce výboje, ktoré medzi zasiahnutými cieľmi zanechávajú viditeľné energetické vlákna.
* **Nová mechanika:**
  * **Žiadny pokles poškodenia (`0 %` redukcia):** Každý preskok udelí plných `100 %` poškodenia (namiesto postupnej degradácie).
  * **Pretrvávajúca elektrická sieť:** Lúče prepájajúce zasiahnutých nepriateľov zostanú aktívne na bojisku **`1.2 s`** a zraňujú všetkých nepriateľov, ktorí cez ne prejdú (`40 %` DMG / `0.4 s`).
  * **Uzavretie okruhu:** Ak blesk preskočí aspoň na 3 ciele, posledný výboj sa vráti späť na prvý cieľ za bonusových `+50 %` DMG.
* **Stat bonus pri evolúcii:** `+2` extra preskoky, `+20 %` dosah preskoku.

---

### 9. ⚡ Thunderstrike *(Thunderstrike)* + 📜 Múdrosť Ódina *(Odin's Wisdom)*
#### → **Hnev Allfathera *(Allfather's Judgment)***
* **Vizuálna premena:** Mohutné zlato-modré stĺpy blesku z neba sprevádzané staroseverským runovým kruhom na zemi.
* **Nová mechanika:**
  * **Trojitá kaskáda:** Pri každom spustení udrú v rýchlom slede (`0.18 s`) **3 zosilnené blesky** — prvý vždy mieri na bossa alebo nepriateľa s najvyšším HP, ďalšie dva na najhustejšie skupiny v okolí.
  * **Elektrizovaná runová zóna:** Po každom dopade zostane na `3.0 s` nabitý kruh (`polomer 160 px`), ktorý spomaľuje nepriateľov o `30 %` a udeľuje `35 %` DMG každých `0.5 s`.
  * **Požehnanie Ódina:** Nepriatelia zabití priamo týmto bleskom vypustia **extra XP orb** (`+1 XP` navyše).
* **Stat bonus pri evolúcii:** `+4` základné poškodenie, `+25 %` splash polomer.

---

## 📊 Prehľadová Tabuľka Párovania (9 Aktívnych × 9 Pasívnych)

| # | Aktívny útok (`7/7`) | Potrebná pasívna schopnosť | Evolúcia | Hlavná premena |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **Luk** | Oko Huginna *(Crit)* | **Hviezdny Luk Skadi** | Nekonečný prieraz, navádzané odrazy, ľadové črepiny pri crite |
| 2 | **Vrhacia Sekera** | Zúrivosť Berserkra *(Low-HP DMG)* | **Krvavý Rozorvač** | `0.6 s` pílová zastávka + zber XP pri návrate + crit pod `40 % HP` |
| 3 | **Meč** | Štít Einherjarov *(Armor)* | **Tyrfing — Čepeľ Valhally** | Plný `360°` sek + letiaca energetická vlna + knockback |
| 4 | **Plamenné Sféry** | Výheň Brokka a Sindriho *(AoE)* | **Koróna Muspelheimu** | Permanentný orbit bez CD + ohnivá reťaz + pulzujúci rádius |
| 5 | **Mjolnir** | Odplata Thora *(Thorns)* | **Búrkový Mjolnir** | Bočné blesky pri zásahu + hromový výbuch + návrat do ruky |
| 6 | **Padajúca Sekera** | Prísaha Lovca Obrov *(Boss DMG)* | **Gilotína Ragnaröku** | Rázová puklina zeme + `2×` poprava pod `30 % HP` (`+40 %` bossom) |
| 7 | **Ohnivá Guľa** | Hostina Fenrira *(Heal on kill)* | **Plameň Fenrira** | Lávová stopa na `3.5 s` + reťazové výbuchy horiacich pri smrti |
| 8 | **Reťazový Blesk** | Rýchlosť Valkýry *(Cooldown)* | **Búrková Sieť Bifröstu** | `0 %` degradácia DMG + `1.2 s` pretrvávajúca elektrická sieť |
| 9 | **Thunderstrike** | Múdrosť Ódina *(Bonus XP)* | **Hnev Allfathera** | Kaskáda 3 bleskov + `3 s` runová slow/DMG zóna + extra XP orb |

---

## 🔮 Rezerva pre Budúce Zbrane (Zvyšných 6 Pasívnych Schopností)

Z 15 pasívnych schopností v [passive_abilities_proposals.md](passive_abilities_proposals.md) zostáva **6 voľných pasív**, ktoré sa prirodzene hodia pre budúce zbrane z [active_equipment_proposals.md](active_equipment_proposals.md):

| Budúci aktívny útok | Voľná pasívna schopnosť | Návrh evolúcie |
| :--- | :--- | :--- |
| **Kopija Valhally** | Veterné Čižmy Hermóda *(Speed)* | **Gungnir** — nekonečne dlhý zlatý prierazný výpad |
| **Mrazivá Snehová Búrka** | Mrazivá Aura Niflheimu *(Slow Aura)* | **Fimbulvetr** — zamrznutie cieľov a trieštenie ľadu |
| **Odinove Vranie Kŕdle** | Runový Magnet Mímira *(XP Magnet)* | **Huginn a Muninn** — krkavce útočia a zbierajú XP z celej mapy |
| **Runový Krvavý Švih** | Krv Ymira *(Max HP)* | **Kosa Helheimu** — `360°` kosa so zvýšeným Life Stealom a preliečením do štítu |
| **Zrkadlový Štít Odrazu** | Horský Postoj *(Knockback Res)* | **Aegis Asgardu** — `360°` odrazová bariéra odrážajúca aj projektily |
| **Duchovný Bojovník Einherjar** | Zlaté Jablko Idunn *(HP Regen)* | **Légia Valhally** — 3 trvalí duchovní bojovníci liečiaci hrdinu pri zásahoch |

---

## 🏗️ Návrh Technického Napojenia v Kóde

1. **Dátový model (`upgrades/WeaponEvolution.kt`):**
   * `data class WeaponEvolutionDefinition(val weaponType: UpgradeType, val requiredPassiveId: String, val evolutionId: String, val titleKey: StringKey, val descriptionKey: StringKey)`
   * Príznak `var isEvolved: Boolean = false` priamo na `*Properties` triede každej zbrane (napr. `BowProperties.isEvolved`).
2. **Výber kariet (`UpgradeManager.kt`):**
   * Nová funkcia `getAvailableEvolutions(gameState)` skontroluje `weapon.totalUpgrades >= MAX_WEAPON_UPGRADES && !weapon.isEvolved && gameState.hasPassive(requiredPassiveId)`.
   * Ak existuje dostupná evolúcia, zaradí sa do ponuky Level Up ako špeciálna karta typu `UpgradeCategory.EVOLUTION` (zlaté orámovanie v `ModalRenderer`).
3. **Testovací režim (`TestingLevel` / `TEST SETTINGS` / `TEST INFO`):**
   * V `TEST SETTINGS` možnosť jedným klikom prepnúť odomknutú zbraň do stavu `EVO` na rýchle overenie vizuálu a balansu.
   * V `TEST INFO` zobrazovať pri evolvovaných útokoch zlatý štítok `EVO` a upravené live štatistiky.
