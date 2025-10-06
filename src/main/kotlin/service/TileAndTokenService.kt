package service

import entity.HabitatTile
import entity.HabitatType
import entity.WildLifeToken
import entity.WildLifeType

/**
 * A Service class that creates Lists of and validates [entity.HabitatTile] and [entity.WildLifeToken].
 *
 * @property rootService Is the connection to the [RootService] for this class.
 */
class TileAndTokenService(
    private val rootService : RootService,
) : AbstractRefreshingService()
{
    /**
     * Creates a list of [entity.HabitatTile] in [entity.CascadiaGame] for the playable tiles, by loading data from
     * a csv file.
     * All tiles that are not used this game are put in [entity.CascadiaGame.unusedTiles].
     *
     * @throws IllegalStateException if the function is called when no current game exists.
     * @throws IllegalArgumentException if the csv contained wrongly formatted data.
     */
    fun createTileList() {
        val game = rootService.currentGame ?: throw IllegalStateException("No game is active.")

        // Load the tiles from the csv.
        var tileList = loadTiles("/tiles.csv")

        // Shuffle the tileList.
        tileList.shuffle()

        // Remove tiles from the tileList depending on the number of players and put them in unusedTiles instead.
        val removeN : Int = when(game.playerList.size) {
            2 -> 42
            3 -> 22
            4 -> 2
            else -> throw IllegalStateException()
        }
        game.unusedTiles.addAll(tileList.takeLast(removeN))
        tileList = tileList.dropLast(removeN).toMutableList()

        // Add tileList to habitatTileList.
        game.habitatTileList.clear()
        game.habitatTileList.addAll(tileList)
    }

    /**
     * Creates a list of [entity.WildLifeToken] in [entity.CascadiaGame] for the starter tiles, by loading data from
     * a csv file.
     *
     * @throws IllegalStateException if the function is called when no current game exists.
     * @throws IllegalArgumentException if the csv contained wrongly formatted data.
     */
    fun createStarterTileList() {
        val game = rootService.currentGame ?: throw IllegalStateException("No game is active.")

        // Load the tiles from the csv.
        val tileList = loadTiles("/start_tiles.csv")

        // Add tileList to starterTileList.
        game.starterTileList.clear()
        game.starterTileList.addAll(tileList)
    }

    /**
     * Creates a list of [entity.WildLifeToken] in [entity.CascadiaGame] for the drawable tokens.
     *
     * @throws IllegalStateException if the function is called when no current game exists.
     */
    fun createTokenList() {
        val game = rootService.currentGame ?: throw IllegalStateException("No game is active.")

        // Create a list for the tokens.
        val tokenList = mutableListOf<WildLifeToken>()

        // Fill the list.
        for(i in 1..5) {
            val currentAnimal = when(i) {
                1 -> WildLifeType.BEAR
                2 -> WildLifeType.ELK
                3 -> WildLifeType.SALMON
                4 -> WildLifeType.HAWK
                5 -> WildLifeType.FOX
                else -> throw IllegalArgumentException()
            }
            for(j in 1..20) {
                print(j) // because why the hell not
                tokenList.add(WildLifeToken(currentAnimal))
            }
        }

        // Shuffle the list.
        tokenList.shuffle()

        // Add tokenList to wildLifeTokenList.
        game.wildLifeTokenList.clear()
        game.wildLifeTokenList.addAll(tokenList)
    }

    /**
     * Validates the [entity.WildLifeToken] currently in [entity.Player.chosenToken] of the current [entity.Player].
     * A token is valid when it can be placed on the given coordinate.
     *
     * @param coordinate The coordinate in which the [entity.WildLifeToken] should be placed.
     * //TODO abgleichen mit Network
     *
     * @return [Boolean] that is true, when the token is valid.
     */
    fun validateToken(coordinate : Pair<Int,Int>) : Boolean {
        val game = rootService.currentGame ?: throw IllegalStateException("No game is active.")

        // Get the currentPlayer and the clickedTile.
        val currentPlayer = game.playerList[game.currentPlayer]
        val clickedTile = currentPlayer.playerBoard.find { it.coordinate == coordinate } ?: return false

        // The clickedTile already contains a token.
        if(clickedTile.containedToken != null) return false

        // Does the tile support the WildLifeType of the token?
        val chosenToken = currentPlayer.chosenToken ?: return false
        return clickedTile.wildLifeType.contains(chosenToken.wildLifeType)
    }

    /**
     * Validates the [entity.HabitatTile] currently in [entity.Player.chosenTile] of the current [entity.Player].
     * A tile is valid when it can be placed on the given coordinate.
     *
     * @param coordinate The coordinate in which the [entity.HabitatTile] should be placed.
     * //TODO abgleichen mit Network
     *
     * @return [Boolean] that is true, when the token is valid.
     */
    fun validateTile(coordinate : Pair<Int,Int>) : Boolean {
        val game = rootService.currentGame ?: throw IllegalStateException("No game is active.")

        // Get the currentPlayer
        val currentPlayer = game.playerList[game.currentPlayer]

        // List of axial coordinate offsets for the 6 adjacent tiles in a hex grid
        val adjacentOffsets = listOf(
            Pair(1, 0), Pair(-1, 0), // Right, Left
            Pair(0, 1), Pair(0, -1), // Top-left, Bottom-right
            Pair(1, -1), Pair(-1, 1) // Top-right, Bottom-left
        )

        // Check if any of the adjacent coordinates have an existing habitat tile
        for (offset in adjacentOffsets) {
            val adjacentCoordinate = Pair(coordinate.first + offset.first, coordinate.second + offset.second)
            // Check if the adjacent coordinate contains a HabitatTile
            if (currentPlayer.playerBoard.find { it.coordinate == adjacentCoordinate } != null) {
                return true // If found, placement is valid
            }
        }

        return false // If no valid adjacent tile, placement is invalid
    }

    private fun loadCSV(resourcePath : String) : List<String> {
        val inputStream = this::class.java.getResourceAsStream(resourcePath)
        val csv = mutableListOf<String>()
        val pattern = Regex("^\\d+;[A-Z]{6};[A-Z]+;(yes|no)$")

        if (inputStream != null) {
            val reader = inputStream.bufferedReader()
            reader.useLines { lines ->
                lines.forEach { line ->
                    if (line.matches(pattern)) csv.add(line)
                }
            }
        } else {
            println("File not found in resources: $resourcePath")
        }
        return csv
    }

    /**
     * Loads the [HabitatTile]s from a given Path.
     *
     * @param resourcePath a [String] that specifies the location of the CSV.
     *
     * @return the loaded CSV in form of a [MutableList].
     */
    fun loadTiles(resourcePath : String) : MutableList<HabitatTile> {
        val csv = loadCSV(resourcePath)
        val tileList = mutableListOf<HabitatTile>()

        for(line : String in csv) {
            val tileData = line.split(";")
            val habitatTypeData = mutableListOf<HabitatType>()
            val wildLifeTypeData = mutableListOf<WildLifeType>()

            for(habitatType in tileData[1]) {
                habitatTypeData.add(HabitatType.toHabitat(habitatType.toString()))
            }

            for(wildLifeType in tileData[2]) {
                wildLifeTypeData.add(WildLifeType.toWildlife(wildLifeType.toString()))
            }

            tileList.add(HabitatTile(
                id = tileData[0].toInt(),
                habitatType = habitatTypeData,
                wildLifeType = wildLifeTypeData,
                isKeyStone = when(tileData[3]) {
                    "yes" -> true
                    "no" -> false
                    else -> throw IllegalArgumentException()
                }
            ))
        }

        return tileList
    }
}