package gui

import entity.Player
import entity.WildLifeType
import service.RootService
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.UIComponent
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.style.BackgroundRadius
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual
import tools.aqua.bgw.visual.Visual
import tools.aqua.bgw.components.uicomponents.Button
import java.awt.Color
/**
 * Class for ResultMenuScene
 */
class ResultMenuScene(val rootService: RootService) : MenuScene(1920, 1080,
    ImageVisual("Cascadia-Brettspiel-Kosmos-Review-Regeln.jpg")), Refreshable {

    private val roundedVisual = ColorVisual(menuBackroundGreen).apply {
        //borderRadius = BorderRadius(20)
        backgroundRadius = BackgroundRadius(20)

    }
    private val overlayPane = Pane<UIComponent>(
        posX = 1920/2 - 1680/2,
        posY = 1080/2-840/2,
        width = 1680,
        height= 840,
        visual= roundedVisual
    )

    private val titleFont = Font(
        size = 70,
        color = Color.WHITE,
        family = "DynaPuff",
        fontWeight = Font.FontWeight.BOLD,
        fontStyle = Font.FontStyle.NORMAL,
    )

    private val resultLable = Label(
        text = "Results",
        font = titleFont,
        width = 500,
        height = 100,
        posY = overlayPane.posY+20,
        posX = overlayPane.posX+1680/2-250,
        alignment = Alignment.CENTER,
        visual = Visual.EMPTY
    )

    private val winnerPane = Pane<UIComponent>(
        width = overlayPane.width - 100,
        height = overlayPane.height/2,
        posX = overlayPane.posX + 50,
        posY = overlayPane.posY + overlayPane.height/4,
        visual = ColorVisual(subMenuBackroundGree)
    )

    private val winnerLabel = Label(
        text = "-Winner-",
        font = Font(50, Color.WHITE, "DynaPuff"),
        width = 250,
        height = 70,
        posX = winnerPane.posX + winnerPane.width/2 - 125,
        posY = winnerPane.posY,
        alignment = Alignment.CENTER,
        visual = Visual.EMPTY
    )

//    private val bonusLabel = Label(
//        text = "-Bonus-",
//        font = Font(50, Color.WHITE, "DynaPuff"),
//        width = 250,
//        height = 70,
//        posX = overlayPane.posX + overlayPane.width/4 + overlayPane.width/2,
//        posY = winnerPane.posY,
//        alignment = Alignment.CENTER,
//        visual = Visual.EMPTY
//    )

    private val winnerNameLabel = Label(
        visual = ColorVisual(winnergreen),
        width = 300,
        height = 50,
        posX = winnerLabel.posX + winnerLabel.width/2 - 150,
        posY = winnerLabel.posY+winnerLabel.height,
        alignment = Alignment.CENTER,
        font = Font(46, Color.WHITE, "DynaPuff")
    )

    private val scoreLabel = Label(
        text = "Total: xxx",  //Test
        visual = Visual.EMPTY,
        width = 250,
        height = 70,
        posX = winnerLabel.posX + winnerLabel.width/2 - 125,
        posY = winnerNameLabel.posY + winnerNameLabel.height,
        alignment = Alignment.CENTER,
        font = Font(50, Color.WHITE, "DynaPuff")
    )

    private val bearPane = Pane<UIComponent>(
        visual = ColorVisual(ingameSubMenuGreen),
        width = 180,
        height = 210,
        posX = winnerLabel.posX + winnerLabel.width/2 - 90 ,
        posY = scoreLabel.posY + scoreLabel.height,
    )

    private val hawkPane = Pane<UIComponent>(
        visual = ColorVisual(ingameSubMenuGreen),
        width = 180,
        height = 210,
        posX = bearPane.posX -180 -10 ,
        posY = bearPane.posY
    )

    private val elkPane = Pane<UIComponent>(
        visual = ColorVisual(ingameSubMenuGreen),
        width = 180,
        height = 210,
        posX = hawkPane.posX -180 -10 ,
        posY = bearPane.posY
    )

    private val salmonPane = Pane<UIComponent>(
        visual = ColorVisual(ingameSubMenuGreen),
        width = 180,
        height = 210,
        posX = bearPane.posX +180 +10 ,
        posY = bearPane.posY
    )

    private val foxPane = Pane<UIComponent>(
        visual = ColorVisual(ingameSubMenuGreen),
        width = 180,
        height = 210,
        posX = salmonPane.posX +180 +10 ,
        posY = bearPane.posY
    )

    private val bearLabel = Label(
        text = "BEAR",
        font = Font(30, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        width = 100,
        height = 40,
        posX = bearPane.posX + 90 - 50,
        posY = bearPane.posY
    )

    private val bearScore = Label(
        text = "xxx", //Test
        alignment = Alignment.CENTER,
        font = bearLabel.font,
        width = 100,
        height = 40,
        posX = bearPane.posX + bearPane.width/2-50,
        posY = bearPane.posY + bearPane.height/2-20
    )

    private val hawkLabel = Label(
        text = "HAWK",
        font = Font(30, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        width = 100,
        height = 40,
        posX = hawkPane.posX + 90 - 50,
        posY = hawkPane.posY
    )

    private val hawkScore = Label(
        text = "xxx", //Test
        alignment = Alignment.CENTER,
        font = bearLabel.font,
        width = 100,
        height = 40,
        posX = hawkPane.posX + hawkPane.width/2-50,
        posY = hawkPane.posY + hawkPane.height/2-20
    )

    private val elkLabel = Label(
        text = "ELK",
        font = Font(30, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        width = 100,
        height = 40,
        posX = elkPane.posX + 90 - 50,
        posY = elkPane.posY
    )

    private val elkScore = Label(
        text = "xxx", //Test
        alignment = Alignment.CENTER,
        font = bearLabel.font,
        width = 100,
        height = 40,
        posX = elkPane.posX + elkPane.width/2-50,
        posY = elkPane.posY + elkPane.height/2-20
    )

    private val salmonLabel = Label(
        text = "SALMON",
        font = Font(30, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        width = 140,
        height = 40,
        posX = salmonPane.posX + 90 - 70,
        posY = bearPane.posY
    )

    private val salmonScore = Label(
        text = "xxx", //Test
        alignment = Alignment.CENTER,
        font = bearLabel.font,
        width = 100,
        height = 40,
        posX = salmonPane.posX + salmonPane.width/2-50,
        posY = bearPane.posY + bearPane.height/2-20
    )

    private val foxLabel = Label(
        text = "FOX",
        font = Font(30, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
        width = 100,
        height = 40,
        posX = foxPane.posX + 90 - 50,
        posY = bearPane.posY
    )

    private val foxScore = Label(
        text = "xxx", //Test
        alignment = Alignment.CENTER,
        font = bearLabel.font,
        width = 100,
        height = 40,
        posX = foxPane.posX + foxPane.width/2-50,
        posY = bearPane.posY + bearPane.height/2-20
    )

//    private val bonusPane = Pane<UIComponent>(
//        visual = ColorVisual(lightergrey),
//        width = 300,
//        height = 300,
//        posX = bonusLabel.posX + bonusLabel.width/2 -150,
//        posY = bonusLabel.posY + bonusLabel.height + 10,
//    )

    private val borderwinnerPane = winnerPane.posY+winnerPane.height
    private val borderOverlay = overlayPane.posY+ overlayPane.height
    private val difference = borderOverlay - borderwinnerPane

    private val thirdPlayerInfo = Pane<UIComponent>(
        visual = ColorVisual(greyRed),
        width = 500,
        height = 70,
        posX = 1920/2 -250,
        posY = borderwinnerPane+difference/2-35,
    ).apply {
        isVisible = false
    }

    private val secondPlayerInfo = Pane<UIComponent>(
        visual = ColorVisual(greyRed),
        width = 500,
        height = 70,
        posX = thirdPlayerInfo.posX - 500 -20,
        posY = thirdPlayerInfo.posY,
    )

    private val fourthPlayerInfo = Pane<UIComponent>(
        visual = ColorVisual(greyRed),
        width = 500,
        height = 70,
        posX = thirdPlayerInfo.posX + 500 +20,
        posY = thirdPlayerInfo.posY,
    ).apply {
        isVisible = false
    }

    private val scoringCardsThird = Button(
        text = "Scoring Cards",
        font = Font(20, Color.WHITE, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = ColorVisual(subMenuBackroundGree),
        width = 200,
        height = 50,
        posX = thirdPlayerInfo.posX + thirdPlayerInfo.width/2-100,
        posY = thirdPlayerInfo.posY + thirdPlayerInfo.height + 10,
        ).apply {
            onMouseClicked = {rootService.playerActionService.onAllRefreshables { openOtherScores(2) }}
            isVisible = false
        }

    private val scoringCardsSecond = Button(
        text = "Scoring Cards",
        font = Font(20, Color.WHITE, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = ColorVisual(subMenuBackroundGree),
        width = 200,
        height = 50,
        posX = secondPlayerInfo.posX + secondPlayerInfo.width/2-100,
        posY = secondPlayerInfo.posY + secondPlayerInfo.height + 10,
    ).apply {
        onMouseClicked = {rootService.playerActionService.onAllRefreshables { openOtherScores(1) }}
    }

    private val scoringCardsFourth = Button(
        text = "Scoring Cards",
        font = Font(20, Color.WHITE, "DynaPuff"),
        alignment = Alignment.CENTER,
        visual = ColorVisual(subMenuBackroundGree),
        width = 200,
        height = 50,
        posX = fourthPlayerInfo.posX + fourthPlayerInfo.width/2-100,
        posY = fourthPlayerInfo.posY + fourthPlayerInfo.height + 10,
    ).apply {
        isVisible = false
        onMouseClicked = {rootService.playerActionService.onAllRefreshables { openOtherScores(3) }}
    }

    private val thirdName = Label(
        width = 200,
        height = 70,
        posX = thirdPlayerInfo.posX,
        posY = thirdPlayerInfo.posY + thirdPlayerInfo.height/2 -35,
        text = "Player 3",
        font = Font(30, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
    ).apply {
        isVisible = false
    }

    private val thirdScore = Label(
        width = 200,
        height = 70,
        posX = thirdPlayerInfo.posX + thirdPlayerInfo.width -200,
        posY = thirdName.posY,
        alignment = Alignment.CENTER,
        text = "Total: xxx", //Test,
        font = Font(30, Color.WHITE, "DynaPuff"),
    ).apply {
        isVisible = false
    }

    private val secondName = Label(
        width = 200,
        height = 70,
        posX = secondPlayerInfo.posX,
        posY = thirdName.posY,
        font = Font(30, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
    )

    private val secondScore = Label(
        width = 200,
        height = 70,
        posX = secondPlayerInfo.posX + secondPlayerInfo.width -200,
        posY = secondName.posY,
        alignment = Alignment.CENTER,
        text = "Total: xxx", //Test,
        font = Font(30, Color.WHITE, "DynaPuff"),
    )

    private val fourthName = Label(
        width = 200,
        height = 70,
        posX = fourthPlayerInfo.posX,
        posY = thirdName.posY,
        text = "Player 4",
        font = Font(30, Color.BLACK, "DynaPuff"),
        alignment = Alignment.CENTER,
    ).apply {
        isVisible = false
    }

    private val fourthScore = Label(
        width = 200,
        height = 70,
        posX = fourthPlayerInfo.posX + fourthPlayerInfo.width -200,
        posY = fourthName.posY,
        alignment = Alignment.CENTER,
        text = "Total: xxx", //Test,
        font = Font(30, Color.WHITE, "DynaPuff"),
    ).apply {
        isVisible = false
    }

    init {
        ImageVisual("Cascadia-Brettspiel-Kosmos-Review-Regeln.jpg").apply {
            opacity = 0.3 // Bild abdunkeln (0.0 = unsichtbar, 1.0 = vollständig sichtbar)
        }

        addComponents(overlayPane, resultLable, winnerPane, winnerLabel, winnerNameLabel, scoreLabel, bearPane,
            hawkPane, elkPane, salmonPane, foxPane, bearLabel, bearScore, hawkScore, hawkLabel, elkLabel, elkScore,
            salmonLabel, salmonScore, foxScore, foxLabel, secondPlayerInfo,
            scoringCardsSecond, secondScore, secondName, thirdPlayerInfo, thirdName, thirdScore, scoringCardsThird,
            fourthPlayerInfo, scoringCardsFourth,
            fourthScore, fourthName
        )

    }


    private val winner : MutableList<Player> = mutableListOf()

    private fun setVisibilityForThirdPlayer () {
        thirdPlayerInfo.isVisible = true
        thirdName.isVisible = true
        scoringCardsThird.isVisible = true
        thirdScore.isVisible = true
    }

    private fun setVisibilityForFourthPlayer() {
        fourthPlayerInfo.isVisible = true
        scoringCardsFourth.isVisible = true
        fourthScore.isVisible = true
        fourthName.isVisible = true
    }

    override fun refreshAfterEndGame() {
        val game = rootService.currentGame
        checkNotNull(game)
        val player1 = game.playerList[0]
        val player2 = game.playerList[1]
        val player3 : Player
        val player4: Player
        winner.add(player1)
        winner.add(player2)

        when (game.playerList.size){
            3 -> {
                setVisibilityForThirdPlayer()

                player3 = game.playerList[2]
                winner.add(player3)}
            4 -> {
                setVisibilityForThirdPlayer()
                setVisibilityForFourthPlayer()

                player3 = game.playerList[2]
                player4 = game.playerList[3]
                winner.add(player3)
                winner.add(player4)
            }
        }

        winner.sortByDescending { it.score }

        winnerNameLabel.text = winner[0].name
        scoreLabel.text = "Total: "+ winner[0].score.toString()

        refreshAfterEndGameHelper()
        secondName.text = winner[1].name
        secondScore.text = "Total: "+winner[1].score.toString()
        if (!game.gameState.isNetworkGame) {
            setOthersInfos(game.playerList.size)
        }
    }

    private fun refreshAfterEndGameHelper(){
        val game = rootService.currentGame
        checkNotNull(game)
        for (card in game.wildLifeScoring) {
            when (card.wildLifeType){
                WildLifeType.ELK -> {
                    if (card.isA){
                        elkScore.text = rootService.scoringService.calculateElk(winner[0], true).toString()
                    }
                    else {
                        elkScore.text = rootService.scoringService.calculateElk(winner[0], false).toString()
                    }
                }
                WildLifeType.HAWK -> {
                    if (card.isA){
                        hawkScore.text = rootService.scoringService.calculateHawkA(winner[0]).toString()
                    }
                    else {
                        hawkScore.text = rootService.scoringService.calculateHawkB(winner[0]).toString()
                    }
                }
                WildLifeType.BEAR -> {
                    if (card.isA){
                        bearScore.text = rootService.scoringService.calculateBearsA(winner[0]).toString()
                    }
                    else {
                        bearScore.text = rootService.scoringService.calculateBearsB(winner[0]).toString()
                    }
                }
                WildLifeType.SALMON -> {
                    if (card.isA){
                        salmonScore.text = rootService.scoringService.calculateSalmon(winner[0], true).toString()
                    }
                    else {
                        salmonScore.text = rootService.scoringService.calculateSalmon(winner[0], false).toString()
                    }
                }
                WildLifeType.FOX -> {
                    if (card.isA){
                        foxScore.text = rootService.scoringService.calculateFoxA(winner[0]).toString()
                    }
                    else {
                        foxScore.text = rootService.scoringService.calculateFoxB(winner[0]).toString()
                    }
                }
            }
        }
    }

    private fun setOthersInfos(number: Int){
        when (number){
            3 -> {
                thirdName.text = winner[2].name
                thirdScore.text = "Total: "+winner[2].score.toString()}
            4 -> {
                thirdName.text = winner[2].name
                thirdScore.text = "Total: "+winner[2].score.toString()
                fourthName.text = winner[3].name
                fourthScore.text = "Total: "+winner[3].score.toString()
            }
        }
    }

    private fun openOtherScores(place: Int) {
        rootService.playerActionService.onAllRefreshables { refreshAfterOpenOtherScoring(winner, place) }
    }
}