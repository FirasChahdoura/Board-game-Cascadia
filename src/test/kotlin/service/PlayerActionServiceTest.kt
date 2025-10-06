package service

import entity.*
import org.junit.jupiter.api.assertThrows
import kotlin.test.*

/**
 * Class PlayerActionServiceTest tests all Methods of class PlayerActionService
 */
class PlayerActionServiceTest {
    private lateinit var rootService: RootService

    /**
     * Set Up for class PlayerActionService
     */
    @BeforeTest
    fun setUp() {
        rootService = RootService()
        val playerList= mutableListOf(Player("player1",PlayerType.NETWORK),
            Player("player2",PlayerType.LOCAL), Player("player3",PlayerType.LOCAL))

        val scoringCard= listOf(ScoringCard(true,WildLifeType.BEAR), ScoringCard(false,WildLifeType.SALMON))
        rootService.gameService.startGame(playerList, scoringCard, 10)
    }

    /**
     * Tests the discardWildlife method
     */
    @Test
    fun testDiscardWildlife() {
        val game = rootService.currentGame
        val currentPlayer = game!!.playerList[game.currentPlayer]

        val wildlifeToken = WildLifeToken(WildLifeType.HAWK)
        currentPlayer.chosenToken = wildlifeToken

        rootService.playerActionService.discardWildlife()

        assertEquals(null, currentPlayer.chosenToken)
        assertTrue(game.wildLifeTokenList.contains(wildlifeToken))
    }

    /**
     * Tests the useNature method
     * */
    @Test
    fun testUseNature() {
        val game = rootService.currentGame
        val currentPlayer = game!!.playerList[game.currentPlayer]
        currentPlayer.natureToken = 1

        rootService.playerActionService.useNature()

        assertEquals(0, currentPlayer.natureToken)
        assertEquals(26, game.remainingNatureTokens)
    }

    /**
     * Tests the rotateTile method
     * */
    @Test
    fun testRotateTile() {
        val game = rootService.currentGame
        val currentPlayer = game!!.playerList[game.currentPlayer]

        val habitatTile = HabitatTile(
            5, false, listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.FOX)
        )

        habitatTile.rotation = 0
        currentPlayer.chosenTile = habitatTile

        rootService.playerActionService.rotateTile(1)

        assertEquals(1, habitatTile.rotation)

        rootService.playerActionService.rotateTile(-1)

        assertEquals(0, habitatTile.rotation)

        val exception = assertFailsWith<IllegalArgumentException> {
            rootService.playerActionService.rotateTile(2)
        }
        assertEquals("No valid rotation.", exception.message)


    }


    /**Test the startTurn method*/
    @Test
    fun startTurnTest(){
        val currentGame = rootService.currentGame
        assertNotNull(currentGame)

        currentGame.gameState.actionOne=true
        currentGame.gameState.overpopulationOfThree=true
        currentGame.gameState.hasSwapped = true

        rootService.playerActionService.startTurn()

        assertFalse { currentGame.gameState.hasSwapped}
        if(!currentGame.gameState.overpopulationOfThree) {
            assertFalse { currentGame.gameState.overpopulationOfThree }
        }else{
            assertTrue { currentGame.gameState.overpopulationOfThree }
        }
        assertFalse { currentGame.gameState.actionOne }
    }

    /** Test playHabitat method*/
    @Test
    fun playHabitatTest(){
        val currentGame = rootService.currentGame
        assertNotNull(currentGame)

        val currentPlayer=currentGame.currentPlayer
        //give the player a tile
        currentGame.playerList[currentPlayer].chosenTile= HabitatTile(1234, false,
            listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.FOX))
        //play tile
        rootService.playerActionService.playHabitat(Pair(0,2))
        assertTrue { currentGame.playerList[currentPlayer].playerBoard.last().id==1234}
        assertEquals(Pair(0,2),currentGame.playerList[currentPlayer].playerBoard.last().coordinate)
    }

    /**test Habitat method with invalid placement*/
    @Test
    fun playInvalidHabitatTest(){
        val currentGame = rootService.currentGame
        assertNotNull(currentGame)

        val currentPlayer=currentGame.currentPlayer
        //give the player a tile
        currentGame.playerList[currentPlayer].chosenTile= HabitatTile(1234, false,
            listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.FOX))

        val exception =
            assertThrows<IllegalArgumentException> { rootService.playerActionService.playHabitat(Pair(600,-50)) }
        assertEquals("You cannot place this tile here. Please choose a valid spot.",exception.message)
    }

    /**test handleOverpopulationOfThree method*/
    @Test
    fun handleOverpopulationOfThreeTest(){
        val currentGame = rootService.currentGame
        assertNotNull(currentGame)

        currentGame.gameState.overpopulationOfThree=true
        //trigger an overPopulation of three situation
        currentGame.availableTokens[0]=WildLifeToken(WildLifeType.FOX)
        currentGame.availableTokens[1]=WildLifeToken(WildLifeType.FOX)
        currentGame.availableTokens[2]=WildLifeToken(WildLifeType.FOX)
        currentGame.availableTokens[3]=WildLifeToken(WildLifeType.SALMON)
        //replace the tokens in wildLifeTokenList in order to know which tokens are going to be drawn
        currentGame.wildLifeTokenList.clear()
        currentGame.wildLifeTokenList.add(WildLifeToken(WildLifeType.SALMON))
        currentGame.wildLifeTokenList.add(WildLifeToken(WildLifeType.BEAR))
        currentGame.wildLifeTokenList.add(WildLifeToken(WildLifeType.BEAR))

        rootService.playerActionService.handleOverpopulationOfThree()
        var countSalmon=0
        var countBear=0
        for (i in currentGame.availableTokens){
            if (i?.wildLifeType==WildLifeType.SALMON){countSalmon++}
            else if (i?.wildLifeType==WildLifeType.BEAR){countBear++}
        }

        assertTrue{countBear==2}
        assertTrue{countSalmon==2}
        assertTrue{currentGame.gameState.hasSwapped}
        currentGame.availableTokens[0]=WildLifeToken(WildLifeType.FOX)
        currentGame.availableTokens[1]=WildLifeToken(WildLifeType.FOX)
        currentGame.availableTokens[2]=WildLifeToken(WildLifeType.SALMON)
        currentGame.availableTokens[3]=WildLifeToken(WildLifeType.FOX)
        currentGame.gameState.hasSwapped = false
        rootService.playerActionService.handleOverpopulationOfThree()
        currentGame.availableTokens[0]=WildLifeToken(WildLifeType.FOX)
        currentGame.availableTokens[1]=WildLifeToken(WildLifeType.SALMON)
        currentGame.availableTokens[2]=WildLifeToken(WildLifeType.FOX)
        currentGame.availableTokens[3]=WildLifeToken(WildLifeType.FOX)
        currentGame.gameState.hasSwapped = false
        rootService.playerActionService.handleOverpopulationOfThree()
        currentGame.availableTokens[0]=WildLifeToken(WildLifeType.SALMON)
        currentGame.availableTokens[1]=WildLifeToken(WildLifeType.FOX)
        currentGame.availableTokens[2]=WildLifeToken(WildLifeType.FOX)
        currentGame.availableTokens[3]=WildLifeToken(WildLifeType.FOX)
        currentGame.gameState.hasSwapped = false
        rootService.playerActionService.handleOverpopulationOfThree()
    }

    /**test handleOverpopulationOfThree with player has swapped*/
    @Test
    fun handleOverPopulationOfThreeHasSwappedTest(){
        val currentGame = rootService.currentGame
        assertNotNull(currentGame)

        currentGame.gameState.hasSwapped=true
        val exception =
            assertThrows<IllegalStateException> { rootService.playerActionService.handleOverpopulationOfThree() }
        assertEquals("You have already swapped tokens this turn. You cannot perform another swap.",
            exception.message)
    }

    /**test handleOverpopulationOfThree with an invalid overpopulationOfThree situation*/
    @Test
    fun handleOverPopulationOfThreeInvalidSituationTest(){
        val currentGame = rootService.currentGame
        assertNotNull(currentGame)

        assertThrows<IllegalStateException> {
            rootService.playerActionService.handleOverpopulationOfThree()
        }
    }

    /**
     * Test valid playWildlife
     */
    @Test
    fun playWildlifeTest() {
        val currentGame = rootService.currentGame
        assertNotNull(currentGame)
        val currentPlayer = currentGame.playerList[currentGame.currentPlayer]

        // no token chosen
        rootService.playerActionService.playWildlife(Pair(1, 1))

        // invalid coordinate
        currentPlayer.chosenToken = WildLifeToken(WildLifeType.FOX)
        assertThrows<IllegalStateException> {
            rootService.playerActionService.playWildlife(Pair(2, 2))
        }

        // invalid token placement
        val habitatTile = HabitatTile(1, false, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.BEAR))
        habitatTile.coordinate = Pair(1, 1)
        currentPlayer.playerBoard.add(habitatTile)
        assertThrows<IllegalArgumentException> {
            rootService.playerActionService.playWildlife(Pair(1, 1))
        }

        // successful placement with keystone
        val keystoneTile = HabitatTile(2, true, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.FOX))
        keystoneTile.coordinate = Pair(2, 2)
        currentPlayer.playerBoard.add(keystoneTile)
        currentGame.remainingNatureTokens = 1
        currentPlayer.chosenToken = WildLifeToken(WildLifeType.FOX)

        rootService.playerActionService.playWildlife(Pair(2, 2))

        assertEquals(WildLifeType.FOX, keystoneTile.containedToken)
        assertNull(currentPlayer.chosenToken)
        assertEquals(1, currentPlayer.natureToken)
        assertEquals(0, currentGame.remainingNatureTokens)

    }

    /**
     * Test invalid playWildlife
     */
    @Test
    fun playInvalidWildlifeTest() {
        val currentGame = rootService.currentGame
        assertNotNull(currentGame)

        val currentPlayer = currentGame.playerList[currentGame.currentPlayer]

        // Assign a WildLifeToken to the player
        val wildlifeToken = WildLifeToken(WildLifeType.FOX)
        currentPlayer.chosenToken = wildlifeToken

        // Test invalid coordinate where no HabitatTile exists
        val exception = assertThrows<IllegalStateException> {
            rootService.playerActionService.playWildlife(Pair(2, 2))
        }
        assertEquals("No HabitatTile found at this coordinate.", exception.message)
    }

    /**
     * Test pickCombo
     */
    @Test
    fun testPickCombo() {

        // initialize game
        val game = rootService.currentGame
        assertNotNull(game)
        val currentPlayer = game.playerList[game.currentPlayer]

        // test tokenIndex == -1
        val invalidWildLifeToken = WildLifeToken(WildLifeType.BEAR)
        val invalidHabitatTile = HabitatTile(1, false, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.BEAR))
        assertThrows<IllegalArgumentException> {
            rootService.playerActionService.pickCombo(invalidWildLifeToken, invalidHabitatTile)
        }

        // test tokenIndex != tileIndex
        val wildLifeFromIndex0 = game.availableTokens[0]
        val habitatFromIndex1 = game.availableTiles[1]
        checkNotNull(wildLifeFromIndex0)
        checkNotNull(habitatFromIndex1)
        assertThrows<IllegalArgumentException> {
            rootService.playerActionService.pickCombo(wildLifeFromIndex0, habitatFromIndex1)
        }

        // valid combination when actionOne is false
        val wildLife = game.availableTokens[0]
        val habitat = game.availableTiles[0]
        checkNotNull(wildLife)
        checkNotNull(habitat)

        rootService.playerActionService.pickCombo(wildLife, habitat)

        assertEquals(wildLife, currentPlayer.chosenToken)
        assertEquals(habitat, currentPlayer.chosenTile)
        assertNull(game.availableTokens[0])
        assertNull(game.availableTiles[0])

        // invalid combination when actionOne is false
        val invalidWildLife = WildLifeToken(WildLifeType.BEAR)
        val invalidHabitat = HabitatTile(1, false, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.BEAR))

        assertThrows<IllegalArgumentException> {
            rootService.playerActionService.pickCombo(invalidWildLife, invalidHabitat)
        }

        // any combination is valid when actionOne is true
        game.gameState.actionOne = true
        val anyWildLife = WildLifeToken(WildLifeType.FOX)
        val anyHabitat = HabitatTile(2, false, listOf(HabitatType.FORESTS), listOf(WildLifeType.FOX))

        game.availableTiles[0] = (anyHabitat)
        game.availableTokens[2] = (anyWildLife)
        rootService.playerActionService.pickCombo(anyWildLife, anyHabitat)

        assertEquals(anyWildLife, currentPlayer.chosenToken)
        assertEquals(anyHabitat, currentPlayer.chosenTile)
    }
}