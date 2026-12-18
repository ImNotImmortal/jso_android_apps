# Aktívna Zbraň: Thunderstrike (Blesk z oblohy)

Detailná dokumentácia pre kúzlo **Thunderstrike (Blesk z oblohy)**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/equipment/active/thunderstrike/ThunderstrikeProperties.kt`
* `com/example/tosurvivevalhalla/equipment/active/thunderstrike/ThunderstrikeEffect.kt`
* `com/example/tosurvivevalhalla/equipment/active/thunderstrike/Thunderstrike.kt`
* `com/example/tosurvivevalhalla/equipment/active/thunderstrike/ThunderstrikeUpgrades.kt`
* `com/example/tosurvivevalhalla/equipment/active/thunderstrike/ThunderstrikeRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti (`ThunderstrikeProperties`)

| Atribút | Základná hodnota | Max úroveň / Limit | Popis účinku |
| :--- | :--- | :--- | :--- |
| **`totalUpgrades`** | `0` | `7` | Celkový počet aplikovaných balíkových vylepšení Thunderstrike (každé aplikuje 3 efekty). |
| **`shotsPerSecond`** | `0.333 /s` | Bez pevného limitu | Kadencia kúzlenia (1 zoslanie každé **3.0 sekundy**). |
| **`damage`** | `5 HP` | Bez pevného limitu | Poškodenie priameho úderu blesku do nepriateľa. |
| **`strikeCount`** | `1` | `5 bleskov` | Počet bleskov udierajúcich z oblohy pri jednom zoslaní. |
| **`impactRadius`** | `60 px` | `200 px` | Polomer tlakovej rázovej vlny pri dopade blesku (50% splash damage pre okolie). |
| **`burstCount`** | `1` | `4 dávky` | Počet dávok bleskov vymrštených v sérii za sebou (0.12 s pauza). |
| **`critChance`** | `0.15` (15%) | `0.60` (60%) | Šanca na kritický úder (udelí **2× násobné poškodenie**). |

---

## ⚡ Mechaniky a Zosielanie (`Thunderstrike.kt` & `ThunderstrikeRenderer.kt`)

1. **Vážený Náhodný Výber Cieľa (`selectWeightedRandomTarget`):**
   * Blesk nevychádza z hrdinu – udiera priamo z oblohy na cieľového nepriateľa.
   * Nepriateľ sa vyberá váženou pravdepodobnosťou úmernou druhej mocnine jeho HP (`hp²`), vďaka čomu blesk uprednostňuje najsilnejších nepriateľov s vysokým HP.
2. **Plošné Poškodenie v Bode Dopadu (Splash Impact):**
   * Okrem priameho plného poškodenia cieľa utŕžia nepriatelia v okruhu `impactRadius` (60 px) **50% splash poškodenie** z tlakovej rázovej vlny dopadu.
3. **Vizuálny Efekt a Animácia (`ThunderstrikeRenderer`):**
   * Štvornásobný zubatý nebeský stĺp blesku (fialová aura, azúrový obal, zlaté jadro, biely stred), sekundárne ovíjajúce sa vlákno, prízemný kráter, elipsovitá tlaková vlna a radiálne prízemné iskry.

---

## 🃏 Vylepšenia Thunderstrike (`ThunderstrikeUpgrades`)

Pri Level Up sa v modálnom okne ponúkajú náhodné vlastnosti zo zoznamu:
1. **Poškodenie blesku:** `damage += 1`
2. **Rýchlejšie kúzlenie:** `shotsPerSecond *= 1.25f` (skráti 3.0s cooldown)
3. **Viac bleskov naraz:** `strikeCount += 1` (max 5)
4. **Väčší rázový polomer (Splash):** `impactRadius *= 1.25f` (max 200 px)
5. **Hromový úder:** `critChance += 0.15f` (max 60%)
6. **Séria bleskov:** `burstCount += 1` (max 4)
