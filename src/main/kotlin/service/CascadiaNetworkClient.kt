package service

import edu.udo.cs.sopra.ntf.messages.GameInitMessage
import edu.udo.cs.sopra.ntf.messages.PlaceMessage
import edu.udo.cs.sopra.ntf.messages.ResolveOverpopulationMessage
import edu.udo.cs.sopra.ntf.messages.ShuffleWildlifeTokensMessage
import edu.udo.cs.sopra.ntf.messages.SwappedWithNatureTokenMessage
import entity.Player
import entity.PlayerType
import tools.aqua.bgw.core.BoardGameApplication
import tools.aqua.bgw.net.client.BoardGameClient
import tools.aqua.bgw.net.client.NetworkLogging
import tools.aqua.bgw.net.common.annotations.GameActionReceiver
import tools.aqua.bgw.net.common.notification.PlayerJoinedNotification
import tools.aqua.bgw.net.common.response.*

/**
 * [BoardGameClient] implementation for network communication.
 *
 * @param networkService the [NetworkService] to potentially forward received messages to.
 */
class CascadiaNetworkClient(
    playerName: String,
    host: String,
    secret: String,
    var networkService: NetworkService,
): BoardGameClient(playerName, host, secret, NetworkLogging.VERBOSE)  {

    /** the identifier of this game session; can be null if no session started yet. */
    var sessionID: String? = null

    /**
     * The names of the opposing players. Can be null if no message from them were received yet.
     */
    val otherPlayerNames: MutableList<Player> = mutableListOf()

    /**
     * Handle a [CreateGameResponse] sent by the server. Will await the guest player when its
     * status is [CreateGameResponseStatus.SUCCESS]. As recovery from network problems is not
     * implemented in NetWar, the method disconnects from the server and throws an
     * [IllegalStateException] otherwise.
     *
     * @throws IllegalStateException if status != success or currently not waiting for a game creation response.
     */
    override fun onCreateGameResponse(response: CreateGameResponse) {
        BoardGameApplication.runOnGUIThread {
            check(networkService.connectionState == ConnectionState.WAITING_FOR_HOST_CONFIRMATION)
            { "unexpected CreateGameResponse" }

            when (response.status) {
                CreateGameResponseStatus.SUCCESS -> {
                    networkService.updateConnectionState(ConnectionState.WAITING_FOR_GUEST)
                    sessionID = response.sessionID
                    networkService.client?.sessionID = response.sessionID
                }
                else -> disconnectAndError(response.status)
            }
        }
    }

    //TODO Warum kann das WAITING_FOR_INIT sein? refreshable?
    override fun onPlayerJoined(notification: PlayerJoinedNotification){
        BoardGameApplication.runOnGUIThread{
            check(networkService.connectionState == ConnectionState.WAITING_FOR_GUEST
                    || networkService.connectionState == ConnectionState.WAITING_FOR_INIT
            ){"not awaiting any Guests " + networkService.connectionState}
            otherPlayerNames.add(Player(notification.sender, PlayerType.NETWORK))
            //refreshable
        }
    }

    /**
     * Handle a [JoinGameResponse] sent by the server. Will await the init message when its
     * status is [JoinGameResponseStatus.SUCCESS]. As recovery from network problems is not
     * implemented in NetWar, the method disconnects from the server and throws an
     * [IllegalStateException] otherwise.
     *
     * @throws IllegalStateException if status != success or currently not waiting for a join game response.
     */
    override fun onJoinGameResponse(response: JoinGameResponse) {
        BoardGameApplication.runOnGUIThread {
            check(networkService.connectionState == ConnectionState.WAITING_FOR_JOIN_CONFIRMATION)
            { "unexpected JoinGameResponse" }

            when (response.status) {
                JoinGameResponseStatus.SUCCESS -> {
                    sessionID = response.sessionID
                    networkService.client?.sessionID = response.sessionID
                    networkService.updateConnectionState(ConnectionState.WAITING_FOR_INIT)
                }
                else -> disconnectAndError(response.status)
            }
        }
    }


    /**
     * handle a [GameInitMessage] sent by the server
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onInitReceived(message: GameInitMessage, sender: String) {
        BoardGameApplication.runOnGUIThread {
            networkService.startNewJoinedGame(
                message = message
            )
        }
    }

    /**
     * Handle a [PlaceMessage] sent by the server.
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onPlacedMessage(message: PlaceMessage, sender: String){
        BoardGameApplication.runOnGUIThread{
            networkService.receivedPlaceMessage(message)
        }
    }

    /**
     * Handle a [ResolveOverpopulationMessage] sent by the server.
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onResolveOverpopulationMessage(message: ResolveOverpopulationMessage, sender: String){
        BoardGameApplication.runOnGUIThread{
            networkService.receiveResolveOverpopulationMessage()
        }
    }

    /**
     * Handle a [ShuffleWildlifeTokensMessage] sent by the server.
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onShShuffleWildlifeToken(message: ShuffleWildlifeTokensMessage, sender: String){
        BoardGameApplication.runOnGUIThread{
            networkService.receiveShuffleWildlifeTokensMessage(message)
        }
    }

    /**
     * Handle a [SwappedWithNatureTokenMessage] sent by the server.
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onSwappedWithNatureTokenMessage(message: SwappedWithNatureTokenMessage, sender: String){
        BoardGameApplication.runOnGUIThread{
            networkService.receiveSwappedWithNatureTokenMessage(message)
        }
    }

    private fun disconnectAndError(message: Any) {
        networkService.disconnect()
        error(message)
    }
}