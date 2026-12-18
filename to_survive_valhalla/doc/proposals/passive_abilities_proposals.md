# Návrhy Pasívnych Schopností pre Hráča (Passive Abilities Proposals)

Dokumentácia **15 tematických severských pasívnych schopností (artefaktov / požehnaní)** pre hrdinu v hre **To Survive Valhalla**. Návrhy sú navrhnuté tak, aby prirodzene dopĺňali súčasné mechaniky hráča (`100 HP`, `0.25 HP/s` regenerácia, `350 px/s` rýchlosť, `applySlow`, `applyKnockback`, `accumulatedDespawnedXp`), všetkých 9 aktívnych útokov aj súboje so 6 bossmi.

Rozhranie v kóde pripravené na implementáciu:
* `app/src/main/java/com/example/tosurvivevalhalla/equipment/passive/PassiveEquipment.kt`

---

## 🧭 Navrhovaný Rámec pre Pasívne Schopnosti

* **Počet úrovní:** Každá pasívna schopnosť má **5 úrovní** (`maxLevel = 5`), aby mala zreteľný progres bez zahltia Level-Up ponuky.
* **Sloty hráča:** Hrdina môže mať počas jednej hry aktívnych napr. **4 až 6 pasívnych schopností** (v budúcnosti prepojiteľné s evolúciou zbraní pri `7/7` vylepšeniach).
* **Zobrazovanie v UI:** Malé runové ikony pod spodnou lištou zbraní alebo v `TEST INFO` / pauze s číslom úrovne (`1–5`).

---

## 🛡️ 15 Tematických Návrhov Pasívnych Schopností

### 1. 🛡️ Štít Einherjarov *(Einherjar Aegis)*
* **Kategória:** Obrana
* **Koncept:** Starobylý kovaný štít padlých bojovníkov Valhally pohlcuje časť každého prijatého zásahu.
* **Efekt (Lv 1 → Lv 5):** Znižuje každé prijaté poškodenie o **`-0.4 / -0.8 / -1.2 / -1.6 / -2.0 HP`** (výsledné poškodenie však nikdy neklesne pod `0.5 HP`).
* **Synergia v hre:** Výrazne tlmí časté drobné zásahy z hordy (`WalkingTree`, `WildWolf`, ohnivá stopa `DreadHuntsmanBoss`, aura `Skorgmör`).
* **Napojenie v kóde:** `Player.takeDamage(amount)` — odpočet plochej hodnoty brnenia pred znížením `hp`.

---

### 2. ❤️ Krv Ymira *(Blood of Ymir)*
* **Kategória:** Prežitie
* **Koncept:** Životná sila prastarého obra zväčšuje telesnú odolnosť hrdinu a posilňuje jeho zotavenie po veľkých víťazstvách.
* **Efekt (Lv 1 → Lv 5):**
  * Maximálne zdravie: **`+15 / +30 / +45 / +60 / +75 maxHp`** (až `175 HP`; pri vylepšení sa pridané HP ihneď dolieči).
  * Bonus k liečeniu za zabitie bossa (`BOSS_KILL_HEAL_AMOUNT = 25 HP`): **`+20 % / +40 % / +60 % / +80 % / +100 %`** (až `+50 HP` za bossa).
* **Synergia v hre:** Bezpečnostná rezerva proti silným útokom bossov (*Runová mína*, *Dážď kostných šípov*, *Posmrtný švih Dread Jarla*).
* **Napojenie v kóde:** `Player.maxHp` + násobič `GameState.BOSS_KILL_HEAL_AMOUNT`.

---

### 3. 🌿 Zlaté Jablko Idunn *(Idunn's Golden Apple)*
* **Kategória:** Prežitie
* **Koncept:** Požehnanie bohyne večnej mladosti trvalo obnovuje rany bojovníka počas dlhého prežitia.
* **Efekt (Lv 1 → Lv 5):** Zvyšuje pasívnu regeneráciu zdravia o **`+0.15 / +0.30 / +0.45 / +0.60 / +0.75 HP/s`** (spolu so základom `0.25 HP/s` až **`1.00 HP/s` = `60 HP/min`**).
* **Synergia v hre:** Dlhodobá udržateľnosť v `Level 1` (`13:00` + Clean-up) a v nekonečnom `DefaultSurvivalLevel`.
* **Napojenie v kóde:** `Player.hpRegenPerSecond`.

---

### 4. 👢 Veterné Čižmy Hermóda *(Hermód's Stride)*
* **Kategória:** Mobilita
* **Koncept:** Rýchlosť posla bohov umožňuje hrdinovi kľučkovať medzi projektilmi a uniknúť z obkľúčenia.
* **Efekt (Lv 1 → Lv 5):**
  * Rýchlosť pohybu: **`+25 / +50 / +75 / +100 / +125 px/s`** (zo základných `350 px/s` až na `475 px/s`).
  * Skrátenie trvania spomalenia (`Slow` debuff): **`-15 % / -30 % / -45 % / -60 % / -75 %`**.
* **Synergia v hre:** Priamy protiťah na *Aurochs Charge* (`JotunnAurochsBoss`), únik zo zón *Dažďa kostných šípov* a obehávanie *Rotujúcich runových lúčov* (`RunarokBoss`).
* **Napojenie v kóde:** `Player.maxSpeed` a `Player.applySlow(...)`.

---

### 5. 🧲 Runový Magnet Mímira *(Mímir's Magnet)*
* **Kategória:** Progresia
* **Koncept:** Staroseverská runa priťahuje padlé úlomky skúseností z diaľky a privoláva aj duše rozptýlené za hranicou bojiska.
* **Efekt (Lv 1 → Lv 5):**
  * Dosah priťahovania XP guličiek: **`+60 / +120 / +180 / +240 / +300 px`**.
  * Každých **`15 / 12 / 10 / 8 / 6 s`** automaticky vytiahne a pripočíta nazbierané stratené XP z `accumulatedDespawnedXp`.
* **Synergia v hre:** Využíva už existujúcu rezervu `GameState.accumulatedDespawnedXp` a umožňuje zbierať XP bez riskantného behu späť do hordy.
* **Napojenie v kóde:** Polomer zberu v `XpOrb` logike + čerpanie `GameState.accumulatedDespawnedXp`.

---

### 6. 📜 Múdrosť Ódina *(Odin's Wisdom)*
* **Kategória:** Progresia
* **Koncept:** Ódinov dar poznania mení každú porazenú bytosť na cennejšiu bojovú skúsenosť.
* **Efekt (Lv 1 → Lv 5):** **`+15 % / +30 % / +45 % / +60 % / +75 %`** šanca, že bežný XP orb udelí **`+2 XP`** namiesto `+1 XP` (efektívne až `1.75×` rýchlejší leveling).
* **Synergia v hre:** Urýchľuje dosiahnutie maximálnych `7/7` vylepšení na kľúčových útokoch pred príchodom neskorých bossov (`DreadJarlBoss`, `RunarokBoss`).
* **Napojenie v kóde:** `GameState` pri spracovaní zberu `XpOrbType.NORMAL`.

---

### 7. 👁️ Oko Huginna *(Eye of Huginn)*
* **Kategória:** Útok
* **Koncept:** Havran myšlienky odhaľuje slabiny nepriateľov a navádza všetky zbrane na kritické miesta.
* **Efekt (Lv 1 → Lv 5):** Globálna šanca na kritický zásah pre **všetky aktívne útoky** **`+6 % / +12 % / +18 % / +24 % / +30 %`** s násobkom **`1.75×`** poškodenia (zobrazuje sa zlatým `DamageText`).
* **Synergia v hre:** Výrazne posilňuje zbrane s vysokým základným poškodením (*Mjolnir*, *Chain Lightning*, *Thunderstrike*, *Fireball*) a kumuluje sa s critom *Meča* a *Vrhacej sekery*.
* **Napojenie v kóde:** Centrálny výpočet kritického zásahu pri aplikácii poškodenia zbraní v `GameState`.

---

### 8. ⚡ Rýchlosť Valkýry *(Valkyrie Haste)*
* **Kategória:** Útok
* **Koncept:** Bojový zápal Valkýr urýchľuje tempo útokov a skracuje čas medzi zoslaním kúziel.
* **Efekt (Lv 1 → Lv 5):** Skracuje cooldown všetkých aktívnych zbraní o **`-5 % / -10 % / -15 % / -20 % / -25 %`** (pre *Plamenné sféry* zvyšuje rýchlosť rotácie o rovnaké percento).
* **Synergia v hre:** Univerzálny DPS multiplikátor pre všetky buildy; obzvlášť silný pre zbrane s dlhším cooldownom (*Mjolnir*, *Thunderstrike*, *Falling Axe*).
* **Napojenie v kóde:** Globálny multiplikátor `attackCooldownMultiplier` aplikovaný v `update()` jednotlivých zbraní.

---

### 9. 🔥 Výheň Brokka a Sindriho *(Brokkr's Forge)*
* **Kategória:** Synergia (Dosah & AoE)
* **Koncept:** Trpasličí kováči zväčšujú rozsah čepelí, výbuchov a magických výbojov.
* **Efekt (Lv 1 → Lv 5):** Zväčšuje plošný rádius a dosah útokov o **`+10 % / +20 % / +30 % / +40 % / +50 %`**.
* **Synergia v hre:**
  * *Meč:* väčší rádius oblúka seku.
  * *Ohnivá guľa & Thunderstrike:* väčší polomer výbuchu / dopadu blesku.
  * *Reťazový blesk:* dlhší dosah preskoku medzi cieľmi.
  * *Plamenné sféry:* väčší polomer orbitu a veľkosť gúľ.
  * *Padajúca sekera & Mjolnir:* väčší zásahový polomer.
* **Napojenie v kóde:** Globálny multiplikátor `areaSizeMultiplier` čítaný zbraňami pri vytváraní projektilov/zón.

---

### 10. 🩸 Zúrivosť Berserkra *(Berserker's Fury)*
* **Kategória:** Risk / Reward
* **Koncept:** S každou ranou sa v bojovníkovi prebúdza nespútaná severská zúrivosť, ktorá znásobuje silu jeho úderov.
* **Efekt (Lv 1 → Lv 5):** Lineárne zvyšuje globálne poškodenie podľa chýbajúceho zdravia (maximum dosiahnuté pri `≤ 20 % HP`): až **`+20 % / +35 % / +50 % / +65 % / +80 % DMG`**.
* **Synergia v hre:** Pri poklese HP zafarbí hrdinu jemnou červenou runovou aurou; výborne sa kombinuje s *Krvou Ymira* (väčší priestor bezpečne hrať na nižšom % HP) a *Štítom Einherjarov*.
* **Napojenie v kóde:** Výpočet `berserkDamageMultiplier` z `(1f - (player.hp / player.maxHp))`.

---

### 11. 🐺 Hostina Fenrira *(Fenrir's Feast)*
* **Kategória:** Prežitie / Agresia
* **Koncept:** Každý padlý nepriateľ posilňuje lovcovu vitalitu a odmeňuje rýchle čistenie vĺn.
* **Efekt (Lv 1 → Lv 5):** Za každých **`22 / 18 / 15 / 12 / 10`** zabitých nepriateľov okamžite vylieči hrdinu o **`+1.5 HP`**.
* **Synergia v hre:** Skvelé proti hustým vlnám `WalkingTree` a `WildWolf` alebo počas Clean-up fázy v `Level 1`; vytvára prirodzený rozdiel oproti pasívnej regenerácii *Idunn* (vyžaduje zabíjať, nie len utekať).
* **Napojenie v kóde:** Počítadlo zabití v `GameState` pri smrti nepriateľa → `player.heal(1.5f)`.

---

### 12. 🪨 Horský Postoj *(Mountain Stance)*
* **Kategória:** Obrana / Kontrola davu
* **Koncept:** Hrdina zapustí nohy do severskej skaly, odolá nárazom a pri prudkom útoku odhodí obkľučujúcu hordu.
* **Efekt (Lv 1 → Lv 5):**
  * Odolnosť voči odhodeniu (`applyKnockback`): **`20 % / 40 % / 60 % / 80 % / 100 %`**.
  * **Štítová tlaková vlna:** Ak hrdina stratí `≥ 10 HP` v priebehu `2.0 s`, uvoľní sa rázová vlna (`polomer 180–260 px`), ktorá odhodí okolitých bežných nepriateľov a získa **`0.4 / 0.5 / 0.6 / 0.7 / 0.8 s`** krátkej ochrany pred ďalším kontaktným zásahom (vnútorný CD `12 s → 8 s`).
* **Synergia v hre:** Zabraňuje situácii, keď hrdinu zakliní svorka vlkov alebo odhodí *Shield Bash* (`DreadJarlBoss`) priamo do steny chápadiel či *Runovej míny*.
* **Napojenie v kóde:** `Player.applyKnockback(...)` + krátky tracker poškodenia v `GameState`.

---

### 13. ❄️ Mrazivá Aura Niflheimu *(Niflheim Chill)*
* **Kategória:** Kontrola davu
* **Koncept:** Okolo bojovníka sa vznáša ľadový opar z ríše hmly, ktorý znehybňuje ruky aj nohy príliš blízkych nepriateľov.
* **Efekt (Lv 1 → Lv 5):** Trvalá aura s polomerom **`140 / 165 / 190 / 215 / 240 px`**, ktorá spomaľuje pohyb nepriateľov v dosahu o **`12 % / 18 % / 24 % / 30 % / 36 %`** (na bossov polovičný efekt: `6 % – 18 %`).
* **Synergia v hre:** Udržiava rýchlych nepriateľov (`WildWolf`, rozbehnutý `TundraAurochs`, `DraugrRaider`) v ideálnom pásme pre *Plamenné sféry*, *Meč* a *Luk*.
* **Napojenie v kóde:** Efektívna rýchlosť nepriateľa v `EnemySpawner.update(...)` podľa vzdialenosti od hráča + jemný ľadový kruh v `PlayerRenderer`.

---

### 14. ⚡ Odplata Thora *(Thor's Retaliation)*
* **Kategória:** Obrana / Protiútok
* **Koncept:** Kto sa opováži zraniť vyvoleného bojovníka Valhally, pocíti hnev hromovládcu.
* **Efekt (Lv 1 → Lv 5):** Pri prijatí poškodenia vyšle hrdina bleskový výboj späť do okolia (`180 px`), ktorý zraní útočníka a až 3 najbližších nepriateľov za **`4 / 7 / 10 / 13 / 16 HP`** (vnútorný cooldown **`1.8 / 1.6 / 1.4 / 1.2 / 1.0 s`**).
* **Synergia v hre:** Výborná kombinácia so *Štítom Einherjarov* a *Krvou Ymira* pre „tank/brawler“ štýl hrania; okamžite čistí dotieravých nepriateľov v kontakte.
* **Napojenie v kóde:** Hook pri úspešnom zásahu do `Player` v `GameState` + krátky vizuálny bleskový efekt.

---

### 15. 👑 Prísaha Lovca Obrov *(Jötunn Slayer's Oath)*
* **Kategória:** Boss boj
* **Koncept:** Stará vikingská prísaha zasvätená porazeniu najväčších netvorov deviatich svetov.
* **Efekt (Lv 1 → Lv 5):**
  * Bonusové poškodenie proti bossom (`enemy.isBoss`): **`+12 % / +24 % / +36 % / +48 % / +60 %`**.
  * Zníženie poškodenia prijímaného od bossov a ich špeciálnych útokov: **`-8 % / -14 % / -20 % / -26 % / -32 %`**.
* **Synergia v hre:** Cielený taktický výber na zrýchlenie súbojov proti silným bossom s vysokým HP (*Jotunn Aurochs*, *Dread Jarl*, *Runarok*) a zmiernenie ich silných kúziel (*Seizmický kruh*, *Runové lúče*, *Zemný otras*).
* **Napojenie v kóde:** Kontrola `isBoss` pri aplikácii poškodenia zbraní aj pri zásahu od bossa/bossovej zóny.

---

## 📊 Súhrnná Tabuľka 15 Pasívnych Schopností

| # | Názov | Kategória | Max Lv | Hlavný efekt na Max Lv (Lv 5) |
| :-: | :--- | :--- | :-: | :--- |
| 1 | **Štít Einherjarov** | Obrana | 5 | `-2.0 HP` z každého zásahu (min `0.5 HP`) |
| 2 | **Krv Ymira** | Prežitie | 5 | `+75 maxHp`, `+100 %` boss kill heal (`+50 HP`) |
| 3 | **Zlaté Jablko Idunn** | Prežitie | 5 | `+0.75 HP/s` regenerácia (spolu `1.00 HP/s`) |
| 4 | **Veterné Čižmy Hermóda** | Mobilita | 5 | `+125 px/s` rýchlosť, `-75 %` trvanie spomalenia |
| 5 | **Runový Magnet Mímira** | Progresia | 5 | `+300 px` dosah XP + zber `accumulatedDespawnedXp` každých `6 s` |
| 6 | **Múdrosť Ódina** | Progresia | 5 | `+75 %` šanca na dvojité XP z bežného orbu |
| 7 | **Oko Huginna** | Útok | 5 | `+30 %` globálny crit (`1.75×` DMG) pre všetky zbrane |
| 8 | **Rýchlosť Valkýry** | Útok | 5 | `-25 %` cooldown všetkých aktívnych zbraní |
| 9 | **Výheň Brokka a Sindriho** | Synergia | 5 | `+50 %` AoE polomer a dosah zbraní |
| 10 | **Zúrivosť Berserkra** | Risk/Reward | 5 | Až `+80 % DMG` pri nízkom HP (`≤ 20 %`) |
| 11 | **Hostina Fenrira** | Prežitie | 5 | `+1.5 HP` za každých `10` zabitých nepriateľov |
| 12 | **Horský Postoj** | Obrana | 5 | `100 %` odolnosť voči knockbacku + obranná vlna pri burst zásahu |
| 13 | **Mrazivá Aura Niflheimu** | Kontrola | 5 | `240 px` aura spomaľujúca nepriateľov o `36 %` (bossov o `18 %`) |
| 14 | **Odplata Thora** | Protiútok | 5 | Bleskový protiútok za `16 HP` v `180 px` pri zásahu (CD `1.0 s`) |
| 15 | **Prísaha Lovca Obrov** | Boss boj | 5 | `+60 % DMG` do bossov, `-32 %` prijaté poškodenie od bossov |
