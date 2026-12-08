package com.example.tosurvivevalhalla.levels

import com.example.tosurvivevalhalla.levels.defaultsurvival.DefaultSurvivalLevel
import com.example.tosurvivevalhalla.levels.level1.Level1
import com.example.tosurvivevalhalla.levels.testing.TestingLevel

/**
 * Centrálny register všetkých dostupných levelov v hre.
 * Nové levely (každý vo vlastnom priečinku v `levels/`) sa registrujú tu.
 */
object LevelRegistry {
    val level1: GameLevel = Level1
    val testingLevel: GameLevel = TestingLevel
    val defaultLevel: GameLevel = DefaultSurvivalLevel

    val allLevels: List<GameLevel> = listOf(
        Level1,
        DefaultSurvivalLevel,
        TestingLevel
    )

    val playableLevels: List<GameLevel>
        get() = allLevels.filter { !it.supportsTestSettings }

    fun findById(id: String): GameLevel? = allLevels.firstOrNull { it.id == id }
}
