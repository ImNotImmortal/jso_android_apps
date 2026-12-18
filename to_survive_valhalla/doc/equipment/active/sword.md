# Aktívna Zbraň: Meč (Sword)

Detailná dokumentácia pre zbraň **Meč (Sword)**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/equipment/active/sword/SwordProperties.kt`
* `com/example/tosurvivevalhalla/equipment/active/sword/SwordSlashEffect.kt`
* `com/example/tosurvivevalhalla/equipment/active/sword/Sword.kt`
* `com/example/tosurvivevalhalla/equipment/active/sword/SwordUpgrades.kt`
* `com/example/tosurvivevalhalla/equipment/active/sword/SwordRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti (`SwordProperties`)

| Atribút | Základná hodnota | Max úroveň / Limit | Popis účinku |
| :--- | :--- | :--- | :--- |
| **`totalUpgrades`** | `0` | `7` | Celkový počet aplikovaných balíkových vylepšení meča (každé aplikuje 3 efekty). |
| **`shotsPerSecond`** | `0.5 /s` | Bez pevného limitu | Kadencia sekania (1 seknutie každé **2.0 sekundy**). |
| **`damage`** | `2 HP` | Bez pevného limitu | Základné poškodenie meča pri seknutí. |
| **`slashRadius`** | `160 px` | `450 px` | Dosah/rádius výseku seknutia v pixeloch pred hrdinom. |
| **`slashArcAngle`** | `85°` | `270°` | Uhol výseku seknutia pred hrdinom v stupňoch. |
| **`swordCount`** | `1` | `4 smery` | Počet smerov seknutia pri jednom útoku. |
| **`burstCount`** | `1` | `4 seknutia` | Počet seknutí v rýchlej sérii za sebou (0.08 s pauza). |
| **`critChance`** | `0.0` (0%) | `0.60` (60%) | Šanca na kritický úder (udelí **2× násobné poškodenie**). |

---

## ⚔️ Mechaniky a Animácia Seknutia (`Sword.kt` & `SwordSlashEffect.kt`)

1. **Útok na Blízko (Melee AOE):** Meč vykoná švih na blízku vzdialenosť pred hrdinom smerom k najbližšiemu nepriateľovi alebo v smere chôdze.
2. **Plošné Zranenie (AOE Hit):** Seknutie okamžite zraní **všetkých nepriateľov**, ktorí sa nachádzajú v radiuse `slashRadius` (160 px) a v uhle výseku `slashArcAngle` (85°).
3. **Dynamická Animácia Švihu (Zhora / Zdola):**
   * Pre každý útok sa náhodne rozhodne smer švihu (`isSwingFromTop`):
     * **Seknutie zhora nadol:** Výsek prebieha z horného okraja uhla smerom nadol.
     * **Seknutie zdola nahor:** Výsek prebieha z dolného okraja uhla smerom nahor.
   * **Svietiaci hrot:** Na čele švihu sa pohybuje žiarivá biela bodka na okraji výseku.

---

## 🃏 Vylepšenia Meča (`SwordUpgrades`)

Pri Level Up sa v modálnom okne ponúkajú náhodné vlastnosti zo zoznamu:
1. **Poškodenie meča:** `damage += 1`
2. **Rýchlejšie sekanie:** `shotsPerSecond *= 1.20f`
3. **Väčší dosah:** `slashRadius *= 1.25f` (max 450 px)
4. **Širší uhol:** `slashArcAngle = (slashArcAngle + 20f).coerceAtMost(270f)`
5. **Viac seknutí naraz:** `swordCount += 1` (max 4 smery)
6. **Smrtiace seknutie:** `critChance += 0.15f` (max 60%)
7. **Séria seknutí:** `burstCount += 1` (max 4)
