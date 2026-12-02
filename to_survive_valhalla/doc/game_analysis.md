# Analytická dokumentácia hry: To Survive Valhalla

## 1. Základné informácie
- **Názov hry:** To Survive Valhalla
- **Platforma:** Android (Native)
- **Žáner:** 2D Survivor-like / Roguelite
- **Téma:** Severská mytológia, Ragnarök, Valhalla, Midgard
- **Grafický štýl:** Pixel Art 2D (Top-down pohľad)

## 2. Architektúra a technológie
Hra je kompletne vyvinutá priamo v Android Studio pomocou natívnych technológií bez použitia externých herných enginov (Unity/Godot):
- **Kotlin & Android SDK**
- **Android Canvas** na výkonné 2D vykresľovanie.
- **Custom View (`GameView`)** pre hernú obrazovku.
- **Choreographer (`GameLoop`)** pre stabilný herný cyklus s podporou vysokých obnovovacích frekvencií (60/120 FPS).
- **Delta Time** pre plynulý a nezávislý pohyb postáv.
- **Modulárna architektúra:** Oddelená herná logika (`GameEngine`), vykresľovanie (`GameRenderer`), stav hry (`GameState`), nepriatelia (`enemies/`), zbrane/ability (`weapons/`) a rozhranie (`ui/`).

## 3. Herná slučka (Core Gameplay Loop)
1. Hráč ovláda vikingského bojovníka pomocou responzívneho dotykového joysticku v reálnom čase.
2. Horda nepriateľov (**Walking Tree**) sa neustále spawnuje mimo obrazovku a útočí na hráča.
3. Hrdina automaticky útočí zbraňou (**Bow**).
4. Po zabití nepriateľov zostávajú na mieste skúsenostné guličky (**XP Orbs**), ktoré hráč zbiera.
5. Zberom XP sa zvyšuje úroveň hrdinu (`Level`), pričom hra sleduje čas prežitia (**Survival Time**).
6. Hra obsahuje systém pauzy (ťuknutie na časomieru) a obrazovku pri prehres (**Game Over**) s možnosťou okamžitého reštartu.

## 4. Prehľad dokumentácie a komponentov
Pre podrobnejšie informácie o jednotlivých častiach hry si pozrite nasledujúce dokumenty:
- 🛡️ [character.md](file:///C:/Users/janso/Documents/Github/jso_android_apps/ToSurviveValhalla/doc/character.md) – Podrobná dokumentácia hrdinu, HP, pohybu a systému úrovní.
- ⚡ [abilities.md](file:///C:/Users/janso/Documents/Github/jso_android_apps/ToSurviveValhalla/doc/abilities.md) – Dokumentácia akčných slotov, aktívnych kúziel (Active Spells) a pasívnych vlastností (Passive Traits).
- 🌲 [enemy.md](file:///C:/Users/janso/Documents/Github/jso_android_apps/ToSurviveValhalla/doc/enemy.md) – Popis nepriateľa Walking Tree, jeho štatistík a správania.
