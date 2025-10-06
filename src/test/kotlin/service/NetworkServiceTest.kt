package service


import edu.udo.cs.sopra.ntf.entity.Animal
import entity.*
import java.util.*
import kotlin.test.*
import edu.udo.cs.sopra.ntf.messages.*
import tools.aqua.bgw.net.common.notification.PlayerJoinedNotification
import tools.aqua.bgw.net.common.response.CreateGameResponse
import tools.aqua.bgw.net.common.response.CreateGameResponseStatus
import tools.aqua.bgw.net.common.response.JoinGameResponse
import tools.aqua.bgw.net.common.response.JoinGameResponseStatus
import java.lang.IndexOutOfBoundsException


/**
 * Class that provides tests for the [NetworkService]. It will connect to the
 * SoPra server (twice) and actually send messages through that server. This
 * might fail if the server is offline or [NETWORK_SECRET] is outdated.
 */
class NetworkServiceTest {

    private lateinit var rootServiceHost: RootService
    private lateinit var rootServiceGuest: RootService

    companion object {
        const val NETWORK_SECRET = "cascadia24d"
    }
    /**
     * Initialize both connections and start the game, so that the players of both games
     * (represented by [rootServiceHost] and [rootServiceGuest]) are in their turns.
     */
    private fun initConnections() {
        rootServiceHost = RootService()
        rootServiceGuest = RootService()

        val sessionID = UUID.randomUUID().toString().substring(0, 8)
        rootServiceHost.networkService.hostGame(NETWORK_SECRET, "Test Host", sessionID)
        rootServiceHost.waitForState(ConnectionState.WAITING_FOR_GUEST)
        //val sessionID = rootServiceHost.networkService.client?.sessionID
        assertNotNull(sessionID)

        rootServiceGuest.networkService.joinGame(NETWORK_SECRET, "Test Guest", sessionID, PlayerType.LOCAL)
        //rootServiceGuest.waitForState(ConnectionState.PLAYING_MY_TURN)

        val hostClient = rootServiceHost.networkService.client
        val guestClient = rootServiceGuest.networkService.client

        checkNotNull(hostClient)
        checkNotNull(guestClient)
        //guestClient.sessionID = hostClient.sessionID
        val newPlayerList = mutableListOf(Player(hostClient.playerName, PlayerType.LOCAL),
            Player(guestClient.playerName, PlayerType.NETWORK)
        )

        val newScoring = mutableListOf(
            ScoringCard(true, WildLifeType.FOX),
            ScoringCard(true, WildLifeType.SALMON),
            ScoringCard(true, WildLifeType.ELK),
            ScoringCard(true, WildLifeType.HAWK),
            ScoringCard(false, WildLifeType.BEAR)
        )

        rootServiceGuest.waitForState(ConnectionState.WAITING_FOR_INIT)
        rootServiceHost.networkService.startNewHostedGame(newPlayerList, newScoring, 0)


        val hostGame = rootServiceHost.currentGame
        checkNotNull(hostGame)

        if(hostClient.playerName == hostGame.playerList[0].name) {
            rootServiceGuest.waitForState(ConnectionState.WAITING_FOR_OPPONENT)
        }else rootServiceGuest.waitForState(ConnectionState.PLAYING_MY_TURN)

        hostGame.gameState.isNetworkGame = true
    }

    /**
     * Test that the habitatTileList, playerList, gameRules, starterTiles and wildlifeTokenList are the same, for both
     * host and guest after sending and receiving a [GameInitMessage].
     */
    @Test
    fun testHostAndJoinGame() {
        initConnections()


        val currentGameHost = rootServiceHost.currentGame
        checkNotNull(currentGameHost)

        if(currentGameHost.playerList[currentGameHost.currentPlayer].name ==
            rootServiceHost.networkService.client?.playerName
        )
        {
            assertEquals(rootServiceHost.networkService.connectionState, ConnectionState.PLAYING_MY_TURN)
            rootServiceGuest.waitForState(ConnectionState.WAITING_FOR_OPPONENT)
            assertEquals(ConnectionState.WAITING_FOR_OPPONENT, rootServiceGuest.networkService.connectionState)
        }else {
            assertEquals(rootServiceGuest.networkService.connectionState, ConnectionState.PLAYING_MY_TURN)
            assertEquals(ConnectionState.WAITING_FOR_OPPONENT, rootServiceHost.networkService.connectionState)
        }
        val hostGame = rootServiceHost.currentGame
        val guestGame = rootServiceGuest.currentGame

        assertNotNull(hostGame)
        assertNotNull(guestGame)

        assertEquals(hostGame.playerList[0].playerBoard, guestGame.playerList[0].playerBoard)

        val guestGames = mutableListOf(guestGame)
        assertPlayerWildlifeTokenListEqual(hostGame, guestGames)

        assertTileListEquals(hostGame, guestGames)

        assertAvailableEquals(hostGame, guestGames)

        for(i in 0 until hostGame.playerList.size){
            assert(hostGame.playerList[i].name == guestGame.playerList[i].name)
        }

        assertEquals(hostGame.playerList[0].playerBoard, guestGame.playerList[0].playerBoard)
        assertEquals(hostGame.wildLifeScoring, guestGame.wildLifeScoring)

        //rootServiceGuest.networkService.startNewJoinedGame(GameInitMessage(listOf(10, 3, 4, 6, 7, 2), listOf("A", "B"),
        //  mapOf(Animal.BEAR, ScoringCards), listOf(1, 2, 3, 4, 5), listOf(Animal.FOX)))
    }

    /**
     * Test that the wildlifeTokenList are equal after sending and receiving a [ResolveOverpopulationMessage]
     */
    @Test
    fun testResolveOverpopulationMessage(){
        initConnections()

        val hostGame = rootServiceHost.currentGame
        val guestGame = rootServiceGuest.currentGame
        checkNotNull(hostGame)
        checkNotNull(guestGame)

        rootServiceGuest.networkService.updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)

        for(i in 0..1){
            hostGame.wildLifeTokenList.add(WildLifeToken(WildLifeType.ELK))
            hostGame.wildLifeTokenList.add(WildLifeToken(WildLifeType.SALMON))
            guestGame.wildLifeTokenList.add(WildLifeToken(WildLifeType.ELK))
            guestGame.wildLifeTokenList.add(WildLifeToken(WildLifeType.SALMON))
        }

        for(i in 0..3) {
            hostGame.availableTokens[i] = WildLifeToken(WildLifeType.BEAR)
            guestGame.availableTokens[i] = WildLifeToken(WildLifeType.BEAR)
        }

        rootServiceHost.networkService.sendResolveOverpopulationMessage()
        for(i in 0..3){
            hostGame.availableTokens[i] = hostGame.wildLifeTokenList.removeLast()
        }

        Thread.sleep(100)

        rootServiceGuest.waitForState(ConnectionState.SWAPPING_WILDLIFE_TOKEN)

        val guestGames = mutableListOf(guestGame)
        assertAvailableEquals(hostGame, guestGames)
        assertPlayerWildlifeTokenListEqual(hostGame, guestGames)

        for(i in 0..2) {
            hostGame.availableTokens[i] = WildLifeToken(WildLifeType.BEAR)
            guestGame.availableTokens[i] = WildLifeToken(WildLifeType.BEAR)
        }
        hostGame.availableTokens[3] = WildLifeToken(WildLifeType.FOX)
        guestGame.availableTokens[3] = WildLifeToken(WildLifeType.FOX)

        hostGame.wildLifeTokenList.add(WildLifeToken(WildLifeType.ELK))
        hostGame.wildLifeTokenList.add(WildLifeToken(WildLifeType.SALMON))
        hostGame.wildLifeTokenList.add(WildLifeToken(WildLifeType.HAWK))

        guestGame.wildLifeTokenList.add(WildLifeToken(WildLifeType.ELK))
        guestGame.wildLifeTokenList.add(WildLifeToken(WildLifeType.SALMON))
        guestGame.wildLifeTokenList.add(WildLifeToken(WildLifeType.HAWK))

        rootServiceHost.networkService.sendResolveOverpopulationMessage()
        for(i in 0 .. 2){
            hostGame.availableTokens[i] = hostGame.wildLifeTokenList.removeLast()
        }
        Thread.sleep(100)
        assertAvailableEquals(hostGame, guestGames)
        assertPlayerWildlifeTokenListEqual(hostGame, guestGames)
    }

    /**
     * Test that the available tokens/tiles, wildlifeTokenList are equal after sending and receiving a
     * [SwappedWithNatureTokenMessage].
     */
    @Test
    fun testSwappedWithNatureTokenMessage(){
        initConnections()

        val hostGame = rootServiceHost.currentGame
        val guestGame = rootServiceGuest.currentGame
        checkNotNull(hostGame)
        checkNotNull(guestGame)

        for(i in 0..2) {
            hostGame.availableTokens[i] = WildLifeToken(WildLifeType.BEAR)
            guestGame.availableTokens[i] = WildLifeToken(WildLifeType.BEAR)
        }
        hostGame.availableTokens[3] = WildLifeToken(WildLifeType.FOX)
        guestGame.availableTokens[3] = WildLifeToken(WildLifeType.FOX)

        val toDiscard = mutableListOf(0, 1, 2)

        rootServiceHost.gameService.executeActionTwo(toDiscard)

        //needed for the message to be sent and received
        Thread.sleep(100)

        val guestGames = mutableListOf(guestGame)

        assertAvailableEquals(hostGame, guestGames)
        assertPlayerWildlifeTokenListEqual(hostGame, guestGames)

        //assertEquals(ConnectionState.PLAYING_MY_TURN, rootServiceHost.networkService.connectionState)
        //assertEquals(ConnectionState.WAITING_FOR_OPPONENT, rootServiceGuest.networkService.connectionState)
    }

    /**
     * Test that the wildlifeTokenList is equal after sending and receiving a [ShuffleWildlifeTokensMessage].
     */
    @Test
    fun testShuffleWildlifeTokensMessage(){
        initConnections()

        val hostGame = rootServiceHost.currentGame
        val guestGame = rootServiceGuest.currentGame
        checkNotNull(hostGame)
        checkNotNull(guestGame)

        hostGame.wildLifeTokenList.shuffle()
        rootServiceHost.networkService.updateConnectionState(ConnectionState.SWAPPING_WILDLIFE_TOKENS)
        rootServiceGuest.networkService.updateConnectionState(ConnectionState.SWAPPING_WILDLIFE_TOKEN)

        rootServiceHost.networkService.sendShuffleWildlifeTokensMessage()

        Thread.sleep(100)

        val guestGames = mutableListOf(guestGame)

        assertPlayerWildlifeTokenListEqual(hostGame, guestGames)
    }

    /**
     * Test that the placed Tile, wildlifeTokenList, habitatTileList is equal after sending and receiving a
     * [PlaceMessage].
     */
    @Test
    fun testPlaceMessage(){
        initConnections()

        val hostGame = rootServiceHost.currentGame
        val guestGame = rootServiceGuest.currentGame
        checkNotNull(hostGame)
        checkNotNull(guestGame)

        val habitatTile = HabitatTile(11, true,
            listOf(HabitatType.FORESTS, HabitatType.FORESTS,HabitatType.FORESTS, HabitatType.FORESTS,
                HabitatType.FORESTS,HabitatType.FORESTS), listOf(WildLifeType.FOX))

        hostGame.availableTiles[2] = habitatTile
        guestGame.availableTiles[2] = habitatTile
        hostGame.availableTokens[2] = WildLifeToken(WildLifeType.FOX)
        guestGame.availableTokens[2] = WildLifeToken(WildLifeType.FOX)

        hostGame.gameState.selectedTileIndex = 2
        hostGame.playerList[0].playerBoard.last().coordinate = Pair(1,0)
        hostGame.playerList[0].playerBoard.last().rotation = 1

        hostGame.gameState.selectedTokenIndex = 2
        hostGame.gameState.placedTokenCoordinate = Pair(0,0)

        rootServiceHost.networkService.updateConnectionState(ConnectionState.PLAYING_MY_TURN)

        hostGame.gameState.qCoord = 1
        hostGame.gameState.rCoord = 0
        rootServiceHost.networkService.sendPlaceMessage()

        val guestGames = mutableListOf(guestGame)

        assertPlayerWildlifeTokenListEqual(hostGame, guestGames)
        assertTileListEquals(hostGame, guestGames)
        Thread.sleep(100)
        assertEquals(habitatTile, guestGame.playerList[0].playerBoard.last())

        assertEquals(ConnectionState.PLAYING_MY_TURN, rootServiceGuest.networkService.connectionState)
    }

    /**
     * This method test a lot of cases where exceptions are thrown.
     */
    @Test
    fun testsThatFail() {
        rootServiceHost = RootService()
        rootServiceGuest = RootService()
        rootServiceHost.networkService.updateConnectionState(ConnectionState.PLAYING_MY_TURN)
        rootServiceHost.networkService.sendResolveOverpopulationMessage()
        rootServiceHost.networkService.updateConnectionState(ConnectionState.DISCONNECTED)
        rootServiceHost.networkService.hostGame("hi", "Testing", null)
        rootServiceHost.networkService.disconnect()
        rootServiceHost.networkService.joinGame(
            "xxxxxxxxxxxx", "TTes", "3125659AA57",
            PlayerType.LOCAL
        )

        rootServiceHost.networkService.disconnect()
        rootServiceHost.networkService.updateConnectionState(ConnectionState.PLAYING_MY_TURN)
        assertFailsWith<IllegalArgumentException> {
            rootServiceHost.networkService.hostGame("ih", "Test", null)
        }
        assertFailsWith<IllegalArgumentException> {
            rootServiceHost.networkService.hostGame("", "", null)
        }
        rootServiceHost.networkService.disconnect()
        assertFailsWith<IllegalArgumentException> {
            rootServiceHost.networkService.hostGame("a", "", null)
        }
        rootServiceHost.networkService.disconnect()
        rootServiceHost.networkService.hostGame("hi", "Testing", null)
        rootServiceHost.networkService.updateConnectionState(ConnectionState.PLAYING_MY_TURN)
        assertFailsWith<IllegalStateException> {
            rootServiceHost.networkService.startNewHostedGame(mutableListOf(), mutableListOf(), 0)
        }
        rootServiceHost.networkService.updateConnectionState(ConnectionState.WAITING_FOR_GUEST)
        rootServiceHost.networkService.startNewHostedGame(mutableListOf(
            Player("Test", PlayerType.NETWORK), Player("Test", PlayerType.NETWORK)),
            mutableListOf(), 0)
        rootServiceHost.networkService.disconnect()
        rootServiceHost.networkService.updateConnectionState(ConnectionState.WAITING_FOR_HOST_CONFIRMATION)
    }

    /**
     * This method test a lot of alternative routes in if cases, mostly in receive methods.
     */
    @Test
    fun receiveMethodTests(){
        initConnections()
        rootServiceGuest.networkService.updateConnectionState(ConnectionState.SWAPPING_WILDLIFE_TOKEN)
        rootServiceGuest.currentGame = null
        assertFailsWith<IllegalStateException>{rootServiceGuest.networkService.receiveResolveOverpopulationMessage()}
        rootServiceGuest.networkService.updateConnectionState(ConnectionState.CONNECTED)
        assertFailsWith<IllegalStateException>{rootServiceGuest.networkService.receiveResolveOverpopulationMessage()}
        rootServiceGuest.currentGame = CascadiaGame(mutableListOf(), 0)
        val game = rootServiceGuest.currentGame
        checkNotNull(game)
        for(i in 0..3) {
            game.availableTokens[i] = WildLifeToken(WildLifeType.FOX)
        }
        rootServiceGuest.networkService.updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
        assertFailsWith<IndexOutOfBoundsException>{rootServiceGuest.networkService.receiveResolveOverpopulationMessage()}
        game.availableTokens[2] = null
        assertFailsWith<NoSuchElementException>{rootServiceGuest.networkService.receiveResolveOverpopulationMessage()}
        game.availableTokens[2] = WildLifeToken(WildLifeType.BEAR)
        assertFailsWith<NoSuchElementException>{rootServiceGuest.networkService.receiveResolveOverpopulationMessage()}
        rootServiceHost.networkService.updateConnectionState(ConnectionState.CONNECTED)
        assertFailsWith<IllegalStateException>{rootServiceHost.networkService.sendResolveOverpopulationMessage()}
        rootServiceHost.networkService.updateConnectionState(ConnectionState.PLAYING_MY_TURN)

    }

    /**
     * Tests what happens when [NetworkService.startNewJoinedGame] is called with the wrong [ConnectionState].
     */
    @Test
    fun startNewJoinedGameFailsTest() {
        val rootServiceHost = RootService()
        val message = GameInitMessage(
            listOf(),
            listOf(),
            mapOf(),
            listOf(),
            listOf())

        assertFailsWith<IllegalStateException>{rootServiceHost.networkService.startNewJoinedGame(message)}
        rootServiceHost.networkService.updateConnectionState(ConnectionState.WAITING_FOR_INIT)
        assertFailsWith<NoSuchElementException> {rootServiceHost.networkService.startNewJoinedGame(message)  }
        val placeMessage = PlaceMessage(
            placedTile = -1,
            qcoordTile = -1,
            rcoordTile = -1,
            selectedToken = -1,
            qcoordToken = null,
            rcoordToken = null,
            usedNatureToken = false,
            tileRotation = -1,
            wildlifeTokens = emptyList())
        assertFailsWith<IllegalStateException>{rootServiceHost.networkService.receivedPlaceMessage(placeMessage)}
        rootServiceHost.networkService.updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
        rootServiceHost.currentGame = null
        assertFailsWith<IllegalStateException> {rootServiceHost.networkService.receivedPlaceMessage(placeMessage)}

    }

    /**
     * Tests if the methods in [CascadiaNetworkClient] are called with the wrong message or in the wrong
     * [ConnectionState].
     */
    @Test
    fun cascadiaNetworkClientTestFails(){
        initConnections()
        rootServiceHost.networkService.updateConnectionState(ConnectionState.PLAYING_MY_TURN)
        assertFailsWith<IllegalStateException>{rootServiceHost.networkService.client?.onCreateGameResponse(
            CreateGameResponse(Pair(CreateGameResponseStatus.SUCCESS, "")))}
        rootServiceHost.networkService.updateConnectionState(ConnectionState.WAITING_FOR_HOST_CONFIRMATION)
        assertFailsWith<IllegalStateException>{rootServiceHost.networkService.client?.onCreateGameResponse(
            CreateGameResponse(Pair(CreateGameResponseStatus.SERVER_ERROR, "")))}

        rootServiceGuest.networkService.updateConnectionState(ConnectionState.WAITING_FOR_INIT)
        rootServiceGuest.networkService.client?.onPlayerJoined(
            PlayerJoinedNotification("test", "Host"))
        rootServiceGuest.networkService.updateConnectionState(ConnectionState.PLAYING_MY_TURN)
        assertFailsWith<IllegalStateException>{rootServiceGuest.networkService.client?.onPlayerJoined(
            PlayerJoinedNotification("test", "Host"))}

        initConnections()
        assertFailsWith<IllegalStateException>{rootServiceHost.networkService.client?.onJoinGameResponse(
            JoinGameResponse(JoinGameResponseStatus.SUCCESS, "", listOf(""), ""))}
        rootServiceHost.networkService.updateConnectionState(ConnectionState.WAITING_FOR_JOIN_CONFIRMATION)
        assertFailsWith<IllegalStateException>{rootServiceHost.networkService.client?.onJoinGameResponse(
            JoinGameResponse(JoinGameResponseStatus.SERVER_ERROR, "", listOf(""), ""))}
    }

    /**
     * Tests edge cases in [NetworkService.receivedPlaceMessage] and in [NetworkService.resolveOverpopulationOfThree]
     */
    @Test
    fun receivePlaceMessageTest(){
        initConnections()
        val placeMessage = PlaceMessage(
            placedTile = 1,
            qcoordTile = 0,
            rcoordTile = 0,
            selectedToken = 2,
            qcoordToken = null,
            rcoordToken = null,
            usedNatureToken = true,
            tileRotation = 2,
            wildlifeTokens = listOf(Animal.FOX,Animal.FOX,Animal.FOX,Animal.FOX, Animal.BEAR, Animal.BEAR, Animal.BEAR,
                    Animal.FOX,Animal.FOX,Animal.FOX,Animal.FOX, Animal.BEAR, Animal.BEAR, Animal.BEAR))
        rootServiceGuest.networkService.receivedPlaceMessage(placeMessage)

        val hostGame = rootServiceHost.currentGame
        checkNotNull(hostGame)
        hostGame.habitatTileList.removeAll { true }
        rootServiceHost.networkService.updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
        rootServiceHost.networkService.receivedPlaceMessage(placeMessage)

        val guestGame = rootServiceGuest.currentGame
        checkNotNull(guestGame)
        for(i in 0..3){
            guestGame.availableTokens[i] = WildLifeToken(WildLifeType.FOX)
        }
        guestGame.availableTokens[3] = WildLifeToken(WildLifeType.HAWK)
        rootServiceGuest.networkService.updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
        rootServiceGuest.networkService.receiveResolveOverpopulationMessage()
        for(i in 0..3){
            guestGame.availableTokens[i] = WildLifeToken(WildLifeType.FOX)
        }
        guestGame.availableTokens[1] = WildLifeToken(WildLifeType.HAWK)
        rootServiceGuest.networkService.receiveResolveOverpopulationMessage()
        for(i in 0..3){
            guestGame.availableTokens[i] = WildLifeToken(WildLifeType.FOX)
        }
        guestGame.availableTokens[2] = WildLifeToken(WildLifeType.HAWK)
        rootServiceGuest.networkService.receiveResolveOverpopulationMessage()
        for(i in 0..3){
            guestGame.availableTokens[i] = WildLifeToken(WildLifeType.FOX)
        }
        guestGame.availableTokens[0] = WildLifeToken(WildLifeType.HAWK)
        rootServiceGuest.networkService.receiveResolveOverpopulationMessage()
    }

    /**
     * Assert that all WildlifeTokenList are equal.
     */
    private fun assertPlayerWildlifeTokenListEqual(hostGame: CascadiaGame, guestGames: List<CascadiaGame>){
        val hostWildlifeList = hostGame.wildLifeTokenList
        val guest1WildlifeList = guestGames.first().wildLifeTokenList
        for(i in hostWildlifeList.indices){
            assertEquals(hostWildlifeList[i]?.wildLifeType, guest1WildlifeList[i]?.wildLifeType)
        }
        if(guestGames.size > 1){
            val guest2WildlifeList = guestGames[1].wildLifeTokenList
            for(i in hostWildlifeList.indices){
                assertEquals(hostWildlifeList[i]?.wildLifeType, guest2WildlifeList[i]?.wildLifeType)
            }
            if(guestGames.size == 3){
                val guest3WildlifeList = guestGames[2].wildLifeTokenList
                for(i in hostWildlifeList.indices){
                    assertEquals(hostWildlifeList[i]?.wildLifeType, guest3WildlifeList[i]?.wildLifeType)
                }
            }
        }
    }

    /**
     * Assert that all habitatTileList are equal.
     */
    private fun assertTileListEquals(hostGame: CascadiaGame, guestGames: List<CascadiaGame>){
        val hostTileList = hostGame.habitatTileList
        val guest1TileList = guestGames[0].habitatTileList
        assertEquals(hostTileList.size, guest1TileList.size)
        assertEquals(hostTileList, guest1TileList)
        if(guestGames.size > 1){
            val guest2TileList = guestGames[1].habitatTileList
            assertEquals(hostTileList, guest2TileList)
            if(guestGames.size == 3){
                val guest3TileList = guestGames[2].habitatTileList
                assertEquals(hostTileList, guest3TileList)
            }
        }
    }

    /**
     * Asserts that all available Tiles and Token Lists are equal.
     */
    private fun assertAvailableEquals(hostGame: CascadiaGame, guestGames: List<CascadiaGame>){
        val hostAvailableTiles = hostGame.availableTiles
        val hostAvailableToken = hostGame.availableTokens
        val guest1AvailableTiles = hostGame.availableTiles
        val guest1AvailableToken = guestGames[0].availableTokens


        assertEquals(hostAvailableTiles, guest1AvailableTiles)

        for(i in hostAvailableToken.indices){
            assertEquals(hostAvailableToken[i]?.wildLifeType, guest1AvailableToken[i]?.wildLifeType)
        }

        if(guestGames.size > 1){
            val guest2AvailableTileList = guestGames[1].availableTiles
            val guest2AvailableTokenList = guestGames[1].availableTokens
            assertEquals(hostAvailableTiles, guest2AvailableTileList)
            for(i in hostAvailableToken.indices){
                assertEquals(hostAvailableToken[i]?.wildLifeType, guest2AvailableTokenList[i]?.wildLifeType)
            }
            if(guestGames.size == 3){
                val guest3AvailableTileList = guestGames[2].availableTiles
                val guest3AvailableTokenList = guestGames[2].availableTokens
                assertEquals(hostAvailableTiles, guest3AvailableTileList)
                for(i in hostAvailableToken.indices){
                    assertEquals(hostAvailableToken[i]?.wildLifeType, guest3AvailableTokenList[i]?.wildLifeType)
                }
            }
        }
    }

    /**
     * Test disconnecting after starting the game. State expected to be [ConnectionState.DISCONNECTED]
     * afterward and the [NetworkService.client]s must be null.
     */
    @Test
    fun testDisconnect() {
        initConnections()

        rootServiceHost.networkService.disconnect()
        rootServiceGuest.networkService.disconnect()

        rootServiceHost.waitForState(ConnectionState.DISCONNECTED)
        rootServiceGuest.waitForState(ConnectionState.DISCONNECTED)

        assertNull(rootServiceHost.networkService.client)
        assertNull(rootServiceGuest.networkService.client)
    }

    /**
     * busy waiting for the game represented by this [RootService] to reach the desired network [state].
     * Polls the desired state every 100 ms until the [timeout] is reached.
     *
     * This is a simplification hack for testing purposes, so that tests can be linearized on
     * a single thread.
     *
     * @param state the desired network state to reach
     * @param timeout maximum milliseconds to wait (default: 5000)
     *
     * @throws IllegalStateException if desired state is not reached within the [timeout]
     */
    private fun RootService.waitForState(state: ConnectionState, timeout: Int = 5000) {
        var timePassed = 0
        while (timePassed < timeout) {
            if (networkService.connectionState == state)
                return
            else {
                Thread.sleep(100)
                timePassed += 100
            }
        }
        error("Did not arrive at state $state after waiting $timeout ms " + networkService.connectionState)
    }
}