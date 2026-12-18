# Aktívna Zbraň: Ohnivá Guľa (Fireball)

Detailná dokumentácia pre kúzlo **Ohnivá Guľa (Fireball)**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/equipment/active/fireball/FireballProperties.kt`
* `com/example/tosurvivevalhalla/equipment/active/fireball/FireballProjectile.kt`
* `com/example/tosurvivevalhalla/equipment/active/fireball/Fireball.kt`
* `com/example/tosurvivevalhalla/equipment/active/fireball/FireballUpgrades.kt`
* `com/example/tosurvivevalhalla/equipment/active/fireball/FireballRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti (`FireballProperties`)

| Atribút | Základná hodnota | Max úroveň / Limit | Popis účinku |
| :--- | :--- | :--- | :--- |
| **`totalUpgrades`** | `0` | `7` | Celkový počet aplikovaných balíkových vylepšení ohnivej gule (každé aplikuje 3 efekty). |
| **`shotsPerSecond`** | `0.50 /s` | Bez pevného limitu | Kadencia výstrelov (1 výstrel každé **2.0 sekundy**). |
| **`damage`** | `2 HP` | Bez pevného limitu | Poškodenie pri priamom dopade ohnivej gule. |
| **`fireballCount`** | `1` | `5 gulí` | Počet ohnivých gulí vystrelených naraz vo vejári. |
| **`isBurnEnabled`** | `false` | `true` | Aktivuje zapálenie nepriateľov (Burn DoT). |
| **`burnDuration`** | `4.0 s` | `8.0 s` | Trvanie zapálenia nepriateľa v sekundách. |
| **`fireballSpeed`** | `800 px/s` | `1800 px/s` | Rýchlosť letu ohnivej gule. |
| **`burstCount`** | `1` | `4 dávky` | Počet dávok gulí vystrelených v sérii za sebou (0.08 s pauza). |
| **`critChance`** | `0.0` (0%) | `0.60` (60%) | Šanca na kritický úder (udelí **2× násobné poškodenie**). |

---

## 🔥 Mechaniky, Penetrácia a Zapálenie (`Fireball.kt` & `FireballProjectile.kt`)

1. **Let cez Celú Obrazovku (Off-Screen Despawn):**
   * Ohnivá guľa vyletí smerom k najbližšiemu nepriateľovi Rýchlosťou `800 px/s`.
   * Preletí celú obrazovku a zmizne až pri odletení dostatočne ďaleko mimo viditeľný výrez.
2. **Preseknutie Všetkých Nepriateľov (Multi-Hit Penetration):**
   * Ohnivá guľa sa pri prvom náraze nezničí, ale zraní **všetkých nepriateľov vo svojej dráhe letu**.
3. **Zapálenie Nepriateľov (Burn DoT - 50% Damage over 4 seconds):**
   * Pri zakúpení vylepšenia **Zapálenie nepriateľov** (`isBurnEnabled = true`) ohnivá guľa okrem priameho dopadu nepriateľov aj zapáli.
   * Zapálený nepriateľ dostáva počas **4 sekúnd postupne 50% z pôvodného dopadového poškodenia** (napr. pri 2 HP náraze dostane celkovo +1 HP poškodenia rozložené v tikaní po 1.0s).
   * Nad zapálenými nepriateľmi sa zobrazujú malé plamienkové iskry.
4. **Vizuálny Model:**
   * Svietiaca ohnivá guľa s bielym horúcim stredom, zlatým jadrom a dymovým plameňovým chvostom zanechávajúcim stopu vo vzduchu.

---

## 🃏 Vylepšenia Ohnivej Gule (`FireballUpgrades`)

Pri Level Up sa v modálnom okne ponúkajú náhodné vlastnosti zo zoznamu:
1. **Poškodenie ohnivej gule:** `damage += 1`
2. **Rýchlejšie kúzlenie:** `shotsPerSecond *= 1.25f` (skráti 2.0s cooldown)
3. **Viac ohnivých gulí naraz:** `fireballCount += 1` (max 5 gulí vo vejári)
4. **Zapálenie nepriateľov (Burn DoT):** `isBurnEnabled = true` (50% damage over 4s)
5. **Rýchlejší let:** `fireballSpeed *= 1.25f` (max 1800 px/s)
6. **Smrtiaci plameň:** `critChance += 0.15f` (max 60%)
7. **Séria výstrelov:** `burstCount += 1` (max 4)
