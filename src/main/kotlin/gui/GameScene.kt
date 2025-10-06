package gui

import entity.HabitatTile
import entity.PlayerType
import service.RootService
import tools.aqua.bgw.animation.DelayAnimation
import tools.aqua.bgw.components.ComponentView
import tools.aqua.bgw.components.container.HexagonGrid
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.core.BoardGameScene

import tools.aqua.bgw.components.gamecomponentviews.HexagonView
import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.components.layoutviews.CameraPane
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.UIComponent
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.event.MouseButtonType
import tools.aqua.bgw.style.BorderColor
import tools.aqua.bgw.style.BorderWidth
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.*
import java.awt.Color
/**
 * Class for GameScene
 */
@Suppress ("LargeClass")
class GameScene (val rootService: RootService): BoardGameScene(1920, 1080,
    ImageVisual("Cascadia-Brettspiel-Kosmos-Review-Regeln.jpg")), Refreshable{
    private var selectedHexa : HexagonView? = null
    private var selectedHexaFlag = false
    private var placedHabitat = false
    private var placedWildLife = false
    private var occupiedHabitatTile : HexagonView? = null
    private var occupiedHabitatTileFlag = false
    private var habitatTileForType : HabitatTile? = null
    private var selectedCoordinate : Pair<Int,Int>? = null
    private var selectedCoordinateFlag = false
    private var selectedWildLifePlacementCoordinate : Pair<Int,Int>? = null
    private var selectedWildLifePlacementFlag = false
    private var selectedToken : TokenView? = null
    private var selectedTokenFlag = false
    private var pickedCombo = false
    private var rotatedLeft = false
    private var startedTurn = false
    private var discardedWildLife = false
    private val playerBoardList : MutableList<HexagonGrid<HexagonView>> = mutableListOf()
    private val indicesForActionTwo : MutableList<Int> = mutableListOf()
    private val flagListForACtionTwo : MutableList<Boolean> = mutableListOf(false,false,false,false)

    private val candidatePane = Pane<ComponentView>(
        posX = 100,
        posY = 350,
        width = 600,
        height = 400,
        visual = ImageVisual("candidatePane.png")
    ).apply {
        isVisible = false
    }

    private val gridPane = Pane<ComponentView> (
        posY = 0,
        posX = 0,
        width = 0,
        height = 0,
    ).apply {
        isVisible = true
    }
    private val cameraPane = CameraPane (
        posX = 1100-200,
        posY = 150,
        width = 800,
        height = 800,
        visual = ImageVisual("playArea.png"),
        target = gridPane
    ).apply {
        visual.borderWidth = BorderWidth(4)
        visual.borderColor = BorderColor(Color.BLACK)
        isVisible = false
        interactive = true
        isZoomLocked = true
        panMouseButton = MouseButtonType.RIGHT_BUTTON
    }



    private val pickCombo = Button(
        width = 240,
        height = 50,
        posX = 160,
        posY = 880,
        text = "Pick Combo",
        font = Font(26, Color.WHITE, "DynaPuff"),
        visual = ColorVisual(actionTwoOrange)
    ).apply {
        isVisible = false
        onMouseClicked = {
        val game = rootService.currentGame
        checkNotNull(game)
        if(selectedHexaFlag&&selectedTokenFlag){
            if (habitatTiles.indexOf(selectedHexa) == wildLifeTokens.indexOf(selectedToken)){
                val selectedWildLifeToken = game.availableTokens[wildLifeTokens.indexOf(selectedToken)]
                val selectedHabitatTile = game.availableTiles[habitatTiles.indexOf(selectedHexa)]
                checkNotNull(selectedWildLifeToken)
                checkNotNull(selectedHabitatTile)
                rootService.playerActionService.pickCombo(selectedWildLifeToken,
                    selectedHabitatTile)
                pickedCombo = true
            }else if(game.gameState.actionOne){
                val selectedWildLifeToken = game.availableTokens[wildLifeTokens.indexOf(selectedToken)]
                val selectedHabitatTile = game.availableTiles[habitatTiles.indexOf(selectedHexa)]
                checkNotNull(selectedWildLifeToken)
                checkNotNull(selectedHabitatTile)
                rootService.playerActionService.pickCombo(selectedWildLifeToken,
                    selectedHabitatTile)
                pickedCombo = true
            }else{
                selectedHexa = null
                selectedToken = null
                selectedHexaFlag = false
                selectedTokenFlag = false
            }
        }else{
            println("something's missing")
        }
    } }
    private val confirm = Button(
        width = 50,
        height = 50,
        posX = candidatePane.width/2 -25,
        posY = 350 / 2 + 120,
        font = Font(color = Color.WHITE, fontStyle = Font.FontStyle.ITALIC, size = 15,
            fontWeight = Font.FontWeight.BOLD),
        visual = CompoundVisual(
            ColorVisual(startButtonGreen),
            ImageVisual("check_24dp_000000_FILL0_wght400_GRAD0_opsz24.png"))
    ).apply {
        isVisible = false
        onMouseClicked = {
        if(selectedCoordinateFlag && pickedCombo && !placedHabitat){
            val playCoordinate = selectedCoordinate
            checkNotNull(playCoordinate)
            rootService.playerActionService.playHabitat(playCoordinate)

        }else if (selectedWildLifePlacementFlag && pickedCombo){ // placing WildLifeToken

            val potentialCoordinate = selectedWildLifePlacementCoordinate
            println("This is potentialCoordinate = $$potentialCoordinate")
            val game = rootService.currentGame
            checkNotNull(game)


            //testing
            for(tiles in game.playerList[game.currentPlayer].playerBoard){
                println("---------------------------------")
                println("Coordinate = ${tiles.coordinate}" )
                println ("WildLifeType = ${tiles.wildLifeType}")
                println ("IsKeystone =  ${tiles.isKeyStone}")
                println("---------------------------------")
            }
            checkNotNull(potentialCoordinate)
            if(rootService.tileAndTokenService.validateToken(potentialCoordinate)) {
                println("Placed WildLife")
                rootService.playerActionService.playWildlife(potentialCoordinate)
            }else{
                println("couldnt find token")
            }
        }else{
            println("something's missing")
        }
    } }

    private val actionSelectPane = Pane<UIComponent> (
        width = 300,
        height = 500,
        posX = 1920 / 2 - 300 / 2,
        posY = 1080 / 2 - 500 / 2,
        visual = ImageVisual("useNaturePane.png")
    ).apply { isVisible = false }

    private val actioneOne = Button(
        width = 240,
        height = 50,
        posX = 300 / 2 - 240 / 2,
        posY = 500 / 2 - 50 / 2 - 100,
        text = "Action One",
        font = Font(color = Color.WHITE, family = "DynaPuff"),
        visual = ColorVisual(greyRed)
    ).apply {
        isVisible = false
        onMouseClicked = {
            println("ACTION ONE")
            val game = rootService.currentGame
            checkNotNull(game)
            rootService.gameService.executeActionOne()
            refreshAfterActionOne()
        } }

    private val actioneTwo = Button(
        width = 240,
        height = 50,
        posX = 300 / 2 - 240 / 2,
        posY = 500 / 1.5 - 50 / 2,
        text = "Action Two",
        font = Font(color = Color.WHITE, family = "DynaPuff"),
        visual = ColorVisual(actionTwoOrange)
    ).apply {
        isVisible = false
        onMouseClicked = {
            println("ACTION TWO")
            val game = rootService.currentGame
            checkNotNull(game)
            println("Indices $indicesForActionTwo")
            rootService.gameService.executeActionTwo(indicesForActionTwo)
            refreshAfterActionTwo()
        }
    }



//    private val hex2 = HexagonView(
//        visual = ColorVisual(greyRed),
//        size = 70,
//        posX = 1920/15,
//        posY = 1080/2 -105-70
//    )
//
//
//    private val hex1 = HexagonView(
//        visual = ColorVisual(greyRed),
//        size = 70,
//        posX = hex2.posX,
//        posY = hex2.posY -190
//    )
//
//
//
//    private val hex3 = HexagonView(
//        visual = ColorVisual(greyRed),
//        size = 70,
//        posX = hex1.posX,
//        posY = hex2.posY + 190
//    )
//
//    private val hex4 = HexagonView(
//        visual = ColorVisual(greyRed),
//        size = 70,
//        posX = hex1.posX,
//        posY = hex3.posY + 190
//    )
//
//    private val tok1 = TokenView(
//        visual = ColorVisual(greyRed).apply {
//            backgroundRadius = BackgroundRadius(70) // Die Hälfte von width/height für einen perfekten Kreis
//        },
//        posX = hex1.posX + 200,
//        posY = hex1.posY,
//        width = 140,
//        height = 140
//    )
//
//    private val tok2 = TokenView(
//        visual = ColorVisual(greyRed).apply {
//            backgroundRadius = BackgroundRadius(70) // Die Hälfte von width/height für einen perfekten Kreis
//        },
//        posX = hex2.posX + 200,
//        posY = hex2.posY,
//        width = 140,
//        height = 140
//    )
//
//    private val tok3 = TokenView(
//        visual = ColorVisual(greyRed).apply {
//            backgroundRadius = BackgroundRadius(70) // Die Hälfte von width/height für einen perfekten Kreis
//        },
//        posX = hex3.posX + 200,
//        posY = hex3.posY,
//        width = 140,
//        height = 140
//    )
//
//    private val tok4 = TokenView(
//        visual = ColorVisual(greyRed).apply {
//            backgroundRadius = BackgroundRadius(70) // Die Hälfte von width/height für einen perfekten Kreis
//        },
//        posX = hex4.posX + 200,
//        posY = hex4.posY,
//        width = 140,
//        height = 140
//    )

    private val scoringCardsButton = Button(
        text = "Scoring Cards",
        font = Font(26, Color.WHITE, "DynaPuff"),
        visual = ColorVisual(subMenuBackroundGree),
        alignment = Alignment.CENTER,
        width = 240,
        height = 50,
        posX = 20,
        posY = 1080-20- 70
    ).apply {
        onMouseClicked = {rootService.playerActionService.onAllRefreshables { refreshAfterClickedSeeScoreCards()}}
    }

    private val pineconeButton = Button(
        width = 100,
        height = 100,
        posX = 1920/3 -50,
        posY = 1080/2 -10-100,
        visual = CompoundVisual(
            ColorVisual(darkGrey),
            ImageVisual("pine-cone_653583(2).png") )
    ).apply {
        onMouseClicked = {
            val game = rootService.currentGame
            checkNotNull(game)
            if (!game.gameState.actionOne && game.playerList[game.currentPlayer].natureToken != 0 && !pickedCombo) {
                rootService.playerActionService.useNature()
            } else {
                println("Either used nature token or none left")
            }
        }
    }

    //PLAYAREAS
    private var playAreaOne: HexagonGrid<HexagonView> = HexagonGrid<HexagonView>(
        coordinateSystem = HexagonGrid.CoordinateSystem.AXIAL,
        posX = 330,
        posY = 250,
    ).apply { isVisible = true }

    private var playAreaTwo: HexagonGrid<HexagonView> = HexagonGrid<HexagonView>(
        coordinateSystem = HexagonGrid.CoordinateSystem.AXIAL,
        posX = 330,
        posY = 250,
    ).apply { isVisible = true }

    private var playAreaThree: HexagonGrid<HexagonView> = HexagonGrid<HexagonView>(
        coordinateSystem = HexagonGrid.CoordinateSystem.AXIAL,
        posX = 330,
        posY = 250,
    ).apply { isVisible = true }

    private var playAreaFour: HexagonGrid<HexagonView> = HexagonGrid<HexagonView>(
        coordinateSystem = HexagonGrid.CoordinateSystem.AXIAL,
        posX = 330,
        posY = 250,
    ).apply { isVisible = true }

    private var habitatTiles: LinearLayout<HexagonView> = LinearLayout<HexagonView>(
        height = 200,
        width = 600,
        posX = -150,
        posY = 450,
        spacing = 200,
    ).apply {
        isVisible = false
        rotation = 90.0 }

    private var wildLifeTokens: LinearLayout<TokenView> = LinearLayout<TokenView>(
        height = 200,
        width = 600,
        posX = 50,
        posY = 450,
        spacing = 200,
    ).apply {
        isVisible = false
        rotation = 90.0 }

    private var habitatCandidate : LinearLayout<HexagonView> = LinearLayout(
        height = 100,
        width = 100,
        posX = candidatePane.width/4 - 50,
        posY = candidatePane.height/4 -50,
    )

    private var wildLifeCandidate: LinearLayout<TokenView> = LinearLayout(
        height = 60,
        width = 60,
        posX = candidatePane.width/4 + candidatePane.width/2 -30,
        posY = candidatePane.height/4 - 30,
    )

    private val overpopulationButton = Button(
        width = 100,
        height = 100,
        posX = pineconeButton.posX,
        posY = 1080/2 +10,
        visual = CompoundVisual(
            ColorVisual(darkGrey),
            ImageVisual("money_bag_24dp_000000_FILL0_wght400_GRAD0_opsz24.png"))
    ).apply{

        onMouseClicked = {
            val game = rootService.currentGame
            checkNotNull(game)
            if (game.gameState.overpopulationOfThree && !pickedCombo && !game.gameState.hasSwapped) {
                rootService.playerActionService.handleOverpopulationOfThree()
            }
        }
    }

    private val discardButton = Button(
        width = 50,
        height = 50,
        posX = candidatePane.width - 50 -10,
        posY = 10,
        visual = CompoundVisual(
            ColorVisual(ingameSubMenuGreen),
            ImageVisual("delete_24dp_000000_FILL0_wght400_GRAD0_opsz24.png"))
    ).apply{
        onMouseClicked = {
            val game = rootService.currentGame
            checkNotNull(game)
            if (pickedCombo && selectedTokenFlag) {
                rootService.playerActionService.discardWildlife()
            }
        }
    }

    private val gamePane = Pane<UIComponent>(
        width = 1280,
        height = 1080,
        posX = 640,
        posY = 0,
        visual = Visual.EMPTY
    )
    private val startTurnButton = Button(
        text = "Start Turn",
        font = scoringCardsButton.font,
        width = 240,
        height = 50,
        posX = 1280-120,
        posY = 1080/2 -25,
        visual = ColorVisual(startButtonGreen)
    ).apply { onMouseClicked = {
        rootService.playerActionService.startTurn()
    } }

    private val player1Pane = Pane<UIComponent>(
        width = 600,
        height = 500,
        posX = gamePane.posX,
        posY = gamePane.posY,
        visual = Visual.EMPTY
    )

    private val player2Pane = Pane<UIComponent>(
        width = 600,
        height = 500,
        posX = gamePane.posX + gamePane.width -600,
        posY = gamePane.posY,
        visual = Visual.EMPTY
    )

    private val player3Pane = Pane<UIComponent>(
        width = 600,
        height = 500,
        posX = player1Pane.posX,
        posY = gamePane.posY + gamePane.height - 500,
        visual = Visual.EMPTY
    ).apply {
        isVisible = false
    }

    private val player4Pane = Pane<UIComponent>(
        width = 600,
        height = 500,
        posX = player2Pane.posX,
        posY = player3Pane.posY,
        visual = Visual.EMPTY
    ).apply {
        isVisible = false
    }



    private val player1Name = Label(
        font = Font(30, Color.WHITE, "DynaPuff"),
        width = 200,
        height = 50,
        posX = player1Pane.posX,
        posY = player1Pane.posY,
        alignment = Alignment.CENTER
    )

    private val player2Name = Label(
        font = Font(30, Color.WHITE, "DynaPuff"),
        width = 200,
        height = 50,
        posX = player2Pane.posX + player2Pane.width - 200,
        posY = player2Pane.posY,
        alignment = Alignment.CENTER
    )

    private val player3Name = Label(
        font = Font(30, Color.WHITE, "DynaPuff"),
        width = 200,
        height = 50,
        posX = player3Pane.posX,
        posY = player3Pane.posY + player3Pane.height -50,
        alignment = Alignment.CENTER
    ).apply {
        isVisible = false
    }

    private val player4Name = Label(
        font = Font(30, Color.WHITE, "DynaPuff"),
        width = 200,
        height = 50,
        posX = player4Pane.posX + player4Pane.width - 200,
        posY = player3Name.posY,
        alignment = Alignment.CENTER
    ).apply {
        isVisible = false
    }

    private var playAreaPlayer1 = Pane<ComponentView>(
        posY = player2Pane.posY + player2Pane.height/2 - 100,
        posX = player3Pane.posX + player3Pane.width / 2 - 200,
        width = 400,
        height = 200,
        visual = ColorVisual.WHITE
    ).apply {
        rotation = -45.0
        isVisible = false
    }

    private var playAreaPlayer2 =Pane<ComponentView>(
        posX = player2Pane.posX + player2Pane.width / 2 - 200,
        posY = player2Pane.posY + player2Pane.height/2 - 100,
        width = 400,
        height = 200,
        visual = ColorVisual.WHITE
    ).apply {
        rotation= 45.0
        isVisible = false
    }

    private var playAreaPlayer3 = Pane<ComponentView>(
        posX = player3Pane.posX + player3Pane.width / 2 - 200,
        posY = player3Pane.posY + player3Pane.height/2 - 100,
        width = 400,
        height = 200,
        visual = ColorVisual.WHITE
    ).apply { rotation = 45.0
        isVisible = false}

    private var playAreaPlayer4 = Pane<ComponentView>(
        posX = player4Pane.posX + player4Pane.width / 2 - 200,
        posY = player4Pane.posY + player4Pane.height/2 - 100,
        width = 400,
        height = 200,
        visual = ColorVisual.WHITE
    ).apply {
        rotation = -45.0
        isVisible = false
    }


    private val pineConesPlayer1 = Label(
        font = Font(40, Color.WHITE, "DynaPuff"),
        width = 80,
        height = 80,
        visual = ImageVisual("pine-cone_653419.png"),
        alignment = Alignment.CENTER,
        posX = player1Name.posX + player1Name.width + 10,
        posY = 10
    )

    private val pineConesPlayer2 = Label(
        font = Font(40, Color.WHITE, "DynaPuff"),
        width = pineConesPlayer1.width,
        height = pineConesPlayer1.height,
        visual = ImageVisual("pine-cone_653419.png"),
        alignment = Alignment.CENTER,
        posX = player2Name.posX -80 - 10,
        posY = 10
    )

    private val pineConesPlayer3 = Label(
        font = Font(40, Color.WHITE, "DynaPuff"),
        width = pineConesPlayer1.width,
        height = pineConesPlayer1.height,
        visual = ImageVisual("pine-cone_653419.png"),
        alignment = Alignment.CENTER,
        posX = player3Name.posX + player3Name.width + 10,
        posY = 1080-80-10
    ).apply {
        isVisible = false
    }

    private val pineConesPlayer4 = Label(
        font = Font(40, Color.WHITE, "DynaPuff"),
        width = pineConesPlayer1.width,
        height = pineConesPlayer1.height,
        visual = ImageVisual("pine-cone_653419.png"),
        alignment = Alignment.CENTER,
        posX = player4Name.posX -80 - 10,
        posY = 1080-80-10
    ).apply {
        isVisible = false
    }

    private val yourTurnLabel1 = Label(
        text = "Your Turn!",
        font = Font(60, Color(0x1A9C52), "DynaPuff"),
        width = 200,
        height = 200,
        isWrapText = true,
        alignment = Alignment.CENTER,
        posX = player1Name.posX,
        posY = player1Name.posY + player1Name.height + 10
    ).apply {
        isVisible = false
    }

    private val yourTurnLabel2 = Label(
        text = "Your Turn!",
        font = Font(60, Color(0x1A9C52), "DynaPuff"),
        width = 200,
        height = 200,
        isWrapText = true,
        alignment = Alignment.CENTER,
        posX = player2Name.posX+player2Name.width-180,
        posY = player2Name.posY + player2Name.height + 10
    ).apply {
        isVisible = false
    }

    private val yourTurnLabel3 = Label(
        text = "Your Turn!",
        font = Font(60, Color(0x1A9C52), "DynaPuff"),
        width = 200,
        height = 200,
        isWrapText = true,
        alignment = Alignment.CENTER,
        posX = player3Name.posX,
        posY = player3Name.posY - 200-10
    ).apply {
        isVisible = false
    }

    private val yourTurnLabel4 = Label(
        text = "Your Turn!",
        font = Font(60, Color(0x1A9C52), "DynaPuff"),
        width = 200,
        height = 200,
        isWrapText = true,
        alignment = Alignment.CENTER,
        posX = player4Name.posX + player4Name.width -180,
        posY = player4Name.posY -200-10
    ).apply {
        isVisible = false
    }

    private val yourTurnList : MutableList<Label> = mutableListOf(yourTurnLabel1, yourTurnLabel2,
        yourTurnLabel3, yourTurnLabel4)

    private val rotateLeft = Button (
        width = 50,
        height = 50,
        posX = habitatCandidate.posX + habitatCandidate.width/2 - 50 +9 ,
        posY = habitatCandidate.posY + habitatCandidate.height +50,
        visual = CompoundVisual(
            ColorVisual(actionTwoOrange),
            ImageVisual("rotate_left_24dp_000000_FILL0_wght400_GRAD0_opsz24.png")
        )).apply {
        onMouseClicked = {
            if (selectedHexaFlag) {
                rotatedLeft = true
                rootService.playerActionService.rotateTile( 1)
            }
        }
    }

    private val rotateRight = Button (
        width = 50,
        height = 50,
        posX = rotateLeft.posX + 50 +20,
        posY = rotateLeft.posY,
        visual = CompoundVisual(
            ColorVisual(actionTwoOrange),
            ImageVisual("rotate_right_24dp_000000_FILL0_wght400_GRAD0_opsz24.png"))
    ).apply {
        onMouseClicked = {
            if(selectedHexaFlag) {
                rotatedLeft = false
                rootService.playerActionService.rotateTile(-1)
            }
        }
    }



    init {
        ImageVisual("Cascadia-Brettspiel-Kosmos-Review-Regeln.jpg").apply {
            opacity = 0.3 // Bild abdunkeln (0.0 = unsichtbar, 1.0 = vollständig sichtbar)
        }

        candidatePane.add(habitatCandidate)
        candidatePane.add(wildLifeCandidate)
        candidatePane.add(discardButton)
        candidatePane.add(rotateLeft)
        candidatePane.add(rotateRight)
        candidatePane.add(confirm)
        gridPane.add(playAreaOne)
        gridPane.add(playAreaTwo)
        gridPane.add(playAreaThree)
        gridPane.add(playAreaFour)
        actionSelectPane.add(actioneOne)
        actionSelectPane.add(actioneTwo)


        addComponents(//hex1, hex2, hex3, hex4, tok1, tok2, tok3, tok4,
            scoringCardsButton,
            pineconeButton, overpopulationButton, gamePane, startTurnButton,player1Pane, player2Pane, player3Pane,
            player4Pane, player1Name, player2Name, player3Name, player4Name, playAreaPlayer1,
            playAreaPlayer2, playAreaPlayer3, playAreaPlayer4, pineConesPlayer1, pineConesPlayer2, pineConesPlayer3,
            pineConesPlayer4, yourTurnLabel1, yourTurnLabel2, yourTurnLabel3, yourTurnLabel4,

            wildLifeTokens, habitatTiles, pickCombo, cameraPane, candidatePane)
    }
    private fun findNeighbours(row: Int, col: Int, playArea : HexagonGrid<HexagonView>){
            if (playArea[row + 1, col] !is HexagonView) {
                val hexagon = HexagonView(
                    size = 70,
                    visual = ColorVisual(darkGrey).apply { this.transparency = 0.7 }
                ).apply {
                    onMouseClicked = {
                        if (it.button == MouseButtonType.LEFT_BUTTON) {
                            println("Clicked on ${row + 1},$col")
                            selectCoordinate(Pair(row + 1, col), playArea)
                            //findNeighbours(row+1,col)
                        }
                    }
                }
                playArea[row + 1, col] = hexagon
            }
            if (playArea[row - 1, col] !is HexagonView) {
                val hexagon = HexagonView(
                    size = 70,
                    visual = ColorVisual(darkGrey).apply { this.transparency = 0.7 }
                ).apply {
                    onMouseClicked = {
                        if (it.button == MouseButtonType.LEFT_BUTTON) {
                            println("Clicked on ${row - 1},$col")
                            selectCoordinate(Pair(row - 1, col), playArea)
                            //findNeighbours(row+1,col)
                        }
                    }
                }
                playArea[row - 1, col] = hexagon
            }
            if (playArea[row, col + 1] !is HexagonView) {
                val hexagon = HexagonView(
                    size = 70,
                    visual = ColorVisual(darkGrey).apply { this.transparency = 0.7 }
                ).apply {
                    onMouseClicked = {
                        if (it.button == MouseButtonType.LEFT_BUTTON) {
                            println("Clicked on $row,${col + 1}")
                            selectCoordinate(Pair(row, col + 1), playArea)
                            //findNeighbours(row+1,col)
                        }
                    }
                }
                playArea[row, col + 1] = hexagon
            }
        findNeighbourHelper(row, col, playArea)
    }
    private fun findNeighbourHelper(row: Int, col: Int,playArea: HexagonGrid<HexagonView>){
        if (playArea[row, col - 1] !is HexagonView) {
            val hexagon = HexagonView(
                size = 70,
                visual = ColorVisual(darkGrey).apply { this.transparency = 0.7 }
            ).apply {
                onMouseClicked = {
                    if (it.button == MouseButtonType.LEFT_BUTTON) {
                        println("Clicked on $row,${col - 1}")
                        selectCoordinate(Pair(row, col - 1), playArea)
                        //findNeighbours(row+1,col)
                    }
                }
            }
            playArea[row, col - 1] = hexagon
        }
        if (playArea[row + 1, col - 1] !is HexagonView) {
            val hexagon = HexagonView(
                size = 70,
                visual = ColorVisual(darkGrey).apply { this.transparency = 0.7 }
            ).apply {
                onMouseClicked = {
                    if (it.button == MouseButtonType.LEFT_BUTTON) {
                        println("Clicked on ${row + 1},${col - 1}")
                        selectCoordinate(Pair(row + 1, col - 1), playArea)
                        //findNeighbours(row+1,col)
                    }
                }
            }
            playArea[row + 1, col - 1] = hexagon
        }
        if (playArea[row - 1, col + 1] !is HexagonView) {
            val hexagon = HexagonView(
                size = 70,
                visual = ColorVisual(darkGrey).apply { this.transparency = 0.7 }
            ).apply {
                onMouseClicked = {
                    if (it.button == MouseButtonType.LEFT_BUTTON) {
                        println("Clicked on ${row - 1},${col + 1}")
                        selectCoordinate(Pair(row - 1, col + 1), playArea)
                        //findNeighbours(row+1,col)
                    }
                }
            }
            playArea[row - 1, col + 1] = hexagon
        }

    }

    private fun getHabitatTileByCoordinate( coordinate: Pair<Int,Int>) {
        val game = rootService.currentGame
        checkNotNull(game)
        for( habitatTile in game.playerList[game.currentPlayer].playerBoard){
            val coordinateChosen = habitatTile.coordinate
            checkNotNull(coordinateChosen)
            if(coordinateChosen.first == coordinate.first && coordinateChosen.second == coordinate.second){
                habitatTileForType = habitatTile
            }
        }
    }

    private fun selectHexa (habitatTile : HexagonView, visualPath : String, wildLifeType: String){
        val game = rootService.currentGame
        checkNotNull(game)
        if (!selectedHexaFlag && !playerBoardList[game.currentPlayer].contains(habitatTile)) {
            selectedHexaFlag = true
            selectedHexa = habitatTile
            println("selected")
            refreshAfterSelectingTile(habitatTile, visualPath, wildLifeType)
        }else if(playerBoardList[game.currentPlayer].contains(habitatTile)){
            println("picked coordinates for wildLife TokenPlacement")
            //refreshAfterSelectWildLifePlacement()
        }else{
            selectedHexaFlag = false
            selectedHexa = null
            println("not selected")
            refreshAfterSelectingTile(habitatTile, visualPath, wildLifeType)
        }
    }

    private fun selectWildLifePlacement (coordinate: Pair<Int, Int>, visualPath: String
                                         ,habitatTile : HexagonView, wildLifeType: String ){
        val game = rootService.currentGame
        checkNotNull(game)
        if (!selectedWildLifePlacementFlag){
            selectedWildLifePlacementFlag = true
            selectedWildLifePlacementCoordinate = coordinate
            //reset habitatTile placing coordinate in case it set
            selectedCoordinate = null
            selectedCoordinateFlag = false
            occupiedHabitatTile = habitatTile
            occupiedHabitatTileFlag  = true
            println("Selected wildLife placement")
            refreshAfterSelectWildLifePlacement(coordinate, visualPath, habitatTile, wildLifeType)
        }else{
            selectedWildLifePlacementFlag = false
            selectedWildLifePlacementCoordinate = null
            selectedCoordinateFlag = false
            selectedCoordinate = null
            occupiedHabitatTile = null
            occupiedHabitatTileFlag = false
            println("not selected coordinate")
            refreshAfterSelectWildLifePlacement(coordinate, visualPath, habitatTile, wildLifeType)
        }
    }

    private fun selectCoordinate (coordinate : Pair<Int,Int>, playArea: HexagonGrid<HexagonView>){
        val game = rootService.currentGame
        checkNotNull(game)
        if (!selectedCoordinateFlag ){
            selectedWildLifePlacementFlag = false
            selectedWildLifePlacementCoordinate = null
            selectedCoordinateFlag = true
            selectedCoordinate = coordinate
            println(" = $selectedCoordinate")
            refreshAfterSelectCoordinate(coordinate, playArea)
        }else{
            selectedCoordinateFlag = false
            selectedCoordinate = null
            println("not selected coordinate")
            refreshAfterSelectCoordinate(coordinate, playArea)
        }
    }

    private fun selectedToken ( wildLifeToken : TokenView, path : String){
        val game = rootService.currentGame
        checkNotNull(game)
        if (!selectedTokenFlag){
            selectedTokenFlag = true
            selectedToken = wildLifeToken
            if(!flagListForACtionTwo[wildLifeTokens.indexOf(wildLifeToken)]) {
                indicesForActionTwo.add(wildLifeTokens.indexOf(wildLifeToken))
                flagListForACtionTwo[wildLifeTokens.indexOf(wildLifeToken)] = true
            }
            println("selected wildLifeToken")
            refreshAfterSelectingToken( wildLifeToken, path)

        }else{
            selectedTokenFlag = false
            selectedToken = null
            if(flagListForACtionTwo[wildLifeTokens.indexOf(wildLifeToken)]) {
                indicesForActionTwo.remove(wildLifeTokens.indexOf(wildLifeToken))
                flagListForACtionTwo[wildLifeTokens.indexOf(wildLifeToken)] = false
            }
            println("not selected")
            refreshAfterSelectingToken(wildLifeToken, path)
        }
    }

    /**
     * Hides all startTurn components.
     * */
    private fun hideStartTurnComponents(){
//        hex1.isVisible = false
//        hex2.isVisible = false
//        hex3.isVisible = false
//        hex4.isVisible = false
//        tok1.isVisible = false
//        tok2.isVisible = false
//        tok3.isVisible = false
//        tok4.isVisible = false
        gamePane.isVisible = false
        startTurnButton.isVisible = false
        playAreaPlayer1.isVisible = false
        playAreaPlayer2.isVisible = false
        playAreaPlayer3.isVisible = false
        playAreaPlayer4.isVisible = false
    }

    /**
     * Shows all startTurn components.
     * */
    private fun showStartTurnComponents(){
//        hex1.isVisible = true
//        hex2.isVisible = true
//        hex3.isVisible = true
//        hex4.isVisible = true
//        tok1.isVisible = true
//        tok2.isVisible = true
//        tok3.isVisible = true
//        tok4.isVisible = true
        gamePane.isVisible = true
        startTurnButton.isVisible = true
        player1Pane.isVisible = true
        player2Pane.isVisible = true
        player3Pane.isVisible = true
        player4Pane.isVisible = true
    }

    /**
     * shows all active game components
     * */
    private fun showActiveGameComponents(){
        wildLifeTokens.isVisible = true
        habitatTiles.isVisible = true
        confirm.isVisible = true
        pickCombo.isVisible = true
        cameraPane.isVisible = true
    }

    /**
     * hides all active game components
     * */
    private fun hideActiveGameComponents(){

        wildLifeTokens.isVisible = false
        habitatTiles.isVisible = false
        confirm.isVisible = false
        pickCombo.isVisible = false
        cameraPane.isVisible = false
        //actionSelectPane -> not needed
        //candidatePane -> not needed
    }

    private fun showOthersComponents(number: Int){
        val game = rootService.currentGame
        checkNotNull(game)
        when (number) {
            3 -> {
                player3Name.text = game.playerList[2].name
                pineConesPlayer3.text = game.playerList[2].natureToken.toString()
                pineConesPlayer3.isVisible = true
                player3Name.isVisible = true
                player3Pane.isVisible = true
                playAreaPlayer3.isVisible = false
            }

            4 -> {
                player3Name.text = game.playerList[2].name
                player4Name.text = game.playerList[3].name
                pineConesPlayer3.text = game.playerList[2].natureToken.toString()
                pineConesPlayer4.text = game.playerList[3].natureToken.toString()
                pineConesPlayer3.isVisible = true
                player3Name.isVisible = true
                player3Pane.isVisible = true
                playAreaPlayer3.isVisible = false
                pineConesPlayer4.isVisible = true
                player4Name.isVisible = true
                player4Pane.isVisible = true
                playAreaPlayer4.isVisible = false
            }

            else-> return

        }
    }

    private fun addPlayAres(){
        playerBoardList.add(playAreaOne)
        playerBoardList.add(playAreaTwo)
        playerBoardList.add(playAreaThree)
        playerBoardList.add(playAreaFour)
    }
    override fun refreshAfterStartGame() {
        val game = rootService.currentGame
        checkNotNull(game)
        addPlayAres()

        println("PLAYER TYPES [${game.playerList[0].playerType} , ${game.playerList[1].playerType}]")
        player1Name.text = game.playerList[0].name
        player2Name.text = game.playerList[1].name

        showOthersComponents(game.playerList.size)

        game.habitatTileList.apply { forEach {print("${it.id} ,") } }

        for (habitatTile in game.availableTiles){
            val wildeLifeType = habitatTile?.wildLifeType
            val habitatView = HexagonView(
                size = 70,
                visual = CompoundVisual(ImageVisual("${habitatTile?.id}.png"))).
            apply {
                rotation = -90.0
                onMouseClicked = {
                    selectHexa(this,"${habitatTile?.id}.png", wildeLifeType.toString() )
                }
            }
            checkNotNull(habitatTile)
            habitatTiles.add(habitatView)
        }

        //this.opacity = 0.3
        //gives visual to wildlifeTokens in availableTokens list
        //wildLifeTokens.clear()
        for (wildLifeToken in game.availableTokens){
            val wildLifeView = TokenView(
                height = 100,
                width = 100,
                visual = ImageVisual("${wildLifeToken?.wildLifeType}.png")
            ).apply {
                rotation = -90.00
                onMouseClicked = {
                    selectedToken(this, "${wildLifeToken?.wildLifeType}.png")
                } }
            checkNotNull(wildLifeToken)
            wildLifeTokens.add(wildLifeView)
        }

        wildLifeTokens.isVisible = true
        habitatTiles.isVisible = true


        pineConesPlayer1.text = game.playerList[0].natureToken.toString()
        pineConesPlayer2.text = game.playerList[1].natureToken.toString()



        for(playArea in playerBoardList) {
            playArea.isVisible = false
        }

        refreshAfterStartGameHelper()
    }

    private fun refreshAfterStartGameHelper(){
        val game = rootService.currentGame
        checkNotNull(game)
        val currentPlayer = game.currentPlayer
        yourTurnList[currentPlayer].isVisible = true

        for (i in 0 until game.playerList.size) {
            for (habitatTile in game.playerList[i].playerBoard) {
                val firstCoordinate = habitatTile.coordinate?.first
                val secondCoordinate = habitatTile.coordinate?.second
                checkNotNull(firstCoordinate)
                checkNotNull(secondCoordinate)
                val wildeLifeType = habitatTile.wildLifeType
                if (habitatTile.coordinate == Pair(0, 0) || habitatTile.coordinate == Pair(0, 1)
                    || habitatTile.coordinate == Pair(-1, 1)
                ) {
                    val habitatView = HexagonView(
                        size = 70,
                        visual = CompoundVisual(
                            ImageVisual("start${habitatTile.id}.png")
                        )
                    ).apply {
                        onMouseClicked = {
                            selectWildLifePlacement(Pair(firstCoordinate, secondCoordinate),
                                "start${habitatTile.id}.png" ,this, wildeLifeType.toString())
                            val placedCoordinate = Pair(firstCoordinate, secondCoordinate)
                            println("Selected Coordinate =  $placedCoordinate")
                        }
                    }
                    val starterTileCoordinate = habitatTile.coordinate
                    checkNotNull(starterTileCoordinate)
                    playerBoardList[i][starterTileCoordinate.first, starterTileCoordinate.second] =
                        habitatView
                    findNeighbours(
                        starterTileCoordinate.first,
                        starterTileCoordinate.second,
                        playerBoardList[i]
                    )
                }
            }
        }
    }

    override fun refreshAfterStartTurn() {
        val game = rootService.currentGame
        startedTurn = true
        checkNotNull(game)
        hideStartTurnComponents()
        showActiveGameComponents()

        val currentPlayer = game.playerList[game.currentPlayer]
        yourTurnList[game.currentPlayer].isVisible = false

        if (game.gameState.overpopulationOfThree && !pickedCombo && !game.gameState.hasSwapped){
            overpopulationButton.visual = CompoundVisual(ColorVisual(brightPlayerListGreen),
                ImageVisual("money_bag_24dp_000000_FILL0_wght400_GRAD0_opsz24.png"))
        }else{
            overpopulationButton.visual = CompoundVisual(ColorVisual(darkGrey),
                ImageVisual("money_bag_24dp_000000_FILL0_wght400_GRAD0_opsz24.png"))
        }
        if (currentPlayer.natureToken>0){
            pineconeButton.visual = CompoundVisual( ColorVisual(brightPlayerListGreen),
                ImageVisual("pine-cone_653583(2).png"))
        }
        else { pineconeButton.visual = CompoundVisual( ColorVisual(darkGrey),
            ImageVisual("pine-cone_653583(2).png")) }

        playerBoardList[game.currentPlayer].isVisible = true
        //loads visuals for starterTiles for every playerBoard

        pineConesPlayer1.text = game.playerList[0].natureToken.toString()
        pineConesPlayer2.text = game.playerList[1].natureToken.toString()

        when (game.playerList.size){
            3->{pineConesPlayer3.text = game.playerList[2].natureToken.toString()}
            4->{pineConesPlayer3.text = game.playerList[2].natureToken.toString()
                pineConesPlayer4.text = game.playerList[3].natureToken.toString()}
        }

    }

    override fun refreshAfterPlayHabitat(coordinate: Pair<Int, Int>) {
        val game = rootService.currentGame
        checkNotNull(game)
        val currentPlayer = game.playerList[game.currentPlayer]
        if(currentPlayer.playerType == PlayerType.BOT || currentPlayer.playerType == PlayerType.RANDOM){
            selectedCoordinate = coordinate
        }
        if (selectedHexa != null &&  selectedCoordinate != null){
            val setHexa = selectedHexa
            val setCoordinate = selectedCoordinate
            checkNotNull(setCoordinate)
            checkNotNull(setHexa)
            val playerBoard = game.playerList[game.currentPlayer].playerBoard
            val tile = playerBoard[playerBoard.size-1]
            //println("Habitat TYPE ${tile.habitatType}")
            //val type = game.playerList[game.currentPlayer].chosenTile?.habitatType
            setHexa.visual = CompoundVisual(ImageVisual("${tile.id}.png"))
            setHexa.onMouseClicked = {
                    selectWildLifePlacement(Pair(setCoordinate.first, setCoordinate.second),
                        "${tile.id}.png",setHexa, tile.wildLifeType.toString())
                    println("Selected Coordinate =  $setCoordinate")
            }
            habitatCandidate.remove(setHexa)
            playerBoardList[game.currentPlayer][setCoordinate.first,setCoordinate.second] = setHexa
            findNeighbours(setCoordinate.first,setCoordinate.second, playerBoardList[game.currentPlayer])
            selectedHexa = null
            selectedCoordinate = null
            selectedCoordinateFlag = false
            selectedHexaFlag = false
            placedHabitat = true

            if (placedWildLife || discardedWildLife){
                delayForEndTurn()
                //rootService.gameService.endTurn()
            }

        }else{
            println("Something's missing")
            selectedHexa = null
            selectedCoordinate = null
            selectedHexaFlag = false
            selectedTokenFlag = false
            pickedCombo = false
            selectedToken = null
            selectedTokenFlag = false
        }
    }

    override fun refreshAfterSelectingTile( hexagonView: HexagonView, path : String, wildLifeType : String) {
        if (selectedHexaFlag){
            hexagonView.visual = CompoundVisual( ImageVisual(path), ImageVisual("selectedTile.png"))
        }else{
            hexagonView.visual = CompoundVisual( ImageVisual(path))
        }
    }

    override fun refreshAfterSelectingToken( tokenView: TokenView, path: String) {
        if(selectedTokenFlag){
            tokenView.visual = CompoundVisual( ImageVisual(path), ImageVisual("selectedToken.png"))
        }else{
            tokenView.visual = CompoundVisual( ImageVisual(path))
        }
    }

    override fun refreshAfterPickCombo() {
        val game = rootService.currentGame
        checkNotNull(game)
        val currentPlayer = game.playerList[game.currentPlayer]
        if(currentPlayer.playerType == PlayerType.BOT || currentPlayer.playerType == PlayerType.RANDOM){
            val tileIndex = game.gameState.selectedTileIndex
            val tokenIndex = game.gameState.selectedTokenIndex
            checkNotNull(tileIndex)
            checkNotNull(tokenIndex)
            selectedHexa =  habitatTiles.elementAt(tileIndex)
            selectedToken = wildLifeTokens.elementAt(tokenIndex)
        }
        habitatTiles.clear()
        selectedHexa?.rotation = 0.0
        val hexa = selectedHexa
        checkNotNull(hexa)
        habitatCandidate.add(hexa)
        wildLifeTokens.clear()
        selectedToken?.rotation = 0.0
        val token = selectedToken
        checkNotNull(token)
        wildLifeCandidate.add(token)
        candidatePane.isVisible = true
        pickCombo.isVisible = false
    }

    override fun refreshAfterUseNature() {
        indicesForActionTwo.clear()
        addComponents(actionSelectPane)
        actionSelectPane.isVisible = true
        actioneOne.isVisible = true
        actioneTwo.isVisible = true
    }

    override fun refreshAfterActionOne() {
        val game = rootService.currentGame
        checkNotNull(game)
        val currentPlayer = game.playerList[game.currentPlayer]
        actionSelectPane.isVisible = false
        actioneOne.isVisible = false
        actioneTwo.isVisible = false
        if (currentPlayer.natureToken>0){
            pineconeButton.visual = CompoundVisual( ColorVisual(brightPlayerListGreen),
                ImageVisual("pine-cone_653583(2).png"))
        }
        removeComponents(actionSelectPane)

    }

    override fun refreshAfterActionTwo() {
        actionSelectPane.isVisible = false
        actioneOne.isVisible = false
        actioneTwo.isVisible = false
        wildLifeTokens.clear()
        val game = rootService.currentGame
        checkNotNull(game)
        val currentPlayer = game.playerList[game.currentPlayer]
        for (wildLifeToken in game.availableTokens){
            val wildLifeView = TokenView(
                height = 100,
                width = 100,
                visual = ImageVisual("${wildLifeToken?.wildLifeType}.png")
            ).apply {
                rotation = -90.00
                onMouseClicked = {
                    selectedToken(this, "${wildLifeToken?.wildLifeType}.png")
                } }
            checkNotNull(wildLifeToken)
            wildLifeTokens.add(wildLifeView)
        }
        if (currentPlayer.natureToken>0){
            pineconeButton.visual = CompoundVisual( ColorVisual(brightPlayerListGreen),
                ImageVisual("pine-cone_653583(2).png"))
        }
        removeComponents(actionSelectPane)
    }

    override fun refreshAfterDiscardWildLife() {
        wildLifeCandidate.clear()
        discardedWildLife = true
        if (placedHabitat){
            delayForEndTurn()
            //rootService.gameService.endTurn()
        }
    }

    override fun refreshAfterChangeWildLife() {
            wildLifeTokens.clear()
            val game = rootService.currentGame
            checkNotNull(game)
            for (i in 0 .. 3) {
                val wildLifeView = TokenView(
                    height = 100,
                    width = 100,
                    visual = ImageVisual("${game.availableTokens[i]?.wildLifeType}.png")
                ).apply {
                    rotation = -90.00
                    onMouseClicked = {
                        selectedToken(this, "${game.availableTokens[i]?.wildLifeType}.png")
                    }
                }
                wildLifeTokens.add(wildLifeView)
            }
        overpopulationButton.visual = CompoundVisual(
            ColorVisual(darkGrey),
            ImageVisual("money_bag_24dp_000000_FILL0_wght400_GRAD0_opsz24.png"))
    }

    override fun refreshAfterRotateTile() {
        habitatCandidate.clear()
        if(rotatedLeft){
            val hexa = selectedHexa
            checkNotNull(hexa)
            hexa.rotation  += -60.0
            rotatedLeft = false
            habitatCandidate.add(hexa)
        }else{
            val hexa = selectedHexa
            checkNotNull(hexa)
            hexa.rotation  += 60.0
            habitatCandidate.add(hexa)
        }
    }

    override fun refreshAfterPlayWildLife(coordinate: Pair<Int, Int>) {
        val game = rootService.currentGame
        checkNotNull(game)
        val currentPlayer = game.playerList[game.currentPlayer]
        if(currentPlayer.playerType == PlayerType.BOT || currentPlayer.playerType == PlayerType.RANDOM){
            selectedWildLifePlacementCoordinate = coordinate
            occupiedHabitatTile = playerBoardList[game.currentPlayer][coordinate.first,coordinate.second]
        }
        val setCoordinate = selectedWildLifePlacementCoordinate
        checkNotNull(setCoordinate)
        getHabitatTileByCoordinate(setCoordinate)
        val neededHabitatTile = habitatTileForType
        val type = habitatTileForType?.containedToken
        checkNotNull(neededHabitatTile)
        checkNotNull(type)
        val occupied = occupiedHabitatTile
        checkNotNull(occupied)
        if(setCoordinate == Pair(0,0) || setCoordinate == Pair(0,1) || setCoordinate == Pair(-1,1)) {
            occupied.onMouseClicked = null
            occupied.visual = CompoundVisual(
                ImageVisual("start${neededHabitatTile.id}.png"),
                ColorVisual(Color.BLACK).apply { this.transparency = 0.3 },
                ImageVisual("${type}_small.png")
            )
            playerBoardList[game.currentPlayer][setCoordinate.first, setCoordinate.second] = occupied
        }else{
            occupied.onMouseClicked = null
            occupied.visual = CompoundVisual(
                ImageVisual("${neededHabitatTile.id}.png"),
                ColorVisual(Color.BLACK).apply { this.transparency = 0.3 },
                ImageVisual("${type}_small.png")
            )
            playerBoardList[game.currentPlayer][setCoordinate.first, setCoordinate.second] = occupied
        }
        wildLifeCandidate.clear()

        //reseting all flags and variables
        placedWildLife = true
        selectedWildLifePlacementFlag = false
        selectedWildLifePlacementCoordinate = null
        selectedToken = null
        selectedTokenFlag = false

        if (placedHabitat){
            delayForEndTurn()
            //rootService.gameService.endTurn()
        }

        println("[GUI] Used WildLife Token.")
    }

    private fun delayForEndTurn (){
        val game = rootService.currentGame
        checkNotNull(game)
        val gameScene = this
        gameScene.lock()
        gameScene.playAnimation(DelayAnimation(game.gameSpeed).apply{
            onFinished = {gameScene.unlock()
            rootService.gameService.endTurn()}
        })
    }

    private fun refreshComponents(){
        selectedHexa  = null
        selectedHexaFlag = false
        placedHabitat = false
        placedWildLife = false
        discardedWildLife = false
        occupiedHabitatTile  = null
        occupiedHabitatTileFlag = false
        habitatTileForType  = null
        selectedCoordinate = null
        selectedCoordinateFlag = false
        selectedWildLifePlacementCoordinate = null
        selectedWildLifePlacementFlag = false
        selectedToken = null
        selectedTokenFlag = false
        pickedCombo = false
        rotatedLeft = false
        startedTurn = false
        showStartTurnComponents()
        hideActiveGameComponents()
    }

    override fun refreshAfterEndTurn() {
        refreshComponents()
        candidatePane.isVisible = false
        for(playAreas in playerBoardList){
            playAreas.isVisible = false
        }

        val game = rootService.currentGame
        checkNotNull(game)
        val currentPlayer = game.currentPlayer
        yourTurnList[currentPlayer].isVisible=true

        wildLifeTokens.clear()
        habitatTiles.clear()

        for (habitatTile in game.availableTiles){
            val wildeLifeType = habitatTile?.wildLifeType
            val habitatView = HexagonView(
                size = 70,
                visual = CompoundVisual(ImageVisual("${habitatTile?.id}.png"))).
            apply {
                rotation = -90.0
                onMouseClicked = {
                    selectHexa(this, "${habitatTile?.id}.png",  wildeLifeType.toString())
                }
            }
            checkNotNull(habitatTile)
            habitatTiles.add(habitatView)
        }

        //this.opacity = 0.3
        //gives visual to wildlifeTokens in availableTokens list
        //wildLifeTokens.clear()
        for (wildLifeToken in game.availableTokens){
            val wildLifeView = TokenView(
                height = 100,
                width = 100,
                visual = ImageVisual("${wildLifeToken?.wildLifeType}.png")
            ).apply {
                rotation = -90.00
                onMouseClicked = {
                    selectedToken(this, "${wildLifeToken?.wildLifeType}.png")
                } }
            checkNotNull(wildLifeToken)
            wildLifeTokens.add(wildLifeView)
        }

        habitatTiles.isVisible = true
        wildLifeTokens.isVisible = true

        if (game.gameState.overpopulationOfThree){
            overpopulationButton.visual = CompoundVisual(ColorVisual(brightPlayerListGreen),
                ImageVisual("money_bag_24dp_000000_FILL0_wght400_GRAD0_opsz24.png"))
        }else{
            CompoundVisual(
                ColorVisual(darkGrey),
                ImageVisual("money_bag_24dp_000000_FILL0_wght400_GRAD0_opsz24.png"))
        }
    }

    override fun refreshAfterSelectCoordinate( coordinate: Pair<Int, Int>, playArea: HexagonGrid<HexagonView>) {
        if(selectedCoordinateFlag){
            playArea[coordinate.first,coordinate.second]?.visual = ColorVisual(selectedCoordinateOrange)
        }else{
            playArea[coordinate.first,coordinate.second]?.visual = ColorVisual(darkGrey)
                .apply { this.transparency = 0.7 }
        }

    }

    override fun refreshAfterSelectWildLifePlacement(coordinate: Pair<Int, Int>, visualPath: String
                                                     ,habitatTile : HexagonView, wildLifeType: String ) {
        if(selectedWildLifePlacementFlag) {
            habitatTile.visual = CompoundVisual(ImageVisual(visualPath),
                ImageVisual("selectedWildLifePlacement.png"))
        }else{
            habitatTile.visual = CompoundVisual(ImageVisual(visualPath))
        }
    }


    override fun refreshAfterPhaseOneRandom() {
        val game = rootService.currentGame
        checkNotNull(game)
        val gameScene = this
        gameScene.lock()
        gameScene.playAnimation(DelayAnimation(game.gameSpeed).apply{
            onFinished = {gameScene.unlock()
            rootService.botService.handlePhase2Random()}
        })
    }

    override fun refreshAfterPhaseTwoRandom() {
        val game = rootService.currentGame
        checkNotNull(game)
        val gameScene = this
        gameScene.lock()
        gameScene.playAnimation(DelayAnimation(game.gameSpeed).apply{
            onFinished = {gameScene.unlock()
                rootService.botService.handlePhase3Random()}
        })
    }

    override fun refreshAfterPhaseThreeRandom() {
        val game = rootService.currentGame
        checkNotNull(game)
        val gameScene = this
        gameScene.lock()
        gameScene.playAnimation(DelayAnimation(game.gameSpeed).apply{
            onFinished = {gameScene.unlock()
                rootService.botService.handlePhase4Random()}
        })
    }


    override fun refreshAfterPhaseOneTournament() {
        val game = rootService.currentGame
        checkNotNull(game)
        val gameScene = this
        gameScene.lock()
        gameScene.playAnimation(DelayAnimation(game.gameSpeed).apply{
            onFinished = {gameScene.unlock()
                rootService.botService.handlePhase2Tournament()}
        })
    }

    override fun refreshAfterPhaseTwoTournament() {
        val game = rootService.currentGame
        checkNotNull(game)
        val gameScene = this
        gameScene.lock()
        gameScene.playAnimation(DelayAnimation(game.gameSpeed).apply{
            onFinished = {gameScene.unlock()
                rootService.botService.handlePhase3Tournament()}
        })
    }

    override fun refreshAfterPhaseThreeTournament() {
        val game = rootService.currentGame
        checkNotNull(game)
        val gameScene = this
        gameScene.lock()
        gameScene.playAnimation(DelayAnimation(game.gameSpeed).apply{
            onFinished = {gameScene.unlock()
                rootService.botService.handlePhase4Tournament()}
        })
    }

    /**
     * Result screen nur bei einem aufgerufen (Netzwerk)
     *
     * WildLifeTokenList im Netzwerk nicht vernünftig Synchronisiert.
     * */
}