package service.bot

import entity.*
import service.AbstractRefreshingService
import service.RootService
import kotlin.random.Random

/**
 * A Service class that handles the behaviour of a [entity.PlayerType.BOT] and a [entity.PlayerType.RANDOM].
 *
 * @property rootService Is the connection to the [RootService] for this class.
 */
class BotService(
    private val rootService : RootService,
) : AbstractRefreshingService() {

    private var chosenCombo : Pair<WildLifeToken?, HabitatTile?> = Pair(null, null)

    private val movesPhase1 : List<() -> Unit> = listOf(
        rootService.playerActionService::handleOverpopulationOfThree,
        { }
    )
    private val movesPhase2 : List<() -> Boolean> = listOf(
        {
            rootService.playerActionService.useNature()
            if(Random.nextBoolean()) rootService.gameService.executeActionOne()
            else {
                var toDiscard : List<Int> = listOf(0, 1, 2, 3).shuffled()
                toDiscard = toDiscard.take(Random.nextInt(1, 5))
                rootService.gameService.executeActionTwo(toDiscard)
            }
            true
        },
        {
            false
        }
    )
    private val movesPhase4 : List<() -> Boolean> = listOf(
        {
            val rotationDirection = if (Random.nextBoolean()) -1 else 1
            rootService.playerActionService.rotateTile(rotationDirection)
            true
        },
        {
            false
        }
    )

    /**
     * Checks if a player is a Bot and specifically which Bot ([entity.PlayerType.BOT] or [entity.PlayerType.RANDOM]).
     * Is invoked after [service.GameService.startGame] and [service.GameService.endTurn].
     */
    fun checkIsPlayerBot() {
        val game = rootService.currentGame
        checkNotNull(game)

        if(game.playerList[game.currentPlayer].playerType == PlayerType.RANDOM) {
            randomBotTurn()
        }
        else if(game.playerList[game.currentPlayer].playerType == PlayerType.BOT) {
            botTurn()
        }
    }

    /**
     * Does one turn for the randomBot.
     */
    private fun randomBotTurn() {
        handlePhase1Random()
    }

    private fun handlePhase1Random() {
        val game = rootService.currentGame
        checkNotNull(game)

        rootService.playerActionService.startTurn()

        // Phase 1: Are 3 Tokens equal? If yes, chose to wipe?
        if(game.gameState.overpopulationOfThree) {
            movesPhase1.random()()
        }

        onAllRefreshables { refreshAfterPhaseOneRandom() }
    }

    /**
     * Handles Phase 2 of the RandomBot.
     */
    fun handlePhase2Random() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Phase 2: Spend a Nature Token?
        while(game.playerList[game.currentPlayer].natureToken > 0) {
            val shouldContinue = movesPhase2.random()()
            if(!shouldContinue) break
        }

        onAllRefreshables { refreshAfterPhaseTwoRandom() }
    }

    /**
     * Handles Phase 3 of the RandomBot.
     */
    fun handlePhase3Random() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Phase 3: Select a combination.
        val chosenTile : HabitatTile?
        val chosenToken : WildLifeToken?

        if(game.gameState.actionOne) {
            chosenTile = game.availableTiles.random()
            checkNotNull(chosenTile)
            chosenToken = game.availableTokens.random()
            checkNotNull(chosenToken)
        } else {
            val chosenIndex = Random.nextInt(game.availableTokens.size)
            chosenTile = game.availableTiles[chosenIndex]
            checkNotNull(chosenTile)
            chosenToken = game.availableTokens[chosenIndex]
            checkNotNull(chosenToken)
        }

        rootService.playerActionService.pickCombo(chosenToken, chosenTile)

        onAllRefreshables { refreshAfterPhaseThreeRandom() }
    }
    /**
     *  Handles Phase 4 of the RandomBot.
     */
    fun handlePhase4Random() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Phase 4: Rotation of the Habitat Tile and Placement of Tile and Token
        while(true) {
            val shouldContinue = movesPhase4.random()()
            if(!shouldContinue) break
        }

        val playOrderTileToken = Random.nextBoolean()

        if(playOrderTileToken) {
            rootService.playerActionService.playHabitat(getRandomTileCoordinate())

            val tokenCoordinate = getRandomTokenCoordinate()
            tokenCoordinate?.let {
                rootService.playerActionService.playWildlife(tokenCoordinate)
            } ?: rootService.playerActionService.discardWildlife()
        } else {
            val tokenCoordinate = getRandomTokenCoordinate()
            tokenCoordinate?.let {
                rootService.playerActionService.playWildlife(tokenCoordinate)
            } ?: rootService.playerActionService.discardWildlife()
            rootService.playerActionService.playHabitat(getRandomTileCoordinate())
        }
    }

    /**
     * Does one turn for the tournamentBot.
     */
    private fun botTurn() {
        handlePhase1Tournament()
    }

    private fun handlePhase1Tournament() {
        val game = rootService.currentGame
        checkNotNull(game)

        rootService.playerActionService.startTurn()

        // Phase 1: Are 3 Tokens equal? If yes, chose to wipe?
        if(game.gameState.overpopulationOfThree) {
            movesPhase1.random()()
        }

        onAllRefreshables { refreshAfterPhaseOneTournament() }
    }

    /**
     * Handles Phase 2 of the TournamentBot.
     */
    fun handlePhase2Tournament() {
        val game = rootService.currentGame
        checkNotNull(game)

        val (combo, useNature) = selectBestTileAndToken()
        chosenCombo = combo

        // Phase 2: Spend a Nature Token?
        if(useNature) {
            rootService.playerActionService.useNature()
            rootService.gameService.executeActionOne() // Only choose action 1.
        }

        onAllRefreshables { refreshAfterPhaseTwoTournament() }
    }

    /**
     * Handles Phase 3 of the TournamentBot.
     */
    fun handlePhase3Tournament() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Phase 3: Select a combination.
        val chosenToken = chosenCombo.first
        val chosenTile = chosenCombo.second
        checkNotNull(chosenToken)
        checkNotNull(chosenTile)

        rootService.playerActionService.pickCombo(chosenToken, chosenTile)

        onAllRefreshables { refreshAfterPhaseThreeTournament() }
    }

    /**
     * Handles Phase 4 of the TournamentBot.
     */
    fun handlePhase4Tournament() {
        val game = rootService.currentGame
        checkNotNull(game)
        val currentPlayer = game.playerList[game.currentPlayer]
        val chosenTile = currentPlayer.chosenTile
        checkNotNull(chosenTile)

        val (tileRotation, tileCoordinate) = decideTileCoordinateAndRotation(currentPlayer.chosenTile)

        // Phase 4: Rotation of the Habitat Tile and Placement of Tile and Token
        while(chosenTile.rotation != tileRotation) {
            rootService.playerActionService.rotateTile(1)
        }

        val (tokenCoordinate, score) = decideTokenCoordinate(currentPlayer.chosenToken)
        println("$score")
        tokenCoordinate?.let {
            rootService.playerActionService.playWildlife(tokenCoordinate)
        } ?: rootService.playerActionService.discardWildlife()
        rootService.playerActionService.playHabitat(tileCoordinate)
    }

    private fun selectBestTileAndToken() : Pair<Pair<WildLifeToken?, HabitatTile?>, Boolean> {
        val game = rootService.currentGame
        checkNotNull(game)

        var useNature = false
        val scores = mutableListOf<Int>()

        for(tile in game.availableTiles) {
            for(token in game.availableTokens) {
                val (tokenCoord, tokenScore) = decideTokenCoordinate(token)
                val (tileRotation, tileCoord, tileScore) = decideTileCoordinateAndRotation(tile)

                println("$tokenCoord, $tileRotation, $tileCoord")

                scores.add(tileScore + tokenScore)
            }
        }

        val excludedIndices = setOf(0, 5, 10, 15)

        for(i in 0 until scores.size) {
            if(i !in excludedIndices) {
                scores[i]--
            }
        }

        val indexMaxScore = scores.indexOf(scores.max())
        var tileIndex = indexMaxScore / 4
        var tokenIndex = indexMaxScore % 4

        if(tileIndex != tokenIndex && game.playerList[game.currentPlayer].natureToken > 0) {
            useNature = true
        }
        else if(tileIndex != tokenIndex && game.playerList[game.currentPlayer].natureToken == 0) {
            useNature = false
            val scoreDirectCombos = listOf(
                scores[0], scores[5], scores[10], scores[15]
            )
            tileIndex = scoreDirectCombos.indexOf(scoreDirectCombos.max())
            tokenIndex = tileIndex
        }

        return Pair(Pair(game.availableTokens[tokenIndex], game.availableTiles[tileIndex]), useNature)
    }

    private fun decideTokenCoordinate(token : WildLifeToken?) : Pair<Pair<Int, Int>?, Int> {
        val game = rootService.currentGame
        checkNotNull(game)
        val currentPlayer = game.playerList[game.currentPlayer]
        checkNotNull(token)

        val availableTiles = currentPlayer.playerBoard.filter {
            it.wildLifeType.contains(token.wildLifeType) && it.containedToken == null
        }

        val scores = mutableListOf<Int>()
        decideTokenCoordinateHelper(availableTiles, scores, token)
        if(scores.maxOrNull() != null) {
            val indexForHighestScore = scores.indexOf(scores.max())
            val tileForHighestScore = availableTiles[indexForHighestScore]
            return Pair(tileForHighestScore.coordinate, scores.max())
        }
        else {
            return Pair(null, 0)
        }
    }

    private fun decideTokenCoordinateHelper(availableTiles : List<HabitatTile>, scores : MutableList<Int>,
                                            token : WildLifeToken?) {
        val game = rootService.currentGame
        checkNotNull(game)
        checkNotNull(token)
        val currentPlayer = game.playerList[game.currentPlayer]

        for(tile in availableTiles) {
            val playerCopy = Player("dummy", PlayerType.LOCAL)
            playerCopy.playerBoard.addAll(currentPlayer.playerBoard.map {
                val habitatTile = HabitatTile(
                    id = it.id, isKeyStone = it.isKeyStone, habitatType = it.habitatType, wildLifeType = it.wildLifeType
                )

                habitatTile.coordinate = it.coordinate
                habitatTile.containedToken = it.containedToken

                habitatTile
            })

            playerCopy.playerBoard[playerCopy.playerBoard.indexOf(tile)].containedToken = token.wildLifeType
            scores.add(
                when (token.wildLifeType) {
                    WildLifeType.ELK -> {
                        if (game.wildLifeScoring[0].isA) {
                            rootService.scoringService.calculateElk(playerCopy, isA = true)
                        } else {
                            rootService.scoringService.calculateElk(playerCopy, isA = false)
                        }
                    }

                    WildLifeType.HAWK -> {
                        if (game.wildLifeScoring[1].isA) {
                            rootService.scoringService.calculateHawkA(playerCopy)
                        } else {
                            rootService.scoringService.calculateHawkB(playerCopy)
                        }
                    }

                    WildLifeType.BEAR -> {
                        if (game.wildLifeScoring[2].isA) {
                            rootService.scoringService.calculateBearsA(playerCopy)
                        } else {
                            rootService.scoringService.calculateBearsB(playerCopy)
                        }
                    }

                    WildLifeType.SALMON -> {
                        if (game.wildLifeScoring[3].isA) {
                            rootService.scoringService.calculateSalmon(playerCopy, isA = true)
                        } else {
                            rootService.scoringService.calculateSalmon(playerCopy, isA = false)
                        }
                    }

                    WildLifeType.FOX -> {
                        if (game.wildLifeScoring[4].isA) {
                            rootService.scoringService.calculateFoxA(playerCopy)
                        } else {
                            rootService.scoringService.calculateFoxB(playerCopy)
                        }
                    }
                }
            )
        }
    }


    private fun decideTileCoordinateAndRotation(tile: HabitatTile?) : Triple<Int, Pair<Int, Int>, Int> {
        val game = rootService.currentGame
        checkNotNull(game)
        val currentPlayer = game.playerList[game.currentPlayer]
        checkNotNull(tile)

        val availableTilePlacements = mutableListOf<Pair<Int, Int>>()

        for (currentTile in currentPlayer.playerBoard) {
            val coordinate = currentTile.coordinate
            checkNotNull(coordinate)

            // Validate the coordinates of all possible neighbours of currentTile
            val adjacentOffsets = mutableListOf(
                Pair(1, 0), Pair(-1, 0), // Right, Left
                Pair(0, 1), Pair(0, -1), // Top-left, Bottom-right
                Pair(1, -1), Pair(-1, 1) // Top-right, Bottom-left
            )

            // Check if any of the adjacent coordinates have an existing habitat tile
            for (offset in adjacentOffsets) {
                val adjacentCoordinate = Pair(coordinate.first + offset.first, coordinate.second + offset.second)
                // Check if the adjacent coordinate contains a HabitatTile
                if ((currentPlayer.playerBoard.find { it.coordinate == adjacentCoordinate } == null)
                    && (!availableTilePlacements.contains(adjacentCoordinate))) {
                        availableTilePlacements.add(adjacentCoordinate)
                }
            }
        }

        val scores = mutableListOf<Int>()
        val bestRotations = mutableListOf<Int>()

        for (tilePlacement in availableTilePlacements) {
            val rotationScores = mutableListOf<Int>()

            for (rotation in 0..5) {
                val habitatScores = mutableListOf<Int>()

                for (habitatType in tile.habitatType.distinct()) {
                    val playerCopy = Player("dummy", PlayerType.LOCAL)
                    playerCopy.playerBoard.addAll(currentPlayer.playerBoard)

                    val chosenTileCopy = tile.copy()
                    chosenTileCopy.coordinate = tilePlacement
                    playerCopy.playerBoard.add(chosenTileCopy)

                    habitatScores.add(
                        rootService.scoringService.calculateHabitatTiles(
                            playerCopy, habitatType
                        )
                    )
                }
                tile.rotation++

                rotationScores.add(habitatScores.max())
            }

            tile.rotation = 0

            scores.add(rotationScores.max())
            bestRotations.add(rotationScores.indexOf(rotationScores.max()))
        }

        val indexForHighestScore = scores.indexOf(scores.max())
        val coordinateForHighestScore = availableTilePlacements[indexForHighestScore]
        val rotationForHighestScore = bestRotations[indexForHighestScore]

        return Triple(rotationForHighestScore, coordinateForHighestScore, scores.max())
    }

    /**
     * Gets a random coordinate for a tile that is a neighbour of a tile but has itself no tile.
     */
    @Suppress("LoopWithTooManyJumpStatements")
    private fun getRandomTileCoordinate() : Pair<Int, Int> {
        val game = rootService.currentGame
        checkNotNull(game)

        var targetCoordinate : Pair<Int, Int>? = null

        while(true) {
            val currentTile = game.playerList[game.currentPlayer].playerBoard.random()
            val coordinate = currentTile.coordinate
            checkNotNull(coordinate)

            // Validate the coordinates of all possible neighbours of currentTile
            val adjacentOffsets = mutableListOf(
                Pair(1, 0), Pair(-1, 0), // Right, Left
                Pair(0, 1), Pair(0, -1), // Top-left, Bottom-right
                Pair(1, -1), Pair(-1, 1) // Top-right, Bottom-left
            )

            // Check if any of the adjacent coordinates have an existing habitat tile
            for(i in 1..6) {
                if (adjacentOffsets.isEmpty()) break // Exit if no more offsets available

                val offset = adjacentOffsets.random()
                adjacentOffsets.remove(offset)
                val adjacentCoordinate = Pair(coordinate.first + offset.first, coordinate.second + offset.second)
                // Check if the adjacent coordinate contains a HabitatTile
                if (game.playerList[game.currentPlayer].playerBoard.find { it.coordinate == adjacentCoordinate }
                    == null) {
                    targetCoordinate = adjacentCoordinate
                    break
                }
            }

            if(targetCoordinate != null) break
        }

        checkNotNull(targetCoordinate)
        return targetCoordinate
    }

    /**
     * Gets a random coordinate for a token to be placed on.
     */
    private fun getRandomTokenCoordinate() : Pair<Int, Int>? {
        val game = rootService.currentGame
        checkNotNull(game)

        val possibleTiles = game.playerList[game.currentPlayer].playerBoard.shuffled()

        for(tile in possibleTiles) {
            val coordinate = tile.coordinate
            checkNotNull(coordinate)

            if(tile.containedToken == null && rootService.tileAndTokenService.validateToken(coordinate)) {
                return coordinate
            }
        }

        return null
    }
}