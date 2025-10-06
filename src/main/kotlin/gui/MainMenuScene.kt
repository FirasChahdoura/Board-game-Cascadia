package gui

import entity.Player
import entity.PlayerType
import entity.ScoringCard
import service.RootService
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.*
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.style.BackgroundRadius
import tools.aqua.bgw.style.BorderColor
import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.style.BorderWidth
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.*
import java.awt.Color
/**
 * Class for MainMenuScene
 */
@Suppress ("LargeClass")
class MainMenuScene (val rootService: RootService): MenuScene(1920,1080,
    ImageVisual("Cascadia-Brettspiel-Kosmos-Review-Regeln.jpg")), Refreshable {

    private val roundedVisual = ColorVisual(menuBackroundGreen).apply {
        //borderRadius = BorderRadius(20)
        // backgroundRadius = BackgroundRadius(20)
    }
    private var setP1 = false
    private var setP2 = false
    private var setP3 = false
    private var setP4 = false
    private val setFlagList :MutableList<Boolean> = mutableListOf(setP1, setP2, setP3, setP4)

    private val overlayPane = Pane<UIComponent>(
        posX = 1920 / 2 - 1680 / 2,
        posY = 1080 / 2 - 840 / 2,
        width = 1680,
        height = 840,
        visual = roundedVisual
    )

    private val gameTitle = Label(
        text = "Cascadia",
        font = Font(70, Color.WHITE, "DynaPuff"),
        width = 500,
        height = 100,
        posY = overlayPane.posY + 20,
        posX = overlayPane.posX + 1680 / 2 - 250,
        alignment = Alignment.CENTER,
        visual = Visual.EMPTY
    )

    private val startGameVisual = ColorVisual(startButtonGreen).apply {
        backgroundRadius = BackgroundRadius(20)
        borderWidth = BorderWidth(5)
        borderRadius = BorderRadius(20)
        borderColor = BorderColor(Color.blue)
    }

    private val startGameButton = Button(
        text = "Start Game",
        width = 300,
        height = 70,
        posX = overlayPane.posX + overlayPane.width / 2 - 150,
        posY = overlayPane.posY + overlayPane.height - 70 - 50,
        visual = startGameVisual,
        font = Font(34, Color.WHITE, "DynaPuff"),
        alignment = Alignment.CENTER
    ).apply {
        onMouseClicked = {
            println("started game")
            startGame()
        }
    }

    private val localButton = Button(
        text = "local",
        font = Font(20, Color.black, "DynaPuff"),
        width = 100,
        height = 50,
        alignment = Alignment.CENTER,
        visual = ColorVisual(darkGrey),  //wenn nicht ausgewählt grau
        posY = gameTitle.posY,
        posX = overlayPane.posX + 50,
    ).apply { onMouseClicked = null }

    private val onlineButton = Button(
        text = "online",
        font = Font(20, Color.BLACK, "DynaPuff"),
        width = 100,
        height = 50,
        alignment = Alignment.CENTER,
        visual = ColorVisual(darkGrey).apply {
            borderRadius = BorderRadius(10)
            borderColor = BorderColor(Color.black)
            borderWidth = BorderWidth(2)
        },  //wenn nicht ausgewählt grau
        posY = gameTitle.posY,
        posX = localButton.posX + localButton.width + 10,
    ).apply { onMouseClicked = null }

    private var botSpeed : Int? = null

    private fun createButton(text: String, posX: Double, posY: Double, onClick: () -> Unit): Button {
        return Button(
            text = text,
            visual = ColorVisual(darkGrey),
            width = 50,
            height = 50,
            font = Font(18, Color.BLACK, "DynaPuff"),
            alignment = Alignment.CENTER,
            posX = posX,
            posY = posY
        ).apply {
            onMouseClicked = { onClick() }
        }
    }

    private val tenButton = createButton(
        text = "1",
        posX = overlayPane.posX + overlayPane.width - 50 - 50,
        posY = gameTitle.posY
    ) {
        refreshAfterClicked10()
        botSpeed = 1000
    }

    private val fiveButton = createButton(
        text = "0.5",
        posX = tenButton.posX - 60,
        posY = tenButton.posY
    ) {
        refreshAfterClicked5()
        botSpeed = 500
    }

    private val oneButton = createButton(
        text = "0",
        posX = fiveButton.posX - 60,
        posY = fiveButton.posY
    ) {
        refreshAfterClicked1()
        botSpeed = 0
    }


    private val speedLabel = Label(
        text = "Speed:",
        visual = Visual.EMPTY,
        font = Font(26, Color.white, "DynaPuff"),
        alignment = Alignment.CENTER,
        width = 100,
        height = 50,
        posX = oneButton.posX - 100 - 10,
        posY = oneButton.posY
    )

    private val scoringCardsPane = Pane<UIComponent>(
        width = 790,
        height = 300,
        posX = overlayPane.posX + overlayPane.width / 2,
        posY = overlayPane.posY + overlayPane.height / 2 - 150,
        visual = ColorVisual(subMenuBackroundGree)
    ).apply {
        visual.borderColor = BorderColor(Color.BLACK)
        visual.borderWidth = BorderWidth(1)
        visual.borderRadius = BorderRadius(20)
    }

    private val scoringCardsLabel = Label(
        text = "-Scoring Cards-",
        width = 300,
        height = 70,
        font = Font(30, Color.white, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = Visual.EMPTY,
        posX = scoringCardsPane.posX + scoringCardsPane.width / 2 - 300 / 2,
        posY = scoringCardsPane.posY
    )

    private val selectCardsButton = Button(
        text = "select Scoring Cards",
        visual = ColorVisual(greyRed),
        font = Font(18, Color.white, "DynaPuff"),
        alignment = Alignment.CENTER,
        width = 250,
        height = 50,
        posX = scoringCardsPane.posX + scoringCardsPane.width / 2 - 125,
        posY = scoringCardsPane.posY + scoringCardsPane.height + 10,
    ).apply {
        onMouseClicked = { rootService.playerActionService.onAllRefreshables {
            refreshAfterClickedSelectScoreCards() } }
    }

    private val playerPane = Pane<UIComponent>(
        width = 300,
        height = 300,
        posX = overlayPane.posX + overlayPane.width / 4 - 150,
        posY = scoringCardsPane.posY,
        visual = ColorVisual(subMenuBackroundGree)
    )

    private val playerListLabel = Label(
        text = "-Player List-",
        width = 300,
        height = 70,
        font = Font(30, Color.white, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = Visual.EMPTY,
        posX = playerPane.posX + playerPane.width / 2 - 300 / 2,
        posY = playerPane.posY - 70
    )

    private val randomizeCheckBox = CheckBox(
        text = "randomize",
        height = 25,
        width = 25,
        font = Font(15, Color.white, "DynaPuff"),
        posX = playerPane.posX + playerPane.width / 2 - 50,
        posY = playerPane.posY + playerPane.height + 60,
    )

    private val upTwo = Button (
        height = 30,
        width = 70,
        visual = CompoundVisual(ColorVisual(ingameSubMenuGreen), TextVisual(font = Font(15, Color.white,
            "DynaPuff"), text = "up")),
        posX = playerPane.posX - 80,
        posY = playerPane.posY + 85,
    ).apply {
        isVisible = false
        onMouseClicked = {
            if(setFlagList[0] && setFlagList[1]) {
                val playerType = playerTypeList[1]
                checkNotNull(playerType)
                refreshAfterSwapPlayer(1,playerType,playerInput2.text,true)
            }
        }
    }
    private val upThree = Button (
        height = 30,
        width = 70,
        visual = CompoundVisual(ColorVisual(ingameSubMenuGreen), TextVisual(font = Font(15, Color.white,
            "DynaPuff"), text = "up")),
        posX = playerPane.posX - 80,
        posY = playerPane.posY + 160,
    ).apply {
        isVisible = false
        onMouseClicked = {
            if(setFlagList[0] && setFlagList[1]) {
                val playerType = playerTypeList[2]
                checkNotNull(playerType)
                refreshAfterSwapPlayer(2,playerType,player3Input.text,true)
            }

        }
    }
    private val upFour = Button (
        height = 30,
        width = 70,
        visual = CompoundVisual(ColorVisual(ingameSubMenuGreen), TextVisual(font = Font(15, Color.white,
            "DynaPuff"), text = "up")),
        posX = playerPane.posX - 80,
        posY = playerPane.posY + 250,
    ).apply {
        isVisible = false
        onMouseClicked = {
            if(setFlagList[0] && setFlagList[1] && setFlagList[2]) {
                val playerType = playerTypeList[3]
                checkNotNull(playerType)
                refreshAfterSwapPlayer(3,playerType,player4Input.text,true)
            }
        }
    }

    private val downOne = Button (
        height = 30,
        width = 70,
        visual = CompoundVisual(ColorVisual(darkGrey), TextVisual(font = Font(15, Color.white,
            "DynaPuff"), text = "down") ),
        posX = playerPane.posX - 80,
        posY = playerPane.posY + 20,
    ).apply {
        isVisible = false
        onMouseClicked = {
            if(setFlagList[0] && setFlagList[1]) {
                val playerType = playerTypeList[1]
                checkNotNull(playerType)
                refreshAfterSwapPlayer(0,playerType,playerInput2.text,false)
            }
        }
    }

    private val downTwo = Button (
        height = 30,
        width = 70,
        visual = CompoundVisual(ColorVisual(darkGrey), TextVisual(font = Font(15, Color.white,
            "DynaPuff"), text = "down")),
        posX = playerPane.posX - 80,
        posY = playerPane.posY + 85 + 35,
    ).apply {
        isVisible = false
        onMouseClicked = {
            if(setFlagList[0] && setFlagList[1]) {
                val playerType = playerTypeList[2]
                checkNotNull(playerType)
                refreshAfterSwapPlayer(1,playerType,player3Input.text,false)
            }
        }
    }

    private val downThree = Button (
        height = 30,
        width = 70,
        visual = CompoundVisual(ColorVisual(darkGrey), TextVisual(font = Font(15, Color.white,
            "DynaPuff"), text = "down")),
        posX = playerPane.posX - 80,
        posY = playerPane.posY + 160 + 35,
    ).apply {
        isVisible = false
        onMouseClicked = {
            if(setFlagList[0] && setFlagList[1] && setFlagList[2]) {
                val playerType = playerTypeList[3]
                checkNotNull(playerType)
                refreshAfterSwapPlayer(2,playerType,player4Input.text,false)
            }
        }
    }


    private var pl1Type: PlayerType? = null
    private var pl2Type: PlayerType? = null
    private var pl3Type: PlayerType? = null
    private var pl4Type: PlayerType? = null


    private val playerInput1 = TextField(
        prompt = "Player 1",
        width = 200,
        height = 75,
        posX = playerPane.posX,
        posY = playerPane.posY,
        font = Font(30, Color.WHITE, "DynaPuff"),
        visual = Visual.EMPTY,
        text = "Player 1"
    )

    private val playerInput2 = TextField(
        prompt = "Player 2",
        width = 200,
        height = 75,
        posX = playerInput1.posX,
        posY = playerPane.posY + playerInput1.height,
        font = Font(30, Color.WHITE, "DynaPuff"),
        visual = Visual.EMPTY,
        text = "Player 2"
    )

    private val addPlayerButton = Button(
        text = "+",
        font = Font(18, Color.white, "DynaPuff"),
        visual = ImageVisual("add_24dp_FFFFFF_FILL0_wght400_GRAD0_opsz24.png"),
        width = 50,
        height = 50,
        posX = playerPane.posX + playerPane.width / 2 - 50 - 10,
        posY = playerPane.posY + playerPane.height + 10,
        //Icon einbinden
    ).apply {
        onMouseClicked = { addPlayer() }
    }

    private val deletePlayerButton = Button(
        visual = ImageVisual("delete_24dp_FFFFFF_FILL0_wght400_GRAD0_opsz24.png"),
        width = 50,
        height = 50,
        posX = addPlayerButton.posX + 50 + 10,
        posY = addPlayerButton.posY,
        //Icon einbinden
    ).apply {
        onMouseClicked = { removePlayer() }
    }




    private val bot1 = Button(
        visual = CompoundVisual(
            ColorVisual(darkGrey),
            ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
        ),
        width = 50,
        height = 50,
        posX = playerPane.posX + playerPane.width - 50 - 10,
        posY = playerInput1.posY + playerInput1.height / 2 - 25
    ).apply {
        onMouseClicked = {
            refreshAfterClickedBot(0)
        }
    }

    private val botTypeLabel1 = Button(
        font = Font(30, Color(0xAA6373), "DynaPuff"),
        visual = ColorVisual(selectedButton),
        width = 2,
        height = 2,
        posX = bot1.posX+bot1.width/2 -10,
        posY =  bot1.posY+bot1.height/2-10,
        alignment = Alignment.CENTER
    ).apply {
        isVisible = false
        onMouseClicked = {refreshAfterClickedBot(0)}
    }

    private val human1 = Button(
        visual = CompoundVisual(
            ColorVisual(darkGrey),
            ImageVisual("person_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
        ),
        width = 50,
        height = 50,
        posX = bot1.posX - 50 - 5,
        posY = bot1.posY
    ).apply {
        onMouseClicked = {
            refreshAfterClickedHuman(1)
        }
    }

    private val bot2 = Button(
        visual = CompoundVisual(
            ColorVisual(darkGrey),
            ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
        ),
        width = 50,
        height = 50,
        posX = bot1.posX,
        posY = playerInput2.posY + playerInput2.height / 2 - 25
    ).apply {
        onMouseClicked = { refreshAfterClickedBot(1) }
    }

    private val botTypeLabel2 = Button(
        text = "T",
        font = Font(30, Color(0xAA6373), "DynaPuff"),
        visual = ColorVisual(selectedButton),
        width = 2,
        height = 2,
        posX = bot2.posX + bot2.width/2-10,
        posY =  bot2.posY + bot2.height/2-10,
        alignment = Alignment.CENTER
    ).apply {
        isVisible = false
        onMouseClicked = {refreshAfterClickedBot(1)}
    }

    private val human2 = Button(
        visual = CompoundVisual(
            ColorVisual(darkGrey),
            ImageVisual("person_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
        ),
        width = 50,
        height = 50,
        posX = bot2.posX - 50 - 5,
        posY = bot2.posY
    ).apply {
        onMouseClicked = { refreshAfterClickedHuman(2) }
    }

    private val elkSCPane = Pane<UIComponent>(
        posX = scoringCardsPane.posX + 25,
        posY = scoringCardsPane.posY + scoringCardsLabel.height,
        width = 140,
        height = 200,
        visual = ColorVisual(ingameSubMenuGreen)
    )

    private val hawkSCPane = Pane<UIComponent>(
        posX = elkSCPane.posX + 140 + 10,
        posY = elkSCPane.posY,
        width = 140,
        height = 200,
        visual = ColorVisual(ingameSubMenuGreen)
    )

    private val bearSCPane = Pane<UIComponent>(
        posX = hawkSCPane.posX + 140 + 10,
        posY = elkSCPane.posY,
        width = 140,
        height = 200,
        visual = ColorVisual(ingameSubMenuGreen)
    )

    private val salmonSCPane = Pane<UIComponent>(
        posX = bearSCPane.posX + 140 + 10,
        posY = elkSCPane.posY,
        width = 140,
        height = 200,
        visual = ColorVisual(ingameSubMenuGreen)
    )

    private val foxSCPane = Pane<UIComponent>(
        posX = salmonSCPane.posX + 140 + 10,
        posY = elkSCPane.posY,
        width = 140,
        height = 200,
        visual = ColorVisual(ingameSubMenuGreen)
    )

    private val elkLabel = Label(
        text = "ELK",
        font = Font(24, Color.WHITE, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = Visual.EMPTY,
        width = elkSCPane.width,
        height = 30,
        posY = elkSCPane.posY,
        posX = elkSCPane.posX + elkSCPane.width / 2 - elkSCPane.width / 2
    )

    private val hawkLabel = Label(
        text = "HAWK",
        font = Font(24, Color.WHITE, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = Visual.EMPTY,
        width = elkSCPane.width,
        height = 30,
        posY = elkSCPane.posY,
        posX = hawkSCPane.posX + hawkSCPane.width / 2 - hawkSCPane.width / 2
    )

    private val bearLabel = Label(
        text = "BEAR",
        font = Font(24, Color.WHITE, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = Visual.EMPTY,
        width = elkSCPane.width,
        height = 30,
        posY = elkSCPane.posY,
        posX = bearSCPane.posX + bearSCPane.width / 2 - bearSCPane.width / 2
    )

    private val salmonLabel = Label(
        text = "SALMON",
        font = Font(24, Color.WHITE, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = Visual.EMPTY,
        width = elkSCPane.width,
        height = 30,
        posY = elkSCPane.posY,
        posX = salmonSCPane.posX + salmonSCPane.width / 2 - salmonSCPane.width / 2
    )

    private val foxLabel = Label(
        text = "FOX",
        font = Font(24, Color.WHITE, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = Visual.EMPTY,
        width = elkSCPane.width,
        height = 30,
        posY = elkSCPane.posY,
        posX = foxSCPane.posX + foxSCPane.width / 2 - foxSCPane.width / 2
    )

    private val elkA = Label(
        text = "A",
        font = Font(20, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = ColorVisual(darkGrey),
        width = 140,
        height = 40,
        posY = elkLabel.posY + elkSCPane.height / 2 - 20 - 5,
        posX = elkLabel.posX
    )

    private val hawkA = Label(
        text = "A",
        font = Font(20, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = ColorVisual(darkGrey),
        width = 140,
        height = 40,
        posY = elkLabel.posY + elkSCPane.height / 2 - 20 - 5,
        posX = hawkLabel.posX
    )

    private val bearA = Label(
        text = "A",
        font = Font(20, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = ColorVisual(darkGrey),
        width = 140,
        height = 40,
        posY = elkLabel.posY + elkSCPane.height / 2 - 20 - 5,
        posX = bearLabel.posX
    )

    private val salmonA = Label(
        text = "A",
        font = Font(20, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = ColorVisual(darkGrey),
        width = 140,
        height = 40,
        posY = elkLabel.posY + elkSCPane.height / 2 - 20 - 5,
        posX = salmonLabel.posX
    )

    private val foxA = Label(
        text = "A",
        font = Font(20, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = ColorVisual(darkGrey),
        width = 140,
        height = 40,
        posY = elkLabel.posY + elkSCPane.height / 2 - 20 - 5,
        posX = foxLabel.posX
    )

    private val foxB = Label(
        text = "B",
        font = Font(20, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = ColorVisual(darkGrey),
        width = elkLabel.width,
        height = 40,
        posY = elkLabel.posY + elkSCPane.height / 2 + 20 + 5,
        posX = foxLabel.posX
    )

    private val salmonB = Label(
        text = "B",
        font = Font(20, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = ColorVisual(darkGrey),
        width = elkLabel.width,
        height = 40,
        posY = elkLabel.posY + elkSCPane.height / 2 + 20 + 5,
        posX = salmonLabel.posX
    )

    private val bearB = Label(
        text = "B",
        font = Font(20, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = ColorVisual(darkGrey),
        width = elkLabel.width,
        height = 40,
        posY = elkLabel.posY + elkSCPane.height / 2 + 20 + 5,
        posX = bearA.posX
    )

    private val hawkB = Label(
        text = "B",
        font = Font(20, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = ColorVisual(darkGrey),
        width = elkLabel.width,
        height = 40,
        posY = elkLabel.posY + elkSCPane.height / 2 + 20 + 5,
        posX = hawkA.posX
    )

    private val elkB = Label(
        text = "B",
        font = Font(20, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = ColorVisual(darkGrey),
        width = elkLabel.width,
        height = 40,
        posY = elkLabel.posY + elkSCPane.height / 2 + 20 + 5,
        posX = elkA.posX
    )

    //    }
    init {
        ImageVisual("Cascadia-Brettspiel-Kosmos-Review-Regeln.jpg").apply {
            opacity = 0.3 // Bild abdunkeln (0.0 = unsichtbar, 1.0 = vollständig sichtbar)
        }

        addComponents(
            overlayPane, gameTitle, startGameButton, localButton, onlineButton, tenButton, fiveButton,
            oneButton, speedLabel,
            scoringCardsPane, scoringCardsLabel, selectCardsButton, playerPane, playerListLabel,
            addPlayerButton, deletePlayerButton, elkSCPane, hawkSCPane, bearSCPane,
            salmonSCPane, foxSCPane, elkLabel, hawkLabel, bearLabel, salmonLabel, foxLabel, elkA, hawkA,
            bearA, salmonA, foxA, foxB, salmonB, bearB, hawkB, elkB, playerInput1, playerInput2, human1, bot1, human2,
            bot2, botTypeLabel1, botTypeLabel2, randomizeCheckBox, upTwo, downOne, upThree, upFour, downTwo, downThree
        )
    }

    private var mode = String()

    override fun refreshAfterGameModeSelected(selectedMode: String) {

        mode = selectedMode

        if (mode == "local") {
            localButton.apply {
                visual = ColorVisual(selectedButton)
            }
        } else {
            onlineButton.apply {
                visual = ColorVisual(selectedButton)
            }
        }

        println("done")
    }

    private val playerInputs = mutableListOf(playerInput1, playerInput2)


    private var selectedSpeed = 0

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



    private val playerTypeList : MutableList<PlayerType?> = mutableListOf(pl1Type, pl2Type, pl3Type, pl4Type)


    private fun refreshAfterClickedHuman(number: Int) {
        setFlagList[number - 1] = true

        updateVisualsForHuman(number)
        playerTypeList[number - 1] = PlayerType.LOCAL
        hideBotLabel(number)
        handleVisibilityForAdjacentArrows(number)
    }

    private fun updateVisualsForHuman(number: Int) {
        val botVisual = CompoundVisual(
            ColorVisual(darkGrey),
            ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
        )
        val humanVisual = CompoundVisual(
            ColorVisual(selectedButton),
            ImageVisual("person_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
        )

        when (number) {
            1 -> {
                bot1.visual = botVisual
                human1.visual = humanVisual
            }
            2 -> {
                bot2.visual = botVisual
                human2.visual = humanVisual
            }
            3 -> {
                bot3.visual = botVisual
                human3.visual = humanVisual
            }
            4 -> {
                bot4.visual = botVisual
                human4.visual = humanVisual
            }
        }
    }

    private fun hideBotLabel(number: Int) {
        when (number) {
            1 -> botTypeLabel1.isVisible = false
            2 -> botTypeLabel2.isVisible = false
            3 -> botTypeLabel3.isVisible = false
            4 -> botTypeLabel4.isVisible = false
        }
    }

    private fun handleVisibilityForAdjacentArrows(number: Int) {
        when (number) {
            2 -> if (setFlagList[0]) {
                upTwo.isVisible = true
                downOne.isVisible = true
            }
            3 -> if (setFlagList[0] && setFlagList[1]) {
                upThree.isVisible = true
                downTwo.isVisible = true
            }
            4 -> if (setFlagList[0] && setFlagList[1] && setFlagList[2]) {
                upFour.isVisible = true
                downThree.isVisible = true
            }
        }
    }


    private fun refreshAfterClickedBot(number: Int) {
        setFlagList[number] = true
        var playerType = playerTypeList[number]

        playerType = when (playerType) {
            PlayerType.BOT, PlayerType.LOCAL -> PlayerType.RANDOM
            PlayerType.RANDOM -> PlayerType.BOT
            else -> PlayerType.RANDOM
        }

        playerTypeList[number] = playerType
        updateBotAndHumanVisuals(number, playerType)
        handleVisibilityForAdjacentArrows(number+1)
    }

    private fun updateBotAndHumanVisuals(number: Int, playerType: PlayerType) {
        val botVisual = CompoundVisual(
            ColorVisual(selectedButton),
            ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
        )
        val humanVisual = CompoundVisual(
            ColorVisual(darkGrey),
            ImageVisual("person_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
        )

        val botTypeLabel = when (number) {
            0 -> botTypeLabel1
            1 -> botTypeLabel2
            2 -> botTypeLabel3
            3 -> botTypeLabel4
            else -> return
        }

        when (number) {
            0 -> {
                bot1.visual = botVisual
                human1.visual = humanVisual
            }
            1 -> {
                bot2.visual = botVisual
                human2.visual = humanVisual
            }
            2 -> {
                bot3.visual = botVisual
                human3.visual = humanVisual
            }
            3 -> {
                bot4.visual = botVisual
                human4.visual = humanVisual
            }
        }

        botTypeLabel.apply {
            text = if (playerType == PlayerType.RANDOM) "R" else "T"
            isVisible = true
        }
    }

    private val player3Input = TextField(
        prompt = "",
        width = 200,
        height = 75,
        posX = playerPane.posX,
        posY = playerInput2.posY + 75,
        font = Font(30, Color.WHITE, "DynaPuff Regular.ttf", fontWeight = Font.FontWeight.BOLD),
        visual = Visual.EMPTY,
        text = "Player 3"
    )
    private val bot3 = Button(
        visual = CompoundVisual(
            ColorVisual(darkGrey),
            ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
        ),
        width = 50,
        height = 50,
        posX = bot1.posX,
        posY = player3Input.posY + player3Input.height / 2 - 25
    ).apply {
        onMouseClicked = { refreshAfterClickedBot(2) }
    }

    private val botTypeLabel3 = Button(
        font = Font(30, Color(0xAA6373), "DynaPuff Regular.ttf", fontWeight = Font.FontWeight.BOLD),
        visual = ColorVisual(greyRed),
        width = 2,
        height = 2,
        posX = bot3.posX + bot3.width/2-10,
        posY =  bot3.posY + bot3.height/2-10,
        alignment = Alignment.CENTER
    ).apply {
        isVisible = false
        onMouseClicked = { refreshAfterClickedBot(2) }
    }

    private val human3 = Button(
        visual = CompoundVisual(
            ColorVisual(darkGrey),
            ImageVisual("person_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
        ),
        width = 50,
        height = 50,
        posX = bot3.posX - 50 - 5,
        posY = bot3.posY
    ).apply {
        onMouseClicked = { refreshAfterClickedHuman(3) }
    }

    private val player4Input = TextField(
        prompt = "",
        width = 200,
        height = 75,
        posX = playerPane.posX,
        posY = playerInput2.posY + 150,
        font = Font(30, Color.WHITE, "DynaPuff Regular.ttf", fontWeight = Font.FontWeight.BOLD),
        visual = Visual.EMPTY,
        text = "Player 4"
    )

    private val bot4 = Button(
        visual = CompoundVisual(
            ColorVisual(darkGrey),
            ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
        ),
        width = 50,
        height = 50,
        posX = bot1.posX,
        posY = player4Input.posY + player4Input.height / 2 - 25
    ).apply {
        onMouseClicked = { refreshAfterClickedBot(3) }
    }

    private val botTypeLabel4 = Button(
        font = Font(30, Color(0xAA6373), "DynaPuff Regular.ttf", fontWeight = Font.FontWeight.BOLD),
        visual = ColorVisual(selectedButton),
        width = 2,
        height = 2,
        posX = bot4.posX + bot4.width/2-10,
        posY =  bot4.posY + bot4.height/2-10,
        alignment = Alignment.CENTER
    ).apply {
        isVisible = false
        onMouseClicked = { refreshAfterClickedBot(3) }
    }

    private val human4 = Button(
        visual = CompoundVisual(
            ColorVisual(darkGrey),
            ImageVisual("person_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
        ),
        width = 50,
        height = 50,
        posX = bot4.posX - 50 - 5,
        posY = bot4.posY
    ).apply {
        onMouseClicked = { refreshAfterClickedHuman(4) }
    }


    private fun addPlayer() {

        if (playerInputs.size >= 4) {
            return
        }

        val currentI = playerInputs.size


        if (currentI == 2 && !components.contains(player3Input)) {
            addComponents(player3Input, bot3, human3, botTypeLabel3)
            playerInputs.add(player3Input)
            println(1)
        } else if (currentI == 3 && components.contains(player3Input) && !components.contains(player4Input)) {
            addComponents(player4Input, human4, bot4, botTypeLabel4)
            playerInputs.add(player4Input)
            println(2)
        } else {
            println("else")
        }
    }

    private fun removePlayer() {

        if (playerInputs.size < 2) {
            return
        }
        val currentI = playerInputs.size
        if (currentI == 4 && components.contains(player4Input)) {
            removeComponents(player4Input, bot4, human4, botTypeLabel4)
            playerInputs.remove(player4Input)
            setFlagList[3] = false
            refreshAfterRemovePlayer(4)
        } else if (currentI == 3) {
            removeComponents(player3Input, bot3, human3, botTypeLabel3)
            playerInputs.remove(player3Input)
            setFlagList[2] = false
            refreshAfterRemovePlayer(3)
        } else {
            println("remove else")
        }
    }

    private var elkCard: ScoringCard? = null
    private var hawkCard: ScoringCard? = null
    private var bearCard: ScoringCard? = null
    private var salmonCard: ScoringCard? = null
    private var foxCard: ScoringCard? = null

    private fun updateVisual(card: ScoringCard, visualA: Label, visualB: Label) {
        if (card.isA) {
            visualA.visual = ColorVisual(selectedButton)
            visualB.visual = ColorVisual(darkGrey)
        } else {
            visualA.visual = ColorVisual(darkGrey)
            visualB.visual = ColorVisual(selectedButton)
        }
    }
    override fun refreshAfterSelectedScoreCards(
        elk: ScoringCard, hawk: ScoringCard, bear: ScoringCard,
        salmon: ScoringCard, fox: ScoringCard
    ) {


        updateVisual(elk, elkA, elkB)
        updateVisual(hawk, hawkA, hawkB)
        updateVisual(bear, bearA, bearB)
        updateVisual(salmon, salmonA, salmonB)
        updateVisual(fox, foxA, foxB)

        elkCard = elk
        hawkCard = hawk
        bearCard = bear
        salmonCard = salmon
        foxCard = fox
    }


    private fun startGame() {
        val players = mutableListOf<Player>() // Initialisierung der Liste

        // Scoring-Karten-Liste
        val scoringCards = listOfNotNull(elkCard, hawkCard, bearCard, salmonCard, foxCard)
        // Spieler 1 und 2 initialisieren
        if (playerTypeList[0] != null && playerTypeList[1] != null) {
            val type1 = playerTypeList[0]
            val type2 = playerTypeList[1]

            checkNotNull(type1)
            checkNotNull(type2)


            val player1 = Player(playerInput1.text, type1)
            val player2 = Player(playerInput2.text, type2)
            players.add(player1)
            players.add(player2)
        }

        // Zusätzliche Spieler basierend auf der Anzahl der Eingaben
        when (playerInputs.size) {
            3 -> {
                val type3 = playerTypeList[2]
                checkNotNull(type3)
                val player3 = Player(player3Input.text, type3)
                players.add(player3)
            }

            4 -> {
                val type3 = playerTypeList[2]
                checkNotNull(type3)
                val type4 = playerTypeList[3]
                checkNotNull(type4)
                val player3 = Player(player3Input.text, type3)
                val player4 = Player(player4Input.text, type4)
                players.add(player3)
                players.add(player4)
            }
        }
        val bot = botSpeed

        if(players.size >=2 && scoringCards.size ==5 && bot != null) {
            if(randomizeCheckBox.isCheckedProperty.value){
                players.shuffle()
            }
            rootService.gameService.startGame(players, scoringCards, bot)
        }

    }

    override fun refreshAfterRemovePlayer( number : Int) {

        if (number == 4){
            upFour.isVisible = false
            downThree.isVisible = false
        }else{
            upThree.isVisible = false
            downTwo.isVisible = false
        }
    }

    private fun switchPlayerTypeVisual(playerTyp: PlayerType, number:Int){
        when (playerTyp) {
            PlayerType.LOCAL -> {
                when (number){
                    1->{
                        refreshAfterClickedHuman(1)
                    }
                    2 -> {
                        refreshAfterClickedHuman(2)
                    }
                    3 ->{
                        refreshAfterClickedHuman(3)
                    }
                    4 ->{
                        refreshAfterClickedHuman(4)
                    }
                }
            }
            PlayerType.RANDOM -> {
                switchPlayerRandom(number)
            }
            else -> {
               switchPlayerTournament(number)
            }
        }
    }

    private fun switchPlayerTournament(number :Int){
        when (number){
            1->{
                bot1.visual = CompoundVisual(
                    ColorVisual(selectedButton),
                    ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
                )
                human1.visual = CompoundVisual(
                    ColorVisual(darkGrey), ImageVisual("person_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
                )
                botTypeLabel1.apply {
                    text = "T"
                    isVisible = true
                }
            }
            2 -> {
                bot2.visual = CompoundVisual(
                    ColorVisual(selectedButton),
                    ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
                )
                human2.visual = CompoundVisual(
                    ColorVisual(darkGrey), ImageVisual("person_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
                )
                botTypeLabel2.apply {
                    text = "T"
                    isVisible = true
                }
            }
            3 ->{
                bot3.visual = CompoundVisual(
                    ColorVisual(selectedButton),
                    ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
                )
                human3.visual = CompoundVisual(
                    ColorVisual(darkGrey), ImageVisual("person_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
                )
                botTypeLabel3.apply {
                    text = "T"
                    isVisible = true
                }
            }
            4 ->{
                bot4.visual = CompoundVisual(
                    ColorVisual(selectedButton),
                    ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
                )
                human4.visual = CompoundVisual(
                    ColorVisual(darkGrey),
                    ImageVisual("person_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
                )
                botTypeLabel4.apply {
                    text = "T"
                    isVisible = true
                }
            }
        }
    }

    private fun switchPlayerRandom(number :Int ){
        when (number){
            1->{
                bot1.visual = CompoundVisual(
                    ColorVisual(selectedButton),
                    ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
                )
                human1.visual = CompoundVisual(
                    ColorVisual(darkGrey),
                    ImageVisual("person_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
                )
                botTypeLabel1.apply {
                    text = "R"
                    isVisible = true
                }
            }
            2 -> {
                bot2.visual = CompoundVisual(
                    ColorVisual(selectedButton),
                    ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
                )
                human2.visual = CompoundVisual(
                    ColorVisual(darkGrey), ImageVisual("person_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
                )
                botTypeLabel2.apply {
                    text = "R"
                    isVisible = true
                }

            }
            3 ->{
                bot3.visual = CompoundVisual(
                    ColorVisual(selectedButton),
                    ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
                )
                human3.visual = CompoundVisual(
                    ColorVisual(darkGrey),
                    ImageVisual("person_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
                )
                botTypeLabel3.apply {
                    text = "R"
                    isVisible = true
                }

            }
            4 ->{
                bot4.visual = CompoundVisual(
                    ColorVisual(selectedButton),
                    ImageVisual("smart_toy_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
                )
                human4.visual = CompoundVisual(
                    ColorVisual(darkGrey),
                    ImageVisual("person_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
                )
                botTypeLabel4.apply {
                    text = "R"
                    isVisible = true
                }
            }
        }
    }


    private fun swapPlayerUp(playerType: PlayerType, playerName : String, index : Int){
        when (index) {
            1 -> {
                playerInput2.text = playerInput1.text
                playerInput1.text = playerName
                playerTypeList[1] = playerTypeList[0]
                playerTypeList[0] = playerType
                val playerTypeOne = playerTypeList[0]
                val playerTypeTwo = playerTypeList[1]
                checkNotNull(playerTypeTwo)
                checkNotNull(playerTypeOne)
                switchPlayerTypeVisual(playerTypeOne, 1)
                switchPlayerTypeVisual(playerTypeTwo, 2)
            }
            2 -> {
                player3Input.text = playerInput2.text
                playerInput2.text = playerName
                playerTypeList[2] = playerTypeList[1]
                playerTypeList[1] = playerType
                val playerTypeOne = playerTypeList[1]
                val playerTypeTwo = playerTypeList[2]
                checkNotNull(playerTypeTwo)
                checkNotNull(playerTypeOne)
                switchPlayerTypeVisual(playerTypeOne,2)
                switchPlayerTypeVisual(playerTypeTwo, 3)
            }
            3 -> {
                player4Input.text = player3Input.text
                player3Input.text = playerName
                playerTypeList[3] = playerTypeList[2]
                playerTypeList[2] = playerType
                val playerTypeOne = playerTypeList[2]
                val playerTypeTwo = playerTypeList[3]
                checkNotNull(playerTypeTwo)
                checkNotNull(playerTypeOne)
                switchPlayerTypeVisual(playerTypeOne,3)
                switchPlayerTypeVisual(playerTypeTwo, 4)
            }
        }
    }

    private fun swapPlayerdown(playerType: PlayerType, playerName : String, index : Int){
        when (index) {
            0 -> {
                playerInput2.text = playerInput1.text
                playerInput1.text = playerName
                playerTypeList[1] = playerTypeList[0]
                playerTypeList[0] = playerType
                val playerTypeOne = playerTypeList[0]
                val playerTypeTwo = playerTypeList[1]
                checkNotNull(playerTypeTwo)
                checkNotNull(playerTypeOne)
                switchPlayerTypeVisual(playerTypeOne, 1)
                switchPlayerTypeVisual(playerTypeTwo, 2)
            }
            1 -> {
                player3Input.text = playerInput2.text
                playerInput2.text = playerName
                playerTypeList[2] = playerTypeList[1]
                playerTypeList[1] = playerType
                val playerTypeOne = playerTypeList[1]
                val playerTypeTwo = playerTypeList[2]
                checkNotNull(playerTypeTwo)
                checkNotNull(playerTypeOne)
                switchPlayerTypeVisual(playerTypeOne, 2)
                switchPlayerTypeVisual(playerTypeTwo, 3)
            }
            2 -> {
                player4Input.text = player3Input.text
                player3Input.text = playerName
                playerTypeList[3] = playerTypeList[2]
                playerTypeList[2] = playerType
                val playerTypeOne = playerTypeList[2]
                val playerTypeTwo = playerTypeList[3]
                checkNotNull(playerTypeTwo)
                checkNotNull(playerTypeOne)
                switchPlayerTypeVisual(playerTypeOne, 3)
                switchPlayerTypeVisual(playerTypeTwo, 4)
            }
        }
    }

    override fun refreshAfterSwapPlayer(number: Int, playerType: PlayerType,playerName : String,up: Boolean) {
        if(up){
            swapPlayerUp(playerType, playerName,number)
        }else{
            swapPlayerdown(playerType, playerName,number)
        }
    }
}