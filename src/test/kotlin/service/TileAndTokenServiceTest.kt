package service

import entity.*
import kotlin.test.*

/**
 * A class to test the service layer class [service.TileAndTokenService].
 */
class TileAndTokenServiceTest {
    private lateinit var rootService: RootService
    private lateinit var tileAndTokenService: TileAndTokenService
    private lateinit var gameService: GameService
    private lateinit var habitatTile1: HabitatTile
    private lateinit var habitatTile2: HabitatTile
    private lateinit var habitatTile3: HabitatTile

    /**
     * A function to set up the testing environment.
     */
    @BeforeTest
    fun setupTests() {
        rootService = RootService()
        tileAndTokenService = TileAndTokenService(rootService)
        gameService = GameService(rootService)
        val game = CascadiaGame(mutableListOf(
            Player("Test1", PlayerType.LOCAL),
            Player("Test2", PlayerType.LOCAL)
        ), 1)
        rootService.currentGame = game

        habitatTile1 = HabitatTile(1, false, listOf(
            HabitatType.RIVERS,
            HabitatType.RIVERS,
            HabitatType.WETLANDS,
            HabitatType.WETLANDS,
            HabitatType.MOUNTAINS,
            HabitatType.MOUNTAINS
        ), listOf(WildLifeType.SALMON, WildLifeType.HAWK))
        habitatTile2 = HabitatTile(1, false, listOf(
            HabitatType.RIVERS,
            HabitatType.RIVERS,
            HabitatType.WETLANDS,
            HabitatType.WETLANDS,
            HabitatType.MOUNTAINS,
            HabitatType.MOUNTAINS
        ), listOf(WildLifeType.SALMON, WildLifeType.HAWK))
        habitatTile3 = HabitatTile(1, false, listOf(
            HabitatType.RIVERS,
            HabitatType.RIVERS,
            HabitatType.WETLANDS,
            HabitatType.WETLANDS,
            HabitatType.MOUNTAINS,
            HabitatType.MOUNTAINS
        ), listOf(WildLifeType.SALMON, WildLifeType.HAWK))

        habitatTile1.coordinate = Pair(0, 0)
        habitatTile2.coordinate = Pair(1, 0)
        habitatTile3.coordinate = Pair(0, 1)
    }

    /**
     * Tests the creation of the tileList.
     */
    @Test
    fun testCreateTileList() {
        val game = rootService.currentGame ?: throw IllegalStateException("No game is active.")

        assertTrue(game.habitatTileList.isEmpty())
        rootService.tileAndTokenService.createTileList()
        assertTrue(game.habitatTileList.isNotEmpty())
    }

    /**
     * Tests the creation of the starterTileList.
     */
    @Test
    fun testCreateStarterTileList() {
        val game = rootService.currentGame ?: throw IllegalStateException("No game is active.")

        assertTrue(game.starterTileList.isEmpty())
        rootService.tileAndTokenService.createStarterTileList()
        assertTrue(game.starterTileList.isNotEmpty())
    }

    /**
     * Tests the creation of the tokenList.
     */
    @Test
    fun testCreateTokenList() {
        val game = rootService.currentGame ?: throw IllegalStateException("No game is active.")

        assertTrue(game.wildLifeTokenList.isEmpty())
        rootService.tileAndTokenService.createTokenList()
        assertTrue(game.wildLifeTokenList.isNotEmpty())
    }

    /**
     * Tests the validation of a token.
     */
    @Test
    fun testValidateToken_ValidToken() {
        val game = rootService.currentGame ?: throw IllegalStateException("No game is active.")
        val currentPlayer = game.playerList[game.currentPlayer]

        currentPlayer.chosenToken = WildLifeToken(WildLifeType.SALMON)
        currentPlayer.playerBoard.add(habitatTile1)

        // Test if the token is valid when it should be
        habitatTile1.coordinate?.let { coordinate ->
            val validationResult = rootService.tileAndTokenService.validateToken(coordinate)
            assertTrue(validationResult)
        } ?: throw IllegalStateException("Tile coordinate is not set.")
    }

    /**
     * Tests the scenario when a token should be placed, but the WildLifeType is not the same as the tile.
     * Also tests the scenario when there is already a token on the tile.
     */
    @Test
    fun testValidateToken_InvalidToken() {
        val game = rootService.currentGame
        checkNotNull(game)
        val currentPlayer = game.playerList[game.currentPlayer]

        val token1 = WildLifeToken(WildLifeType.ELK)
        val token2 = WildLifeToken(WildLifeType.SALMON)

        currentPlayer.chosenToken = token1
        currentPlayer.playerBoard.add(habitatTile1)

        // Test if the token is valid if the WildLifeType is not the same.
        habitatTile1.coordinate?.let { coordinate ->
            assertFalse(rootService.tileAndTokenService.validateToken(coordinate))
        } ?: throw IllegalStateException("Tile coordinate is not set.")

        // Test if the token is valid if there already is a token on the tile.
        currentPlayer.playerBoard.getOrNull(0)?.containedToken = WildLifeType.HAWK
        currentPlayer.chosenToken = token2
        habitatTile1.coordinate?.let { coordinate ->
            assertFalse(rootService.tileAndTokenService.validateToken(coordinate))
        } ?: throw IllegalStateException("Tile coordinate is not set.")
    }

    /**
     * Tests the validation of a tile, when the tile should be valid.
     */
    @Test
    fun testValidateTile_ValidTile() {
        val game = rootService.currentGame ?: throw IllegalStateException("No game is active.")
        val currentPlayer = game.playerList[game.currentPlayer]
        currentPlayer.playerBoard.add(habitatTile1)
        currentPlayer.playerBoard.add(habitatTile2)
        currentPlayer.playerBoard.add(habitatTile3)

        val coordinate = Pair(0, 1)
        val isValid = rootService.tileAndTokenService.validateTile(coordinate)

        assertTrue(isValid)
    }

    /**
     * Tests the validation of a tile, when the tile should be invalid.
     */
    @Test
    fun testValidateTile_InvalidTile() {
        val game = rootService.currentGame ?: throw IllegalStateException("No game is active.")
        val currentPlayer = game.playerList[game.currentPlayer]
        currentPlayer.playerBoard.add(habitatTile1)
        currentPlayer.playerBoard.add(habitatTile2)
        currentPlayer.playerBoard.add(habitatTile3)

        val coordinate = Pair(2, 2)
        val isValid = rootService.tileAndTokenService.validateTile(coordinate)

        assertFalse(isValid)
    }

    /**
     * Tests the loading of tiles from a CSV file.
     */
    @Test
    fun testLoadTiles() {
        // Call the loadTiles function
        val loadedTiles = tileAndTokenService.loadTiles("/tiles_test.csv")

        // Assert that tiles were loaded correctly
        assertEquals(2, loadedTiles.size)

        // Validate first tile
        val tile1 = loadedTiles[0]
        assertEquals(0, tile1.id)
        assertEquals(
            listOf(
                HabitatType.PRAIRIES,
                HabitatType.PRAIRIES,
                HabitatType.PRAIRIES,
                HabitatType.FORESTS,
                HabitatType.FORESTS,
                HabitatType.FORESTS
            ),
            tile1.habitatType
        )
        assertEquals(
            listOf(WildLifeType.SALMON, WildLifeType.HAWK),
            tile1.wildLifeType
        )
        assertFalse(tile1.isKeyStone)

        // Validate second tile
        val tile2 = loadedTiles[1]
        assertEquals(14, tile2.id)
        assertEquals(
            listOf(
                HabitatType.FORESTS,
                HabitatType.FORESTS,
                HabitatType.FORESTS,
                HabitatType.FORESTS,
                HabitatType.FORESTS,
                HabitatType.FORESTS
            ),
            tile2.habitatType
        )
        assertEquals(
            listOf(WildLifeType.BEAR, WildLifeType.ELK),
            tile2.wildLifeType
        )
        assertTrue(tile2.isKeyStone)
    }

}