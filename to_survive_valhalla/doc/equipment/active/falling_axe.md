# Aktívna Zbraň: Padajúca Sekera (Falling Axe)

Detailná dokumentácia pre zbraň **Padajúca Sekera (Falling Axe)**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/equipment/active/fallingaxe/FallingAxeProperties.kt`
* `com/example/tosurvivevalhalla/equipment/active/fallingaxe/FallingAxeProjectile.kt`
* `com/example/tosurvivevalhalla/equipment/active/fallingaxe/FallingAxe.kt`
* `com/example/tosurvivevalhalla/equipment/active/fallingaxe/FallingAxeUpgrades.kt`
* `com/example/tosurvivevalhalla/equipment/active/fallingaxe/FallingAxeRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti (`FallingAxeProperties`)

| Atribút | Základná hodnota | Max úroveň / Limit | Popis účinku |
| :--- | :--- | :--- | :--- |
| **`totalUpgrades`** | `0` | `7` | Celkový počet aplikovaných balíkových vylepšení padajúcej sekery (každé aplikuje 3 efekty). |
| **`shotsPerSecond`** | `0.40 /s` | Bez pevného limitu | Kadencia vrhov (1 vrh každé **2.5 sekundy**). |
| **`damage`** | `3 HP` | Bez pevného limitu | Poškodenie pri dopade/zásahu na nepriateľa. |
| **`pierceCount`** | `0` | `3 nepriatelia` | Počet dodatočných nepriateľov, cez ktorých sekera prejde pri páde (penetrácia/prieraznosť). |
| **`axeCount`** | `1` | `5 sekier` | Počet sekier vymrštených naraz vo vejári nahor. |
| **`burstCount`** | `1` | `4 dávky` | Počet dávok sekier vymrštených v sérii za sebou (0.12 s pauza). |
| **`critChance`** | `0.0` (0%) | `0.60` (60%) | Šanca na kritický úder (udelí **2× násobné poškodenie**). |

---

## 🪓 Mechaniky, Penetrácia a Despawn (`FallingAxe.kt` & `FallingAxeProjectile.kt`)

1. **Vymrštenie Nahor a Gravitačný Pád:**
   * Hrdina vyhodí ťažkú popravčiu sekeru krátochvíľu nad seba (`velY = -480 px/s`).
   * Pôsobením gravitácie (`1100 px/s²`) sekera spomalí svoj stúpanie a začne rýchlo padať smerom dole.
2. **Penetrácia / Prieraznosť (Pierce Mechanics):**
   * V základe (`pierceCount = 0`) sekera po zasiahnutí prvého nepriateľa zmizne.
   * Pri vylepšení `pierceCount` prejde sekera pri páde cez `1 + pierceCount` nepriateľov a zraní ich za sebou pred despawnom.
3. **Despawn pri Minutí (Off-Screen Fall Despawn):**
   * Ak sekera vyčerpá svoj limit penetrácie alebo spadla dole mimo obrazovku (`y > playerY + 1200 px`), automaticky zhasne a zmizne.
4. **Odlišný Model s Dôrazom na Čepeľ:**
   * Na rozdiel od klasickej obojstrannej sekery má Padajúca Sekera model **ťažkej gilotínovej popravčej sekery** s tmavou oceľovou čepieľkou, vrúbkovaným chrbátom a výrazným krvavo-červeným lemovaním (`#FF3D00`).

---

## 🃏 Vylepšenia Padajúcej Sekery (`FallingAxeUpgrades`)

Pri Level Up sa v modálnom okne ponúkajú náhodné vlastnosti zo zoznamu:
1. **Poškodenie padajúcej sekery:** `damage += 1`
2. **Rýchlejší vrh:** `shotsPerSecond *= 1.25f` (skráti 2.5s cooldown)
3. **Viac sekier naraz:** `axeCount += 1` (max 5 sekier vo vejári)
4. **Prierazný dopad (Penetrácia):** `pierceCount += 1` (max 3 nepriatelia, cez ktorých prejde pri páde)
5. **Smrtiaci dopad:** `critChance += 0.15f` (max 60%)
6. **Séria vrhov:** `burstCount += 1` (max 4)
