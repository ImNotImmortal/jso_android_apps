# Aktívna Zbraň: Thorovo Kladivo (Mjolnir)

Detailná dokumentácia pre zbraň **Thorovo Kladivo (Mjolnir)**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/equipment/active/mjolnir/MjolnirProperties.kt`
* `com/example/tosurvivevalhalla/equipment/active/mjolnir/MjolnirProjectile.kt`
* `com/example/tosurvivevalhalla/equipment/active/mjolnir/Mjolnir.kt`
* `com/example/tosurvivevalhalla/equipment/active/mjolnir/MjolnirUpgrades.kt`
* `com/example/tosurvivevalhalla/equipment/active/mjolnir/MjolnirRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti (`MjolnirProperties`)

| Atribút | Základná hodnota | Max úroveň / Limit | Popis účinku |
| :--- | :--- | :--- | :--- |
| **`totalUpgrades`** | `0` | `7` | Celkový počet aplikovaných balíkových vylepšení Mjolniru (každé aplikuje 3 efekty). |
| **`shotsPerSecond`** | `0.25 /s` | Bez pevného limitu | Kadencia vrhov (1 vrh každé **4.0 sekundy**). |
| **`damage`** | `3 HP` | Bez pevného limitu | Základné poškodenie Mjolniru pri zásahu. |
| **`hammerCount`** | `1` | `5 kladív` | Počet kladív vrhnutých naraz vo vějári. |
| **`maxFlyDistance`** | `600 px` | `1400 px` | Maximálna vzdialenosť doletu vpriamok pred zmiznutím. |
| **`flySpeed`** | `650 px/s` | `1500 px/s` | Rýchlosť letu Mjolniru dopredu. |
| **`burstCount`** | `1` | `4 dávky` | Počet dávok Mjolnirov vrhnutých tesne za sebou v sérii (0.12 s pauza). |
| **`critChance`** | `0.0` (0%) | `0.60` (60%) | Šanca na kritický úder (udelí **2× násobné poškodenie**). |

---

## 🔨 Mechaniky a Trajektória Letu (`Mjolnir.kt` & `MjolnirProjectile.kt`)

1. **Vrh v Priamom Smere:** Mjolnir vyletí od hrdinu smerom k najbližšiemu nepriateľovi (alebo v smere pohľadu) v priamej línii.
2. **Plynulá Rotácia okolo pohybujúcej sa Osi:** Počas letu sa masívne kované kladivo rýchlo rotuje okolo vlastnej stredovej pohybujúcej sa osi Rýchlosťou `900°/s`.
3. **Preseknutie Všetkých Nepriateľov (AOE Line Hit):** Mjolnir pri lete zasiahne a zraní **všetkých nepriateľov** nachádzajúcich sa v jeho dráhe.
4. **Despawn po Max Vzdialenosti:** Po preletení maximálnej vzdialenosti `maxFlyDistance` (**600 px** v základe) kladivo zhasne a zmizne zo sveta.
5. **Elektrický Svit a Blesky:** Mjolnir za sebou zanecháva prúd elektrických bleskových častíc `#00E5FF`.

---

## 🃏 Vylepšenia Mjolniru (`MjolnirUpgrades`)

Pri Level Up sa v modálnom okne ponúkajú náhodné vlastnosti zo zoznamu:
1. **Poškodenie Mjolniru:** `damage += 1`
2. **Rýchlejší vrh:** `shotsPerSecond *= 1.25f` (skráti 4.0s cooldown)
3. **Dlhší dolet:** `maxFlyDistance *= 1.25f` (max 1400 px)
4. **Viac kladív naraz:** `hammerCount += 1` (max 5)
5. **Rýchlejší let:** `flySpeed *= 1.25f` (max 1500 px/s)
6. **Hromový úder:** `critChance += 0.15f` (max 60%)
7. **Séria vrhov:** `burstCount += 1` (max 4)
