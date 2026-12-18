# Vybavenie Hráča (Equipment)

Dokumentácia pre systém výbavy, zbraní a pasívnych vlastností v hre **To Survive Valhalla**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/equipment/active/`
* `com/example/tosurvivevalhalla/equipment/passive/`

---

## 📂 Štruktúra Vybavenia

Systém výbavy je rozdelený na 2 hlavné vetvy:

### 1. Aktívne Zbrane (`equipment/active/`)
Útočné zbrane a kúzla, ktoré hrdina používa na automatický útok proti nepriateľom v dosahu (každá zbraň obsahuje svoj vlastný `*Renderer.kt` súbor priamo vo svojej zložke):
* Rozhranie: `ActiveEquipment`
* Implementované zbrane:
  * 🏹 **[Luk (Bow)](active/bow.md):** Strieľa šípy na najbližších nepriateľov, podporuje 7 balíkových vylepšení atribútov (multishot, piercing, burst, ricochet, crit).
  * 🪓 **[Vrhacia Sekera (Throwing Axe)](active/throwing_axe.md):** Vrhať rotujúcu obojstrannú sekeru, ktorá presekne všetkých nepriateľov v trajektórii a vracia sa k hrdinovi.
  * ⚔️ **[Meč (Sword)](active/sword.md):** Útok na blízko (melee AOE) v radiuse 160 px a uhle 85° s dynamickým švihom zhora nadol / zdola nahor.
  * 🔥 **[Plamenné Sféry (Flame Spheres)](active/flame_spheres.md):** Rotujúce plamenné sféry v orbite okolo hrdinu (trvanie 5s, cooldown 10s).
  * 🔨 **[Thorovo Kladivo (Mjolnir)](active/mjolnir.md):** Vrh rotujúceho Mjolniru v priamej línii do vzdialenosti 600 px s elektrickým bleskovým svitom.
  * 🪓 **[Padajúca Sekera (Falling Axe)](active/falling_axe.md):** Vymrštenie gilotínovej sekery nahor, ktorá padá gravitáciou dole a zraňuje nepriateľov.
  * 🔥 **[Ohnivá Guľa (Fireball)](active/fireball.md):** Kúzlo ohnivej gule letiace cez celú obrazovku s prierazom a možným zapálením nepriateľov (Burn DoT 50% dmg počas 4s).
  * ⚡ **[Reťazový Blesk (Chain Lightning)](active/chain_lightning.md):** Bleskový výboj preskakujúci na nepriateľov v okruhu 350 px s 30% redukciou poškodenia per jump.
  * ⚡ **[Thunderstrike](active/thunderstrike.md):** Vertikálny blesk udierajúci z oblohy na náhodného nepriateľa s uprednostnením vyššieho HP a plošnou rázovou vlnou (splash damage).
* 🔮 **[Návrhy Nových Aktívnych Útokov](active/active_equipment_proposals.md):** Koncepty ďalších zbraní.

### 2. Pasívne a Obranné Vybavenie (`equipment/passive/`)
Schopnosti a výbava, ktoré hrdinovi dávajú trvalé štatistické bonusy alebo obranné efekty:
* Rozhranie: `PassiveEquipment` (brnenie, regenerácia HP, rýchlosť behu, magnet na XP).
