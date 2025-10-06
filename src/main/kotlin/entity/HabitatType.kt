package entity

import entity.CardSuit.*


/**
 * Enum to distinguish between the five possible habitat types:
 * Mountains,Forests,Prairies,Wetlands and Rivers.
 *
 * */
enum class HabitatType {
    MOUNTAINS,
    FORESTS,
    PRAIRIES,
    WETLANDS,
    RIVERS
    ;

    /**
     *toString method.
     */
    override fun toString() = when(this) {
        MOUNTAINS -> "M"
        FORESTS -> "F"
        PRAIRIES -> "P"
        WETLANDS -> "W"
        RIVERS -> "R"
    }

    companion object {
        /**
         * toHabitat method.
         * */
        fun toHabitat(initial : String) = when(initial) {
            "M" -> MOUNTAINS
            "F" -> FORESTS
            "P" -> PRAIRIES
            "W" -> WETLANDS
            "R" -> RIVERS
            else -> throw IllegalArgumentException("Invalid Initial Value")
        }
    }
}