package service

import entity.*

/**
 * Handles all player actions during their turn.
 * Actions like placing tiles, using token, and managing turn-based logic.
 *
 * @property rootService Is the connection to the [RootService] for this class.
 */
class PlayerActionService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * Handles the situation when three identical WildlifeToken are on the board.
     * The player can swap these tokens once per turn.
     * After swapping, the `hasSwapped` attribute in GameState is set to true.
     */
    fun handleOverpopulationOfThree() {
        println("Overpopulation of three")
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        //check if the player has already used his hasSwapped ability
        if (!currentGame.gameState.hasSwapped &&  currentGame.gameState.overpopulationOfThree) {
            val indexList : MutableList<Int> = mutableListOf(0,1,2,3)
            if(currentGame.availableTokens[0]?.wildLifeType != currentGame.availableTokens[1]?.wildLifeType){
                if(currentGame.availableTokens[0]?.wildLifeType ==currentGame.availableTokens[2]?.wildLifeType){
                    indexList.remove(1)
                }else{
                    indexList.remove(0)
                }
            }else{
                if(currentGame.availableTokens[2]?.wildLifeType == currentGame.availableTokens[0]?.wildLifeType){
                    indexList.remove(3)
                }else{
                    indexList.remove(2)
                }
            }
            for(i in indexList){
                currentGame.gameState.overpopulationTokens.add(currentGame.availableTokens[i])
                currentGame.availableTokens[i] = currentGame.wildLifeTokenList.removeLast()
            }
                // set hasSwapped to true
                currentGame.gameState.hasSwapped = true
                if(currentGame.gameState.isNetworkGame) {
                    rootService.networkService.sendResolveOverpopulationMessage()
                }
                onAllRefreshables { refreshAfterChangeWildLife() }
                rootService.gameService.checkForOverpopulation()
        } else {
            throw IllegalStateException("You have already swapped tokens this turn. You cannot perform another swap.")
        }
    }

    /**
     * Allows the player to pick a combination of a WildlifeToken and a HabitatTile.
     * A valid combination of a tile and token is, if they share the same index.
     * If actionOne is true: tile and token are directly assigned to the player.
     * If actionOne is false: checks if the chosen combination is valid.
     * If they're valid, the combination is assigned to the player.
     * Tile and Token are removed from the available arrays.
     *
     * @param wildLife the selected WildlifeToken.
     * @param habitat the selected HabitatTile.
     * @throws IllegalArgumentException if an invalid combination is selected when actionOne is false.
     */
    fun pickCombo(wildLife: WildLifeToken, habitat: HabitatTile) {
        val game = rootService.currentGame
        checkNotNull(game)

        // if actionOne is true, the player can choose any tile and token combination
        if (game.gameState.actionOne) {
            game.playerList[game.currentPlayer].chosenToken = wildLife
            game.playerList[game.currentPlayer].chosenTile = habitat
            //Network gameState
            game.gameState.selectedTokenIndex = game.availableTokens.indexOf(wildLife)
            game.gameState.selectedTileIndex = game.availableTiles.indexOf(habitat)

            //Remove tile from tile list
            game.availableTokens[game.availableTokens.indexOf(wildLife)] = null
            game.availableTiles[game.availableTiles.indexOf(habitat)] = null
        } else {
            // find indices of selected tile and token
            val tokenIndex = game.availableTokens.indexOf(wildLife)
            val tileIndex = game.availableTiles.indexOf(habitat)

            game.gameState.selectedTileIndex = tileIndex

            // if they form a valid combination (same index)
            if (tokenIndex == tileIndex && tokenIndex != -1) {
                // assign combo to the player
                game.playerList[game.currentPlayer].chosenToken = wildLife
                game.playerList[game.currentPlayer].chosenTile = habitat
                //Network gameState
                game.gameState.selectedTokenIndex = tokenIndex
                // remove from available arrays
                game.availableTokens[tokenIndex] = null
                game.availableTiles[tileIndex] = null
            } else {
                throw IllegalArgumentException("Selected invalid combination.")
            }
        }
        // update GUI
        onAllRefreshables { refreshAfterPickCombo() }
    }


    /**
     * Places a HabitatTile on the player's board at the specified coordinates.
     * Calls the `validateTile()` method from TileAndTokenService to check if the placement is valid.
     *
     * @param coordinate the coordinates where the tile should be placed.
     */
    fun playHabitat(coordinate: Pair<Int, Int>) {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        val currentPlayer = currentGame.playerList[currentGame.currentPlayer]
        val chosenTile = currentPlayer.chosenTile
        checkNotNull(chosenTile)
        if (rootService.tileAndTokenService.validateTile(coordinate)) {//make sure coordinates are valid.
            chosenTile.coordinate = coordinate //update the played-tile's coordinates.
            println ("PLAYED  : ${chosenTile.id} ----------")
            currentPlayer.playerBoard.add(chosenTile)// add the tile to the player's board.
            currentGame.gameState.qCoord = chosenTile.coordinate?.first
            currentGame.gameState.rCoord = chosenTile.coordinate?.second
            currentPlayer.chosenTile = null // remove the tile from the player's hand.
            onAllRefreshables { refreshAfterPlayHabitat(coordinate) } // call refreshable.
        } else { // else throw an error message.
            throw IllegalArgumentException("You cannot place this tile here. Please choose a valid spot.")
        }

        println("[Service] Played Habitat Tile.")
    }

    /**
     * Places a WildlifeToken on the player's board at the specified coordinates.
     * Calls the `validateToken()` method from TileAndTokenService to check if the placement is valid.
     *
     * @param coordinate the coordinates where the token should be placed.
     */
    fun playWildlife(coordinate: Pair<Int, Int>) {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        val currentPlayer = currentGame.playerList[currentGame.currentPlayer]
        currentPlayer.chosenToken ?: return

        // Find the HabitatTile at the specified coordinates
        val chosenTile = currentPlayer.playerBoard.find { it.coordinate == coordinate }
            ?: throw IllegalStateException("No HabitatTile found at this coordinate.")

        // Validate if the token can be placed on the tile
        if (!rootService.tileAndTokenService.validateToken(coordinate)) {
            throw IllegalArgumentException("The WildLifeToken cannot be placed at this coordinate.")
        }

        // Tile marked as occupied
        chosenTile.containedToken = currentPlayer.chosenToken?.wildLifeType

        // Remove Token from player
        currentPlayer.chosenToken = null

        if (chosenTile.isKeyStone && currentGame.remainingNatureTokens > 0){
            currentPlayer.natureToken ++
            currentGame.remainingNatureTokens--
        }
        //Network
        currentGame.gameState.placedTokenCoordinate = coordinate

        println("[Service] Played WildLife Token.")

        // GUI
        onAllRefreshables { refreshAfterPlayWildLife(coordinate) }

    }

    /**
     * Removes an unwanted WildlifeToken from the player's hand and places it back in wildlifeTokenList.
     */
    fun discardWildlife() {
        val game = rootService.currentGame
        checkNotNull(game)
        val currentPlayer = game.playerList[game.currentPlayer]

        val selectedToken = currentPlayer.chosenToken
            ?: throw IllegalStateException("No WildlifeToken selected to discard.")

        game.wildLifeTokenList.add(selectedToken)
        game.wildLifeTokenList.shuffle()

        currentPlayer.chosenToken = null
        onAllRefreshables {
            refreshAfterDiscardWildLife()
        }

        println("[Service] Discarded WildLife Token.")
    }

    /**
     * Allows the player to use a NatureToken for a special action, if they have enough NatureToken.
     */
    fun useNature() {

        val game = rootService.currentGame
        checkNotNull(game)
        val currentPlayer = game.playerList[game.currentPlayer]

        if (currentPlayer.natureToken <= 0) {
            throw IllegalArgumentException("Player has no Nature Tokens left.")
        }

        currentPlayer.natureToken--
        game.remainingNatureTokens++

        onAllRefreshables {
            refreshAfterUseNature()
        }

        println("[Service] Used Nature Token.")
    }

    /**
     * Rotates a selected HabitatTile.
     * Handles the hexagonal rotation (60°) displayed in 0 to 5.
     *
     * @param rotation the direction of the rotation -1 or 1.
     */
    fun rotateTile(rotation: Int) {

        val game = rootService.currentGame
        checkNotNull(game)
        val currentPlayer = game.playerList[game.currentPlayer]

        val selectedTile = currentPlayer.chosenTile
            ?: throw IllegalStateException("No HabitatTile selected to rotate.")


        if (rotation == -1 || rotation == 1){
            selectedTile.rotation += rotation % 6
        }else{
            throw IllegalArgumentException ("No valid rotation.")
        }

        onAllRefreshables {
            refreshAfterRotateTile()
        }

        println("[Service] Rotated Habitat Tile.")
    }


    /**
     * Starts the player's turn. Resets attributes to false in GameState:
     * - hasSwapped
     * - actionOne
     * - overpopulationOfThree
     */
    fun startTurn() {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        currentGame.gameState.actionOne = false
        currentGame.gameState.overpopulationOfThree = false
        currentGame.gameState.hasSwapped = false
        // is over checkForOverpopulation() supposed to be called in start turn?
        rootService.gameService.checkForOverpopulation()
        onAllRefreshables { refreshAfterStartTurn() }
    }
}
