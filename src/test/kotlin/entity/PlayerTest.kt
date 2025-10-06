package entity

import kotlin.test.*

/**
 *Test Class for testing the functionality of the [Player] class.
 * The class will test the classes ability to output the name, score and nature token variables
 * as well as outputting the correct chosenToken, chosenTile and the playerBoard
 */

class PlayerTest {

    /**
     * Tests that the player's name, score, nature token, chosenToken, chosenTile
     * and the playerBoard are correctly initialized,
     * and ensures that these properties can be modified.
     */
    @Test
    fun testPlayerFunctionality() {

        val player = Player(
            "Jake",  PlayerType.LOCAL
        )

        player.score = 10
        player.natureToken = 5

        player.chosenToken = WildLifeToken(WildLifeType.HAWK)

        player.chosenTile = HabitatTile(
            5, true,
            habitatType = listOf(HabitatType.MOUNTAINS), wildLifeType = listOf(WildLifeType.HAWK),
        )

        player.playerBoard.add(HabitatTile(
            5, true,
            habitatType = listOf(HabitatType.FORESTS), wildLifeType = listOf(WildLifeType.FOX),
        ))

        assertEquals(player.name, "Jake")
        assertEquals(player.score, 10)
        assertEquals(player.natureToken, 5)
        assertEquals(player.playerType,PlayerType.LOCAL)
        //assertEquals(player.chosenToken, WildLifeToken(WildLifeType.HAWK))
        assertEquals(player.chosenTile, HabitatTile(
            5, true,
            habitatType = listOf(HabitatType.MOUNTAINS), wildLifeType = listOf(WildLifeType.HAWK),
        ))
        assertEquals(player.playerBoard.size,1)

        player.score = 20
        assertEquals(player.score, 20)

        player.natureToken = 4
        assertEquals(player.natureToken, 4)
    }

}