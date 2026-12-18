# Systém Vylepšení a Level Up Modal (Upgrades)

Dokumentácia pre systém výberu vylepšení pri postupe na novú úroveň v hre **To Survive Valhalla**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/upgrades/UpgradeOption.kt`
* `com/example/tosurvivevalhalla/upgrades/WeaponUpgradeBundle.kt`
* `com/example/tosurvivevalhalla/upgrades/UpgradeManager.kt`

---

## 🎴 Dátový Model Vylepšenia (`UpgradeOption`)

Každá ponuka v modálnom okne je reprezentovaná objektom `UpgradeOption`:

* `id`: Jedinečný identifikátor vylepšenia.
* `titleKey` / `title`: Dynamicky preložený názov karty podľa zvoleného jazyka (pre balíkové upgrady zbraní `3× Vylepšenie` / `3× Upgrade`).
* `descriptionKey` / `description`: Dynamicky preložený popis účinku karty (pre balíkové karty 3 odrážky `• ...` pod sebou, pričom každá zodpovedá jednému zlepšeniu).
* `levelBadgeKey` / `levelBadge`: Odznak úrovne/typu (napr. `"LUK (3/7)"`, `"THUNDERSTRIKE (1/7)"` alebo `"ZDRAVIE"`).
* `type`: Typ vylepšenia z `UpgradeType` (`BOW_UPGRADE`, `THROWING_AXE_UPGRADE`, `SWORD_UPGRADE`, `FLAME_SPHERES_UPGRADE`, `MJOLNIR_UPGRADE`, `FALLING_AXE_UPGRADE`, `FIREBALL_UPGRADE`, `CHAIN_LIGHTNING_UPGRADE`, `THUNDERSTRIKE_UPGRADE`, `HEAL_FALLBACK`).
* `effects`: Zoznam 3 efektov (`WeaponUpgradeEffect`) aplikovaných naraz pri zvolení balíkovej karty vylepšenia zbrane.
* `bundleSignature`: Kanonický podpis kombinácie efektov (`WeaponType | celkové poškodenie | zoradené ne-poškodzovacie atribúty`), používaný na zaručenie odlišnosti kariet pre tú istú zbraň v jednej ponuke.
* `applyUpgrade`: Funkčný blok vyvolaný pri kliknutí hráča na kartu.

---

## 📦 3-efektové Balíky Vylepšení (`WeaponUpgradeBundleBuilder`)

Každá odomknutá aktívna zbraň môže byť počas hry vylepšená maximálne **7-krát** (`MAX_WEAPON_UPGRADES = 7`, teda max Level 8). Každá karta vylepšenia zbrane však obsahuje **3 zlepšenia naraz**, ktoré sa pri zvolení karty aplikujú súčasne a zvýšia `totalUpgrades` o `+1`:

1. **1. zlepšenie (garantované):** Zvýšenie poškodenia o náhodných **`+1` až `+3` HP**.
2. **2. zlepšenie (náhodné zo všetkých atribútov zbrane vrátane poškodenia):** Môže padnúť opäť poškodenie (`+1` až `+3` HP) alebo ľubovoľný iný dostupný atribút danej zbrane (rýchlosť útoku, počet projektilov, prieraz, dosah, crit, zapálenie atď.).
3. **3. zlepšenie (náhodné iba z ostatných atribútov mimo poškodenia):** Poškodenie je pre 3. slot vylúčené — v jednej karte sa tak vylepšenie poškodenia objaví **maximálne 2-krát** a 3. zlepšenie je vždy iný atribút.
4. **Rešpektovanie limitov:** Pri výbere 2. a 3. slotu sa berú do úvahy zostávajúce limity atribútov (napr. ak je `arrowCount` len o 1 pod maximom `5`, nevyberie sa dvakrát; jednorazové odomknutie `Fireball.isBurnEnabled` môže padnúť max raz).

---

## ⚙️ Správca Vylepšení (`UpgradeManager`)

Pri postupe na novú úroveň zaisťuje vygenerovanie presne **3 kartičiek**:

1. **Odomykanie Nových Zbraní:** Ak má hráč voľné aktívne sloty (`< 8`) a existujú neodomknuté zbrane, správca môže ponúknuť až 2 karty na odomknutie novej zbrane (Lvl 1).
2. **Balíkové Vylepšenia Zbraní (max 7×):** Zvyšné pozície (alebo všetky 3) sa doplnia 3-efektovými kartami odomknutých zbraní s `totalUpgrades < 7`:
   * Rovnaká zbraň sa môže v jednej trojici kariet objaviť aj viackrát (až **2×**, keď sú k dispozícii aspoň 2 vylepšiteľné zbrane; až **3×**, keď zostáva iba 1 vylepšiteľná zbraň).
   * Vďaka `bundleSignature` majú všetky karty rovnakej zbrane v danej ponuke garantovane **odlišnú kombináciu zlepšení**.
3. **Záložné Ozdravenie (+30 HP):**
   * Ak sú všetky vybavené zbrane plne vylepšené (`totalUpgrades >= 7`) a nie sú dostupné ďalšie odomknutia, v modálnom okne sa zobrazí karta **Ozdravenie (+30 HP)** (`HEAL_FALLBACK`).
   * Aplikovanie ozdravenia doplní hrdinovi `+30 HP`, no nepresiahne maximálne HP (`maxHp = 100`).

---

## 🎨 UI Modálneho Okna (3 Kartičky Vedľa Seba)

* Vykresľované v `ModalRenderer.kt` (volané z [GameRenderer.kt](game_engine.md)) pomocou `renderLevelUpModal()`.
* **Ikony zbraní:** Každá karta zobrazuje ikonu príslušnej zbrane prostredníctvom jej dedikovaného rendereru (napr. `bowRenderer.drawIcon`, `thunderstrikeRenderer.drawIcon` atď.).
* **Rozloženie:** 3 vertikálne kartičky umiestnené **horizontálne vedľa seba** (3 stĺpce).
* **Multiline zalomenie s odrážkami:** Funkcia `drawTextMultiline()` rozdeľuje odseky najprv podľa `\n` a následne zalamuje slová podľa šírky stĺpca, takže všetky 3 odrážky (`• ...`) balíkovej karty sú prehľadne zobrazené na samostatných riadkoch.
