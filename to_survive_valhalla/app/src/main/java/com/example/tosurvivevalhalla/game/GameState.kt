package com.example.tosurvivevalhalla.game

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemySpawner
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.alphawildwolfboss.AlphaWildWolfBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.CursedArrowFireTrail
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.CursedArrowProjectile
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.DraugrBonebow
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadhuntsmanboss.BoneArrowRainZone
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadhuntsmanboss.DreadHuntsmanBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadjarlboss.DreadJarlBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.jotunnaurochsboss.JotunnAurochsBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.RunarokBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.RunestoneMine
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.SeismicRingWave
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.RottingWoodAttack
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallBarrier
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.WalkingTreeBoss
import com.example.tosurvivevalhalla.equipment.active.ActiveEquipment
import com.example.tosurvivevalhalla.equipment.active.bow.Bow
import com.example.tosurvivevalhalla.levels.GameLevel
import com.example.tosurvivevalhalla.levels.LevelObjective
import com.example.tosurvivevalhalla.levels.defaultsurvival.DefaultSurvivalLevel
import com.example.tosurvivevalhalla.player.Player
import com.example.tosurvivevalhalla.progression.XpOrb
import com.example.tosurvivevalhalla.progression.XpOrbType
import com.example.tosurvivevalhalla.ui.Joystick
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import kotlin.math.sqrt

/**
 * Udržiava stav celej hry - aktívny level, pozíciu hráča, joystick, nepriateľov, zbrane, skúsenosti (XP), HP, pauzu a Game Over.
 */
class GameState(
    // Boolean pre hlavné menu (v GameEngine štartuje aplikácia s otvoreným Main Menu)
    var isMainMenuOpen: Boolean = false,
    initialLevel: GameLevel = DefaultSurvivalLevel
) {
    companion object {
        // Maximálny počet aktívnych zbraní / útokov, ktoré si hráč môže v jednej hre vybrať (8 slotov v Action Bare)
        const val MAX_ACTIVE_WEAPONS: Int = 8

        // Okamžité doplnenie zdravia hráča pri zabití ľubovoľného bossa
        const val BOSS_KILL_HEAL_AMOUNT: Float = 25f
    }

    // Aktuálne spustený herný level (napr. TestingLevel, DefaultSurvivalLevel alebo budúce kampaňové levely)
    var currentLevel: GameLevel = initialLevel
        private set

    // Odvodený príznak: či aktuálny level sprístupňuje testovacie nastavenia (TEST SETTINGS)
    val isTestGameMode: Boolean
        get() = currentLevel.supportsTestSettings

    var screenWidth: Int = 0
    var screenHeight: Int = 0

    // Pozícia kamery (ľavý horný roh viditeľnej oblasti vo svetových súradniciach)
    val cameraX: Float
        get() = player.x - screenWidth / 2f

    val cameraY: Float
        get() = player.y - screenHeight / 2f

    val player = Player()
    val joystick = Joystick()
    val enemySpawner = EnemySpawner(initialLevel).apply {
        onEnemyKilled = { enemy ->
            val orbType = if (enemy.isBoss) XpOrbType.LEVEL_UP_RED else XpOrbType.NORMAL
            xpOrbs.add(XpOrb(enemy.x, enemy.y, type = orbType))
            if (enemy.isBoss) {
                player.heal(BOSS_KILL_HEAL_AMOUNT)
            }
        }
    }
    val bow = Bow().apply {
        onEnemyHit = { hitX, hitY, damage, isCrit ->
            addDamageText(hitX, hitY, damage, isCrit)
        }
    }
    val throwingAxe = com.example.tosurvivevalhalla.equipment.active.throwingaxe.ThrowingAxe().apply {
        onEnemyHit = { hitX, hitY, damage, isCrit ->
            addDamageText(hitX, hitY, damage, isCrit)
        }
    }
    val sword = com.example.tosurvivevalhalla.equipment.active.sword.Sword().apply {
        onEnemyHit = { hitX, hitY, damage, isCrit ->
            addDamageText(hitX, hitY, damage, isCrit)
        }
    }
    val flameSpheres = com.example.tosurvivevalhalla.equipment.active.flamespheres.FlameSpheres().apply {
        onEnemyHit = { hitX, hitY, damage, isCrit ->
            addDamageText(hitX, hitY, damage, isCrit)
        }
    }
    val mjolnir = com.example.tosurvivevalhalla.equipment.active.mjolnir.Mjolnir().apply {
        onEnemyHit = { hitX, hitY, damage, isCrit ->
            addDamageText(hitX, hitY, damage, isCrit)
        }
    }
    val fallingAxe = com.example.tosurvivevalhalla.equipment.active.fallingaxe.FallingAxe().apply {
        onEnemyHit = { hitX, hitY, damage, isCrit ->
            addDamageText(hitX, hitY, damage, isCrit)
        }
    }
    val fireball = com.example.tosurvivevalhalla.equipment.active.fireball.Fireball().apply {
        onEnemyHit = { hitX, hitY, damage, isCrit ->
            addDamageText(hitX, hitY, damage, isCrit)
        }
    }
    val chainLightning = com.example.tosurvivevalhalla.equipment.active.chainlightning.ChainLightning().apply {
        onEnemyHit = { hitX, hitY, damage, isCrit ->
            addDamageText(hitX, hitY, damage, isCrit)
        }
    }
    val thunderstrike = com.example.tosurvivevalhalla.equipment.active.thunderstrike.Thunderstrike().apply {
        onEnemyHit = { hitX, hitY, damage, isCrit ->
            addDamageText(hitX, hitY, damage, isCrit)
        }
    }

    val xpOrbs = mutableListOf<XpOrb>()

    // Zoznam aktívnych vrhnutých kusov hnijúceho dreva (letiace + 10s hnijúce aury po dopade)
    val rottingWoodAttacks = mutableListOf<RottingWoodAttack>()

    // Zoznam aktívnych horizontálnych nekonečných stien z chápadla bossa (zmiznú po smrti bossa)
    val tentacleWalls = mutableListOf<TentacleWallBarrier>()

    // Zoznam aktívnych prekliatych šípov vystrelených nepriateľmi (Draugr Lukostrelec, Dread Huntsman)
    val cursedArrows = mutableListOf<CursedArrowProjectile>()

    // Zoznam aktívnych horiacich trás na zemi zanechaných nekonečným prekliatym šípom (5 s horenia)
    val cursedFireTrails = mutableListOf<CursedArrowFireTrail>()

    // Zoznam aktívnych zón dažďa kostných šípov bossa Dread Huntsman
    val boneArrowRainZones = mutableListOf<BoneArrowRainZone>()

    // Zoznam aktívnych expandujúcich seizmických prstencov bossa Runarok (80 -> 360 px)
    val seismicRingWaves = mutableListOf<SeismicRingWave>()

    // Zoznam aktívnych položených runových mín bossa Runarok (uložená 10 s alebo výbuch pri stúpení hráča, poškodzuje hráča aj nepriateľov)
    val runestoneMines = mutableListOf<RunestoneMine>()

    // Zoznam všetkých aktívnych vyskakujúcich čísel poškodenia (Damage Text)
    val damageTexts = mutableListOf<DamageText>()

    // Boolean pre potvrdzovací modal ukončenia hry do menu
    var isMainMenuConfirmOpen: Boolean = false

    /**
     * Pridá nové vyskakujúce číslo poškodenia s jemným náhodným posunom pozície.
     */
    fun addDamageText(worldX: Float, worldY: Float, amount: Int, isCrit: Boolean) {
        val offsetX = (kotlin.random.Random.nextFloat() - 0.5f) * 28f
        val offsetY = (kotlin.random.Random.nextFloat() - 0.5f) * 16f
        damageTexts.add(DamageText(worldX + offsetX, worldY + offsetY, amount, isCrit))
    }

    /**
     * Vzdialenosť, za ktorou sa nezozobrané XP orby vyčistia (despawnujú) z pamäte.
     */
    var orbDespawnDistance: Float = 2500f

    /**
     * Počítadlo XP zo všetkých vyčistených (despawnovaných) orbov mimo dosah hráča.
     * Použije sa v budúcnosti pri aktivácii magnetu skúseností.
     */
    var accumulatedDespawnedXp: Int = 0

    var survivalTimeSeconds: Float = 0f
    var isPaused: Boolean = false
    var isGameOver: Boolean = false
    var isLevelCompleted: Boolean = false
    var isSettingsOpen: Boolean = false
    var isRestartConfirmOpen: Boolean = false
    var isTestSettingsOpen: Boolean = false
    var isTestInfoOpen: Boolean = false

    /**
     * True, keď v leveli s cieľom [LevelObjective.SurviveAndClear] vypršal čas spawnovania
     * a hráč dozabíja zvyšných živých nepriateľov na mape.
     */
    val isInCleanUpPhase: Boolean
        get() {
            val objective = currentLevel.objective as? LevelObjective.SurviveAndClear ?: return false
            return !isLevelCompleted && !isGameOver && survivalTimeSeconds >= objective.spawnStopTimeSeconds
        }

    /**
     * Načíta zadaný [GameLevel], nakonfiguruje jeho spawner, štartovacie zbrane a reštartuje herný stav.
     */
    fun loadLevel(level: GameLevel) {
        currentLevel = level
        enemySpawner.loadLevel(level)
        reset()
    }

    // Udáva, či je aktívne otvorený modal s výberom vylepšení pri Level Up
    var isLevelUpModalOpen: Boolean = false

    // Zoznam 3 aktuálne ponúknutých vylepšení v modálnom okne
    val currentUpgradeOptions = mutableListOf<com.example.tosurvivevalhalla.upgrades.UpgradeOption>()

    // Poradie odomknutých zbraní pre vykreslenie v Action Bare
    val unlockedWeaponOrder = mutableListOf<UpgradeType>(UpgradeType.BOW_UPGRADE)

    fun getActiveEquipment(type: UpgradeType): ActiveEquipment? {
        return when (type) {
            UpgradeType.BOW_UPGRADE -> bow
            UpgradeType.THROWING_AXE_UPGRADE -> throwingAxe
            UpgradeType.SWORD_UPGRADE -> sword
            UpgradeType.FLAME_SPHERES_UPGRADE -> flameSpheres
            UpgradeType.MJOLNIR_UPGRADE -> mjolnir
            UpgradeType.FALLING_AXE_UPGRADE -> fallingAxe
            UpgradeType.FIREBALL_UPGRADE -> fireball
            UpgradeType.CHAIN_LIGHTNING_UPGRADE -> chainLightning
            UpgradeType.THUNDERSTRIKE_UPGRADE -> thunderstrike
            UpgradeType.HEAL_FALLBACK -> null
        }
    }

    fun isWeaponEnabled(type: UpgradeType): Boolean {
        return getActiveEquipment(type)?.isUnlocked == true
    }

    /**
     * Prepne (zapne/vypne) vybranú aktívnu zbraň alebo kúzlo v režime Test Settings.
     * Pri vypnutí okamžite vyčistí jej aktívne projektily / efekty a odoberie ju z Action Baru.
     * Pri zapnutí ju odomkne, pridá do Action Baru a resetuje jej cooldown pre okamžité použitie.
     */
    fun toggleTestWeapon(type: UpgradeType): Boolean {
        val equipment = getActiveEquipment(type) ?: return false
        val nowEnabled = !equipment.isUnlocked
        equipment.isUnlocked = nowEnabled

        if (nowEnabled) {
            if (!unlockedWeaponOrder.contains(type)) {
                unlockedWeaponOrder.add(type)
            }
            resetWeaponCooldown(type)
        } else {
            unlockedWeaponOrder.remove(type)
            clearWeaponActiveEffects(type)
        }
        return nowEnabled
    }

    private fun resetWeaponCooldown(type: UpgradeType) {
        when (type) {
            UpgradeType.BOW_UPGRADE -> bow.resetCooldown()
            UpgradeType.THROWING_AXE_UPGRADE -> throwingAxe.resetCooldown()
            UpgradeType.SWORD_UPGRADE -> sword.resetCooldown()
            UpgradeType.FLAME_SPHERES_UPGRADE -> flameSpheres.resetCooldown()
            UpgradeType.MJOLNIR_UPGRADE -> mjolnir.resetCooldown()
            UpgradeType.FALLING_AXE_UPGRADE -> fallingAxe.resetCooldown()
            UpgradeType.FIREBALL_UPGRADE -> fireball.resetCooldown()
            UpgradeType.CHAIN_LIGHTNING_UPGRADE -> chainLightning.resetCooldown()
            UpgradeType.THUNDERSTRIKE_UPGRADE -> thunderstrike.resetCooldown()
            UpgradeType.HEAL_FALLBACK -> Unit
        }
    }

    private fun clearWeaponActiveEffects(type: UpgradeType) {
        when (type) {
            UpgradeType.BOW_UPGRADE -> bow.arrows.clear()
            UpgradeType.THROWING_AXE_UPGRADE -> throwingAxe.projectiles.clear()
            UpgradeType.SWORD_UPGRADE -> sword.slashEffects.clear()
            UpgradeType.FLAME_SPHERES_UPGRADE -> {
                flameSpheres.isOrbitActive = false
                flameSpheres.activeTimer = 0f
                flameSpheres.isVanishing = false
                flameSpheres.vanishingTimer = 0f
            }
            UpgradeType.MJOLNIR_UPGRADE -> mjolnir.projectiles.clear()
            UpgradeType.FALLING_AXE_UPGRADE -> fallingAxe.projectiles.clear()
            UpgradeType.FIREBALL_UPGRADE -> {
                fireball.projectiles.clear()
                fireball.burningEnemies.clear()
            }
            UpgradeType.CHAIN_LIGHTNING_UPGRADE -> chainLightning.boltEffects.clear()
            UpgradeType.THUNDERSTRIKE_UPGRADE -> thunderstrike.strikeEffects.clear()
            UpgradeType.HEAL_FALLBACK -> Unit
        }
    }

    fun getOrderedUnlockedWeapons(): List<Pair<ActiveEquipment, UpgradeType>> {
        val map = mapOf(
            UpgradeType.BOW_UPGRADE to bow,
            UpgradeType.THROWING_AXE_UPGRADE to throwingAxe,
            UpgradeType.SWORD_UPGRADE to sword,
            UpgradeType.FLAME_SPHERES_UPGRADE to flameSpheres,
            UpgradeType.MJOLNIR_UPGRADE to mjolnir,
            UpgradeType.FALLING_AXE_UPGRADE to fallingAxe,
            UpgradeType.FIREBALL_UPGRADE to fireball,
            UpgradeType.CHAIN_LIGHTNING_UPGRADE to chainLightning,
            UpgradeType.THUNDERSTRIKE_UPGRADE to thunderstrike
        )
        for ((type, eq) in map) {
            if (eq.isUnlocked && !unlockedWeaponOrder.contains(type)) {
                unlockedWeaponOrder.add(type)
            }
        }
        val result = mutableListOf<Pair<ActiveEquipment, UpgradeType>>()
        for (type in unlockedWeaponOrder) {
            val eq = map[type]
            if (eq != null && eq.isUnlocked) {
                result.add(eq to type)
            }
        }
        return result
    }

    fun togglePause() {
        if (!isMainMenuOpen && !isGameOver && !isLevelCompleted && !isLevelUpModalOpen) {
            if (isRestartConfirmOpen) {
                isRestartConfirmOpen = false
            } else if (isMainMenuConfirmOpen) {
                isMainMenuConfirmOpen = false
            } else if (isTestSettingsOpen) {
                isTestSettingsOpen = false
            } else if (isTestInfoOpen) {
                isTestInfoOpen = false
            } else if (isSettingsOpen) {
                isSettingsOpen = false
            } else {
                isPaused = !isPaused
                if (isPaused) {
                    joystick.onTouchUp()
                }
            }
        }
    }

    /**
     * Vyberie jedno z 3 ponúknutých vylepšení v modálnom okne.
     */
    fun selectUpgrade(index: Int) {
        if (!isLevelUpModalOpen) return
        if (index in currentUpgradeOptions.indices) {
            val selected = currentUpgradeOptions[index]
            selected.applyUpgrade(this)

            if (selected.type != UpgradeType.HEAL_FALLBACK) {
                if (!unlockedWeaponOrder.contains(selected.type)) {
                    unlockedWeaponOrder.add(selected.type)
                }
            }

            if (player.pendingLevelUps > 0) {
                player.pendingLevelUps -= 1
            }

            currentUpgradeOptions.clear()
            isLevelUpModalOpen = false

            // Ak hráč nezískal ďalšie úrovne súčasne, pokračujeme v hre
            if (player.pendingLevelUps == 0) {
                isPaused = false
            }
        }
    }

    fun update(deltaTime: Float) {
        // Kým je otvorené hlavné menu, herná simulácia vôbec nebeží
        if (isMainMenuOpen) return

        // Ak čaká postup na novú úroveň, otvoríme modálne okno výberu
        if (player.pendingLevelUps > 0 && !isLevelUpModalOpen && !isGameOver && !isLevelCompleted) {
            isLevelUpModalOpen = true
            isPaused = true
            joystick.onTouchUp()
            currentUpgradeOptions.clear()
            currentUpgradeOptions.addAll(com.example.tosurvivevalhalla.upgrades.UpgradeManager.generateOptions(this))
        }

        if (isPaused || isGameOver || isLevelCompleted) return

        survivalTimeSeconds += deltaTime

        // 1. Aktualizácia pohybu hráča (vo svetových súradniciach bez obmedzenia hranicami)
        val prevPlayerX = player.x
        val prevPlayerY = player.y
        player.update(deltaTime, joystick.moveX, joystick.moveY)

        // 1b. Kolízia hráča s aktívnymi stenami z chápadiel bossa (hráč cez ne nemôže prejsť)
        for (wall in tentacleWalls) {
            wall.resolvePlayerCollision(player, prevPlayerX, prevPlayerY)
        }

        // 2. Aktualizácia nepriateľov a ich útoku na blízko (1 HP/s)
        enemySpawner.update(deltaTime, player.x, player.y, player.radius, screenWidth, screenHeight, survivalTimeSeconds, player.level)

        val playerRadius = player.radius
        var pendingWolfSummons: MutableList<Pair<AlphaWildWolfBoss, Int>>? = null
        for (enemy in enemySpawner.enemies) {
            if (!enemy.isAlive) continue

            val dx = enemy.x - player.x
            val dy = enemy.y - player.y
            val distSq = dx * dx + dy * dy
            val hitDist = enemy.radius + playerRadius

            if (distSq <= hitDist * hitDist) {
                // Pri nadviazaní dotyku sa prvý útok odloží o initialAttackDelay (0.25 s)
                if (!enemy.isTouchingPlayer) {
                    enemy.onStartTouchPlayer()
                }

                // Po uplynutí initialAttackDelay / attackCooldownDuration sa vykoná útok
                if (enemy.canAttack) {
                    enemy.performAttack(player)
                }
            } else {
                if (enemy.isTouchingPlayer) {
                    enemy.onStopTouchPlayer()
                }
            }

            // Aplikovanie poškodzujúcej aury nepriateľa (napr. hnijúca aura WalkingTreeBossa)
            enemy.updateAuraDamage(deltaTime, player)

            // Špeciálne útoky WalkingTreeBossa: horizontálna stena z chápadla + vrhanie hnijúceho dreva
            if (enemy is WalkingTreeBoss) {
                enemy.updateTentacleWallAttack(deltaTime, player) { wall ->
                    tentacleWalls.add(wall)
                    wall.resolvePlayerCollision(player, prevPlayerX, prevPlayerY)
                }
                enemy.updateRottingWoodThrow(deltaTime, player) { woodAttack ->
                    rottingWoodAttacks.add(woodAttack)
                }
            }

            // Špeciálne útoky Alfa Wild Wolf bossa: rozbeh (šípka -> 10 dmg / prebehnutie) + zavytie svorky (10s buff) + privolanie 6 extra vlkov
            if (enemy is AlphaWildWolfBoss) {
                enemy.updateChargeAttack(deltaTime, player)
                enemy.updateHowlAttack(deltaTime, enemySpawner.enemies)
                enemy.updateSummonWolvesAttack(deltaTime) { summonCount ->
                    val list = pendingWolfSummons ?: mutableListOf<Pair<AlphaWildWolfBoss, Int>>().also {
                        pendingWolfSummons = it
                    }
                    list.add(enemy to summonCount)
                }
            }

            // Špeciálne útoky Jotunn Aurochs bossa: Aurochs Charge (75/50/25 %), Drtivý dupot (90/60/40 %), Zemný otras (95/50/20 %)
            if (enemy is JotunnAurochsBoss) {
                enemy.updateSpecialAttacks(deltaTime, player)
            }

            // Špeciálne útoky Dread Jarl bossa: Sek bradatou sekerou (2 HP), Náraz štítom (140 px, 4 HP + odhodenie), Posmrtný zúfalý švih (< 25 % HP, 360°, 6 HP)
            if (enemy is DreadJarlBoss) {
                enemy.updateSpecialAttacks(deltaTime, player)
            }

            // Útok na diaľku Draugr Lukostrelca: Prekliaty šíp (0.45 s natiahnutie -> 3 HP)
            if (enemy is DraugrBonebow) {
                enemy.updateRangedAttack(deltaTime, player) { arrow ->
                    cursedArrows.add(arrow)
                }
            }

            // Špeciálne útoky Dread Huntsman bossa: Prekliaty šíp (nekonečný + 5 s horiaca zem), Vejárová salva 3×30°, Dážď kostných šípov (3× 110 px)
            if (enemy is DreadHuntsmanBoss) {
                enemy.updateSpecialAttacks(
                    deltaTime = deltaTime,
                    player = player,
                    onFireArrow = { arrow ->
                        cursedArrows.add(arrow)
                        if (arrow.leavesBurningTrail) {
                            cursedFireTrails.add(
                                CursedArrowFireTrail(
                                    arrow = arrow,
                                    burnDurationSeconds = DreadHuntsmanBoss.CURSED_ARROW_FIRE_DURATION_SECONDS,
                                    trailHalfWidth = DreadHuntsmanBoss.CURSED_ARROW_FIRE_HALF_WIDTH,
                                    damagePerTick = enemy.cursedArrowFireDamagePerTick,
                                    damageIntervalSeconds = DreadHuntsmanBoss.CURSED_ARROW_FIRE_TICK_INTERVAL_SECONDS,
                                )
                            )
                        }
                    },
                    onSpawnRainZone = { zone -> boneArrowRainZones.add(zone) }
                )
            }

            // Špeciálne útoky Runarok bossa: Rotujúce runové lúče (3.0 s, 2×340 px, 3 HP / 0.4 s), Seizmický kruh (80 -> 360 px, 5 HP), Runová mína (10 s / stúpenie, 100 px, 6 HP hráčovi aj nepriateľom)
            if (enemy is RunarokBoss) {
                enemy.updateSpecialAttacks(
                    deltaTime = deltaTime,
                    player = player,
                    onSpawnSeismicRing = { wave -> seismicRingWaves.add(wave) },
                    onSpawnRuneMine = { mine -> runestoneMines.add(mine) }
                )
            }
        }

        // 2a. Spawn extra vlkov privolaných bossom (mimo iteráciu enemySpawner.enemies, bez započítania do maxActiveCount)
        pendingWolfSummons?.forEach { (boss, count) ->
            enemySpawner.spawnExtraWolvesAround(
                centerX = boss.x,
                centerY = boss.y,
                count = count,
                spawnRadius = boss.summonSpawnRadius,
                survivalTimeSeconds = survivalTimeSeconds,
                playerLevel = player.level,
                facingRight = boss.isFacingRight
            )
        }

        // 2b. Aktualizácia vrhnutých kusov hnijúceho dreva a ich 10-sekundových hnijúcich áur na zemi
        val woodIter = rottingWoodAttacks.iterator()
        while (woodIter.hasNext()) {
            val wood = woodIter.next()
            wood.update(deltaTime, player)
            if (!wood.isActive) {
                woodIter.remove()
            }
        }

        // 2c. Aktualizácia nekonečných stien z chápadiel (hnijúca aura + odstránenie po smrti bossa)
        val wallIter = tentacleWalls.iterator()
        while (wallIter.hasNext()) {
            val wall = wallIter.next()
            wall.update(deltaTime, player)
            if (!wall.isActive) {
                wallIter.remove()
            }
        }

        // 2d. Aktualizácia letiacich prekliatych šípov od nepriateľov (Draugr Lukostrelec, Dread Huntsman)
        val arrowIter = cursedArrows.iterator()
        while (arrowIter.hasNext()) {
            val arrow = arrowIter.next()
            arrow.update(deltaTime, player)
            if (!arrow.isActive) {
                arrowIter.remove()
            }
        }

        // 2e. Aktualizácia dopadových zón dažďa kostných šípov bossa Dread Huntsman
        val rainIter = boneArrowRainZones.iterator()
        while (rainIter.hasNext()) {
            val zone = rainIter.next()
            zone.update(deltaTime, player)
            if (!zone.isActive) {
                rainIter.remove()
            }
        }

        // 2f. Aktualizácia horiacej zeme zanechanej v trajektórii prekliatych šípov (5 s horenia)
        val fireTrailIter = cursedFireTrails.iterator()
        while (fireTrailIter.hasNext()) {
            val trail = fireTrailIter.next()
            trail.update(deltaTime, player)
            if (!trail.isActive) {
                fireTrailIter.remove()
            }
        }

        // 2g. Aktualizácia expandujúcich seizmických prstencov bossa Runarok
        val seismicIter = seismicRingWaves.iterator()
        while (seismicIter.hasNext()) {
            val wave = seismicIter.next()
            wave.update(deltaTime, player)
            if (!wave.isActive) {
                seismicIter.remove()
            }
        }

        // 2h. Aktualizácia položených runových mín bossa Runarok (uložená 10 s; výbuch zraňuje hráča aj nepriateľov)
        val mineIter = runestoneMines.iterator()
        while (mineIter.hasNext()) {
            val mine = mineIter.next()
            mine.update(
                deltaTime = deltaTime,
                player = player,
                enemies = enemySpawner.enemies,
                onEnemyHit = { hitX, hitY, damage, isCrit ->
                    addDamageText(hitX, hitY, damage, isCrit)
                },
            )
            if (!mine.isActive) {
                mineIter.remove()
            }
        }

        // Kontrola okamžitej smrti po zásahu nepriateľom
        if (player.isDead) {
            isGameOver = true
            isPaused = true
            isLevelUpModalOpen = false
            joystick.onTouchUp()
            return
        }

        // 3. Zber a čistenie skúsenostných guličiek (XP Orbs)
        val orbDespawnDistSq = orbDespawnDistance * orbDespawnDistance
        val orbIter = xpOrbs.iterator()
        while (orbIter.hasNext()) {
            val orb = orbIter.next()
            if (!orb.isActive) {
                orbIter.remove()
                continue
            }

            val dx = player.x - orb.x
            val dy = player.y - orb.y
            val distSq = dx * dx + dy * dy

            // Čistenie príliš vzdialených XP orbov (červenú boss guličku nedespawnujeme)
            if (orb.type != XpOrbType.LEVEL_UP_RED && distSq > orbDespawnDistSq) {
                accumulatedDespawnedXp += orb.xpValue
                orb.isActive = false
                orbIter.remove()
                continue
            }

            val collectDist = player.radius + orb.radius
            val magnetRadius = 350f // Dosah magnetu pre guličky skúseností

            if (distSq <= collectDist * collectDist) {
                if (orb.type == XpOrbType.LEVEL_UP_RED) {
                    player.addFullLevel()
                } else {
                    player.addXp(orb.xpValue)
                }
                orb.isActive = false
                orbIter.remove()
            } else if (distSq <= magnetRadius * magnetRadius) {
                val dist = sqrt(distSq)
                if (dist > 0f) {
                    val pullSpeed = 650f // Rýchlosť príťahu guličky k hráčovi
                    orb.x += (dx / dist) * pullSpeed * deltaTime
                    orb.y += (dy / dist) * pullSpeed * deltaTime
                }
            }
        }

        // Kontrola postupu na novú úroveň po zozbieraní XP
        if (player.pendingLevelUps > 0 && !isLevelUpModalOpen && !isGameOver) {
            isLevelUpModalOpen = true
            isPaused = true
            joystick.onTouchUp()
            currentUpgradeOptions.clear()
            currentUpgradeOptions.addAll(com.example.tosurvivevalhalla.upgrades.UpgradeManager.generateOptions(this))
        }

        // 4. Kontrola konca hry (Prehra)
        if (player.isDead) {
            isGameOver = true
            isPaused = true
            joystick.onTouchUp()
            return
        }

        // 5. Aktualizácia odomknutých zbraní
        if (bow.isUnlocked) bow.update(deltaTime, player.x, player.y, enemySpawner.enemies, screenWidth, screenHeight)

        if (player.isMoving) {
            val velLen = sqrt(player.currentVelX * player.currentVelX + player.currentVelY * player.currentVelY)
            if (velLen > 0f) {
                val dirX = player.currentVelX / velLen
                val dirY = player.currentVelY / velLen
                throwingAxe.lastFacingDirX = dirX
                throwingAxe.lastFacingDirY = dirY
                sword.lastFacingDirX = dirX
                sword.lastFacingDirY = dirY
                mjolnir.lastFacingDirX = dirX
                mjolnir.lastFacingDirY = dirY
                fallingAxe.lastFacingDirX = dirX
                fallingAxe.lastFacingDirY = dirY
                fireball.lastFacingDirX = dirX
                fireball.lastFacingDirY = dirY
                chainLightning.lastFacingDirX = dirX
                chainLightning.lastFacingDirY = dirY
            }
        }
        if (throwingAxe.isUnlocked) throwingAxe.update(deltaTime, player.x, player.y, enemySpawner.enemies, screenWidth, screenHeight)
        if (sword.isUnlocked) sword.update(deltaTime, player.x, player.y, enemySpawner.enemies, screenWidth, screenHeight)
        if (flameSpheres.isUnlocked) flameSpheres.update(deltaTime, player.x, player.y, enemySpawner.enemies, screenWidth, screenHeight)
        if (mjolnir.isUnlocked) mjolnir.update(deltaTime, player.x, player.y, enemySpawner.enemies, screenWidth, screenHeight)
        if (fallingAxe.isUnlocked) fallingAxe.update(deltaTime, player.x, player.y, enemySpawner.enemies, screenWidth, screenHeight)
        if (fireball.isUnlocked) fireball.update(deltaTime, player.x, player.y, enemySpawner.enemies, screenWidth, screenHeight)
        if (chainLightning.isUnlocked) chainLightning.update(deltaTime, player.x, player.y, enemySpawner.enemies, screenWidth, screenHeight)
        if (thunderstrike.isUnlocked) thunderstrike.update(deltaTime, player.x, player.y, enemySpawner.enemies, screenWidth, screenHeight)

        // 6. Aktualizácia a čistenie vyskakujúcich čísel poškodenia (Damage Text)
        val textIter = damageTexts.iterator()
        while (textIter.hasNext()) {
            val text = textIter.next()
            text.update(deltaTime)
            if (!text.isActive) {
                textIter.remove()
            }
        }

        // 7. Vyhodnotenie cieľa aktuálneho levelu (pripravené pre kampaňové levely s časovým / boss cieľom)
        evaluateLevelObjective()
    }

    private fun evaluateLevelObjective() {
        if (isLevelCompleted || isGameOver) return
        val completed = when (val objective = currentLevel.objective) {
            LevelObjective.Endless -> false
            is LevelObjective.SurviveDuration -> survivalTimeSeconds >= objective.durationSeconds
            is LevelObjective.SurviveAndClear -> {
                survivalTimeSeconds >= objective.spawnStopTimeSeconds &&
                    enemySpawner.enemies.none { it.isAlive }
            }
            is LevelObjective.DefeatBoss -> {
                enemySpawner.getKilledCount(objective.bossTypeId) >= objective.requiredCount
            }
        }
        if (completed) {
            isLevelCompleted = true
            isPaused = true
            isLevelUpModalOpen = false
            joystick.onTouchUp()
        }
    }

    private fun applyLevelStartingWeapons() {
        val startingSet = currentLevel.startingWeapons.toSet()
        val allWeapons = listOf(
            UpgradeType.BOW_UPGRADE to bow,
            UpgradeType.THROWING_AXE_UPGRADE to throwingAxe,
            UpgradeType.SWORD_UPGRADE to sword,
            UpgradeType.FLAME_SPHERES_UPGRADE to flameSpheres,
            UpgradeType.MJOLNIR_UPGRADE to mjolnir,
            UpgradeType.FALLING_AXE_UPGRADE to fallingAxe,
            UpgradeType.FIREBALL_UPGRADE to fireball,
            UpgradeType.CHAIN_LIGHTNING_UPGRADE to chainLightning,
            UpgradeType.THUNDERSTRIKE_UPGRADE to thunderstrike
        )
        unlockedWeaponOrder.clear()
        for ((type, equipment) in allWeapons) {
            equipment.isUnlocked = startingSet.contains(type)
        }
        for (type in currentLevel.startingWeapons) {
            if (getActiveEquipment(type) != null && !unlockedWeaponOrder.contains(type)) {
                unlockedWeaponOrder.add(type)
            }
        }
    }

    fun reset() {
        survivalTimeSeconds = 0f
        isPaused = false
        isGameOver = false
        isLevelCompleted = false
        isSettingsOpen = false
        isRestartConfirmOpen = false
        isTestSettingsOpen = false
        isTestInfoOpen = false
        isLevelUpModalOpen = false
        currentUpgradeOptions.clear()
        accumulatedDespawnedXp = 0
        damageTexts.clear()
        isMainMenuOpen = false
        isMainMenuConfirmOpen = false

        player.reset()
        enemySpawner.reset()
        bow.reset()
        throwingAxe.reset()
        sword.reset()
        flameSpheres.reset()
        mjolnir.reset()
        fallingAxe.reset()
        fireball.reset()
        chainLightning.reset()
        thunderstrike.reset()
        applyLevelStartingWeapons()
        xpOrbs.clear()
        rottingWoodAttacks.clear()
        tentacleWalls.clear()
        cursedArrows.clear()
        cursedFireTrails.clear()
        boneArrowRainZones.clear()
        seismicRingWaves.clear()
        runestoneMines.clear()
        joystick.onTouchUp()
    }
}
