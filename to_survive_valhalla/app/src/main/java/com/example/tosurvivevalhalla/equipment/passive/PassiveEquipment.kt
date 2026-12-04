package com.example.tosurvivevalhalla.equipment.passive

import com.example.tosurvivevalhalla.game.GameState

/**
 * Rozhranie pre pasívne a obranné vybavenie/vylepšenia postavy.
 * Pripravené pre budúce pasívne schopnosti (napr. brnenie, regenerácia HP, rýchlosť behu atď.).
 */
interface PassiveEquipment {
    val id: String
    val name: String
    var level: Int
    val maxLevel: Int

    fun applyPassiveEffect(gameState: GameState)
}
