# Boss: Skorgmör (Walking Tree Boss)

Dokumentácia pre bossa **Skorgmör** (`WalkingTreeBoss`), ktorý vychádza z ideológie nepriateľa **WalkingTree**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/walkingtreeboss/WalkingTreeBoss.kt`
* `com/example/tosurvivevalhalla/nonplayercharacters/enemies/walkingtreeboss/WalkingTreeBossRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **`isBoss`** | `true` | Explicitný príznak bossa. |
| **Veľkosť (`SIZE_MULTIPLIER`)** | `2.5×` | 2,5× väčší vizuál aj kolízny polomer oproti `WalkingTree`. |
| **`radius`** | `90.0 px` | `36.0 × 2.5` kolízny polomer. |
| **`speed`** | `140.0 px/s` | Rovnaká rýchlosť pohybu ako `WalkingTree`. |
| **Životy (`hp`)** | `15× WalkingTree HP` | 15-násobok aktuálnych škálovaných životov `WalkingTree` v momente spawnu. |
| **Poškodenie hrdinovi (melee)** | `3.0 HP/s` | Kontaktné poškodenie pri dotyku s hrdinom. |
| **Hnijúca aura (dosah)** | `450.0 px` | Animovaný zelený hnijúci dym okolo bossa. |
| **Hnijúca aura (poškodenie)** | `2.0 HP / 0.5 s` | Poškodzuje hráča vždy keď sa nachádza v dosahu 450 px od bossa. |
| **Vrhanie hnijúceho dreva** | každé `2.5 s` (prvý po `2.0 s`, let `1.5 s`) | Hádže kus dreva pred hráča (s parabolickým letom, aby sa dalo uhnúť). |
| **Aura z dopadnutého dreva** | polomer `300 px`, `10 s` | Po dopade zostane 10 s hnijúca aura (`radius = 300 px`, `2.0 HP / 0.5 s`) a potom zmizne. |
| **Stena z chápadla (3. útok)** | každých `-25 % HP` (75 %, 50 %, 25 %), zastavenie na `1.5 s` | Pri 75 % a 50 % vypustí 1 nekonečnú stenu (náhodne horizontálne alebo vertikálne), pri 25 % vypustí horizontálne AJ vertikálne naraz; každá má hnijúcu auru (`140 px`, `2.0 HP / 0.5 s`) a trvá až do smrti bossa. |

---

## 🌿 Vizuál a Hnijúca Aura (`WalkingTreeBossRenderer`)

* Model vychádza z `WalkingTree` (2,5× väčší), prerobený do hnijúcej podoby: sivohnedá zotletá kôra, hlboké rany s kvapkajúcim toxickým zeleným slizom, parazitické choroše/huby na kmeni, zvädnutá pleseň, žiariace toxicky zelené oči a stúpajúce výpary z koruny.
* Pod bossom sa vykresľuje animovaná **450 px hnijúca zelená dymová aura** z mäkkých pretiahnutých oblakov dymu (radiálne gradienty do stratena bez tvrdej obvodovej kružnice) a vznášajúcich sa spór.
* Vrhnutý kus hnijúceho dreva ([`RottingWoodAttack`](../../app/src/main/java/com/example/tosurvivevalhalla/nonplayercharacters/enemies/walkingtreeboss/RottingWoodAttack.kt)) letí `1.5 s` po parabolickom oblúku so stopou dymu a jemným tieňom miesta dopadu; po dopade na zemi zostane rozlámané drevo s 10-sekundovou 300 px hnijúcou aurou.
* Nekonečná horizontálna alebo vertikálna stena z chápadla ([`TentacleWallBarrier`](../../app/src/main/java/com/example/tosurvivevalhalla/nonplayercharacters/enemies/walkingtreeboss/TentacleWallBarrier.kt)) sa spúšťa pri poklese HP na 75 % a 50 % v jednom náhodnom smere a pri 25 % v oboch smeroch naraz – počas 1,5 s sa najprv ohlási praskajúcou zemou a zeleným dymom, potom vyrastie ako hrubý zotletý tŕnitý konár s hnijúcou aurou, ktorý nemožno prekročiť (hráč ho musí obísť z opačnej strany okolo koreňového uzla).

---

## 🌊 Podmienky Spawnu (`Config` a Levely)

| Vlastnosť | Hodnota | Popis |
| :--- | :--- | :--- |
| **Základná podmienka (`Config`)** | `100` zabití `walking_tree` | Spawne sa okamžite po zabití 100 ks `WalkingTree`. |
| **V [Level 1](../levels/level1.md)** | `4:00` (`240 s`) **ALEBO** `100` zabití `WalkingTree` | Prvý boss levelu; po jeho smrti sa `WalkingTree` prestanú spawnovať a `WildWolf` prejdú na plný režim. |
| **V `TestingLevel`** | Okamžite po zapnutí | Obchádza podmienku zabití; po smrti sa znova spawne pri ďalšom kliknutí na **POTVRDIŤ** v `TEST SETTINGS`. |
| **Maximálny počet za hru (`maxTotalSpawns`)** | `1` | Spawne sa presne 1× za hru (resetuje sa pri novej hre). |
| **Max aktívnych naraz (`maxActiveCount`)** | `1` | Maximálne 1 boss na bojisku. |

---

## 💀 Smrť a Drop Červenej XP Guličky

* Po smrti bossa vypadne **červená XP gulička** (`XpOrbType.LEVEL_UP_RED`).
* Červená gulička sa nedespawnuje pri odbehnutí hráča.
* Po jej zozbieraní získa hráč okamžite **+1 celý level** bez ohľadu na svoju aktuálnu úroveň (so zachovaním doterajšieho XP progresu v bare) a otvorí sa výber vylepšenia.
