# Aktívna Zbraň: Reťazový Blesk (Chain Lightning)

Detailná dokumentácia pre kúzlo **Reťazový Blesk (Chain Lightning)**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/equipment/active/chainlightning/ChainLightningProperties.kt`
* `com/example/tosurvivevalhalla/equipment/active/chainlightning/ChainLightningBoltEffect.kt`
* `com/example/tosurvivevalhalla/equipment/active/chainlightning/ChainLightning.kt`
* `com/example/tosurvivevalhalla/equipment/active/chainlightning/ChainLightningUpgrades.kt`
* `com/example/tosurvivevalhalla/equipment/active/chainlightning/ChainLightningRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti (`ChainLightningProperties`)

| Atribút | Základná hodnota | Max úroveň / Limit | Popis účinku |
| :--- | :--- | :--- | :--- |
| **`totalUpgrades`** | `0` | `7` | Celkový počet aplikovaných balíkových vylepšení reťazového blesku (každé aplikuje 3 efekty). |
| **`shotsPerSecond`** | `0.333 /s` | Bez pevného limitu | Kadencia kúzlenia (1 výboj každé **3.0 sekundy**). |
| **`damage`** | `5 HP` | Bez pevného limitu | Základné poškodenie primárneho cieľa. |
| **`chainCount`** | `2` | `6 preskokov` | Počet zreťazení/preskokov na ďalších nepriateľov v okolí (2 preskoky = 3 ciele celkovo). |
| **`damageDecayFactor`** | `0.70` (30% decay) | `0.95` (5% decay) | Násobok poškodenia pri každom preskoku (30% redukcia per jump). |
| **`chainRadius`** | `350 px` | `600 px` | Maximálny dosah preskoku blesku medzi dvoma nepriateľmi. |
| **`multicastCount`** | `1` | `4 blesky` | Počet samostatných primárnych bleskov kúzlených naraz. |
| **`critChance`** | `0.0` (0%) | `0.60` (60%) | Šanca na kritický úder (udelí **2× násobné poškodenie**). |

---

## ⚡ Mechaniky, Zreťazenie a Redukcia Poškodenia (`ChainLightning.kt`)

1. **Primárny Zásah:** Blesk udrie od hrdinu do najbližšieho živého nepriateľa a udelí plné poškodenie `damage` (5 HP).
2. **Reťazové Preskoky (Chain Jumps):**
   * Blesk vyhľadá najbližšieho nezasiahnutého nepriateľa v okruhu `chainRadius` (**350 px**) od predchádzajúceho zasiahnutého cieľa.
   * Útok sa zreťazí až `chainCount` krát (celkovo zasiahne `1 + chainCount` nepriateľov).
3. **Redukcia Poškodenia preskokom (30% Damage Decay):**
   * Pri každom preskoku sa poškodenie blesku vynásobí faktorom `damageDecayFactor` (**0.70f** = -30% poškodenia pri každom preskoku).
   * Násobné poškodenie:
     * Cieľ 1 (Primárny): `100% poškodenia` (5 HP)
     * Cieľ 2 (Preskok 1): `70% poškodenia` (3.5 HP -> 3 HP)
     * Cieľ 3 (Preskok 2): `49% poškodenia` (2.45 HP -> 2 HP)
4. **Vizuálna Elektrická Animácia (`ChainLightningBoltEffect`):**
   * Zobrazuje cikcakovitú elektrickú bleskovú čiaru spájajúcu hrdinu a uzly nepriateľov.
   * Kombinuje svietiacu tyrkysovo-modrú farbu `#00E5FF` s jasným žlto-bielym jadrom `#FFEE58` a elektrickými iskrami v uzloch.

---

## 🃏 Vylepšenia Reťazového Blesku (`ChainLightningUpgrades`)

Pri Level Up sa v modálnom okne ponúkajú náhodné vlastnosti zo zoznamu:
1. **Poškodenie blesku:** `damage += 1`
2. **Rýchlejšie kúzlenie:** `shotsPerSecond *= 1.25f` (skráti 3.0s cooldown)
3. **Viac preskokov zreťazenia:** `chainCount += 1` (max 6 preskokov)
4. **Menšia redukcia poškodenia:** `damageDecayFactor += 0.10f` (zníži stratu poškodenia pri preskokoch z 30% na 20%, 10%...)
5. **Širší dosah zreťazenia:** `chainRadius *= 1.25f` (max 600 px)
6. **Multicast blesku:** `multicastCount += 1` (zasiahne viac samostatných cieľov naraz, max 4)
7. **Hromový výboj:** `critChance += 0.15f` (max 60%)
