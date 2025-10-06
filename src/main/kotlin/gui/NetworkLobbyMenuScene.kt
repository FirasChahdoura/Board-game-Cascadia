package gui

import entity.Player
import entity.PlayerType
import entity.ScoringCard
import entity.WildLifeType
import service.RootService
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.*
import tools.aqua.bgw.core.Alignment

import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.CompoundVisual

import tools.aqua.bgw.visual.ImageVisual
import tools.aqua.bgw.visual.Visual
import java.awt.Color

/**
 * Class for NetworkLobbyMenuScene
 */
open class NetworkLobbyMenuScene (val rootService: RootService): MenuScene(1920,1080,
    ImageVisual("Cascadia-Brettspiel-Kosmos-Review-Regeln.jpg")), Refreshable {
    private var selectedSpeed = 0
    private val scoringCards = mutableListOf(
        ScoringCard(true,WildLifeType.ELK),
        ScoringCard(true,WildLifeType.HAWK),
        ScoringCard(true,WildLifeType.BEAR),
        ScoringCard(true,WildLifeType.SALMON),
        ScoringCard(true,WildLifeType.FOX))
    private var hostType : PlayerType? = null

    private val overlayPane = Pane<UIComponent>(
        posX = 1920 / 2 - 1680 / 2,
        posY = 1080 / 2 - 840 / 2,
        width = 1680,
        height = 840,
        visual = ColorVisual(menuBackroundGreen)
    )

    private val title = Label(
        text = "Online Game",
        font = Font(70, Color.WHITE, "DynaPuff"),
        width = 500,
        height = 100,
        posY = overlayPane.posY + 20,
        posX = overlayPane.posX + 1680 / 2 - 250,
        alignment = Alignment.CENTER,
        visual = Visual.EMPTY
    )

    private val localButton = Button(
        text = "Host Game",
        font = Font(40, Color.BLACK, "DynaPuff"),
        width = 300,
        height = 100,
        alignment = Alignment.CENTER,
        visual = ColorVisual(darkGrey),  //wenn nicht ausgewählt grau
        posX = 1920 / 2 - 300 - 5,
        posY = 1080 / 2 - 50
    ).apply {
        onMouseClicked = { clickedHost() }
    }

    private val onlineButton = Button(
        text = "Join Game",
        font = Font(40, Color.BLACK, "DynaPuff"),
        width = 300,
        height = 100,
        alignment = Alignment.CENTER,
        visual = ColorVisual(darkGrey),  //wenn nicht ausgewählt grau
        posY = localButton.posY,
        posX = localButton.posX + 300 + 10
    ).apply {
        onMouseClicked = { clickedJoin() }
    }

    private val hostSessionID = TextField(
        text = "SessionID: ",
        width = 400,
        height = 100,
        font = Font(50, Color.WHITE, "DynaPuff"),
        posX = 1920 / 2 - 200,
        posY = 1080 / 2 - 100 - 50,
        prompt = "",
        visual = ColorVisual(subMenuBackroundGree)
    )

    private val hostPlayerName = TextField(
        text = "Enter Name",
        prompt = "",
        width = 400,
        height = 100,
        posX = 1920 / 2 - 200,
        posY = hostSessionID.posY + 100 + 30,
        font = Font(50, Color.WHITE, "DynaPuff"),
        visual = ColorVisual(subMenuBackroundGree)
    )

    private val joinPlayerName = TextField(
        text = "Enter Name",
        width = 400,
        height = 100,
        posX = hostPlayerName.posX,
        posY = hostPlayerName.posY,
        font = Font(50, Color.WHITE, "DynaPuff"),
        prompt = "",
        visual = ColorVisual(subMenuBackroundGree)
    )

    private val joinSessionID = TextField(
        text = "SessionID",
        width = 400,
        height = 100,
        posX = joinPlayerName.posX,
        posY = 1080 / 2 - 50 - 100 - 10,
        font = Font(50, Color.WHITE, "DynaPuff"),
        prompt = "",
        visual = ColorVisual(subMenuBackroundGree)
    )

    private var isBot = false
    private var isRandom = false

    private val botTypeLabel1 = Button(
        text = "T",
        font = Font(30, Color(0xAA6373), "DynaPuff"),
        visual = ColorVisual(selectedButton),
        width = 2,
        height = 2,
        posX = (joinPlayerName.posX+joinPlayerName.width +10) +100/2 +13,
        posY =  joinPlayerName.posY+ 100/2+10,
        alignment = Alignment.CENTER
    ).apply {
        isVisible = false
    }

    private val isBotButton = Button(
        width = 100,
        height = 100,
        alignment = Alignment.CENTER,
        font = Font(30, Color.WHITE, "DynaPuff"),
        isWrapText = true,
        posX = joinPlayerName.posX + joinPlayerName.width + 10,
        posY = joinPlayerName.posY,
        visual = CompoundVisual(
            ColorVisual(darkGrey),
            ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
        )
    ).apply {
        onMouseClicked = {
            refreshAfterClickedBot()
        }
    }


//    private val easyBotButton = Button(
//        text = "Easy Bot",
//        width = 300,
//        height = 75,
//        alignment = Alignment.CENTER,
//        font = Font(30, Color.WHITE, "DynaPuff Regular.ttf", Font.FontWeight.BOLD),
//        isWrapText = true,
//        posX = 1920/2-150,
//        posY = 700,
//        visual = ColorVisual(darkGrey)
//    )
//
//    private val hardBotButton = Button(
//        text = "Hard Bot",
//        width = 300,
//        height = 75,
//        alignment = Alignment.CENTER,
//        font = Font(30, Color.WHITE, "DynaPuff Regular.ttf", Font.FontWeight.BOLD),
//        isWrapText = true,
//        posX = 1920/2+150+10,
//        posY = 700,
//        visual = ColorVisual(darkGrey)
//    )


//    private val scoringCardsPane = Pane<UIComponent>(
//        width = 790,
//        height = 300,
//        posX = overlayPane.posX + overlayPane.width / 2,
//        posY = overlayPane.posY + overlayPane.height / 2 - 150,
//        visual = ColorVisual(subMenuBackroundGree)
//    ).apply {
//        visual.borderColor = BorderColor(Color.BLACK)
//        visual.borderWidth = BorderWidth(1)
//        visual.borderRadius = BorderRadius(20)
//    }
//
//    private val scoringCardsLabel = Label(
//        text = "-Scoring Cards-",
//        width = 300,
//        height = 70,
//        font = Font(30, Color.white, "DynaPuff"),
//        alignment = Alignment.CENTER,
//        visual = Visual.EMPTY,
//        posX = scoringCardsPane.posX + scoringCardsPane.width / 2 - 300 / 2,
//        posY = scoringCardsPane.posY
//    ))

//    private val selectCardsButton = Button(
//        text = "select Scoring Cards",
//        visual = ColorVisual(greyRed),
//        font = Font(18, Color.white, "DynaPuff"),
//        alignment = Alignment.CENTER,
//        width = 200,
//        height = 50,
//        posX = scoringCardsPane.posX + scoringCardsPane.width / 2 - 100,
//        posY = scoringCardsPane.posY + scoringCardsPane.height + 10,
//    ).apply {
//        onMouseClicked = { rootService.playerActionService.onAllRefreshables { refreshAfterClickedSelectScoreCards() } }
//    }

    private var botSpeed : Int? = null

    private val tenButton = Button(
        text = "1",
        visual = ColorVisual(darkGrey),
        width = 50,
        height = 50,
        font = Font(18, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        posX = overlayPane.posX + overlayPane.width - 50 - 50,
        posY = 1080 / 2 - 840 / 2 + 20,
    ).apply {
        onMouseClicked = {
            refreshAfterClicked10()
            botSpeed = 1000
        }
    }

    private val fiveButton = Button(
        text = "0.5",
        visual = ColorVisual(darkGrey),
        width = 50,
        height = 50,
        font = Font(18, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        posX = tenButton.posX - 60,
        posY = tenButton.posY
    ).apply {
        onMouseClicked = {
            refreshAfterClicked5()
            botSpeed = 500
        }
    }

    private val oneButton = Button(
        text = "0",
        visual = ColorVisual(darkGrey),
        width = 50,
        height = 50,
        font = Font(18, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        posX = fiveButton.posX - 60,
        posY = fiveButton.posY
    ).apply {
        onMouseClicked = {
            refreshAfterClicked1()
            botSpeed = 0
        }
    }

    private val joinStartButton = Button(
        text = "join",
        width = 300,
        height = 70,
        posX = 1920 / 2 - 150,
        posY = overlayPane.posY + overlayPane.height - 70 - 75,
        visual = ColorVisual(startButtonGreen),
        font = Font(30, Color.WHITE, "DynaPuff"),
        alignment = Alignment.CENTER
    ).apply {
        onMouseClicked = {
            joinGame() }
    }

    private val hostStartButton = Button(
        text = "Host",
        width = 300,
        height = 70,
        posX = 1920 / 2 - 150,
        posY = overlayPane.posY + overlayPane.height - 70 - 75,
        visual = ColorVisual(startButtonGreen),
        font = Font(30, Color.WHITE, "DynaPuff"),
        alignment = Alignment.CENTER
    ).apply {
        onMouseClicked = { hostGame() }
    }

    private val startGameButton = Button(
        text = "Start",
        width = 300,
        height = 70,
        posX = 1920 / 2 - 150,
        posY = overlayPane.posY + overlayPane.height - 70 - 30,
        visual = ColorVisual(startButtonGreen),
        font = Font(30, Color.WHITE, "DynaPuff"),
        alignment = Alignment.CENTER
    ).apply {
        onMouseClicked = { startGame() }
    }


    private val randomizeCheckBox = CheckBox(
        text = "randomize",
        height = 25,
        width = 25,
        font = Font(15, Color.white, "DynaPuff"),
        posX = startGameButton.posX,
        posY = startGameButton.posY - 33,
    )


    private val playerListPane = Pane<UIComponent>(
        width = 1000,
        height = 500,
        posX = overlayPane.posX + 350,
        posY = overlayPane.posY + 200,
        visual= ColorVisual(subMenuBackroundGree)
    )

    private val playerOne = Label(
        height = 100,
        width = 200,
        text = "",
        posX = playerListPane.posX/2,
        posY = playerListPane.posY/2 - 100,
        font = Font(30, Color.WHITE, "DynaPuff"),
    )

    private val playerTwo = Label(
        height = 100,
        width = 200,
        text = " ",
        posX = playerListPane.posX/2,
        posY = playerListPane.posY/2,
        font = Font(20, Color.WHITE, "DynaPuff"),
    )


    private val scoringCardsButton = Button(
        text = "Select Scoring Cards",
        font = Font(30, Color.WHITE, "DynaPuff"),
        width = 380,
        height = 75,
        visual = ColorVisual(subMenuBackroundGree),
        posX = overlayPane.posX + overlayPane.width/2 - 190,
        posY = hostPlayerName.posY + hostPlayerName.height + 30
    ).apply {
        onMouseClicked = {
            rootService.playerActionService.onAllRefreshables { refreshAfterHostSelectCards() }
        }

    }


    init {
        addComponents(overlayPane, title, localButton, onlineButton
            ,tenButton,fiveButton,oneButton)
    }

    private fun clickedHost() {
        localButton.isVisible = false
        onlineButton.isVisible = false
        title.text = "Host Game"
        addComponents(hostSessionID, hostPlayerName, isBotButton, hostStartButton, scoringCardsButton,botTypeLabel1)
    }

    private fun clickedJoin() {
        localButton.isVisible = false
        onlineButton.isVisible = false
        title.text = "Join Game"
        addComponents(joinPlayerName, joinSessionID, isBotButton, joinStartButton, botTypeLabel1)
        removeComponents(oneButton,fiveButton, tenButton)

    }

    private fun hostGame() {

        val playerName = hostPlayerName.text
        val sessionID = hostSessionID.text
        //val sessionID = hostSessionID.text

        if (playerName != "" && sessionID != "") {
            println("yes")
            rootService.networkService.hostGame("cascadia24d", playerName, sessionID)
            val bot = botSpeed
            checkNotNull(bot)
            refreshAfterHostGame()
        }
    }

    private fun startGame () {

        val bot  = botSpeed
        //val game =  rootService.currentGame
        val client = rootService.networkService.client
        //checkNotNull(game)
        checkNotNull(bot)
        checkNotNull(client)
        val other = client.otherPlayerNames
        val playerList = mutableListOf<Player>()
        var hostPlayerType = PlayerType.LOCAL
        if(hostType != null) {
            hostPlayerType = hostType as PlayerType
        }
        playerList.add(Player(client.playerName, hostPlayerType))
        playerList.addAll(other)
        if( randomizeCheckBox.isCheckedProperty.value){
            playerList.shuffle()
        }
        rootService.networkService.startNewHostedGame(playerList, scoringCards, bot)
    }

    private fun joinGame() {
        val playerName = joinPlayerName.text
        val sessionID = joinSessionID.text
//        val playerType : PlayerType?
//
//        playerType = if (isBot){
//            PlayerType.BOT
//        } else {
//            PlayerType.NETWORK
//        }

        if (playerName != "" && sessionID != "") {
            val guestType = hostType
            checkNotNull(guestType)
            rootService.networkService.joinGame("cascadia24d", playerName, sessionID, guestType)
            println("Joined Game")
            rootService.networkService.onAllRefreshables { refreshAfterJoinGame() }
        }else {
            println("didnt work")
        }
    }

    private fun refreshAfterClicked10() {
        tenButton.visual = ColorVisual(selectedButton)
        fiveButton.visual = ColorVisual(darkGrey)
        oneButton.visual = ColorVisual(darkGrey)
        selectedSpeed = 10
    }

    private fun refreshAfterClicked5() {
        fiveButton.visual = ColorVisual(selectedButton)
        tenButton.visual = ColorVisual(darkGrey)
        oneButton.visual = ColorVisual(darkGrey)
        selectedSpeed = 5
    }

    private fun refreshAfterClicked1() {
        oneButton.visual = ColorVisual(selectedButton)
        tenButton.visual = ColorVisual(darkGrey)
        fiveButton.visual = ColorVisual(darkGrey)
        selectedSpeed = 1
    }

    override fun refreshAfterHostGame() {

        removeComponents(hostPlayerName,hostSessionID, hostStartButton)
        playerListPane.addAll(playerOne, playerTwo)
        addComponents(playerListPane,startGameButton, randomizeCheckBox)
        val client = rootService.networkService.client
        checkNotNull(client)
        playerOne.text = client.playerName
    }

//    private var elkCard: ScoringCard? = null
//    private var hawkCard: ScoringCard? = null
//    private var bearCard: ScoringCard? = null
//    private var salmonCard: ScoringCard? = null
//    private var foxCard: ScoringCard? = null
    private fun refreshAfterClickedBot(){
        if (isBot&& !isRandom) {
            isBot = false
            isBotButton.visual = CompoundVisual(ColorVisual(darkGrey),
            ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
            )
            botTypeLabel1.isVisible = false
            hostType = PlayerType.LOCAL
            } else {
            isBot = true
            isBotButton.visual = CompoundVisual(
                ColorVisual(selectedButton),
                ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png"))
            if(!isRandom){
                isRandom = true
                botTypeLabel1.apply {
                    text = "R"
                }
                botTypeLabel1.isVisible = true
                hostType = PlayerType.RANDOM
            }else{
                isRandom = false
                botTypeLabel1.apply {
                    text = "T"
                }
                botTypeLabel1.isVisible = true
                hostType = PlayerType.BOT
            }
        }
    }

    override fun refreshAfterHostSelectedCards(
        elk: ScoringCard,
        hawk: ScoringCard,
        bear: ScoringCard,
        salmon: ScoringCard,
        fox: ScoringCard
    ) {
        for(i in 1..5){
            print(i) //static code analysis forced me to
            scoringCards.removeFirst()
    }
        scoringCards.add(elk)
        scoringCards.add(hawk)
        scoringCards.add(bear)
        scoringCards.add(salmon)
        scoringCards.add(fox)
    }
}