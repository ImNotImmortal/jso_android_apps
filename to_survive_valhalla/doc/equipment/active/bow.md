# Aktívna Zbraň: Luk (Bow)

Detailná dokumentácia pre zbraň **Luk (Bow)**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/equipment/active/bow/BowProperties.kt`
* `com/example/tosurvivevalhalla/equipment/active/bow/Bow.kt`
* `com/example/tosurvivevalhalla/equipment/active/bow/Arrow.kt`
* `com/example/tosurvivevalhalla/equipment/active/bow/BowUpgrades.kt`
* `com/example/tosurvivevalhalla/equipment/active/bow/BowRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti (`BowProperties`)

| Atribút | Základná hodnota | Max úroveň / Limit | Popis účinku |
| :--- | :--- | :--- | :--- |
| **`totalUpgrades`** | `0` | `7` | Celkový počet aplikovaných balíkových vylepšení luku (každé aplikuje 3 efekty). |
| **`shotsPerSecond`** | `1.5 /s` | Bez pevného limitu | Kadencia streľby (počet výstrelov za sekundu). |
| **`damage`** | `2 HP` | Bez pevného limitu | Základné poškodenie jedného šípu. |
| **`arrowCount`** | `1` | `5 šípov` | Počet šípov vystrelených naraz vo vějári na blízke ciele. |
| **`burstCount`** | `1` | `4 dávky` | Počet dávok šípov vystrelených tesne za sebou v sérii (0.08 s pauza). |
| **`ricochetCount`** | `0` | `4 odrazy` | Počet odrazov šípu od zasiahnutého nepriateľa na ďalšieho v okolí. |
| **`ricochetRadius`** | `550 px` | Dynamická mierka | Max vzdialenosť pre odraz od nepriateľa (skalovaná podľa 1080p). |
| **`pierceCount`** | `0` | `3 nepriatelia` | Počet nepriateľov, cez ktorých šíp preletí skrz. |
| **`arrowSpeed`** | `950 px/s` | `1800 px/s` | Rýchlosť letu šípu. |
| **`critChance`** | `0.0` (0%) | `0.60` (60%) | Šanca na kritický úder (udelí **2× násobné poškodenie**). |

---

## 🎯 Mechaniky a Logika Streľby (`Bow.kt` & `Arrow.kt`)

1. **Automatické Zameriavanie:** Luk vyhľadá najbližších živých nepriateľov k hrdinovi.
2. **Séria výstrelov (Burst Volley):** Pri `burstCount > 1` vypáli požadovaný počet dávok v rýchlom slede s odstupom `0.08 s`.
3. **Odraz od nepriateľov (Ricochet):**
   * Po zásahu nepriateľa vyhľadá najbližšieho živého nezasiahnutého nepriateľa v okruhu **550 px** (skalované podľa rozlíšenia displeja `ricochetRadius * (screenWidth / 1080f)`).
   * Zmení letový smer šípu a pošle ho priamo k novému cieľu.
4. **Prieraznosť (Piercing):** Ak šíp nemá odraz alebo vyčerpal ricochet, pokračuje rovno skrz nepriateľov až pokým neminie `pierceCount`.

---

## 🃏 Vylepšenia Luku (`BowUpgrades`)

Pri Level Up sa v modálnom okne ponúkajú 3 náhodné vlastnosti zo zoznamu:
1. **Zvýšenie poškodenia:** `damage += 1`
2. **Rýchlejšia streľba:** `shotsPerSecond *= 1.20f`
3. **Viac šípov naraz:** `arrowCount += 1` (max 5)
4. **Séria výstrelov:** `burstCount += 1` (max 4)
5. **Odraz od nepriateľov:** `ricochetCount += 1` (max 4)
6. **Prierazný hrot:** `pierceCount += 1` (max 3)
7. **Ťažká tetička:** `arrowSpeed *= 1.25f` (max 1800 px/s)
8. **Smrtiaca presnosť:** `critChance += 0.15f` (max 60%)
