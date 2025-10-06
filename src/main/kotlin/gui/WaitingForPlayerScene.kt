package gui

import entity.Player
import entity.PlayerType
import entity.ScoringCard
import entity.WildLifeType
import service.RootService
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.UIComponent
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual
import tools.aqua.bgw.visual.Visual
import java.awt.Color
import kotlin.system.exitProcess

/**
 * Class for NetworkLobbyMenuScene
 */
class WaitingForPlayerScene (val rootService: RootService): MenuScene(1920,1080,
    ImageVisual("Cascadia-Brettspiel-Kosmos-Review-Regeln.jpg")),
    Refreshable {
    //private var botSpeed : Int? = null
    private val scoringCards = mutableListOf(ScoringCard(true,WildLifeType.ELK), ScoringCard(true,WildLifeType.HAWK),
        ScoringCard(true,WildLifeType.BEAR),
        ScoringCard(true,WildLifeType.SALMON), ScoringCard(true,WildLifeType.FOX))

    private val overlayPane = Pane<UIComponent>(
        posX = 1920/2 - 1680/2,
        posY = 1080/2-840/2,
        width = 1680,
        height= 840,
        visual= ColorVisual(menuBackroundGreen)
    )


    private val gameTitle = Label(
        text = "Cascadia",
        font = Font(70, Color.WHITE, "DynaPuff"),
        width = 500,
        height = 100,
        posY = 20,
        posX = 1680 / 2 - 250,
        alignment = Alignment.CENTER,
        visual = Visual.EMPTY
    )

    private val playerListTitle = Label(
        text = "-PlayerList-",
        font = Font(50, Color.WHITE, "DynaPuff"),
        width = 500,
        height = 100,
        posY = 100,
        posX = 1680 / 2 - 250,
        alignment = Alignment.CENTER,
        visual = Visual.EMPTY
    )


    private val playerListPane = Pane<UIComponent>(
        width = 1000,
        height = 500,
        posX = overlayPane.posX + 350,
        posY = overlayPane.posY + 200,
        visual= ColorVisual(subMenuBackroundGree)
    )

    private val playerOne = Label(
        text = "P1",
        posX = playerListPane.posX/2,
        posY = playerListPane.posY/2,
        font = Font(50, Color.WHITE, "DynaPuff"),
    ).apply {
        val client = rootService.networkService.client
        if (client != null) {
            this.text = client.playerName
        }
    }

    private val playerTwo = Label(
        text = "P2",
        posX = playerListPane.posX/2,
        posY = playerListPane.posY/2 - 100,
        font = Font(50, Color.WHITE, "DynaPuff"),
    )

    private val xButton = Label(
        visual = ImageVisual("close_24dp_000000_FILL0_wght400_GRAD0_opsz24(1).png"),
        width = 50,
        height = 50,
        posY = 20,
        posX = 20
    ).apply {
        onMouseClicked = { exitProcess(0) }
    }

    private val startGameButton = Button(
        text = "Start",
        width = 300,
        height = 70,
        posX = 1920 / 2 - 220,
        posY = overlayPane.posY + overlayPane.height - 220,
        visual = ColorVisual(startButtonGreen),
        font = Font(30, Color.WHITE, "DynaPuff"),
        alignment = Alignment.CENTER
    ).apply {
        onMouseClicked = { startGame() }
    }


    init {
        overlayPane.addAll(gameTitle, xButton, startGameButton, playerListTitle)
        playerListPane.addAll(playerOne, playerTwo)
        addComponents(overlayPane, playerListPane)
    }


    private fun startGame () {
        val bot  = 1
        //val game =  rootService.currentGame
        val client = rootService.networkService.client
        //checkNotNull(game)
        checkNotNull(client)
        val other = client.otherPlayerNames
        val playerList = mutableListOf<Player>()
        playerList.add(Player(client.playerName, PlayerType.LOCAL))
        playerList.addAll(other)

        //game.playerList.addAll(other)
        rootService.networkService.startNewHostedGame(playerList, scoringCards, bot)
    }

    override fun refreshAfterHostGame() {
        val client = rootService.networkService.client
        checkNotNull(client)
        playerOne.text = client.playerName
    }

    override fun refreshAfterJoinGame() {
        val client = rootService.networkService.client
        checkNotNull(client)
        playerOne.text = client.playerName
        playerTwo.text = client.otherPlayerNames[0].name
    }
}