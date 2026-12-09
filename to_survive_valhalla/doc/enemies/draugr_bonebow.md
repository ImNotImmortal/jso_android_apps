# Nepriateľ: Draugr Lukostrelec (Draugr Bonebow)

Dokumentácia pre nemŕtveho streleckého nepriateľa **Draugr Lukostrelec** (`DraugrBonebow`), vychádzajúceho z vizuálneho návrhu č. 1 (*Classic Draugr Bonebow*).

Súbory v kóde:
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/draugrbonebow/DraugrBonebow.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/draugrbonebow/CursedArrowProjectile.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/draugrbonebow/DraugrBonebowRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **`baseHp`** | `4` | Základný počet životov (škáluje sa aditívne podľa levelu a 80 s intervalov). |
| **`speed`** | `155.0 px/s` | Základná rýchlosť pohybu kostlivého lovca (`0.90×` pri ústupe). |
| **`radius`** | `34.0 px` | Kolízny polomer tela lukostrelca. |
| **Bojový odstup** | `380–520 px` | Pri vzdialenosti `> 520 px` sa približuje, pri `< 380 px` ustupuje, v pásme `380–520 px` stojí a mieri. |
| **Kontaktné poškodenie** | `1.0 HP / útok` | Záložné kontaktné poškodenie pri priamom dotyku s hrdinom každú `1.0 s`. |
| **Šanca na Crit** | `0.00` (0 %) | Nemá bonusovú šancu na kritický zásah. |

---

## 🏹 Útok na Diaľku: Prekliaty šíp (`CursedArrowProjectile`)

| Parameter | Hodnota | Popis |
| :--- | :--- | :--- |
| **Dostrel (`shootRange`)** | `640 px` | Maximálna vzdialenosť, z ktorej lukostrelec začne naťahovať luk. |
| **Čas natiahnutia (`drawDurationSeconds`)** | `0.45 s` | Počas naťahovania tetivy lukostrelec stojí pevne na mieste a hrot šípu sa zreteľne rozžiari. |
| **Poškodenie šípom (`arrowDamage`)** | `3.0 HP` | Zásah prekliatym šípom udelí hrdinovi `3.0 HP` a šíp zanikne. |
| **Rýchlosť šípu (`speed`)** | `440 px/s` | Viditeľný jedovato modrý projektil letiaci v priamej línii (hráč mu vie uhnúť pohybom do strany). |
| **Maximálny dolet (`maxRange`)** | `950 px` | Ak šíp minie hrdinu, po preletení `950 px` sa bezpečne deaktivuje. |
| **Cooldown streľby (`shootCooldownSeconds`)** | `2.10 s` | Medzera medzi výstrelmi (úvodné oneskorenie po spawne: `0.70 s`). |

---

## 🌊 Konfigurácia Vĺn a Škálovania (`Config`)

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **Čas štartu (`startTimeSeconds`)** | `0 s` | Objavuje sa od začiatku hry (v `DefaultSurvivalLevel`; v `TestingLevel` manuálne cez `TEST SETTINGS`). |
| **Frekvencia (`spawnIntervalSeconds`)** | `0.5 s` | Vytvára novú vlnu každých `0.5 s`. |
| **Fáza nábehu (`warmupDurationSeconds`)** | `20 s` | Prvých 20 sekúnd sa spawnuje `2 ks` za vlnu. |
| **Cieľové množstvo (`targetSpawnQuantity`)** | `5 ks` | Plné množstvo po nábehu. |
| **Max aktívnych na mape (`maxActiveCount`)** | `15` | Maximálny okamžitý počet živých Draugr Lukostrelcov na bojisku. |
| **Koniec spawnu (`endTimeSeconds`...)** | `null` | Generuje sa donekonečna. |

---

## 🎨 Vykresľovanie (`DraugrBonebowRenderer`)

* 2D cel-shaded vektorový model **Classic Draugr Bonebow**:
  * Vybielené kosti (`#D5D2C1` / `#9B9784`), vyziabnutý hrudný kôš s odhalenými rebrami a tmavozelený zotletý potrhaný plášť s kapucňou (`#22282B` / `#3F5041` / `#697565`).
  * Kožený tulec na chrbte s trojicou kostených šípov a lebka s jedovato modrými očami (`#38BDF8` / `#E0F7FF`), ktoré zosilňujú žiaru pri naťahovaní tetivy.
  * Zakrivený rohový/kostený luk s plynulou animáciou napínania tetivy (`drawProgress`), svietiacim hrotom šípu počas `0.45 s` prípravy a krátkym spätným rázom po výstrele.
  * Vykresľovanie letiacich prekliatych šípov (`drawCursedArrow`) s azúrovou svetelnou stopou, tmavozeleným operením, kosteným driekom a pulzujúcim zubatým hrotom (`#38BDF8`).
  * Podpora červenej pulzujúcej aury pri buffe zo zavytia bossa `AlphaWildWolfBoss`.
  * Pre-alokované `Paint`, `Path`, `RectF` a `RadialGradient` objekty pre nulovú alokáciu v render slučke.

---

## 💀 Smrť a Drop Skúseností (XP)

* Po klesnutí HP na `0` Draugr Lukostrelec zomrie (`isAlive = false`) a na mieste smrti vypadne **XpOrb** s hodnotou **1 XP**.
