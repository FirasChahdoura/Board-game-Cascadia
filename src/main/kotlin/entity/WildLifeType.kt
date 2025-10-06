package entity

import entity.HabitatType.*

/**
 * Enum to distinguish between the five different wildlife types, which is used by [ScoringCard], [WildLifeToken] and
 * [HabitatTile]
 * hawk, bear, elk, salmon, fox
 */
enum class WildLifeType {
    HAWK,
    BEAR,
    ELK,
    SALMON,
    FOX
    ;

    override fun toString() = when(this) {
        HAWK -> "H"
        BEAR -> "B"
        ELK -> "E"
        SALMON -> "S"
        FOX -> "F"
    }

    companion object {
        /**
         * toHabitat method.
         * */
        fun toWildlife (initial : String) = when(initial) {
            "H" -> HAWK
            "B" -> BEAR
            "E" -> ELK
            "S" -> SALMON
            "F" -> FOX
            else -> throw IllegalArgumentException("Invalid Initial Value")
        }

    }
}