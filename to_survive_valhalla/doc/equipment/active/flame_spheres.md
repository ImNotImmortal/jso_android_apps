# Aktívna Zbraň: Plamenné Sféry (Flame Spheres)

Detailná dokumentácia pre zbraň **Plamenné Sféry (Flame Spheres)**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/equipment/active/flamespheres/FlameSpheresProperties.kt`
* `com/example/tosurvivevalhalla/equipment/active/flamespheres/FlameSpheres.kt`
* `com/example/tosurvivevalhalla/equipment/active/flamespheres/FlameSpheresUpgrades.kt`
* `com/example/tosurvivevalhalla/equipment/active/flamespheres/FlameSpheresRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti (`FlameSpheresProperties`)

| Atribút | Základná hodnota | Max úroveň / Limit | Popis účinku |
| :--- | :--- | :--- | :--- |
| **`totalUpgrades`** | `0` | `7` | Celkový počet aplikovaných balíkových vylepšení plamenných sfér (každé aplikuje 3 efekty). |
| **`duration`** | `5.0 s` | Bez pevného limitu | Doba trvania aktívneho orbitu sfér okolo hrdinu. |
| **`shotsPerSecond`** | `0.10 /s` | Bez pevného limitu | Cooldown pauza medzi vyvolaniami orbitu (**10.0 sekúnd**). |
| **`damage`** | `1 HP` | Bez pevného limitu | Poškodenie jednej sféry pri dotyku s nepriateľom. |
| **`sphereCount`** | `2` | `6 sfér` | Počet plamenných sfér rotujúcich na orbite v rovnomerných rozstupoch. |
| **`orbitRadius`** | `120 px` | `380 px` | Polomer orbitu v pixeloch od hrdinu. |
| **`orbitRotationSpeed`** | `180°/s` | `600°/s` | Rýchlosť otáčania sfér okolo hrdinu v stupňoch za sekundu. |
| **`critChance`** | `0.0` (0%) | `0.60` (60%) | Šanca na kritický úder (udelí **2× násobné poškodenie**). |

---

## 🔮 Mechaniky a Rotácia Orbitu (`FlameSpheres.kt`)

1. **Cyklus Aktívneho Orbitu, Plynulého Miznutia a Pauzy:**
   * Na začiatku hry (alebo po uplynutí cooldownu) sa vyvolajú plamenné sféry, ktoré krúžia okolo hrdinu po dobu **`duration` (5.0s)**.
   * Po uplynutí 5.0s aktívnej doby sféry okamžite nezmiznú, ale vstúpia do **1.0 sekundu trvajúcej fázy plynulého miznutia** (*fade-out*), kedy zmenšujú svoj rozmer a ich priehľadnosť plynule zhasína zo 100% na 0%.
   * Po dokončení 1s miznutia sféry úplne zhasnú a pokračuje 10.0s cooldown pauza, po ktorej sa ohnivý štít vyvolá automaticky znova.
2. **Umiestnenie na Orbite:**
   * Plamenné sféry sú rovnomerne rozložené v uhle `360° / sphereCount` (pri 2 sfére sú naproti sebe o 180°).
   * Ich aktuálna pozícia je v každom rámci prepočítaná ako `(playerX + cos(angle) * orbitRadius, playerY + sin(angle) * orbitRadius)`.
3. **Plošné Zranenie a Zásahová Pauza:**
   * Každá sféra zraní nepriateľov, ktorých sa dotkne.
   * Pre zamedzenie spamu má každý nepriateľ vlastný zásahový časovač (pauza `0.35 s` medzi opakovanými zásahmi od tej istej zbrane).

---

## 🃏 Vylepšenia Plamenných Sfér (`FlameSpheresUpgrades`)

Pri Level Up sa v modálnom okne ponúkajú náhodné vlastnosti zo zoznamu:
1. **Poškodenie sfér:** `damage += 1`
2. **Dlhší orbit:** `duration += 1.5s` (5.0s -> 6.5s -> 8.0s...)
3. **Rýchlejší cooldown:** `shotsPerSecond *= 1.25f` (skráti 10s pauzu)
4. **Viac sfér v orbite:** `sphereCount += 1` (max 6 sfér)
5. **Väčší polomer orbitu:** `orbitRadius *= 1.25f` (max 380 px)
6. **Rýchlejšia rotácia:** `orbitRotationSpeed *= 1.25f` (max 600°/s)
7. **Smrtiaci plameň:** `critChance += 0.15f` (max 60%)
