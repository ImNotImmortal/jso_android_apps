# Systém Vylepšení a Level Up Modal (Upgrades)

Dokumentácia pre systém výberu vylepšení pri postupe na novú úroveň v hre **To Survive Valhalla**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/upgrades/UpgradeOption.kt`
* `com/example/tosurvivevalhalla/upgrades/UpgradeManager.kt`

---

## 🎴 Dátový Model Vylepšenia (`UpgradeOption`)

Každá ponuka v modálnom okne je reprezentovaná objektom `UpgradeOption`:

* `id`: Jedinečný identifikátor vylepšenia.
* `titleKey` / `title`: Dynamicky preložený názov karty podľa zvoleného jazyka.
* `descriptionKey` / `description`: Dynamicky preložený popis účinku karty.
* `levelBadgeKey` / `levelBadge`: Odznak úrovne/typu (napr. `"LUK (3/15)"`, `"THUNDERSTRIKE (1/15)"` alebo `"ZDRAVIE"`).
* `type`: Typ vylepšenia z `UpgradeType` (`BOW_UPGRADE`, `THROWING_AXE_UPGRADE`, `SWORD_UPGRADE`, `FLAME_SPHERES_UPGRADE`, `MJOLNIR_UPGRADE`, `FALLING_AXE_UPGRADE`, `FIREBALL_UPGRADE`, `CHAIN_LIGHTNING_UPGRADE`, `THUNDERSTRIKE_UPGRADE`, `HEAL_FALLBACK`).
* `applyUpgrade`: Funkčný blok vyvolaný pri kliknutí hráča na kartu.

---

## ⚙️ Správca Vylepšení (`UpgradeManager`)

Pri postupe na novú úroveň zaisťuje vygenerovanie presne **3 kartičiek**:

1. **Atribútové Vylepšenia:** Ak má odomknutá alebo dostupná zbraň `totalUpgrades < 15`, správca vygeneruje náhodné 3 rôzne možnosti zo zásoby dostupných vylepšení zbraní.
2. **Limit 15 Vylepšení:** Každé zvolené vylepšenie zvýši `totalUpgrades` danej zbrane o 1 (až do max 15).
3. **Záložné Ozdravenie (+30 HP):**
   * Ak sú všetky vybavené zbrane plne vylepšené (`totalUpgrades >= 15`), v modálnom okne sa zobrazuje karta **Ozdravenie (+30 HP)**.
   * Aplikovanie ozdravenia doplní hrdinovi +30 HP, no nepresiahne maximálne HP (`maxHp = 100`).

---

## 🎨 UI Modálneho Okna (3 Kartičky Vedľa Seba)

* Vykresľované v [GameRenderer.kt](game_engine.md) pomocou `renderLevelUpModal()`.
* **Ikony zbraní:** Každá karta zobrazuje ikonu príslušnej zbrane prostredníctvom jej dedikovaného rendereru (napr. `bowRenderer.drawIcon`, `thunderstrikeRenderer.drawIcon` atď.).
* **Rozloženie:** 3 vertikálne kartičky umiestnené **horizontálne vedľa seba** (3 stĺpce).
* **Multiline zalomenie:** Popis karty využíva funkciu `drawTextMultiline()`, vďaka čomu sa text prispôsobí šírke stĺpca a zalomí do viacerých riadkov.
