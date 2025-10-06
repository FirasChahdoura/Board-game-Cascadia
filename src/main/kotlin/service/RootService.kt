package service

import service.bot.BotService
import entity.CascadiaGame
import gui.Refreshable

/**
 * The base service class provides access to all other services.
 *
 * @property gameService The connected [GameService]
 * @property playerActionService The connected [PlayerActionService]
 * @property tileAndTokenService The connected [TileAndTokenService]
 * @property scoringService The connected [ScoringService]
 * @property currentGame The currently active [CascadiaGame]. Can be `null`, if no game has started yet.
 */
class RootService {
    val gameService = GameService(this)
    val playerActionService = PlayerActionService(this)
    val tileAndTokenService = TileAndTokenService(this)
    val scoringService = ScoringService()
    val botService  = BotService(this)
    val networkService = NetworkService(this)

    /**
     * The currently active game. Can be `null`, if no game has started yet.
     */
    var currentGame: CascadiaGame? = null

    /**
     * Adds the provided [newRefreshable] to all services connected to this root service
     *
     * @param newRefreshable The [Refreshable] to be added
     */
    fun addRefreshable(newRefreshable: Refreshable) {
        gameService.addRefreshable(newRefreshable)
        playerActionService.addRefreshable(newRefreshable)
        tileAndTokenService.addRefreshable(newRefreshable)
        scoringService.addRefreshable(newRefreshable)
        networkService.addRefreshable(newRefreshable)
        botService.addRefreshable(newRefreshable)
    }

    /**
     * Adds each of the provided [newRefreshables] to all services
     * connected to this root service
     *
     * @param newRefreshables The [Refreshable]s to be added
     */
    fun addRefreshables(vararg newRefreshables: Refreshable) {
        newRefreshables.forEach { addRefreshable(it) }
    }
}