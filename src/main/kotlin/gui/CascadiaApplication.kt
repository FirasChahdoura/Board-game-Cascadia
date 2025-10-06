package gui

import entity.Player
import entity.ScoringCard
import service.RootService
import tools.aqua.bgw.core.BoardGameApplication

/**
 *  Implementation of the BGW [BoardGameApplication] for the Boardgame "Cascadia"
 */
object CascadiaApplication : BoardGameApplication("Cascadia"), Refreshable {

    // private val helloScene = HelloScene()


    //creates instance of root service
    private val rootService = RootService()

    private val gameScene = GameScene(rootService)
    private val mainMenuScene = MainMenuScene(rootService)
    private val resultMenuScene = ResultMenuScene(rootService)
    private val networkLobbyMenuScene = NetworkLobbyMenuScene(rootService)
    private val selectScoringCardsMenuScene = SelectScoringCardsMenuScene(rootService)
    private val scoringCardMenuScene = ScoringCardMenuScene(rootService)
    private val ntActionChooseMenuScene = NTActionChooseMenuScene(rootService)
    private val gameModeOverlayScene = GameModeOverlayScene(rootService)
    private val otherResultMenuScene = OtherResultMenuScene(rootService)
    private val useNatureMenuScene = UseNatureMenuScene(rootService)
    private val waitingForPlayerScene = WaitingForPlayerScene(rootService)
    private val waitingForHostScene = WaitingForHostScene(rootService)
    private val hostScoringCardMenuScene = HostScoringCardMenuScene(rootService)

    init {

        loadFont("DynaPuff-Regular.ttf")
        rootService.addRefreshables(this,
            gameScene,
            mainMenuScene,
            resultMenuScene,
            networkLobbyMenuScene,
            selectScoringCardsMenuScene,
            scoringCardMenuScene,
            ntActionChooseMenuScene,
            gameModeOverlayScene,
            otherResultMenuScene,
            useNatureMenuScene,
            waitingForHostScene,
            hostScoringCardMenuScene)

        //this.showMenuScene(mainMenuScene)
        this.showMenuScene(gameModeOverlayScene)
    }

    override fun refreshAfterGameModeSelected(selectedMode: String) {
        this.hideMenuScene(50)
        if (selectedMode == "local"){
            this.showMenuScene(mainMenuScene)
        }
        else if (selectedMode == "online") {
            //SWITCH BACK TO NETWORKLOBBYMENUSCENE
            this.showMenuScene(networkLobbyMenuScene)
        }
    }

    override fun refreshAfterClickedSelectScoreCards() {
        this.showMenuScene(selectScoringCardsMenuScene)
    }

    override fun refreshAfterSelectedScoreCards(elk: ScoringCard, hawk: ScoringCard, bear: ScoringCard,
                                                salmon: ScoringCard, fox: ScoringCard) {
        this.hideMenuScene(50)
        this.showMenuScene(mainMenuScene)

    }

    override fun refreshAfterStartGame() {
        this.hideMenuScene(50)
        this.showGameScene(gameScene)
    }

    override fun refreshAfterClickedSeeScoreCards() {
        showMenuScene(scoringCardMenuScene)
    }

    override fun refreshAfterCloseScoringCardMenu() {
        hideMenuScene(50)
    }

    override fun refreshAfterCloseOtherScoring() {
        hideMenuScene(50)
        showMenuScene(resultMenuScene)
    }

    override fun refreshAfterEndGame() {
        showMenuScene(resultMenuScene)
    }

    override fun refreshAfterOpenOtherScoring(winner: MutableList<Player>, place: Int) {
        showMenuScene(otherResultMenuScene)
    }

    override fun refreshAfterActionOne() {
        hideMenuScene(50)
        showGameScene(gameScene)
    }

    override fun refreshAfterActionTwo() {
        hideMenuScene(50)
        showGameScene(gameScene)
    }

    override fun refreshAfterUseNature() {
        //showMenuScene(useNatureMenuScene)
    }

    override fun refreshAfterHostGame() {
        hideMenuScene(50)
        showMenuScene(waitingForPlayerScene)
    }

    override fun refreshAfterJoinGame() {
        hideMenuScene(50)
        showMenuScene(waitingForHostScene)
    }

    override fun refreshAfterHostSelectCards() {
        showMenuScene(hostScoringCardMenuScene)
    }

    override fun refreshAfterHostSelectedCards(
        elk: ScoringCard,
        hawk: ScoringCard,
        bear: ScoringCard,
        salmon: ScoringCard,
        fox: ScoringCard
    ) {
        hideMenuScene(50)
        showMenuScene(networkLobbyMenuScene)
    }
}
