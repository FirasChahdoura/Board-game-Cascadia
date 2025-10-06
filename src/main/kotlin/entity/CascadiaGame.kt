package entity

/** [CascadiaGame] is a class that represent the main state and configuration of a game of cascadia.
 *
 * @property currentPlayer represents the index of the player currently playing in the playerList.
 * @property remainingNatureTokens represents the number of nature Tokens available in the game.
 * @property gameSpeed the speed of a bot turn.
 * @property playerList the list of players participating in the game.
 * @property gameState an instance of the class [GameState] encapsulating the ongoing game status.
 * @property habitatTileList a list of all the habitat tiles that are going to be played this game.
 * @property starterTileList a list of all starting habitat tiles.
 * @property unusedTiles a list of all unused habitat tiles.
 * @property availableTiles a list of available habitat tiles that the player can choose from this turn.
 * @property availableTokens a list of available wild life tokens that the player can choose from this turn.
 * @property wildLifeTokenList a list of all the wild life tokens that can be drawn this game.
 * @property wildLifeScoring a list of the wild life scoring cards that set the rules of the current game.
 */
class CascadiaGame (
    val playerList:MutableList<Player>,
    val gameSpeed : Int
){
    var currentPlayer = 0
    var remainingNatureTokens = 25
    val gameState = GameState()
    val starterTileList:MutableList<HabitatTile> = mutableListOf()
    val unusedTiles:MutableList<HabitatTile> = mutableListOf()
    //Maybe change afterwards.
    val availableTiles:Array<HabitatTile?> = arrayOfNulls<HabitatTile?>(4)
    val availableTokens:Array<WildLifeToken?> = arrayOfNulls<WildLifeToken?>(4)
    val habitatTileList:MutableList<HabitatTile> = mutableListOf()
    val wildLifeTokenList:MutableList<WildLifeToken?> = mutableListOf()
    val wildLifeScoring:MutableList<ScoringCard> = mutableListOf()
    val starterIdList : MutableList<Int> = mutableListOf(10, 20 , 30, 40, 50).apply { shuffle() }
}