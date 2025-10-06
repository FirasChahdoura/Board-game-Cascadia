package entity

import kotlin.test.*

/**Test class for [CascadiaGame]*/
class CascadiaGameTest {
    /**This method tests the initialization of the class [CascadiaGame]*/
    @Test
    fun gameTest() {
        val game = CascadiaGame(playerList = mutableListOf(), gameSpeed = 10)
        assertEquals(0,game.currentPlayer)
        assertEquals(25,game.remainingNatureTokens)
        assertEquals(10,game.gameSpeed)
        assertTrue(game.playerList.isEmpty())
        assertNotNull(game.gameState)
        //assertTrue(game.gameState is GameState)
        assertTrue(game.habitatTileList.isEmpty())
        assertTrue(game.starterTileList.isEmpty())
        assertTrue(game.unusedTiles.isEmpty())
        assertEquals(game.availableTiles[0], null)
        assertEquals(game.availableTokens[0], null)
        assertTrue(game.wildLifeTokenList.isEmpty())
        assertTrue(game.wildLifeScoring.isEmpty())
    }
}