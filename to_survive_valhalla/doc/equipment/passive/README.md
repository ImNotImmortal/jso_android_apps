# Pasívne Vybavenie (Passive Equipment)

Dokumentácia pre pasívne a obranné schopnosti v hre **To Survive Valhalla**.

Súbor v kóde: `com/example/tosurvivevalhalla/equipment/passive/PassiveEquipment.kt`

---

## 🛡️ Prehľad a Rozhranie (`PassiveEquipment`)

Pasívne vybavenie poskytuje trvalé štatistické bonusy a podporné efekty pre hrdinu.

```kotlin
interface PassiveEquipment {
    val id: String
    val name: String
    var level: Int
    val maxLevel: Int

    fun applyPassiveEffect(gameState: GameState)
}
```

### Pripravené Schopnosti pre Budúci Vývoj:
* **Brnenie (Armor):** Znižuje poškodenie prijímané od nepriateľov.
* **Regenerácia HP:** Postupne doplňuje zdravie hrdinovi.
* **Rýchlosť behu (Move Speed):** Zvyšuje maximálnu rýchlosť hrdinu (`maxSpeed`).
* **Magnet na XP:** Zvyšuje dosah priťahovania XP guličiek a aktivuje zber vyčistených orbov zo zásoby `accumulatedDespawnedXp`.
