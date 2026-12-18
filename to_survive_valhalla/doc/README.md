# To Survive Valhalla - Hlavná Dokumentácia Hry

Vitajte v hlavnej dokumentácii projektu **To Survive Valhalla**, 2D top-down survivor hry vyvíjanej v jazyku Kotlin pre platformu Android.

**Aktuálna stabilná verzia:** `v0.0.2`

---

## 🏛️ Architektúra a Štruktúra Projektu

Projekt je zorganizovaný do modularizovaných balíčkov zodpovedajúcich herným doménam:

```text
doc/                                # Dokumentácia hry
├── README.md                       # Hlavný prehľad
├── CHANGELOG.md                    # Pravidlá verzovania a história verzií (v0.0.1, v0.0.2, ...)
├── architecture.md                 # Architektúra hry, návrhové vzory a dátové toky
├── levels/
│   ├── README.md                   # Systém levelov, LevelRegistry, ciele a Test Level
│   └── level1.md                   # Detailná špecifikácia 13-minútového Levelu 1
├── player.md                       # Hráč a hrdina
├── enemies/
│   ├── README.md                   # Prehľad nepriateľov, bossov a Spawneru
│   ├── walking_tree.md             # Špecifikácia nepriateľa WalkingTree
│   ├── wild_wolf.md                # Špecifikácia nepriateľa Wild wolf
│   ├── tundra_aurochs.md           # Špecifikácia nepriateľa Tundrový zubor
│   ├── draugr_raider.md            # Špecifikácia nepriateľa Draugr Bojovník
│   ├── draugr_bonebow.md           # Špecifikácia nepriateľa Draugr Lukostrelec
│   ├── runestone_construct.md      # Špecifikácia nepriateľa Runový Golem
│   ├── walking_tree_boss.md        # Špecifikácia bossa Skorgmör (Walking Tree Boss)
│   ├── alpha_wild_wolf_boss.md     # Špecifikácia bossa Alfa Wild Wolf (Krvavý tesák)
│   ├── jotunn_aurochs_boss.md      # Špecifikácia bossa Jotunn Aurochs (Kráľ Tundry)
│   ├── dread_jarl_boss.md          # Špecifikácia bossa Dread Jarl (Mŕtvy Jarl)
│   ├── dread_huntsman_boss.md      # Špecifikácia bossa Dread Huntsman (Kostný Lovec)
│   └── runarok_boss.md             # Špecifikácia bossa Runarok (Prastarý Runový Titán)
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
├── proposals/
│   ├── NPC/                        # Vizuálne a herné návrhy nepriateľov a bossov
│   ├── active_equipment_proposals.md   # Návrhy nových aktívnych útokov
│   ├── passive_abilities_proposals.md  # Návrhy 15 pasívnych schopností hráča
│   ├── weapon_evolutions_proposals.md  # Návrhy 9 evolúcií aktívnych útokov
│   └── project_improvements_proposals.md # Návrhy technických a projektových zlepšení
├── upgrades.md                     # Systém vylepšení a Level Up modal
├── language.md                     # Lokalizácia a správca jazykov
└── game_engine.md                  # Herný engine, render, menu, HUD, kamera a svet

app/src/main/java/com/example/tosurvivevalhalla/
├── levels/                         # Systém levelov (GameLevel, LevelRegistry)
│   ├── level1/                     # Level 1 (13-minútový scenár s 3 bossmi a Victory)
│   ├── testing/                    # TestingLevel (Test hra + TEST SETTINGS)
│   └── defaultsurvival/            # DefaultSurvivalLevel (nekonečný survival)
├── player/                         # Hráč, progresia a PlayerRenderer
├── nonplayercharacters/            # Nehráčske postavy (NPC)
│   └── enemies/                    # Generovanie nepriateľov a bossov
│       ├── walkingtree/            # Nepriateľ WalkingTree a WalkingTreeRenderer
│       ├── wildwolf/               # Nepriateľ Wild wolf (Besný lovec) a WildWolfRenderer
│       ├── aurochs/                # Nepriateľ Tundrový zubor (TundraAurochs) a TundraAurochsRenderer
│       ├── draugrraider/           # Nepriateľ Draugr Bojovník (DraugrRaider), DraugrRaiderRenderer a návrhy
│       ├── draugrbonebow/          # Nepriateľ Draugr Lukostrelec (DraugrBonebow), CursedArrowProjectile, renderer a návrhy
│       ├── runestoneconstruct/     # Nepriateľ Runový Golem (RunestoneConstruct) a RunestoneConstructRenderer
│       ├── walkingtreeboss/        # Boss Skorgmör, renderer, RottingWoodAttack, TentacleWallBarrier
│       ├── alphawildwolfboss/      # Boss Alfa Wild Wolf (Krvavý tesák) a AlphaWildWolfBossRenderer
│       ├── jotunnaurochsboss/      # Boss Jotunn Aurochs (Kráľ Tundry) a JotunnAurochsBossRenderer
│       ├── dreadjarlboss/          # Boss Dread Jarl (Mŕtvy Jarl) a DreadJarlBossRenderer
│       ├── dreadhuntsmanboss/      # Boss Dread Huntsman (Kostný Lovec), BoneArrowRainZone a renderer
│       └── runarokboss/            # Boss Runarok (Prastarý Runový Titán), SeismicRingWave, RunestoneMine a renderer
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
├── game/                           # Engine, GameLoop, GameRenderer, GameState, TopHudConfig, BottomBarConfig, DamageText
├── progression/                    # XP Orbs
└── ui/                             # Dotykový Joystick
```

---

## 📚 Odkazy na Podrobnú Dokumentáciu

* 📋 **[História Verzií a Verzovanie (Changelog)](CHANGELOG.md):** Pravidlá verzovania (`versionCode` / `versionName`) a prehľad zmien pre verzie `v0.0.1`, `v0.0.2` a pripravovanú `v0.0.3`.
* 🏛️ **[Architektúra Hry (Architecture)](architecture.md):** Komplexný prehľad architektúry, komponentov, návrhových vzorov (Engine, Single Source of Truth), konfigurácie HUD (`TopHudConfig`, `BottomBarConfig`) a dátových tokov.
* 🗺️ **[Systém Levelov (Levels)](levels/README.md):** Modulárny systém levelov (`GameLevel`, `LevelRegistry`), ciele víťazstva, `TestingLevel` (`TEST SETTINGS`) a detailná časová os pre **[Level 1](levels/level1.md)**.
* 👤 **[Hráč a Postava (Player)](player.md):** Štatistiky hrdinu (vrátane základnej regenerácie `0.1 HP/s`), pohyb, zdravie (HP), získavanie XP, úroveň a `PlayerRenderer`.
* 👹 **[Nepriatelia a Bossovia (Enemies)](enemies/README.md):** Generovanie nepriateľov, škálovanie HP, relokácia, separácia, 5 s ochrana proti dvom bossom naraz, špecifikácia [WalkingTree](enemies/walking_tree.md), [Wild wolf](enemies/wild_wolf.md), [Tundrový zubor](enemies/tundra_aurochs.md), [Draugr Bojovník](enemies/draugr_raider.md), [Draugr Lukostrelec](enemies/draugr_bonebow.md), [Runový Golem](enemies/runestone_construct.md), [Skorgmör (Walking Tree Boss)](enemies/walking_tree_boss.md), [Alfa Wild Wolf (Boss)](enemies/alpha_wild_wolf_boss.md), [Jotunn Aurochs (Boss)](enemies/jotunn_aurochs_boss.md), [Dread Jarl (Boss)](enemies/dread_jarl_boss.md), [Dread Huntsman (Boss)](enemies/dread_huntsman_boss.md) a [Runarok (Boss)](enemies/runarok_boss.md).
* ⚔️ **[Vybavenie a Zbrane (Equipment)](equipment/README.md):** Rozdelenie na aktívne a pasívne vybavenie, detailné dokumentácie pre [Luk (Bow)](equipment/active/bow.md), [Vrhaciu sekeru](equipment/active/throwing_axe.md), [Meč](equipment/active/sword.md), [Plamenné Sféry](equipment/active/flame_spheres.md), [Mjolnir](equipment/active/mjolnir.md), [Padajúcu sekeru](equipment/active/falling_axe.md), [Ohnivú guľu](equipment/active/fireball.md), [Reťazový blesk](equipment/active/chain_lightning.md), [Thunderstrike](equipment/active/thunderstrike.md) a [Návrhy Nových Útokov](equipment/active/active_equipment_proposals.md).
* 🃏 **[Systém Vylepšení (Upgrades)](upgrades.md):** Atribútové vylepšovanie zbraní, 3 kartičky vedľa seba v modálnom okne a záložné ozdravenie (+30 HP).
* 🌍 **[Jazyky a Lokalizácia (Language)](language.md):** Podpora angličtiny, slovenčiny, češtiny a systémového nastavenia zariadenia s okamžitým prekladom.
* ⚙️ **[Herný Engine a Render (Game Engine)](game_engine.md):** 2D cel-shaded vektorový štýl grafiky, modularizovaná architektúra rendererov, hlavné menu, modálne okná (Pause, Settings, Test Settings, Test Info, Game Over, Victory), kamera vycentrovaná na hrdinu, procedurálna severská krajina, HUD, vyskakujúce čísla poškodenia (Damage Text) a pamäťové čistenie XP orbov.
* 💡 **[Návrhy a Koncepty (`proposals/`)](proposals/project_improvements_proposals.md):** Návrhy [zlepšení projektu](proposals/project_improvements_proposals.md), [pasívnych schopností](proposals/passive_abilities_proposals.md), [evolúcií aktívnych útokov](proposals/weapon_evolutions_proposals.md), [aktívnych zbraní](proposals/active_equipment_proposals.md) a [nepriateľov/bossov (`NPC/`)](proposals/NPC/enemy_proposals.md).
