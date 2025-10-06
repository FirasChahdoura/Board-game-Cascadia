package gui

import entity.Player
import entity.PlayerType
import entity.ScoringCard
import service.ConnectionState
import tools.aqua.bgw.components.container.HexagonGrid
import tools.aqua.bgw.components.gamecomponentviews.HexagonView
import tools.aqua.bgw.components.gamecomponentviews.TokenView

/**
 * This interface provides a mechanism for the service layer classes to communicate
 * (usually to the GUI classes) that certain changes have been made to the entity
 * layer, so that the user interface can be updated accordingly.
 *
 * Default (empty) implementations are provided for all methods, so that implementing
 * GUI classes only need to react to events relevant to them.
 *
 * @see service.AbstractRefreshingService
 */
interface Refreshable {

    /**
     * Refreshes the GUI after a new game has been started.
     */
    fun refreshAfterStartGame() {}

    /**
     * Refreshes the GUI after a new turn has been started.
     */
    fun refreshAfterStartTurn() {}

    /**
     * Refreshes the GUI after a combo got picked.
     */
    fun refreshAfterPickCombo() {}

    /**
     * Refreshes the GUI after a [entity.HabitatTile] was played.
     */
    fun refreshAfterPlayHabitat(coordinate: Pair<Int, Int>) {}

    /**
     * Refreshes the GUI after a [entity.WildLifeToken] was played.
     */
    fun refreshAfterPlayWildLife( coordinate: Pair<Int, Int>) {}

    /**
     * Refreshes the GUI after a [entity.WildLifeToken] was changed.
     */
    fun refreshAfterChangeWildLife() {}

    /**
     * Refreshes the GUI after a [entity.WildLifeToken] was discarded.
     */
    fun refreshAfterDiscardWildLife() {}

    /**
     * Refreshes the GUI after a nature token was used.
     */
    fun refreshAfterUseNature() {}

    /**
     * Refreshes the GUI after the to be placed [entity.HabitatTile] was rotated.
     */
    fun refreshAfterRotateTile() {}

    /**
     * Refreshes the GUI after the game has ended.
     */
    fun refreshAfterEndGame() {}

    /**
     * Refreshes the GUI after a turn has ended.
     */
    fun refreshAfterEndTurn() {}

    /**
     * Refreshes the GUI after a game mode was selected
     */
    fun refreshAfterGameModeSelected( selectedMode : String) {}
    /**
     * Refreshes GUI after selectScoreCards was clicked
     * */
    fun refreshAfterClickedSelectScoreCards(){}
    /**
     * RefreshesGUI after a scoring card was selected
     * */
    fun refreshAfterSelectedScoreCards(elk: ScoringCard, hawk:ScoringCard, bear: ScoringCard, salmon: ScoringCard,
                                       fox: ScoringCard) {}
    /**
     * Refreshes GUI after choosing action two
     * */
    fun refreshAfterActionOne(){}
    /**
     * Refreshes GUI after choosing action one
     * */
    fun refreshAfterActionTwo(){}
    /**
     * Refreshes GUI after selecting a WildLifeToken
     * */
    fun refreshAfterSelectingToken( tokenView: TokenView, path: String) {}
    /**
     * Refreshes GUI after selecting a HabitatTile
     * */
    fun refreshAfterSelectingTile(hexagonView: HexagonView, path: String, wildLifeType : String) {}

    /**
     * Refreshes the GUI after the Connection State has changed
     */

    fun refreshConnectionState(state: ConnectionState) {}
    /**
     * Refreshes GUI after ClickedSeeScoreCards
     * */
    fun refreshAfterClickedSeeScoreCards() {}
    /**
     * Refreshes GUI after CloseScoringCardMenu
     * */
    fun refreshAfterCloseScoringCardMenu(){}
    /**
     * Refreshes GUI after CloseOtherScoring
     * */
    fun refreshAfterCloseOtherScoring() {}
    /**
     * Refreshes GUI after OpenOtherScoring
     * */
    fun refreshAfterOpenOtherScoring(winner: MutableList<Player>, place: Int) {}

    /**
     * refreshes the GUI after a new game got hosted
     */

    fun refreshAfterHostGame() {}

    /**
     * Refreshes the GUI after a coordinate was selected
     */

    fun refreshAfterSelectCoordinate(coordinate: Pair<Int, Int>, playArea: HexagonGrid<HexagonView>) {}

    /**
     * Refreshes the GUI after a wildlife placement was selected
     */
    fun refreshAfterSelectWildLifePlacement(coordinate: Pair<Int, Int>, visualPath: String
                                            ,habitatTile : HexagonView, wildLifeType: String ) {}
    /**
     * Refreshes the gui after handlePhaseOne was called.
     * */
    fun refreshAfterPhaseOneRandom(){}
    /**
     * Refreshes the gui after handlePhaseTwo was called.
     * */
    fun refreshAfterPhaseTwoRandom(){}
    /**
     * Refreshes the gui after handlePhaseThree was called.
     * */
    fun refreshAfterPhaseThreeRandom(){}
    /**
     * Refreshes the gui after handlePhaseOne was called.
     * */
    fun refreshAfterPhaseOneTournament(){}
    /**
     * Refreshes the gui after handlePhaseTwo was called.
     * */
    fun refreshAfterPhaseTwoTournament(){}
    /**
     * Refreshes the gui after handlePhaseThree was called.
     * */
    fun refreshAfterPhaseThreeTournament(){}

    /**
     * Refreshes the GUI after a game was joined
     */

    fun refreshAfterJoinGame(){}
    /**
     * Refreshes the GUI after removing a player.
     * */
    fun refreshAfterRemovePlayer(number : Int){}

    /**
     * Refreshes the GUI after changing the players order.
     */

    fun refreshAfterSwapPlayer(number : Int, playerType: PlayerType,playerName : String ,up : Boolean){}

    /**
     * Refreshes the GUI after the host of a game opened the scene for selecting the scoring cards.
     */

    fun refreshAfterHostSelectCards(){}

    /**
     * Refreshes the GUI after the host of a game has selected the scoring cards
     */

    fun refreshAfterHostSelectedCards(elk: ScoringCard, hawk:ScoringCard, bear: ScoringCard, salmon: ScoringCard,
                                      fox: ScoringCard) {}
}