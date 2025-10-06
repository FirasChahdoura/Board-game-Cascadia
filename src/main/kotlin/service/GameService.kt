package service

import entity.*

/**
 * Service Class that handels the game mechanics for [CascadiaGame]
 *
 * @property rootService is the connection to [RootService] for this class. It cannot exist without it
 */
class GameService (
    private val rootService: RootService
    )  : AbstractRefreshingService() {

    /** The method checks if the availableToken list contains four of the same [WildLifeToken]
     * If the Tokens are equal, they will be put aside and changed with four new ones from the bag.
     * After completing the exchange the tokens go back to the bag.
     *
     * @throws IllegalStateException when [RootService] does not have a [CascadiaGame] (is null)
     */
    fun checkForOverpopulation() {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        var overpopulation = true
        for (i in 1 until currentGame.availableTokens.size) {
            if (currentGame.availableTokens[i]?.wildLifeType != currentGame.availableTokens[0]?.wildLifeType) {
                overpopulation = false
            }
        }
        if (overpopulation) {
            exchangeTokens()
        } else {
                checkOverpopulationOfThree()
            }
            if ((currentGame.gameState.hasSwapped || !currentGame.gameState.overpopulationOfThree) &&
                currentGame.gameState.overpopulationTokens.isNotEmpty()
            ) {
                currentGame.wildLifeTokenList.addAll(currentGame.gameState.overpopulationTokens)
                currentGame.gameState.overpopulationTokens.clear()
                currentGame.wildLifeTokenList.shuffle()
                // Network
                if(currentGame.gameState.isNetworkGame) {
                    println("I SHUFFLED")
                    rootService.networkService.sendShuffleWildlifeTokensMessage()
                }
            }

        if(overpopulation) {
            onAllRefreshables { refreshAfterChangeWildLife() }
        }
    }

    private fun checkOverpopulationOfThree(){
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        WildLifeType.values().forEach { type ->
            var count = 0
            for (token in currentGame.availableTokens) {
                checkNotNull(token)
                if (token.wildLifeType == type) count++
                if (count == 3) {
                    currentGame.gameState.overpopulationOfThree = true
                    break
                }
            }
        }
    }

    private fun exchangeTokens(){
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        val newTokens = mutableListOf<WildLifeToken?>()
        if (currentGame.wildLifeTokenList.size < 4) {
            endGame()
            return
        }
        for (i in 0..3) {

            newTokens.add(currentGame.wildLifeTokenList.removeLast())
        }
        // in Game State speichern
        currentGame.gameState.overpopulationTokens.addAll(currentGame.availableTokens)
        for (token in currentGame.availableTokens.indices) {
            currentGame.availableTokens[token] = newTokens.removeFirst()
        }
        //Network message
        if(currentGame.gameState.isNetworkGame) {
            rootService.networkService.sendResolveOverpopulationMessage()
        }
        checkForOverpopulation()
    }

    /** The method executes the ActionOne and ensures that you can choose [HabitatTile] and [WildLifeToken] separately
     *  by updating actionOne bool of [GameState]
     *
     * @throws IllegalStateException when [RootService] does not have a [CascadiaGame] (is null)
     */
    fun executeActionOne() {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        currentGame.gameState.actionOne = true
        onAllRefreshables { refreshAfterActionOne() }
        println("[Service] Action One.")
    }

    /** The method executes ActionTwo by replacing the given List of [WildLifeToken] from the availableToken list
     *  the toDiscard Tokens are put aside before being put back into the bag after completing the exchange
     *  a nature token is used
     *  can´t be called if availableToken list is Empty or toDiscard list is bigger than 4
     *
     * @param toDiscard, list of indices of [WildLifeToken] which want to be discarded
     *
     * @throws IllegalStateException when [RootService] does not have a [CascadiaGame] (is null)
     */
    fun executeActionTwo(toDiscard: List<Int>) {

        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        if (!currentGame.gameState.actionOne) {
            if (currentGame.wildLifeTokenList.size < toDiscard.size) {
                endGame()
            }
            val newTokens = mutableListOf<WildLifeToken?>()
            repeat(toDiscard.size) {
                newTokens.add(currentGame.wildLifeTokenList.removeLast())
            }
            for (i in toDiscard.indices) {
                val discard = toDiscard[i]
                currentGame.wildLifeTokenList.add(currentGame.availableTokens[discard])
                currentGame.availableTokens[discard] = newTokens.removeFirst()
            }

            currentGame.wildLifeTokenList.shuffle()
            if(currentGame.gameState.isNetworkGame){
                rootService.networkService.sendSwappedNatureTokenMessage(toDiscard, currentGame.wildLifeTokenList)
            }
            checkForOverpopulation()
        }
        onAllRefreshables { refreshAfterActionTwo() }
        println("[Service] Action Two.")
    }

    /**
     * Starts the Game by initializing [CascadiaGame] and setting
     * the playerList, wildLifeScoring and botSpeed in [CascadiaGame].
     * Also creates the starter tiles and adds them to the starterTileList in [CascadiaGame] before giving each player
     * one (three [HabitatTile]) starter tile by adding them to their playerBoard.
     * Uses the methods from [TileAndTokenService] to create the complete tile and token list and then adds the
     * available tokens and tiles to the lists in [CascadiaGame]
     *
     * @param playerList the list of [Player] that are taking part in the game, must be 2-4 [Player]
     * @param scoringCards the list of [ScoringCard] that are used in the game to calculate the score
     * @param botSpeed the speed of the bots that are in the game
     *
     * @throws IllegalStateException when playerList has less than 2 or more than 4 [Player]
     */
    fun startGame(playerList: MutableList<Player>, scoringCards: List<ScoringCard>, botSpeed: Int) {
        //playerList.shuffle()
        rootService.currentGame = CascadiaGame(playerList, botSpeed)

        val currentGame = rootService.currentGame
        checkNotNull(currentGame)

        currentGame.wildLifeScoring.addAll(scoringCards)
        rootService.tileAndTokenService.createTileList()
        rootService.tileAndTokenService.createTokenList()
        rootService.tileAndTokenService.createStarterTileList()


        val starterList: MutableList<Int> = currentGame.starterIdList

        for (playerIndex in currentGame.playerList.indices) {
            createPlayerTiles(playerIndex,starterList)
        }
        for (i in 0..3) {

            currentGame.availableTokens[i] = currentGame.wildLifeTokenList.removeLast()
            currentGame.availableTiles[i] = currentGame.habitatTileList.removeLast()
        }
        for (i in starterList) {
            currentGame.starterTileList
        }
        onAllRefreshables { refreshAfterStartGame() }
        rootService.botService.checkIsPlayerBot()

        println("PlayerList " + currentGame.playerList.size)
        println("Guest playerboard : " + currentGame.playerList[1].playerBoard.size)
        println("Guest habitatTileList : " + currentGame.habitatTileList.size)


        //println(currentGame.habitatTileList.groupingBy { it.id}.eachCount().filter { it.value > 1 })
    }

    private fun createPlayerTiles(playerIndex : Int, starterList: MutableList<Int>) {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        var starterId = starterList[playerIndex]
        var starterHabitatTile: HabitatTile? = null
        for (tiles in 0..2) {
            for (starterTileIndex in currentGame.starterTileList.indices) {
                if (currentGame.starterTileList[starterTileIndex].id == starterId) {
                    starterHabitatTile = currentGame.starterTileList[starterTileIndex]
                }
            }
            var toPlacePair = Pair(0, 0)
            when (tiles) {
                0 -> toPlacePair = Pair(0, 0)
                1 -> toPlacePair = Pair(0, 1)
                2 -> toPlacePair = Pair(-1, 1)
            }
            checkNotNull(starterHabitatTile)
            starterHabitatTile.coordinate = toPlacePair
            currentGame.playerList[playerIndex].playerBoard.add(starterHabitatTile)
            starterId++
        }
    }

    /** The method ends the game and calculates the player´s score with tbd
     *
     *  @throws IllegalStateException when [rootService] does not have a [CascadiaGame] (is null)
     */
    fun endGame() {
        println("Endeded Game")
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        val mountains = mutableMapOf<Player, Int>()
        val forests = mutableMapOf<Player, Int>()
        val prairies = mutableMapOf<Player, Int>()
        val wetlands = mutableMapOf<Player, Int>()
        val rivers = mutableMapOf<Player, Int>()


        for (player in currentGame.playerList) {
            for (scoring in currentGame.wildLifeScoring) {
                calculateWildLifePoints(player,scoring)
            }
            player.score += player.natureToken

            mountains[player] = rootService.scoringService.calculateHabitatTiles(player, HabitatType.MOUNTAINS)
            forests[player] = rootService.scoringService.calculateHabitatTiles(player, HabitatType.FORESTS)
            prairies[player] = rootService.scoringService.calculateHabitatTiles(player, HabitatType.PRAIRIES)
            wetlands[player] = rootService.scoringService.calculateHabitatTiles(player, HabitatType.WETLANDS)
            rivers[player] = rootService.scoringService.calculateHabitatTiles(player, HabitatType.RIVERS)

            player.score += mountains[player] ?: 0
            player.score += forests[player] ?: 0
            player.score += prairies[player] ?: 0
            player.score += wetlands[player] ?: 0
            player.score += rivers[player] ?: 0
        }

        if(currentGame.playerList.size ==2) {
            calculateBonus2Players(mountains)
            calculateBonus2Players(forests)
            calculateBonus2Players(prairies)
            calculateBonus2Players(wetlands)
            calculateBonus2Players(rivers)
        }else{
            calculateBonus(mountains)
            calculateBonus(forests)
            calculateBonus(prairies)
            calculateBonus(wetlands)
            calculateBonus(rivers)
        }
        onAllRefreshables { refreshAfterEndGame() }
    }

    private fun calculateWildLifePoints(player: Player,scoring : ScoringCard){
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)

        if (scoring.isA) {
            player.score += when (scoring.wildLifeType) {
                WildLifeType.SALMON -> rootService.scoringService.calculateSalmon(player, true)
                WildLifeType.BEAR -> rootService.scoringService.calculateBearsA(player)
                WildLifeType.FOX -> rootService.scoringService.calculateFoxA(player)
                WildLifeType.HAWK -> rootService.scoringService.calculateHawkA(player)
                WildLifeType.ELK -> rootService.scoringService.calculateElk(player,true)
            }
        } else {
            player.score += when (scoring.wildLifeType) {
                WildLifeType.SALMON -> rootService.scoringService.calculateSalmon(player, false)
                WildLifeType.BEAR -> rootService.scoringService.calculateBearsB(player)
                WildLifeType.FOX -> rootService.scoringService.calculateFoxB(player)
                WildLifeType.HAWK -> rootService.scoringService.calculateHawkB(player)
                WildLifeType.ELK -> rootService.scoringService.calculateElk(player,false)
            }
        }

    }


    private fun calculateBonus(habitatMap: MutableMap<Player, Int>) {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        val biggestHabitatPlayers = mutableListOf<Player>()
        val secondBiggestHabitatPlayers = mutableListOf<Player>()
        fillLists(habitatMap,biggestHabitatPlayers, secondBiggestHabitatPlayers)

        if (biggestHabitatPlayers.size > 2) {
            for (player in biggestHabitatPlayers) {
                player.score += 1
            }
        } else if (biggestHabitatPlayers.size == 2) {
            biggestHabitatPlayers[0].score += 2
            biggestHabitatPlayers[1].score += 2
        } else {
            biggestHabitatPlayers[0].score += 3
        }

        if(biggestHabitatPlayers.size == 1 && secondBiggestHabitatPlayers.size == 1) {
            secondBiggestHabitatPlayers[0].score += 1
        }

    }

    private fun fillLists( habitatMap: MutableMap<Player, Int>,
                          biggestHabitatPlayers : MutableList<Player>,
                          secondBiggestHabitatPlayers : MutableList<Player>) {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        var max = 0
        var second = 0
        for (player in currentGame.playerList) {
            if (max < (habitatMap[player] ?: 0)) {
                second = max
                max = habitatMap[player] ?: 0
            }else if (second < (habitatMap[player] ?: 0)) {
                second = habitatMap[player] ?: 0
            }
        }
        for(player in currentGame.playerList) {
            if (habitatMap[player] == max){
                biggestHabitatPlayers.add(player)
            }else if(habitatMap[player] == second){
                secondBiggestHabitatPlayers.add(player)
            }
        }
    }

    private fun calculateBonus2Players(habitatMap : MutableMap<Player,Int>){
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)

        if ((habitatMap[currentGame.playerList[0]] ?: 0) == (habitatMap[currentGame.playerList[1]] ?: 0)){
            currentGame.playerList[0].score +=1
            currentGame.playerList[1].score +=1
        } else if((habitatMap[currentGame.playerList[0]] ?: 0) < (habitatMap[currentGame.playerList[1]] ?: 0)){
            currentGame.playerList[1].score +=2
            currentGame.playerList[0].score +=1
        } else{
            currentGame.playerList[0].score +=2
            currentGame.playerList[1].score +=1
        }
    }

    /**
     * Ends the turn for the current [Player] after they used their [HabitatTile] and [WildLifeToken].
     * Changes the currentPlayer in [CascadiaGame] to the next one in line
     * and refills the available tiles and tokens unless the habitatTileList in [CascadiaGame] is empty,
     * then [endGame] needs to be called.
     *
     * @throws IllegalStateException when [rootService] does not have a [CascadiaGame] (is null) or when the [Player]
     * still has a [HabitatTile] or [WildLifeToken]
     */
    fun endTurn(){
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        if (currentGame.playerList[currentGame.currentPlayer].chosenTile == null
            && currentGame.playerList[currentGame.currentPlayer].chosenToken == null){
            // if you don't use handleOverpopulationOfThree()
            if (currentGame.gameState.overpopulationTokens.size != 0){
                currentGame.wildLifeTokenList.addAll(currentGame.gameState.overpopulationTokens)
                currentGame.gameState.overpopulationTokens.clear()
                currentGame.wildLifeTokenList.shuffle()
            }
            currentGame.currentPlayer = (currentGame.currentPlayer + 1) % currentGame.playerList.size
            println("--------- ${currentGame.habitatTileList.size}-----------------")
            if (currentGame.habitatTileList.isEmpty()){
                if(currentGame.gameState.isNetworkGame){
                    println("Network game ending game")
                    rootService.networkService.sendPlaceMessage()
                }
                println("ended turn to end game")
                endGame()
            }else{
            if(currentGame.gameState.isNetworkGame){
                println("Network game")
                rootService.networkService.sendPlaceMessage()
            }
                refillTilesAndTokens()

                onAllRefreshables { refreshAfterEndTurn() }
                rootService.botService.checkIsPlayerBot()
            }
        }

    }
    private fun refillTilesAndTokens() {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        for (index in currentGame.availableTokens.indices){
            if (currentGame.availableTokens[index] == null){
                currentGame.availableTokens[index] = currentGame.wildLifeTokenList.removeLast()
            }
            if (currentGame.availableTiles[index] == null){
                currentGame.availableTiles[index] = currentGame.habitatTileList.removeLast()
            }
        }
        currentGame.gameState.selectedTileIndex = null
        currentGame.gameState.placedTokenCoordinate = null
        currentGame.gameState.selectedTokenIndex = null
    }
}