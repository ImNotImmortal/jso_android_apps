# Návrhy pre Nové Aktívne Útoky a Zbrane (Active Equipment Proposals)

Dokumentácia konceptov a návrhov nových aktívnych útokov pre hru **To Survive Valhalla**.

---

## 🔮 Prehľad 15 Návrhov Nových Zbraní

### 1. 🔱 Kopija Valhally (Valkyrie Spear)
* **Koncept:** Rýchle bodnutie priamo vpred v úzkej čiare s vysokým prierazom.
* **Štatistiky:**
  * **Damage:** `3 HP`
  * **Cooldown:** `1.5 s`
  * **Dosah/Dĺžka bodnutia:** `300 px`
  * **Šírka bodnutia:** `40 px`
* **Špeciálna mechanika:** Prieraz skrz všetkých nepriateľov v priamej línii + zvýšené poškodenie prvého zasiahnutého cieľa.
* **Vylepšenia:** Dlhšie bodnutie, širšie bodnutie, vyššie poškodenie, bodnutie dozadu.

---

### 2. ⚡ Reťazový Blesk (Chain Lightning) [IMPLEMENTOVANÉ]
* **Koncept:** Bleskový výboj udierajúci primárneho nepriateľa a preskakujúci na ďalších nepriateľov v dosahu 350 px so 30% redukciou poškodenia per jump.
* **Štatistiky:**
  * **Damage:** `5 HP`
  * **Cooldown:** `3.0 s`
  * **Počet preskokov:** `2 preskoky` (3 ciele celkovo)
  * **Redukcia poškodenia:** `30% per jump` (factor 0.70f)
  * **Dosah preskoku:** `350 px`
* **Špeciálna mechanika:** Cikcakovitý elektrický blesk (modro-tyrkysový so žltým jadrom) prepojí zreťazené ciele a zraňuje ich s postupnou degradáciou poškodenia.
* **Vylepšenia:** Vyššie poškodenie, kratší cooldown, viac preskokov, menšia redukcia poškodenia (20%, 10%...), širší dosah preskoku, multicast (viac bleskov naraz).

---

### 3. 🛡️ Ohnivé Gule v Orbite (Orbital Fireballs) [IMPLEMENTOVANÉ]
* **Koncept:** Ohnivé gule krúžiace okolo hrdinu ako trvalý obranný a útočný štít.
* **Štatistiky:**
  * **Damage:** `1 HP` (pri dotyku s nepriateľom)
  * **Počet gulí v orbite:** `2 gule`
  * **Rýchlosť rotácie:** `180°/s`
  * **Polomer orbitu:** `120 px`
* **Špeciálna mechanika:** Trvalá prítomnosť gulí okolo hrdinu. Pri dotyku s nepriateľom mu udelí poškodenie.
* **Vylepšenia:** Viac gulí (max 6), väčší polomer orbitu, ohnivé zapálenie (*DoT damage over time*).

---

### 4. 🗡️ Vrhacie Dýky (Throwing Daggers)
* **Koncept:** Rýchla kadencia vrhov ľahkých dýk vo vejárovom rozptyle.
* **Štatistiky:**
  * **Damage:** `1 HP`
  * **Cooldown:** `0.8 s` (veľmi rýchla streľba)
  * **Počet dýk:** `3 dýky`
* **Špeciálna mechanika:** Vysoká rýchlosť letu (`1100 px/s`) s krátkym doletom (`500 px`).
* **Vylepšenia:** Vyššia kadencia, viac dýk vo vejári (max 9), otrava (*poison*).

---

### 5. 🔨 Thorovo Kladivo Mjolnir (Thunder Hammer Throws) [IMPLEMENTOVANÉ]
* **Koncept:** Vrh rotujúceho kovaného Mjolniru v priamej línii do vzdialenosti 600 px s elektrickým bleskovým stopovým svitom.
* **Štatistiky:**
  * **Damage:** `3 HP`
  * **Cooldown:** `4.0 s`
  * **Dolet:** `600 px`
  * **Rýchlosť letu:** `650 px/s`
* **Špeciálna mechanika:** Rotuje okolo vlastnej osi (900°/s), presekne všetkých nepriateľov v trajektórii a zmizne po 600 px.
* **Vylepšenia:** Vyššie poškodenie, kratší cooldown, dlhší dolet (až 1400 px), viac kladív naraz, séria vrhov.

---

### 6. ❄️ Mrazivá Snehová Búrka (Frost Blizzard / Ice Nova)
* **Koncept:** Výbuch mrazivej vlny v kruhu okolo hrdinu, ktorý spomalí a zraní nepriateľov.
* **Štatistiky:**
  * **Damage:** `1 HP`
  * **Cooldown:** `3.0 s`
  * **Rádius výbuchu:** `250 px`
  * **Spomalenie:** `40% slow na 2.0s`
* **Špeciálna mechanika:** Plošné spomalenie pohybu všetkých nepriateľov zasiahnutých mrazivou vlnou.
* **Vylepšenia:** Väčší rádius, silnejšie spomalenie (až zamrznutie na 1s), vyššie poškodenie.

---

### 7. 🦅 Odinove Vranie Kŕdle (Odin's Raven Flock)
* **Koncept:** Dva čierne krkavce (*Huginn a Muninn*) vyletia od hrdinu, krúžia vo špirále a útočia na najvzdialenejších nepriateľov.
* **Štatistiky:**
  * **Damage:** `2 HP`
  * **Cooldown:** `3.5 s`
  * **Počet vrán:** `2 vrany`
  * **Trvanie letu:** `3.0 s`
* **Špeciálna mechanika:** Vrany prelietavajú bojiskom a automaticky napádajú ciele aj mimo obrazovky.
* **Vylepšenia:** Viac vrán (max 5), rýchlejší let, vyššie poškodenie.

---

### 8. 🩸 Runový Krvavý Švih (Blood Scythe)
* **Koncept:** Veľká červená rúnická kosa sa zametie v širokom 180° oblúku pred hrdinom a vysaje zdravie pri zabití cieľa.
* **Štatistiky:**
  * **Damage:** `3 HP`
  * **Cooldown:** `3.2 s`
  * **Rádius švihu:** `200 px`
  * **Uhol výseku:** `180°`
* **Špeciálna mechanika:** *Life Steal* – pri zabití nepriateľa touto kosou doplní hrdinovi +1 HP (nepresiahne max HP).
* **Vylepšenia:** Širší uhol (až 360° okolo hrdinu), vyšší Life Steal, vyššie poškodenie.

---

### 9. ☄️ Meteor zo Severu (Meteor Strike / Starfall)
* **Koncept:** Z oblohy dopadne masívny ohnivý meteor na náhodnú pozíciu s vysokou hustotou nepriateľov.
* **Štatistiky:**
  * **Damage:** `5 HP` (vysoký burst damage)
  * **Cooldown:** `5.0 s`
  * **Dopadový rádius:** `180 px`
  * **Horiaca zem:** `1 HP/s na 3.0s`
* **Špeciálna mechanika:** Po dopade zanechá na 3 sekundy horiacu zónu, ktorá postupne zraňuje nepriateľov.
* **Vylepšenia:** 2 meteory naraz, väčší kráter, dlhšie horenie zeme.

---

### 10. 🏹 Elfský Svetelný Lúč (Elven Solar Beam)
* **Koncept:** Úzky žiarivý lúč čistého svetla prebodne celú obrazovku v smere pohľadu a presekne všetko v ceste.
* **Štatistiky:**
  * **Damage:** `4 HP`
  * **Cooldown:** `4.0 s`
  * **Dĺžka lúča:** `1200 px` (cez celú obrazovku)
  * **Šírka lúča:** `35 px`
* **Špeciálna mechanika:** Okamžitý prierazný lúč bez cestovného času (*instant raycast hit*).
* **Vylepšenia:** Širší lúč, rýchlejší cooldown, 2 lúče do kríža.

---

### 11. 💣 Trpasličí Výbušný Súdok (Dwarven Powder Keg)
* **Koncept:** Hrdina položí na zem súdok s pušným prachom, ktorý po 1.5s vybuchne a odhodí všetko okolo.
* **Štatistiky:**
  * **Damage:** `4 HP`
  * **Cooldown:** `4.5 s`
  * **Výbuch Rádius:** `220 px`
  * **Knockback:** `100 px`
* **Špeciálna mechanika:** Nášľapná výbušnina. Nepriatelia v blízkosti súdka spustia odpočet výbuchu.
* **Vylepšenia:** Viac súdkov naraz (max 3), retiazkový výbuch, väčší rádius.

---

### 12. 🐍 Jörmungandrov Jedovatý Plamienok (Jörmungandr's Toxic Spit)
* **Koncept:** Vystreknutie jedovatej zelenej kyseliny v 3 prúdoch pred hrdinu, vytvárajúce jedovatú mláku.
* **Štatistiky:**
  * **Damage:** `1 HP` priásahu + `1 HP/s Poison na 3.0s`
  * **Cooldown:** `2.8 s`
  * **Počet prúdov:** `3 prúdy`
* **Špeciálna mechanika:** Aplikuje stav *Poison* (postupné zraňovanie HP počas 3 sekúnd).
* **Vylepšenia:** Viac prúdov jedu (max 7), dlhšie trvanie jedu, spomalenie zasiahnutej skupiny.

---

### 13. 👻 Duchovný Bojovník Einherjar (Einherjar Ghost Summon)
* **Koncept:** Vyvolanie fantómového bojovníka z Valhally na 5s, ktorý pobieha a útočí mečom na nepriateľov.
* **Štatistiky:**
  * **Damage:** `2 HP/sek`
  * **Trvanie:** `5.0 s`
  * **Cooldown:** `8.0 s`
* **Špeciálna mechanika:** Autonómna jednotka vyvolaná pri hrdinovi, ktorá samostatne vyhľadáva a seká ciele.
* **Vylepšenia:** 2 duchovný bojovníci naraz, dlhšie trvanie (až 8s), vyšší pohyb a dmg.

---

### 14. 🌀 Veterný Trikrát Zatočený Vír (Whirlwind Tornado)
* **Koncept:** Malé tornádo, ktoré sa pohybuje dopredu, priťahuje k sebe nepriateľov (*suction/pull effect*) a zraňuje ich.
* **Štatistiky:**
  * **Damage:** `1 HP / 0.5s`
  * **Cooldown:** `4.0 s`
  * **Trvanie tornáda:** `3.0 s`
  * **Priťahovací rádius:** `200 px`
* **Špeciálna mechanika:** Priťahuje nepriateľov do svojho stredu (kontroluje pohyb davu / *crowd control*).
* **Vylepšenia:** Väčší priťahovací rádius, 2 tornáda naraz, dlhšie trvanie.

---

### 15. 🛡️ Zrkadlový Štít Odrazu (Aegis Mirror Shield)
* **Koncept:** Zrkadlová energetická bariéra pred hrdinom, ktorá odrazí dotyk nepriateľov a odhodí ich.
* **Štatistiky:**
  * **Damage:** `2 HP`
  * **Cooldown:** `6.0 s`
  * **Trvanie štítu:** `2.5 s`
* **Špeciálna mechanika:** Vytvorí polkruhovú bariéru pred hrdinom, do ktorej keď nepriatelia narazia, dostanú zranenie a sú odhodení dozadu.
* **Vylepšenia:** Dlhšie trvanie štítu, 360° plný kruhový štít, vyššie odhodenie.
