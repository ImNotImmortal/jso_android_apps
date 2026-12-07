# To Survive Valhalla - Hlavná Dokumentácia Hry

Vitajte v hlavnej dokumentácii projektu **To Survive Valhalla**, 2D top-down survivor hry vyvíjanej v jazyku Kotlin pre platformu Android.

**Aktuálna stabilná verzia:** `v0.0.1`

---

## 🏛️ Architektúra a Štruktúra Projektu

Projekt je zorganizovaný do modularizovaných balíčkov zodpovedajúcich herným doménam:

```text
doc/                                # Dokumentácia hry
├── README.md                       # Hlavný prehľad
├── architecture.md                 # Architektúra hry, návrhové vzory a dátové toky
├── player.md                       # Hráč a hrdina
├── enemies/
│   ├── README.md                   # Prehľad nepriateľov, bossov a Spawneru
│   ├── walking_tree.md             # Špecifikácia nepriateľa WalkingTree
│   ├── wild_wolf.md                # Špecifikácia nepriateľa Wild wolf
│   ├── tundra_aurochs.md           # Špecifikácia nepriateľa Tundrový zubor
│   ├── walking_tree_boss.md        # Špecifikácia bossa Skorgmör (Walking Tree Boss)
│   ├── alpha_wild_wolf_boss.md     # Špecifikácia bossa Alfa Wild Wolf (Krvavý tesák)
│   └── jotunn_aurochs_boss.md      # Špecifikácia bossa Jotunn Aurochs (Kráľ Tundry)
├── equipment/
│   ├── README.md                   # Prehľad vybavenia (Aktívne a Pasívne)
│   ├── active/
│   │   ├── bow.md                  # Detailná dokumentácia zbrane Luk (Bow)
│   │   ├── throwing_axe.md         # Detailná dokumentácia Vrhacej Sekery (Throwing Axe)
│   │   ├── sword.md                # Detailná dokumentácia zbrane Meč (Sword)
│   │   ├── flame_spheres.md        # Detailná dokumentácia Plamenných Sfér
│   │   ├── mjolnir.md              # Detailná dokumentácia Thorovho Kladiva (Mjolnir)
│   │   ├── falling_axe.md          # Detailná dokumentácia Padajúcej Sekery
│   │   ├── fireball.md             # Detailná dokumentácia kúzla Ohnivá Guľa (Fireball)
│   │   ├── chain_lightning.md      # Detailná dokumentácia kúzla Reťazový Blesk
│   │   ├── thunderstrike.md        # Detailná dokumentácia kúzla Thunderstrike
│   │   └── active_equipment_proposals.md # Návrhy nových aktívnych útokov
│   └── passive/
│       └── README.md               # Pasívne schopnosti a obrana
├── upgrades.md                     # Systém vylepšení a Level Up modal
├── language.md                     # Lokalizácia a správca jazykov
└── game_engine.md                  # Herný engine, render, kamera a svet

app/src/main/java/com/example/tosurvivevalhalla/
├── player/                         # Hráč, progresia a PlayerRenderer
├── enemies/                        # Generovanie nepriateľov a bossov
│   ├── walkingtree/                # Nepriateľ WalkingTree a WalkingTreeRenderer
│   ├── wildwolf/                   # Nepriateľ Wild wolf (Besný lovec) a WildWolfRenderer
│   ├── aurochs/                    # Nepriateľ Tundrový zubor (TundraAurochs) a TundraAurochsRenderer
│   ├── walkingtreeboss/            # Boss Skorgmör, renderer, RottingWoodAttack, TentacleWallBarrier
│   ├── alphawildwolfboss/          # Boss Alfa Wild Wolf (Krvavý tesák) a AlphaWildWolfBossRenderer
│   └── jotunnaurochsboss/          # Boss Jotunn Aurochs (Kráľ Tundry) a JotunnAurochsBossRenderer
├── equipment/
│   ├── active/                     # Útočné zbrane a ich renderery
│   │   ├── bow/                    # Luk a BowRenderer
│   │   ├── throwingaxe/            # Vrhacia Sekera a ThrowingAxeRenderer
│   │   ├── sword/                  # Meč a SwordRenderer
│   │   ├── flamespheres/           # Plamenné Sféry a FlameSpheresRenderer
│   │   ├── mjolnir/                # Thorovo Kladivo a MjolnirRenderer
│   │   ├── fallingaxe/             # Padajúca Sekera a FallingAxeRenderer
│   │   ├── fireball/               # Ohnivá Guľa a FireballRenderer
│   │   ├── chainlightning/         # Reťazový Blesk a ChainLightningRenderer
│   │   ├── thunderstrike/          # Blesk z oblohy a ThunderstrikeRenderer
│   │   └── electricHash.kt         # Zdieľaný deterministický hash efektov
│   └── passive/                    # Obranné a pasívne traity
├── upgrades/                       # Správca vylepšení a UI karta
├── language/                       # Lokalizačný systém (i18n)
├── game/                           # Engine, GameLoop, GameRenderer, GameState, DamageText
├── progression/                    # XP Orbs
└── ui/                             # Dotykový Joystick
```

---

## 📚 Odkazy na Podrobnú Dokumentáciu

* 🏛️ **[Architektúra Hry (Architecture)](architecture.md):** Komplexný prehľad architektúry, komponentov, návrhových vzorov (Engine, Single Source of Truth), konfigurácie HUD (`TopHudConfig`, `BottomBarConfig`) a dátových tokov.
* 👤 **[Hráč a Postava (Player)](player.md):** Štatistiky hrdinu, pohyb, zdravie (HP), získavanie XP, úroveň a `PlayerRenderer`.
* 👹 **[Nepriatelia a Bossovia (Enemies)](enemies/README.md):** Generovanie nepriateľov, škálovanie HP, relokácia, separácia, špecifikácia [WalkingTree](enemies/walking_tree.md), [Wild wolf](enemies/wild_wolf.md), [Tundrový zubor](enemies/tundra_aurochs.md), [Skorgmör (Walking Tree Boss)](enemies/walking_tree_boss.md), [Alfa Wild Wolf (Boss)](enemies/alpha_wild_wolf_boss.md) a [Jotunn Aurochs (Boss)](enemies/jotunn_aurochs_boss.md).
* ⚔️ **[Vybavenie a Zbrane (Equipment)](equipment/README.md):** Rozdelenie na aktívne a pasívne vybavenie, detailné dokumentácie pre [Luk (Bow)](equipment/active/bow.md), [Vrhaciu sekeru](equipment/active/throwing_axe.md), [Meč](equipment/active/sword.md), [Plamenné Sféry](equipment/active/flame_spheres.md), [Mjolnir](equipment/active/mjolnir.md), [Padajúcu sekeru](equipment/active/falling_axe.md), [Ohnivú guľu](equipment/active/fireball.md), [Reťazový blesk](equipment/active/chain_lightning.md), [Thunderstrike](equipment/active/thunderstrike.md) a [Návrhy Nových Útokov](equipment/active/active_equipment_proposals.md).
* 🃏 **[Systém Vylepšení (Upgrades)](upgrades.md):** Atribútové vylepšovanie zbraní, 3 kartičky vedľa seba v modálnom okne a záložné ozdravenie (+30 HP).
* 🌍 **[Jazyky a Lokalizácia (Language)](language.md):** Podpora angličtiny, slovenčiny, češtiny a systémového nastavenia zariadenia s okamžitým prekladom.
* ⚙️ **[Herný Engine a Render (Game Engine)](game_engine.md):** 2D cel-shaded vektorový štýl grafiky, modularizovaná architektúra rendererov, kamera vycentrovaná na hrdinu, procedurálna severská krajina, čisté HUD, vyskakujúce čísla poškodenia (Damage Text) a pamäťové čistenie XP orbov.
