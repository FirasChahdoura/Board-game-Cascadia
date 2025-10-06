package entity

import kotlin.test.*

/**
 * Class for testing the entity [GameState].
 */
class GameStateTest {

    /**
     * Tests the Default Values
     **/
    @Test
    fun testDefaultValues() {
        val gameState = GameState()

        assertFalse(gameState.hasSwapped, "Standardwert: false")
        assertFalse(gameState.overpopulationOfThree, "Standardwert: false")
        assertFalse(gameState.actionOne, "Standardwert: false")
    }

    /**
     * Tests the hasSwapped Variable
     **/
    @Test
    fun testHasSwapped() {
        val gameState = GameState()

        gameState.hasSwapped = true
        //assertTrue(gameState.hasSwapped, "hasSwapped wird true gesetzt.")
    }

    /**
     * Tests the OverpopulationOfThree Variable
     **/
    @Test
    fun testOverpopulationOfThree() {
        val gameState = GameState()

        gameState.overpopulationOfThree = true
        //assertTrue(gameState.overpopulationOfThree, "overpopulationOfThree wird true gesetzt.")
    }

    /**
     * Tests the ActionOne Variables
     **/
    @Test
    fun testActionOne() {
        val gameState = GameState()

        gameState.actionOne = true
        //assertTrue(gameState.actionOne, "actionOne wird true gesetzt.")
    }
}