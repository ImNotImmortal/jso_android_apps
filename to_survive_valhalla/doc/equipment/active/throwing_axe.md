# Aktívna Zbraň: Vrhacia Sekera (Throwing Axe)

Detailná dokumentácia pre zbraň **Vrhacia Sekera (Throwing Axe)**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/equipment/active/throwingaxe/ThrowingAxeProperties.kt`
* `com/example/tosurvivevalhalla/equipment/active/throwingaxe/ThrowingAxeProjectile.kt`
* `com/example/tosurvivevalhalla/equipment/active/throwingaxe/ThrowingAxe.kt`
* `com/example/tosurvivevalhalla/equipment/active/throwingaxe/ThrowingAxeUpgrades.kt`
* `com/example/tosurvivevalhalla/equipment/active/throwingaxe/ThrowingAxeRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti (`ThrowingAxeProperties`)

| Atribút | Základná hodnota | Max úroveň / Limit | Popis účinku |
| :--- | :--- | :--- | :--- |
| **`totalUpgrades`** | `0` | `7` | Celkový počet aplikovaných balíkových vylepšení vrhacej sekery (každé aplikuje 3 efekty). |
| **`shotsPerSecond`** | `0.333 /s` | Bez pevného limitu | Kadencia vrhov (1 vrh každé **3.0 sekundy**). |
| **`damage`** | `2 HP` | Bez pevného limitu | Základné poškodenie vrhacej sekery pri zásahu. |
| **`axeCount`** | `1` | `5 sekier` | Počet sekier vrhnutých naraz vo vejári pri jednom útoku. |
| **`maxFlyDistance`** | `450 px` | `1200 px` | Maximálna vzdialenosť letu dopredu pred návratom k hrdinovi. |
| **`flySpeed`** | `500 px/s` | Bez pevného limitu | Rýchlosť letu sekery dopredu aj pri návrate k hrdinovi. |
| **`burstCount`** | `1` | `4 dávky` | Počet dávok sekier vrhnutých tesne za sebou v sérii (0.10 s pauza). |
| **`critChance`** | `0.0` (0%) | `0.60` (60%) | Šanca na kritický úder (udelí **2× násobné poškodenie**). |

---

## 🪓 Mechaniky a Dráha Letu (`ThrowingAxe.kt` & `ThrowingAxeProjectile.kt`)

1. **Rotácia vo vzduchu:** Sekera sa pri lete točí vo vzduchu rýchlosťou `800°/s`.
2. **Preseknutie nepriateľov (Trajektória):** Sekera sa po prvom zásahu nezničí, ale **presekne a zraní všetkých nepriateľov v celej svojej dráhe letu**.
3. **Priebeh letu a Návrat (Homing Return):**
   * **Fáza `FORWARD`:** Sekera letí vopred stanoveným smerom do vzdialenosti `maxFlyDistance` (450 px).
   * **Fáza `RETURNING`:** Po preletení 450 px zmaže zoznam zasiahnutých nepriateľov a začne sa vracať priamo k **aktuálnej pozícii hrdinu** so zvýšenou rýchlosťou (`flySpeed * 1.15f`).
   * Po návrate k hrdinovi ju hrdina chytí a sekera zhasne.
4. **Jednotný Vizuálny Model:**
   * Sekera používa v UI aj v hernom svete model obojstrannej vikingskej sekery s motívom vrany a koženým ovinutím rukoväte.

---

## 🃏 Vylepšenia Vrhacej Sekery (`ThrowingAxeUpgrades`)

Pri Level Up sa v modálnom okne ponúkajú náhodné vlastnosti zo zoznamu:
1. **Poškodenie vrhacej sekery:** `damage += 1`
2. **Rýchlejší vrh:** `shotsPerSecond *= 1.25f`
3. **Viac vrhacích sekier naraz:** `axeCount += 1` (max 5)
4. **Dlhší dolet:** `maxFlyDistance *= 1.25f` (max 1200 px)
5. **Smrtiaci pád:** `critChance += 0.15f` (max 60%)
6. **Séria vrhov:** `burstCount += 1` (max 4)
