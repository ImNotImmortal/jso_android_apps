# Hráč a Postava (Player)

Dokumentácia hlavného hrdinu (Vikingského bojovníka) v hre **To Survive Valhalla**.

Súbory v kóde:
* `com/example/tosurvivevalhalla/player/Player.kt`
* `com/example/tosurvivevalhalla/player/PlayerRenderer.kt`

---

## 📊 Štatistiky a Vlastnosti Postavy

| Vlastnosť | Hodnota | Popis pre hrateľnosť |
| :--- | :--- | :--- |
| **`maxHp`** | `100.0` | Maximálne zdravie hrdinu. Ak klesne na 0, hra končí (*Game Over*). |
| **`hp`** | `100.0` | Aktuálne zdravie. Ubúda pri zásahoch nepriateľmi a bossmi. |
| **`hpRegenPerSecond`** | `0.25 HP/s` | Základná pasívna regenerácia zdravia hrdinu (`15 HP/min`; plynule dopĺňa HP až po `maxHp`, kým je hrdina nažive). |
| **`maxSpeed`** | `350.0 px/s` | Rýchlosť behu hrdinu vo svetových súradniciach pri plnom vychýlení joysticku. |
| **`radius`** | `40.0 px` | Zásahový polomer tela postavy pre kolízie s nepriateľmi a zber XP guličiek. |
| **`level`** | `1` | Aktuálna úroveň postavy. Postupom sa otvára okno vylepšení. |
| **`xp`** | `0` | Nasobrané skúsenosti na aktuálnej úrovni. |
| **`xpToNextLevel`** | `5` | Požadované XP na postup. Po každom Level Up sa požiadavka navýši o **+5 XP**. |
| **`pendingLevelUps`**| `0` | Počet neotvorených okien vylepšení pri získaní viacerých úrovní naraz. |

---

## 🚶 Pohyb a Fyzika Hrdinu

Pohyb je riadený pomocou virtuálneho **Joysticku** (`com/example/tosurvivevalhalla/ui/Joystick.kt`):

1. **Akcelerácia:** Pri vychýlení joysticku hrdina plynule zrýchľuje smerom k cieľovej rýchlosti (`accel = 60f`).
2. **Spomalenie / Dobeh:** Po pustení joysticku hrdina plynule dobieha a zastaví sa (`decel = 60f`).
3. **Dočasné spomalenie (Slow debuff):** Nepriatelia/bossovia môžu cez `applySlow(durationSeconds, speedReduction)` dočasne znížiť efektívnu rýchlosť hráča (`effectiveMaxSpeed`, napr. *Aurochs Charge* bossa [Jotunn Aurochs](enemies/jotunn_aurochs_boss.md) zníži rýchlosť o `50 px/s` na `3.0 s` s vizuálnym kruhom pod čižmami).
4. **Odhodenie (Knockback):** Nepriatelia/bossovia môžu cez `applyKnockback(dirX, dirY, distance, durationSeconds)` udeliť hrdinovi krátky plynulý impulz odhodenia (`isKnockedBack`, napr. *Náraz štítom / Shield Bash* bossa [Dread Jarl](enemies/dread_jarl_boss.md) odhodí hrdinu o `110 px` počas `0.18 s`). Odhodenie prebieha v `Player.update()`, takže naďalej rešpektuje prekážky ako steny z chápadiel.
5. **Otočenie spritu (`isFacingRight`):**
   * Pri pohybe doprava (`inputX > 0.05f`) sa sprite hrdinu otočí vpravo.
   * Pri pohybe doľava (`inputX < -0.05f`) sa sprite hrdinu horizontálne zrkadlí doľava.

---

## 📈 Progresia a Postup na Nové Úrovne

1. **Zber XP orbov a odmena za bossa:** Pri zabití bežného nepriateľa vypadne XP gulička (`+1 XP`). Po zabití bossa sa hrdina okamžite vylieči o **`+25 HP`** (`GameState.BOSS_KILL_HEAL_AMOUNT`, max `maxHp`) a vypadne **červená XP gulička** (`XpOrbType.LEVEL_UP_RED`), ktorá volá `addFullLevel()` a okamžite pridá **+1 celý level** so zachovaním doterajšieho XP progresu v bare.
2. **Level Up:**
   ```kotlin
   fun addXp(amount: Int) {
       xp += amount
       while (xp >= xpToNextLevel) {
           xp -= xpToNextLevel
           level += 1
           pendingLevelUps += 1
           xpToNextLevel += 5 // Zvýšenie požiadavky pre ďalšiu úroveň
       }
   }
   ```
3. **Trigger Vylepšenia:** Ak `pendingLevelUps > 0`, [GameState](game_engine.md) automaticky pozastaví hru a otvorí [Level Up Modal](upgrades.md).
