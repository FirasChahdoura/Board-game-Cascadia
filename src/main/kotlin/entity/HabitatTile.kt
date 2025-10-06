package entity

/**
 * Represents a habitat tile in Cascadia game.
 *
 * @property id Identifier of the habitat tile.
 * @property isKeyStone If true, the [Player] gets a nature Token, when playing a [WildLifeToken] onto this tile.
 * @property habitatType The [HabitatType] of the tile.
 * @property wildLifeType The [WildLifeType] of the tile.
 * @property coordinate Represents where the habitat tile is on the player board.
 * @property rotation The rotation of the tile.
 * @property containedToken represents the [WildLifeToken] that is place on the habitatTile.
 */
data class HabitatTile(
    val id : Int,
    val isKeyStone: Boolean,
    val habitatType: List<HabitatType>,
    val wildLifeType: List<WildLifeType>
) {
    var coordinate: Pair<Int, Int>? = null
    var rotation = 0
    var containedToken: WildLifeType? = null
}