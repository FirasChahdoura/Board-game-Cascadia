package entity
/**
 * Entity to represent a Player in the game "CascadiaGame" which includes having a name,
 * a score of the completed trios and an exchange button to exchange with card in middle
 *
 * @property name Gives the name of the Player
 * @property score Gives the score of the Player
 * @property natureToken Gives the number of nature tokens the player has
 * @property playerType Gives the type of Player - Bot,Random,Local or Network
 * @property chosenToken Gives the chosen Wildlife token of the player for his turn
 * @property playerBoard Gives the complete Player Board of the player
 * @property chosenTile Gives the chosen Tile by the player
 */
class Player(
    val name: String,
    val playerType: PlayerType
)
{
    var chosenTile: HabitatTile? = null
    val playerBoard: MutableList<HabitatTile> = mutableListOf()
    var chosenToken: WildLifeToken? = null
    var score = 0
    var natureToken = 0
}
