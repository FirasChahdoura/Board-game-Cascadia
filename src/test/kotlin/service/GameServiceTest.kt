package service
import entity.*
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import kotlin.test.*


/** Class that is responsible for the testing of the [GameService]*/
class GameServiceTest {
    private lateinit var rootService: RootService
    private lateinit var gameService: GameService
    private lateinit var tileAndTokenService: TileAndTokenService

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
    }

    /**
     * A function that tests the methode checkForOverpopulation().
     */
    @Test
    fun testCheckForOverpopulation()
    {
        val game = rootService.currentGame
        assertNotNull(game)

        // Create Test-Tokens (four of a kind)
        val testToken = WildLifeToken(WildLifeType.BEAR)
        val testToken2 = WildLifeToken(WildLifeType.BEAR)
        val testToken3 = WildLifeToken(WildLifeType.BEAR)
        val testToken4 = WildLifeToken(WildLifeType.BEAR)

        // Create Bag-Tokens (three of a kind)
        val bagToken = WildLifeToken(WildLifeType.FOX)
        val bagToken2 = WildLifeToken(WildLifeType.BEAR)
        val bagToken3 = WildLifeToken(WildLifeType.BEAR)
        val bagToken4 = WildLifeToken(WildLifeType.BEAR)

        // fill CascadiaGame lists
        // maybe will be changed to array
        val testList = listOf(testToken, testToken2, testToken3, testToken4)
        game.availableTokens[0] = testList[0]
        game.availableTokens[1] = testList[1]
        game.availableTokens[2] = testList[2]
        game.availableTokens[3] = testList[3]
        game.wildLifeTokenList.addAll(listOf(bagToken, bagToken2, bagToken3, bagToken4))

        gameService.checkForOverpopulation()
        assertTrue(game.gameState.overpopulationOfThree)

        // set bool to false
        game.gameState.overpopulationOfThree = false

        // make sure that there are no four- or three of a kind pairs of WildLifeTokens
        game.availableTokens[0] = (WildLifeToken(WildLifeType.HAWK))

        gameService.checkForOverpopulation()
        assertFalse(game.gameState.overpopulationOfThree)
        // check if List is unchanged
        assertEquals(game.availableTokens.first()?.wildLifeType, WildLifeType.HAWK)

        game.availableTokens[0] = testToken
        game.availableTokens[1] = testToken2
        game.availableTokens[2] = testToken3
        game.availableTokens[3] = testToken4

        game.wildLifeTokenList.clear()

        // endGame() gets called
        gameService.checkForOverpopulation()

        rootService.currentGame = null
        assertThrows<IllegalStateException>{  gameService.checkForOverpopulation()}
    }


    /**
     * A function that tests the methode executeActionOne().
     */
    @Test
    fun testExecuteActionOne()
    {
        val game = rootService.currentGame
        checkNotNull(game)

        assertDoesNotThrow {  gameService.executeActionOne()}
        assertTrue(game.gameState.actionOne)
        rootService.currentGame = null
        assertThrows<IllegalStateException>{  gameService.executeActionOne()}
    }

    /**
     * A function that tests the methode executeActionTwo().
     */
    @Test
    fun testExecuteActionTwo()
    {
        val game = rootService.currentGame
        checkNotNull(game)

        // Create Test-Tokens
        val testToken = WildLifeToken(WildLifeType.BEAR)
        val testToken2 = WildLifeToken(WildLifeType.BEAR)
        val testToken3 = WildLifeToken(WildLifeType.HAWK)
        val testToken4 = WildLifeToken(WildLifeType.FOX)

        // Create Bag-Tokens
        val bagToken = WildLifeToken(WildLifeType.BEAR)
        val bagToken2 = WildLifeToken(WildLifeType.BEAR)
        val bagToken3 = WildLifeToken(WildLifeType.BEAR)
        val bagToken4 = WildLifeToken(WildLifeType.FOX)

        // fill CascadiaGame lists
        val testList = listOf(testToken, testToken2, testToken3, testToken4)
        game.availableTokens[0] = testList[0]
        game.availableTokens[1] = testList[1]
        game.availableTokens[2] = testList[2]
        game.availableTokens[3] = testList[3]
        game.wildLifeTokenList.addAll(listOf(bagToken, bagToken2, bagToken3, bagToken4))

        gameService.executeActionTwo(listOf(1,2))
        //assertEquals(game.availableTokens[2].wildLifeType,WildLifeType.BEAR)

        rootService.currentGame = null
        assertThrows<IllegalStateException>{  gameService.executeActionTwo(listOf(1,2))}
    }

    /**
     * A function that tests the methode startGame().
     */
    @Test
    fun testStartGame()
    {
        val testPlayer1 = Player("Test1", PlayerType.LOCAL)
        val testPlayer2 = Player("Test2", PlayerType.LOCAL)
        val testScoringBear = ScoringCard(true, WildLifeType.BEAR)
        val testScoringHawk = ScoringCard(true, WildLifeType.HAWK)
        val testScoringFox = ScoringCard(false, WildLifeType.FOX)
        val testScoringElk = ScoringCard(true, WildLifeType.ELK)
        val testScoringSalmon = ScoringCard(true, WildLifeType.SALMON)

        val scoringCardList = listOf(testScoringSalmon,testScoringElk,
            testScoringBear,testScoringFox, testScoringHawk)

        gameService.startGame(mutableListOf(testPlayer1,testPlayer2),scoringCardList, 1)

        val game = rootService.currentGame
        checkNotNull(game)

        // check if all scoring cards are set
        assertEquals(game.wildLifeScoring.size,5)
        // check if the playerBoard is initialized correctly
        assertEquals(game.playerList[0].playerBoard.size,3)
        assertEquals(game.playerList[1].playerBoard.size,3)
        // check id coordinates are set properly
        assertEquals(game.playerList[0].playerBoard[0].coordinate, Pair(0,0))
        assertEquals(game.playerList[0].playerBoard[1].coordinate, Pair(0,1))
        assertEquals(game.playerList[0].playerBoard[2].coordinate, Pair(-1,1))
        // check if tile id´s are different
        assertNotEquals(game.playerList[0].playerBoard[0].id, game.playerList[1].playerBoard[0].id )


    }

    /**
     * A function that tests the methode endTurn().
     */
    @Test
    fun testEndTurn()
    {
        val game = rootService.currentGame
        checkNotNull(game)

        val testToken = WildLifeToken(WildLifeType.BEAR)
        val testToken2 = null
        val testToken3 = WildLifeToken(WildLifeType.HAWK)
        val testToken4 = WildLifeToken(WildLifeType.FOX)

        val testTile = HabitatTile(1, true, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.HAWK))
        val testTile2 = HabitatTile(2, true, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.HAWK))
        val testTile3 = HabitatTile(3, true, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.HAWK))
        val testTile4 = HabitatTile(4, true, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.HAWK))


        val bagToken = WildLifeToken(WildLifeType.SALMON)

        val testList = listOf(testToken, testToken2, testToken3, testToken4)
        game.availableTokens[0] = testList[0]
        game.availableTokens[1] = testList[1]
        game.availableTokens[2] = testList[2]
        game.availableTokens[3] = testList[3]

        game.wildLifeTokenList.add(bagToken)
        game.habitatTileList.addAll(listOf(testTile, testTile2, testTile3, testTile4))

        gameService.endTurn()

        assertEquals(game.availableTokens[1]?.wildLifeType, WildLifeType.SALMON)
        assertNotNull(game.availableTiles[0])

        game.playerList[1].chosenToken = WildLifeToken(WildLifeType.HAWK)
        gameService.endTurn()

        game.gameState.overpopulationTokens.add(WildLifeToken(WildLifeType.HAWK))

        game.playerList[1].chosenToken = null
        gameService.endTurn()

        assertEquals(game.currentPlayer, 0)
        assertTrue(game.gameState.overpopulationTokens.isEmpty())


        rootService.currentGame = null
        assertThrows<IllegalStateException>{  gameService.endTurn()}
    }

    /**
     * A function that tests the methode endGame().
     */
    @Suppress("LongMethod")
    @Test
    fun testEndGame(){
        val game = rootService.currentGame
        checkNotNull(game)


        val testTile1Player1 =  HabitatTile(1, false,
        listOf(HabitatType.FORESTS,HabitatType.FORESTS,HabitatType.FORESTS,
            HabitatType.FORESTS,HabitatType.FORESTS,HabitatType.FORESTS,
        ),
        listOf(WildLifeType.FOX))
        testTile1Player1.coordinate = Pair(0,0)
        val testTile2Player1 =  HabitatTile(2, false,
            listOf(HabitatType.FORESTS,HabitatType.FORESTS,HabitatType.FORESTS,
                HabitatType.FORESTS,HabitatType.FORESTS,HabitatType.FORESTS,
            ),
            listOf(WildLifeType.FOX))
        testTile2Player1.coordinate = Pair(-1,0)
        game.playerList[0].playerBoard.addAll(listOf(testTile1Player1,testTile2Player1))


        val testTile1Player2 =  HabitatTile(3, false,
            listOf(HabitatType.FORESTS,HabitatType.FORESTS,HabitatType.FORESTS,
                HabitatType.FORESTS,HabitatType.FORESTS,HabitatType.FORESTS,
            ),
            listOf(WildLifeType.FOX))
        testTile1Player2.coordinate = Pair(-1,0)
        game.playerList[1].playerBoard.add(testTile1Player2)

        val scoringCards = mutableListOf<ScoringCard>()
        val scoringCardBear = ScoringCard(true,WildLifeType.BEAR)
        val scoringCardElk = ScoringCard(true,WildLifeType.ELK)
        val scoringCardSalmon = ScoringCard(true,WildLifeType.SALMON)
        val scoringCardHawk = ScoringCard(true,WildLifeType.HAWK)
        val scoringCardFox = ScoringCard(true,WildLifeType.FOX)

        scoringCards.addAll(listOf(scoringCardBear,scoringCardElk,scoringCardSalmon
            ,scoringCardHawk,scoringCardFox))

        game.wildLifeScoring.clear()
        game.wildLifeScoring.addAll(scoringCards)

        rootService.gameService.endGame()
        // 2 points for Forest ,4 points for tie on others, 2 points for biggest bonus
        assertEquals(game.playerList[0].score,8)
        // 1 point for Forest, 4 point for tie on others, 1 point for second-biggest forest
        assertEquals(game.playerList[1].score,6)

        game.playerList[0].score = 0
        game.playerList[1].score = 0

        val player3 = (Player("test",PlayerType.LOCAL))
        val scoringCardBearB = ScoringCard(false,WildLifeType.BEAR)
        val scoringCardElkB = ScoringCard(false,WildLifeType.ELK)
        val scoringCardSalmonB = ScoringCard(false,WildLifeType.SALMON)
        val scoringCardHawkB = ScoringCard(false,WildLifeType.HAWK)
        val scoringCardFoxB = ScoringCard(false,WildLifeType.FOX)

        game.wildLifeScoring.clear()
        game.wildLifeScoring.addAll(listOf(scoringCardBearB,scoringCardElkB,scoringCardSalmonB
            ,scoringCardHawkB,scoringCardFoxB))

        val testTile1Player3 =  HabitatTile(1, false,
            listOf(HabitatType.FORESTS,HabitatType.FORESTS,HabitatType.FORESTS,
                HabitatType.FORESTS,HabitatType.FORESTS,HabitatType.FORESTS,
            ),
            listOf(WildLifeType.FOX))
        testTile1Player3.coordinate = Pair(0,0)
        player3.playerBoard.add(testTile1Player3)
        game.playerList.add(player3)

        rootService.gameService.endGame()
        // 2 points for Forest ,4 points for tie on others, 3 points for biggest bonus
        assertEquals(game.playerList[0].score,9)
        // no points for second in Forest
        assertEquals(game.playerList[1].score,5)

        game.playerList[0].score = 0
        game.playerList[1].score = 0
        game.playerList[2].score = 0

        val testTile2Player3 =  HabitatTile(2, false,
            listOf(HabitatType.FORESTS,HabitatType.FORESTS,HabitatType.FORESTS,
            HabitatType.FORESTS,HabitatType.FORESTS,HabitatType.FORESTS,
        ),
            listOf(WildLifeType.FOX))

        testTile2Player3.coordinate = Pair(0,1)
        player3.playerBoard.add(testTile2Player3)
        rootService.gameService.endGame()

        // 2 points for Forest , 4 points for tie on others, 2 points for tie on Forest with player3
        assertEquals(game.playerList[0].score,8)
        // 1 point for Forest, 4 points for tie on others, 0 points for second-biggest Forest
        assertEquals(game.playerList[1].score,5)
        // 2 points for Forest , 4 points for tie on others, 2 points for tie on Forest with player1
        assertEquals(game.playerList[2].score,8)


        rootService.currentGame = null
        assertThrows<IllegalStateException>{  gameService.endGame()}
    }
}