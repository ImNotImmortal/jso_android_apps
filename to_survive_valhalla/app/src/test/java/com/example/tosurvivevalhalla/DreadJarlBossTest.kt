package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.levels.testing.TestingLevel
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemySpawner
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrraider.DraugrRaider
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadjarlboss.DreadJarlAttackType
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadjarlboss.DreadJarlBoss
import com.example.tosurvivevalhalla.player.Player
import com.example.tosurvivevalhalla.progression.XpOrbType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DreadJarlBossTest {

    @Test
    fun dreadJarlConfigMatchesSpecification() {
        val cfg = DreadJarlBoss.Config
        assertEquals("dread_jarl_boss", cfg.typeId)
        assertEquals("Dread Jarl", cfg.name)
        assertTrue(cfg.isBoss)
        assertEquals(DraugrRaider.BASE_HP * 15, cfg.baseHp)
        assertEquals(90, cfg.baseHp)
        assertEquals(DraugrRaider.BASE_SPEED, cfg.speed, 0.001f)
        assertEquals(DraugrRaider.BASE_RADIUS * 2f, cfg.radius, 0.001f)
        assertEquals(76f, cfg.radius, 0.001f)
        assertEquals(2.0f, cfg.damagePerSecond, 0.001f)
        assertEquals(0.10f, cfg.critChance, 0.001f)
        assertEquals(DraugrRaider.BASE_CONFIG.typeId, cfg.hpScaleSourceTypeId)
        assertEquals(15, cfg.hpScaleMultiplier)
        assertEquals(DraugrRaider.BASE_CONFIG.typeId, cfg.requiredKillsTypeId)
        assertEquals(100, cfg.requiredKillsCount)
        assertEquals(1, cfg.maxActiveCount)
        assertEquals(1, cfg.maxTotalSpawns)

        val boss = DreadJarlBoss()
        assertEquals("Dread Jarl", boss.name)
        assertTrue(boss.isBoss)
        assertEquals(90, boss.hp)
        assertEquals(76f, boss.radius, 0.001f)
    }

    @Test
    fun attack1BeardedAxeCleaveHasShortWindupAndHitsFrontalArcForTwoHp() {
        val boss = DreadJarlBoss(x = 0f, y = 0f).apply {
            critChance = 0f
            shieldBashCooldownTimer = 99f
        }
        val player = Player(x = 110f, y = 0f)

        // Spustí krátky náprah (0.22 s), zatiaľ bez okamžitého zásahu
        boss.performAttack(player)
        assertEquals(DreadJarlAttackType.BEARDED_AXE_CLEAVE, boss.activeAttack)
        assertEquals(100f, player.hp, 0.001f)

        // Po 0.10 s stále prebieha náprah
        boss.update(0.10f, player.x, player.y, player.radius)
        boss.updateSpecialAttacks(0.10f, player)
        assertEquals(100f, player.hp, 0.001f)
        assertFalse(boss.axeHitFired)

        // Po dovŕšení 0.22 s oblúkový sek zasiahne hrdinu pred bossom za 2 HP
        boss.update(0.15f, player.x, player.y, player.radius)
        boss.updateSpecialAttacks(0.15f, player)
        assertTrue(boss.axeHitFired)
        assertEquals(98f, player.hp, 0.001f)

        // Po dokončení animácie je boss opäť v stave NONE
        boss.update(0.25f, player.x, player.y, player.radius)
        boss.updateSpecialAttacks(0.25f, player)
        assertEquals(DreadJarlAttackType.NONE, boss.activeAttack)
    }

    @Test
    fun attack1BeardedAxeCleaveMissesWhenPlayerDodgesBehindBossDuringWindup() {
        val boss = DreadJarlBoss(x = 0f, y = 0f).apply {
            critChance = 0f
            shieldBashCooldownTimer = 99f
        }
        val player = Player(x = 110f, y = 0f)

        boss.performAttack(player)
        assertEquals(DreadJarlAttackType.BEARDED_AXE_CLEAVE, boss.activeAttack)

        // Hrdina sa počas náprahu dostane za chrbát bossa mimo predný oblúk
        player.x = -120f
        player.y = 0f

        boss.update(0.25f, player.x, player.y, player.radius)
        boss.updateSpecialAttacks(0.25f, player)
        assertTrue(boss.axeHitFired)
        assertEquals(100f, player.hp, 0.001f)
    }

    @Test
    fun attack2ShieldBashPreparesFor04sLunges140pxDeals4HpAndKnocksPlayerBack() {
        val boss = DreadJarlBoss(x = 0f, y = 0f).apply {
            shieldBashCooldownTimer = 0f
        }
        val player = Player(x = 190f, y = 0f)

        // Prvý tik spustí 0.4 s prípravu
        boss.updateSpecialAttacks(0.05f, player)
        assertEquals(DreadJarlAttackType.SHIELD_BASH, boss.activeAttack)
        assertTrue(boss.isPreparingShieldBash)
        assertEquals(0f, boss.x, 0.001f)

        // Počas prípravy (do 0.4 s) sa boss nehýbe
        repeat(6) {
            boss.update(0.05f, player.x, player.y, player.radius)
            boss.updateSpecialAttacks(0.05f, player)
        }
        assertTrue(boss.isPreparingShieldBash)
        assertEquals(0f, boss.x, 0.001f)
        assertEquals(100f, player.hp, 0.001f)

        // Po 0.4 s prejde do výpadu dopredu (LUNGING)
        boss.update(0.06f, player.x, player.y, player.radius)
        boss.updateSpecialAttacks(0.06f, player)
        assertTrue(boss.isLungingShieldBash)

        // Počas výpadu zasiahne hráča na 190 px -> 4 HP + odhodenie doprava
        var steps = 0
        while (boss.isLungingShieldBash && steps < 20) {
            boss.update(0.04f, player.x, player.y, player.radius)
            boss.updateSpecialAttacks(0.04f, player)
            steps++
        }

        assertTrue(boss.hasHitPlayerDuringBash)
        assertEquals(96f, player.hp, 0.001f)
        assertTrue(player.isKnockedBack)

        val xBeforeKb = player.x
        repeat(10) {
            player.update(0.03f, 0f, 0f)
        }
        assertFalse(player.isKnockedBack)
        assertEquals(xBeforeKb + DreadJarlBoss.SHIELD_BASH_KNOCKBACK_DISTANCE, player.x, 1.5f)
    }

    @Test
    fun attack2ShieldBashTravels140pxWhenMissingPlayer() {
        val boss = DreadJarlBoss(x = 0f, y = 0f).apply {
            shieldBashCooldownTimer = 0f
        }
        val player = Player(x = 300f, y = 0f)

        // Spustenie prípravy a dokončenie 0.4 s prípravy
        boss.updateSpecialAttacks(0.05f, player)
        boss.updateSpecialAttacks(0.40f, player)
        assertTrue(boss.isLungingShieldBash)

        // Hrdina uskočí nabok mimo dráhu výpadu
        player.y = 300f

        // Simulujeme celý výpad (140 px pri 700 px/s = 0.20 s)
        repeat(10) {
            boss.update(0.03f, player.x, player.y, player.radius)
            boss.updateSpecialAttacks(0.03f, player)
        }

        assertFalse(boss.hasHitPlayerDuringBash)
        assertEquals(140f, boss.x, 1.0f)
        assertEquals(100f, player.hp, 0.001f)

        // Po krátkom zotavení sa vráti do normálneho režimu
        boss.update(0.25f, player.x, player.y, player.radius)
        boss.updateSpecialAttacks(0.25f, player)
        assertEquals(DreadJarlAttackType.NONE, boss.activeAttack)
    }

    @Test
    fun attack3DesperateCleaveTriggersOnceBelow25PercentHpAndDeals6HpIn115pxRadius() {
        val boss = DreadJarlBoss(x = 0f, y = 0f, hp = 100, maxHp = 100).apply {
            shieldBashCooldownTimer = 99f
        }
        val player = Player(x = 120f, y = 0f) // Vzdialenosť 120 px -> prekrýva 115 px kruh (115 + 40 = 155 px)

        // Presne na 25 % HP sa ešte NESPUSTÍ ("pod 25 % HP")
        boss.takeDamage(75) // 25 / 100 HP
        boss.updateSpecialAttacks(0.05f, player)
        assertFalse(boss.hasTriggeredDesperateCleave)
        assertEquals(DreadJarlAttackType.NONE, boss.activeAttack)

        // Klesne pod 25 % HP (24 / 100 HP) -> okamžite spustí Posmrtný zúfalý švih
        boss.takeDamage(1)
        boss.updateSpecialAttacks(0.05f, player)
        assertTrue(boss.hasTriggeredDesperateCleave)
        assertEquals(DreadJarlAttackType.DESPERATE_CLEAVE, boss.activeAttack)
        assertEquals(100f, player.hp, 0.001f) // Počas krátkeho náprahu ešte nezasiahne

        // Po náprahu (0.35 s) prebehne 360° otočkový sek za 6 HP
        boss.update(0.35f, player.x, player.y, player.radius)
        boss.updateSpecialAttacks(0.35f, player)
        assertTrue(boss.desperateCleaveHasHitPlayer)
        assertEquals(94f, player.hp, 0.001f)

        // Po dokončení celej otočky sa útok ukončí a už sa nikdy nezopakuje
        boss.update(0.45f, player.x, player.y, player.radius)
        boss.updateSpecialAttacks(0.45f, player)
        assertEquals(DreadJarlAttackType.NONE, boss.activeAttack)

        boss.takeDamage(10) // 14 / 100 HP
        boss.updateSpecialAttacks(0.50f, player)
        assertEquals(DreadJarlAttackType.NONE, boss.activeAttack)
        assertEquals(94f, player.hp, 0.001f)
    }

    @Test
    fun attack3DesperateCleaveDoesNotHitPlayerOutside115pxRing() {
        val boss = DreadJarlBoss(x = 0f, y = 0f, hp = 100, maxHp = 100).apply {
            shieldBashCooldownTimer = 99f
        }
        val player = Player(x = 200f, y = 0f) // Mimo dosahu 115 px + 40 px = 155 px

        boss.takeDamage(80) // 20 % HP
        boss.updateSpecialAttacks(0.05f, player)
        assertEquals(DreadJarlAttackType.DESPERATE_CLEAVE, boss.activeAttack)

        repeat(10) {
            boss.update(0.10f, player.x, player.y, player.radius)
            boss.updateSpecialAttacks(0.10f, player)
        }

        assertFalse(boss.desperateCleaveHasHitPlayer)
        assertEquals(100f, player.hp, 0.001f)
    }

    @Test
    fun dreadJarlSpawnsInTestingLevelScales15xDraugrHpAndDropsRedXpOrbOnDeath() {
        val state = GameState(initialLevel = TestingLevel).apply {
            isMainMenuOpen = false
            screenWidth = 1080
            screenHeight = 2400
        }

        assertTrue(state.enemySpawner.toggleTestEnemySpawn(DreadJarlBoss.Config.typeId))
        state.update(0.1f)

        val boss = state.enemySpawner.enemies.filterIsInstance<DreadJarlBoss>().single()
        assertEquals(90, boss.maxHp)
        assertEquals("Dread Jarl", boss.name)

        // Zabijeme bossa -> musí vypadnúť červená boss XP gulička (+1 celý level)
        boss.takeDamage(1000)
        assertFalse(boss.isAlive)
        assertTrue(state.xpOrbs.any { it.type == XpOrbType.LEVEL_UP_RED })

        // Overíme 15× dynamické škálovanie oproti DraugrRaider v EnemySpawner na Lvl 6 (+100% HP = 12 -> 180 HP)
        val spawner = EnemySpawner()
        val scaledDraugrHp = spawner.getCurrentScaledHp(DraugrRaider.Config.typeId, 0f, playerLevel = 1)
        assertEquals(6, scaledDraugrHp)
        val scaledBossHp = spawner.getCurrentScaledHp(DreadJarlBoss.Config.typeId, 0f, playerLevel = 1)
        assertEquals(90, scaledBossHp)
    }
}
