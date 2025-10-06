package service

import edu.udo.cs.sopra.ntf.entity.Animal
import edu.udo.cs.sopra.ntf.entity.ScoringCards
import edu.udo.cs.sopra.ntf.messages.*
import entity.*

/**
 * Service layer class that realizes the necessary logic for sending and receiving messages
 * in multiplayer network games. Bridges between the [CascadiaNetworkClient] and the other services.
 */
@Suppress("TooManyFunctions")
class NetworkService(private val rootService: RootService) : AbstractRefreshingService() {

    companion object {
        /** URL of the SoPra server hosted for SoPra participants */
        const val SERVER_ADDRESS = "sopra.cs.tu-dortmund.de:80/bgw-net/connect"

        const val GAME_SECRET = "cascadia24d"

        /** Name of the game as registered with the server */
        const val GAME_ID = "Cascadia"
    }

    /**
     *
     */
    private var localPlayerType = PlayerType.LOCAL

    /** Network client. Nullable for offline games. */
    var client: CascadiaNetworkClient? = null
        private set

    /**
     * current state of the connection in a network game.
     */
    var connectionState: ConnectionState = ConnectionState.DISCONNECTED
        private set

    /**
     * Connects to server and creates a new game session.
     *
     * @param secret Server secret.
     * @param name Player name.
     * @param sessionID identifier of the hosted session (to be used by guest on join)
     *
     * @throws IllegalStateException if already connected to another game or connection attempt fails
     */
    fun hostGame(secret: String, name: String, sessionID: String?) {
        if (!connect(secret, name)) {
            error("Connection failed")
        }
        updateConnectionState(ConnectionState.CONNECTED)

        if (sessionID.isNullOrBlank()) {
            client?.createGame(GAME_ID, "Welcome!")
        } else {
            client?.createGame(GAME_ID, sessionID, "Welcome!")
        }
        updateConnectionState(ConnectionState.WAITING_FOR_HOST_CONFIRMATION)
    }

    /**
     * Disconnects the [client] from the server, nulls it and updates the
     * [connectionState] to [ConnectionState.DISCONNECTED]. Can safely be called
     * even if no connection is currently active.
     */
    fun disconnect() {
        client?.apply {
            if (sessionID != null) leaveGame("Goodbye!")
            if (isOpen) disconnect()
        }
        client = null
        updateConnectionState(ConnectionState.DISCONNECTED)
    }

    /**
     * Connects to server and joins a game session as guest player.
     *
     * @param secret Server secret.
     * @param name Player name.
     * @param sessionID identifier of the joined session (as defined by host on create)
     *
     * @throws IllegalStateException if already connected to another game or connection attempt fails
     */
    fun joinGame(secret: String, name: String, sessionID: String, playerType: PlayerType) {
        if (!connect(secret, name)) {
            error("Connection failed")
        }
        updateConnectionState(ConnectionState.CONNECTED)

        localPlayerType = playerType

        client?.joinGame(sessionID, "Hello!")

        println("Join Game")
        updateConnectionState(ConnectionState.WAITING_FOR_JOIN_CONFIRMATION)
    }

    /**
     * Connects to server, sets the [NetworkService.client] if successful and returns `true` on success.
     *
     * @param secret Network secret. Must not be blank (i.e. empty or only whitespaces)
     * @param name Player name. Must not be blank
     *
     * @throws IllegalArgumentException if secret or name is blank
     * @throws IllegalStateException if already connected to another game
     */
    private fun connect(secret: String, name: String): Boolean {
        require(connectionState == ConnectionState.DISCONNECTED && client == null)
        { "already connected to another game" }

        require(secret.isNotBlank()) { "server secret must be given" }
        require(name.isNotBlank()) { "player name must be given" }

        val newClient =
            CascadiaNetworkClient(
                playerName = name,
                host = SERVER_ADDRESS,
                secret = GAME_SECRET,
                networkService = this
            )

        return if (newClient.connect()) {
            this.client = newClient
            true
        } else {
            false
        }
    }

    /**
     * set up the game using [GameService.startGame] and send the game init message
     * to the guest player. [connectionState] needs to be [ConnectionState.WAITING_FOR_GUEST].
     *
     * @throws IllegalStateException if [connectionState] != [ConnectionState.WAITING_FOR_GUEST]
     */
    fun startNewHostedGame(playerList : MutableList<Player>, scoringCards : MutableList<ScoringCard>, botSpeed : Int) {
        check(connectionState == ConnectionState.WAITING_FOR_GUEST)
        { "currently not prepared to start a new hosted game." }

        rootService.gameService.startGame(playerList, scoringCards, botSpeed)
        val game = rootService.currentGame
        checkNotNull(game) { "game should not be null right after starting it." }
        game.gameState.isNetworkGame = true
        val mutableHabitatTileIds: MutableList<Int> = game.habitatTileList.map { it.id }.toMutableList()
        for(i in 0..3){
            checkNotNull(game.availableTiles[i])
            mutableHabitatTileIds.add(game.availableTiles[i]!!.id)
        }
        val habitatTileIds : List<Int> = mutableHabitatTileIds
        val playerListString = game.playerList.map { it.name }
        val gameRules : Map<Animal, ScoringCards> = game.wildLifeScoring.associate {
            val animal = toAnimal(it.wildLifeType)
            val scoringCard = if(it.isA) ScoringCards.A else ScoringCards.B
            animal to scoringCard
        }
        //val filteredStarterTileList = game.starterTileList.filter { it.id % 10 == 0 }
        val starterTilesInt = game.starterIdList.map { it /10 }
        val mutableAnimalList: MutableList<Animal> = game.wildLifeTokenList.mapNotNull {
            it?.wildLifeType?.let {wildlifeType ->
                toAnimal(wildlifeType)
            }
        }.toMutableList()
        for(i in 3 downTo 0){
            checkNotNull(game.availableTokens[i])
            mutableAnimalList.add(toAnimal(game.availableTokens[i]!!.wildLifeType))
        }
        val animalList : List<Animal> = mutableAnimalList

        val message = GameInitMessage(
            habitatTileIds,
            playerListString,
            gameRules,
            starterTilesInt,
            animalList
        )
        if(game.playerList[0].playerType == PlayerType.NETWORK) {
            updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
        }
        else{
            updateConnectionState(ConnectionState.PLAYING_MY_TURN)
        }
        client?.sendGameActionMessage(message)
    }

    /**
     * Initializes the entity structure with the data given by the [GameInitMessage] sent by the host.
     * [connectionState] needs to be [ConnectionState.WAITING_FOR_INIT].
     * This method should be called from the [CascadiaNetworkClient] when the host sends the init message.
     * See [CascadiaNetworkClient.onInitReceived].
     *
     * @throws IllegalStateException if not currently waiting for an init message
     */
    fun startNewJoinedGame(message: GameInitMessage) {
        check(connectionState == ConnectionState.WAITING_FOR_INIT) { "not waiting for game init message. " }

        val newPlayerList :MutableList<Player> = mutableListOf()
        message.playerList.forEach{name ->
            if(name == client?.playerName) newPlayerList.add(Player(name, localPlayerType))
            else newPlayerList.add(Player(name, PlayerType.NETWORK))
        }
        val game = CascadiaGame(newPlayerList, 500)
        rootService.currentGame = game
        val wildlifeList = message.initWildlifeTokens.map {
            toWildLifeType(it)
        }
        wildlifeList.forEach { wildLifeType ->
            val currentGame = rootService.currentGame
            checkNotNull(currentGame)
            currentGame.wildLifeTokenList.add(WildLifeToken(wildLifeType))
        }
        rootService.tileAndTokenService.createStarterTileList()
        val newStartTileList : MutableList<Int> = mutableListOf()

        message.startTiles.forEach { startTiles ->
            newStartTileList.add(startTiles*10)
            newStartTileList.add((startTiles*10+1))
            newStartTileList.add(startTiles*10+2)
        }
        game.starterTileList.sortBy {newStartTileList.indexOf(it.id) }

        message.gameRules.forEach{(animal, scoringcards) ->
            game.wildLifeScoring.add(ScoringCard(scoringcards == ScoringCards.A,
                toWildLifeType(animal)))
        }

        val tileList = rootService.tileAndTokenService.loadTiles("/tiles.csv")
        message.habitatTileList.forEach { tile ->
            game.habitatTileList.add(tileList[tile])
        }

        for(i in 0..3){
            game.availableTiles[3-i] = game.habitatTileList.removeLast()
            game.availableTokens[i] = game.wildLifeTokenList.removeLast()
        }

        game.playerList.forEach { player->
            for(i in 0..2) {
                player.playerBoard.add(game.starterTileList.removeFirst())
                when(i){
                    0 -> player.playerBoard.last().coordinate = Pair(0,0)
                    1 -> player.playerBoard.last().coordinate = Pair(0,1)
                    2 -> player.playerBoard.last().coordinate = Pair(-1,1)
                }
            }
        }

        if(client?.playerName == game.playerList[0].name) {
            updateConnectionState(ConnectionState.PLAYING_MY_TURN)
        }
        else{
            updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
        }
        game.gameState.isNetworkGame = true
        onAllRefreshables { refreshAfterStartGame() }
        rootService.botService.checkIsPlayerBot()
    }

    /**
     * Play the opponents turn by handling the [PlaceMessage] send through the server.
     */
    fun receivedPlaceMessage(message: PlaceMessage){

        var endGameCalled = false
        check(connectionState == ConnectionState.WAITING_FOR_OPPONENT)
        {"Not waiting for PlaceMessage."}

        val currentGame = rootService.currentGame
        checkNotNull(currentGame)

        val toPlaceTile = currentGame.availableTiles[message.placedTile]
        checkNotNull(toPlaceTile)
        currentGame.playerList[currentGame.currentPlayer].playerBoard.add(toPlaceTile)
        currentGame.playerList[currentGame.currentPlayer].playerBoard.last().coordinate =
            Pair(message.qcoordTile, message.rcoordTile)
        if(currentGame.habitatTileList.isNotEmpty()) {
            currentGame.availableTiles[message.placedTile] = currentGame.habitatTileList.removeLast()
        }

        if(message.usedNatureToken)
            currentGame.playerList[currentGame.currentPlayer].natureToken --
            currentGame.remainingNatureTokens++

        if(currentGame.playerList[currentGame.currentPlayer].natureToken <0)
            println("Error: Other player used nature Token while none where available")

        currentGame.wildLifeTokenList.removeAll { true }
        message.wildlifeTokens.forEach { animal ->
            currentGame.wildLifeTokenList.add(WildLifeToken(toWildLifeType(animal)))
        }

        currentGame.playerList[currentGame.currentPlayer].playerBoard.forEach { habitatTile ->
            if(message.qcoordToken != null && habitatTile.coordinate == Pair(message.qcoordToken, message.rcoordToken)){
                val wildLifeToken = currentGame.availableTokens[message.selectedToken]
                checkNotNull(wildLifeToken)
                habitatTile.containedToken = wildLifeToken.wildLifeType
                if(habitatTile.isKeyStone) currentGame.playerList[currentGame.currentPlayer].natureToken++
            }
        }

        currentGame.availableTokens[message.selectedToken] = currentGame.wildLifeTokenList.removeLast()

        currentGame.currentPlayer = (currentGame.currentPlayer +1) % currentGame.playerList.size

        if(currentGame.habitatTileList.isEmpty()) {
            if(client?.playerName  != currentGame.playerList[currentGame.playerList.size-1].name) {
                rootService.gameService.endGame()
                endGameCalled = true
            }
        }

        if(client?.playerName == currentGame.playerList[currentGame.currentPlayer].name) {
            updateConnectionState(ConnectionState.PLAYING_MY_TURN)
        }
        else{
            updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
        }

        if(!endGameCalled) {
            onAllRefreshables { refreshAfterEndTurn() }
            rootService.botService.checkIsPlayerBot()
        }
    }

    /**
     * This method sends a [PlaceMessage] to the server.
     */
    fun sendPlaceMessage(){
        check(connectionState == ConnectionState.PLAYING_MY_TURN){
            "Connection State : ${rootService.networkService.connectionState}"}

        val currentGame = rootService.currentGame
        checkNotNull(currentGame)

        val qcoord = currentGame.gameState.qCoord
        checkNotNull(qcoord)
        val rcoord = currentGame.gameState.rCoord
        checkNotNull(rcoord)


        val gameState = rootService.currentGame?.gameState
        checkNotNull(gameState)
        val selectedTokenIndex = currentGame.gameState.selectedTokenIndex
        checkNotNull(selectedTokenIndex)
        val selectedTileIndex = currentGame.gameState.selectedTileIndex
        checkNotNull(selectedTileIndex)
        val message = PlaceMessage(
            placedTile = selectedTileIndex,
            qcoordTile = qcoord,
            rcoordTile = rcoord,
            selectedToken = selectedTokenIndex,
            qcoordToken = currentGame.gameState.placedTokenCoordinate?.first,
            rcoordToken = currentGame.gameState.placedTokenCoordinate?.second,
            usedNatureToken = gameState.actionOne,
            tileRotation = currentGame.playerList[currentGame.currentPlayer].playerBoard.last().rotation,
            wildlifeTokens = currentGame.wildLifeTokenList.map { wildLifeToken ->
                checkNotNull(wildLifeToken)
                toAnimal(wildLifeToken.wildLifeType)
            }
        )
        updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)

        client?.sendGameActionMessage(message)
        onAllRefreshables { refreshAfterStartTurn() }
    }

    /**
     * This method handles a received [ResolveOverpopulationMessage] from the server.
     */
    fun receiveResolveOverpopulationMessage(){

        check(connectionState == ConnectionState.SWAPPING_WILDLIFE_TOKEN
                || connectionState == ConnectionState.WAITING_FOR_OPPONENT)

        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        var overpopulation = true
        for (i in 1 until currentGame.availableTokens.size){
            if (currentGame.availableTokens[i]?.wildLifeType != currentGame.availableTokens[0]?.wildLifeType){
                overpopulation = false
            }
        }
        if (overpopulation) {
            if (currentGame.wildLifeTokenList.size < 4) {
                rootService.gameService.endGame()
            }
            val newTokens : MutableList<WildLifeToken?> = mutableListOf()
            for (token in 0..3) {
                newTokens.add(currentGame.wildLifeTokenList.removeLast())
            }
            for(index in 0..3){
                currentGame.availableTokens[index] = newTokens.removeFirst()
            }
        }else {
            resolveOverpopulationOfThree()
        }

        updateConnectionState(ConnectionState.SWAPPING_WILDLIFE_TOKEN)
        onAllRefreshables { refreshAfterChangeWildLife() }
    }

    /**
     * This method sends a [ResolveOverpopulationMessage] to the server.
     */
    fun sendResolveOverpopulationMessage(){
        check(connectionState == ConnectionState.SWAPPING_WILDLIFE_TOKENS ||
                connectionState == ConnectionState.PLAYING_MY_TURN)
        val message = ResolveOverpopulationMessage()
        updateConnectionState(ConnectionState.SWAPPING_WILDLIFE_TOKENS)
        client?.sendGameActionMessage(message)
    }

    /**
     * This method handles a received [ShuffleWildlifeTokensMessage] from the server.
     */
    fun receiveShuffleWildlifeTokensMessage(message: ShuffleWildlifeTokensMessage){
        check(connectionState == ConnectionState.SWAPPING_WILDLIFE_TOKEN)
        val newWildlifeTokenList = message.shuffledWildlifeTokens.map { animal ->
            WildLifeToken(toWildLifeType(animal))
        }.toMutableList()
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)

        currentGame.wildLifeTokenList.removeAll { true }
        currentGame.wildLifeTokenList.addAll(newWildlifeTokenList)

        updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
        onAllRefreshables { refreshAfterChangeWildLife() }
    }

    /**
     * This method sends a message to the server, when the WildlifeTokenList gets shuffeld.
     */
    fun sendShuffleWildlifeTokensMessage(){
        check(connectionState == ConnectionState.SWAPPING_WILDLIFE_TOKENS)
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)
        val newAnimalList = currentGame.wildLifeTokenList.map { wildLifeToken ->
            checkNotNull(wildLifeToken)
            when(wildLifeToken.wildLifeType){
                WildLifeType.HAWK -> Animal.HAWK
                WildLifeType.ELK -> Animal.ELK
                WildLifeType.FOX -> Animal.FOX
                WildLifeType.BEAR -> Animal.BEAR
                WildLifeType.SALMON -> Animal.SALMON
            }
        }.toMutableList()

        val shuffledWildlifeTokens: List<Animal> = newAnimalList

        val message = ShuffleWildlifeTokensMessage(shuffledWildlifeTokens)

        updateConnectionState(ConnectionState.PLAYING_MY_TURN)

        client?.sendGameActionMessage(message)
    }

    /**
     * This method handles a received [SwappedWithNatureTokenMessage] from the server.
     */
    fun receiveSwappedWithNatureTokenMessage(message: SwappedWithNatureTokenMessage){
        check(connectionState == ConnectionState.WAITING_FOR_OPPONENT)
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)

        message.swappedSelectedTokens.forEach { index ->
            currentGame.availableTokens[index] = currentGame.wildLifeTokenList.removeLast()
        }

        currentGame.wildLifeTokenList.removeAll { true }
        message.swappedWildlifeTokens.forEach { animal ->
            currentGame.wildLifeTokenList.add(WildLifeToken(toWildLifeType(animal)))
        }
        currentGame.playerList[currentGame.currentPlayer].natureToken--
        currentGame.remainingNatureTokens++
        onAllRefreshables { refreshAfterChangeWildLife() }
    }

    /**
     * This method sends a message to the server, when [GameService.executeActionTwo] is used.
     */
    fun sendSwappedNatureTokenMessage(toDiscard: List<Int>, wildLifeTokenList: MutableList<WildLifeToken?>){
        check(connectionState == ConnectionState.PLAYING_MY_TURN)

        val message = SwappedWithNatureTokenMessage(toDiscard, wildLifeTokenList.map { token ->
            checkNotNull(token)
            toAnimal(token.wildLifeType)
        })

        client?.sendGameActionMessage(message)
    }

    /**
     * Takes an [Animal] and gives out the corresponding [WildLifeType]
     */
    private fun toWildLifeType(animal : Animal): WildLifeType{
        return when(animal){
            Animal.HAWK -> WildLifeType.HAWK
            Animal.ELK -> WildLifeType.ELK
            Animal.FOX -> WildLifeType.FOX
            Animal.SALMON -> WildLifeType.SALMON
            Animal.BEAR -> WildLifeType.BEAR
        }
    }

    /**
     * Takes a [WildLifeType] and gives out the corresponding [Animal]
     */
    private fun toAnimal(wildLifeType: WildLifeType):Animal{
        return when(wildLifeType){
            WildLifeType.HAWK -> Animal.HAWK
            WildLifeType.ELK -> Animal.ELK
            WildLifeType.FOX -> Animal.FOX
            WildLifeType.BEAR -> Animal.BEAR
            WildLifeType.SALMON -> Animal.SALMON
        }
    }

    /**
     * Handles Overpopulation of three when a [ResolveOverpopulationMessage] is received.
     */
    private fun resolveOverpopulationOfThree(){
        val currentGame = rootService.currentGame
        checkNotNull(currentGame)

        val indexList : MutableList<Int> = mutableListOf(0,1,2,3)
        if(currentGame.availableTokens[0]?.wildLifeType != currentGame.availableTokens[1]?.wildLifeType){
            if(currentGame.availableTokens[0]?.wildLifeType ==currentGame.availableTokens[2]?.wildLifeType){
                indexList.remove(1)
            }else{
                indexList.remove(0)
            }
        }else{
            if(currentGame.availableTokens[2]?.wildLifeType == currentGame.availableTokens[0]?.wildLifeType){
                indexList.remove(3)
            }else{
                indexList.remove(2)
            }
        }
        for(i in indexList){
            currentGame.availableTokens[i] = currentGame.wildLifeTokenList.removeLast()
        }
        //currentGame.gameState.hasSwapped = true
    }

    /**
     * Updates the [connectionState] to [newState] and notifies
     * all refreshables via [gui.Refreshable.refreshConnectionState]
     */
    fun updateConnectionState(newState: ConnectionState) {
        this.connectionState = newState
        onAllRefreshables {
            refreshConnectionState(newState)
        }
    }

}