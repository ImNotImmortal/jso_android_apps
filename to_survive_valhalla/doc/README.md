# To Survive Valhalla - Hlavná Dokumentácia Hry

Vitajte v hlavnej dokumentácii projektu **To Survive Valhalla**, 2D top-down survivor hry vývíjanej v jazyku Kotlin pre platformu Android.

**Aktuálna stabilná verzia:** `v0.0.1`

---

## 🏛️ Architektúra a Štruktúra Projektu

Projekt je zorganizovaný do modularizovaných balíčkov zodpovedajúcich herným doménam:

```text
doc/                                # Dokumentácia hry
├── README.md                       # Hlavný prehľad
├── player.md                       # Hráč a hrdina
├── enemies/
│   ├── README.md                   # Prehľad nepriateľov a Spawneru
│   └── walking_tree.md             # Špecifikácia nepriateľa WalkingTree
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
│   │   └── active_equipment_proposals.md # Návrhy nových aktívnych útokov
│   └── passive/
│       └── README.md               # Pasívne schopnosti a obrana
├── upgrades.md                     # Systém vylepšení a Level Up modal
├── language.md                     # Lokalizácia a správca jazykov
└── game_engine.md                  # Herný engine, render, kamera a svet

app/src/main/java/com/example/tosurvivevalhalla/
├── player/                         # Hráč a jeho progresia
├── enemies/                        # Generovanie nepriateľov
│   └── walkingtree/                # Konkrétny nepriateľ WalkingTree
├── equipment/
│   ├── active/                     # Útočné zbrane
│   │   ├── bow/                    # Zbraň Luk
│   │   ├── throwingaxe/            # Zbraň Vrhacia Sekera
│   │   ├── sword/                  # Zbraň Meč
│   │   ├── flamespheres/           # Zbraň Plamenné Sféry v Orbite
│   │   ├── mjolnir/                # Zbraň Thorovo Kladivo (Mjolnir)
│   │   ├── fallingaxe/             # Zbraň Padajúca Sekera
│   │   ├── fireball/               # Kúzlo Ohnivá Guľa (Fireball)
│   │   └── chainlightning/         # Kúzlo Reťazový Blesk (Chain Lightning)
│   └── passive/                    # Obranné a pasívne traity
├── upgrades/                       # Správca vylepšení a UI karta
├── language/                       # Lokalizačný systém (i18n)
├── game/                           # Engine, GameLoop, Renderer, GameState
├── progression/                    # XP Orbs
└── ui/                             # Dotykový Joystick
```

---

## 📚 Odkazy na Podrobnú Dokumentáciu

* 👤 **[Hráč a Postava (Player)](player.md):** Štatistiky hrdinu, pohyb, zdravie (HP), získavanie XP a úroveň.
* 👹 **[Nepriatelia (Enemies)](enemies/README.md):** Generovanie nepriateľov, relokácia, separácia a špecifikácia [Chodiaceho stroma (WalkingTree)](enemies/walking_tree.md).
* ⚔️ **[Vybavenie a Zbrane (Equipment)](equipment/README.md):** Rozdelenie na aktívne a pasívne vybavenie, detailné dokumentácie pre [Luk (Bow)](equipment/active/bow.md), [Sekeru (Axe)](equipment/active/axe.md), [Meč (Sword)](equipment/active/sword.md) a [Návrhy Nových Útokov](equipment/active/active_equipment_proposals.md).
* 🃏 **[Systém Vylepšení (Upgrades)](upgrades.md):** Atribútové vylepšovanie zbraní, 3 kartičky vedľa seba v modálnom okne a záložné ozdravenie (+30 HP).
* 🌍 **[Jazyky a Lokalizácia (Language)](language.md):** Podpora angličtiny, slovenčiny, češtiny a systémového nastavenia zariadenia s okamžitým prekladom.
* ⚙️ **[Herný Engine a Render (Game Engine)](game_engine.md):** Kvázi nekonečný svet, kamera vycentrovaná na hrdinu, čisté HUD, vyskakujúce čísla poškodenia (Damage Text) a pamäťové čistenie XP orbov.
