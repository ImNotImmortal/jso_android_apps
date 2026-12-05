package com.example.tosurvivevalhalla.game

import com.example.tosurvivevalhalla.enemies.EnemySpawner
import com.example.tosurvivevalhalla.equipment.active.ActiveEquipment
import com.example.tosurvivevalhalla.equipment.active.bow.Bow
import com.example.tosurvivevalhalla.player.Player
import com.example.tosurvivevalhalla.progression.XpOrb
import com.example.tosurvivevalhalla.ui.Joystick
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import kotlin.math.sqrt

/**
 * Udržiava stav celej hry - pozíciu hráča, joystick, nepriateľov, zbrane, skúsenosti (XP), HP, pauzu a Game Over.
 */
class GameState(
    // Boolean pre hlavné menu (v GameEngine štartuje aplikácia s otvoreným Main Menu)
    var isMainMenuOpen: Boolean = false
) {
    companion object {
        // Maximálny počet aktívnych zbraní / útokov, ktoré si hráč môže v jednej hre vybrať (8 slotov v Action Bare)
        const val MAX_ACTIVE_WEAPONS: Int = 8
    }

    var screenWidth: Int = 0
    var screenHeight: Int = 0

    // Pozícia kamery (ľavý horný roh viditeľnej oblasti vo svetových súradniciach)
    val cameraX: Float
        get() = player.x - screenWidth / 2f

    val cameraY: Float
        get() = player.y - screenHeight / 2f

    val player = Player()
    val joystick = Joystick()
    val enemySpawner = EnemySpawner().apply {
        onEnemyDied = { deadX, deadY ->
            xpOrbs.add(XpOrb(deadX, deadY))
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
    var isSettingsOpen: Boolean = false
    var isRestartConfirmOpen: Boolean = false

    // Udáva, či je aktívne otvorený modal s výberom vylepšení pri Level Up
    var isLevelUpModalOpen: Boolean = false

    // Zoznam 3 aktuálne ponúknutých vylepšení v modálnom okne
    val currentUpgradeOptions = mutableListOf<com.example.tosurvivevalhalla.upgrades.UpgradeOption>()

    // Poradie odomknutých zbraní pre vykreslenie v Action Bare
    val unlockedWeaponOrder = mutableListOf<UpgradeType>(UpgradeType.BOW_UPGRADE)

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
        if (!isMainMenuOpen && !isGameOver && !isLevelUpModalOpen) {
            if (isRestartConfirmOpen) {
                isRestartConfirmOpen = false
            } else if (isMainMenuConfirmOpen) {
                isMainMenuConfirmOpen = false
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
        if (player.pendingLevelUps > 0 && !isLevelUpModalOpen && !isGameOver) {
            isLevelUpModalOpen = true
            isPaused = true
            joystick.onTouchUp()
            currentUpgradeOptions.clear()
            currentUpgradeOptions.addAll(com.example.tosurvivevalhalla.upgrades.UpgradeManager.generateOptions(this))
        }

        if (isPaused || isGameOver) return

        survivalTimeSeconds += deltaTime

        // 1. Aktualizácia pohybu hráča (vo svetových súradniciach bez obmedzenia hranicami)
        player.update(deltaTime, joystick.moveX, joystick.moveY)

        // 2. Aktualizácia nepriateľov a ich útoku na blízko (1 HP/s)
        enemySpawner.update(deltaTime, player.x, player.y, player.radius, screenWidth, screenHeight, survivalTimeSeconds, player.level)

        val playerRadius = player.radius
        for (enemy in enemySpawner.enemies) {
            if (!enemy.isAlive) continue

            val dx = enemy.x - player.x
            val dy = enemy.y - player.y
            val distSq = dx * dx + dy * dy
            val hitDist = enemy.radius + playerRadius

            if (distSq <= hitDist * hitDist) {
                // Pri nadviazaní dotyku sa prvý útok odloží o 0.5s
                if (!enemy.isTouchingPlayer) {
                    enemy.onStartTouchPlayer()
                }

                // Po uplynutí 0.5s sa vykoná útok
                if (enemy.canAttack) {
                    enemy.performAttack(player)
                }
            } else {
                if (enemy.isTouchingPlayer) {
                    enemy.onStopTouchPlayer()
                }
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

            // Čistenie príliš vzdialených XP orbov a odloženie ich XP do počítadla pre budúci magnet
            if (distSq > orbDespawnDistSq) {
                accumulatedDespawnedXp += orb.xpValue
                orb.isActive = false
                orbIter.remove()
                continue
            }

            val collectDist = player.radius + orb.radius
            val magnetRadius = 350f // Dosah magnetu pre guličky skúseností

            if (distSq <= collectDist * collectDist) {
                player.addXp(orb.xpValue)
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
    }

    fun reset() {
        survivalTimeSeconds = 0f
        isPaused = false
        isGameOver = false
        isSettingsOpen = false
        isRestartConfirmOpen = false
        isLevelUpModalOpen = false
        currentUpgradeOptions.clear()
        unlockedWeaponOrder.clear()
        unlockedWeaponOrder.add(UpgradeType.BOW_UPGRADE)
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
        xpOrbs.clear()
        joystick.onTouchUp()
    }
}
