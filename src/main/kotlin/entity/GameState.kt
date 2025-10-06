package entity

/**
 * Verwaltet den aktuellen Zustand des Spiels zu einem bestimmten Zeitpunkt.
 *
 * @property hasSwapped true, wenn der Spieler in seinem Zug bereits drei gleiche WildlifeToken getauscht hat.
 * @property overpopulationOfThree true, wenn drei gleiche WildlifeToken auf dem Spielfeld liegen.
 * @property actionOne true, wenn Aktion 1 (beliebiges HabitatTile und WildlifeToken nehmen) ausgeführt wurde.
 * @property overpopulationTokens holds the tokens that are replaced when using checkForOverpopulation()
 * @property selectedTokenIndex keeps track of the index of the placed wildLifeToken from [CascadiaGame.availableTokens].
 * @property placedTokenCoordinate keeps track on which coordinate the wildLifeToken was placed.
  * @property selectedTileIndex keeps track of the index of the placed habitatTile from [CascadiaGame.availableTiles].
  * @property isNetworkGame flag is true if game is a networkGame.
 * @property qCoord saves the qCoord for the played [HabitatTile].
 * @property rCoord saves the rCoord for the played [HabitatTile].
 */
class GameState{
    var hasSwapped = false
    var overpopulationOfThree = false
    var actionOne = false
    val overpopulationTokens : MutableList<WildLifeToken?> = mutableListOf()
    var selectedTokenIndex : Int? = null
    var placedTokenCoordinate : Pair<Int, Int>? = null
    var selectedTileIndex : Int? = null
     var isNetworkGame = false
     var qCoord :Int? = null
     var rCoord :Int? = null
}