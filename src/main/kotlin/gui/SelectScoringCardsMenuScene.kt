package gui

import entity.ScoringCard
import entity.WildLifeType
import service.RootService
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.UIComponent
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.style.BackgroundRadius
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual
import tools.aqua.bgw.visual.Visual
import java.awt.Color

/**
 * Class for SelectScoringCardsMenuScene
 */
class SelectScoringCardsMenuScene (val rootService: RootService): MenuScene(1920,1080,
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
        family = "DynaPuff"
    )

    private val instructionText = Label(
        text = "Select your Scoring Cards:",
        font = titleFont,
        width = 900,
        height = 150,
        posX = overlayPane.posX + overlayPane.width / 2 -450,
        posY = overlayPane.posY,
        visual = Visual.EMPTY
    )

    private val bearACard = Button(
        width = 248,
        height = 162,
        posX = overlayPane.posX + overlayPane.width / 2 - 124,
        posY = overlayPane.posY + overlayPane.height / 2 - 162 -20 ,
        visual = ImageVisual ( "bearA.PNG")
    ).apply {
        onMouseClicked = {selectCard(WildLifeType.BEAR, "A")}
    }

    private val bearALabel = Label(
        width = 250,
        height = 164,
        posX = bearACard.posX -1,
        posY = bearACard.posY -1,
        visual = ColorVisual (darkGrey)
    )

    private val bearBCard = Button(
        width = 248,
        height = 162,
        posX = bearACard.posX,
        posY = overlayPane.posY + overlayPane.height / 2 + 20,
        visual = ImageVisual("bearB.PNG")
    ).apply {
        onMouseClicked = {selectCard(WildLifeType.BEAR, "B")}
    }

    private val bearBLabel = Label(
        width = 250,
        height = 164,
        posX = bearBCard.posX -1,
        posY = bearBCard.posY -1,
        visual = ColorVisual (darkGrey)
    )

    private val hawkACard = Button(
        width = 248,
        height = 162,
        posX = bearACard.posX - 248 - 75,
        posY = bearACard.posY ,
        visual = ImageVisual ("hawkA.PNG")
    ).apply {
        onMouseClicked = {selectCard(WildLifeType.HAWK, "A")}
    }

    private val hawkALabel = Label(
        width = 250,
        height = 164,
        posX = hawkACard.posX -1,
        posY = hawkACard.posY -1,
        visual = ColorVisual (darkGrey)
    )

    private val hawkBCard = Button(
        width = 248,
        height = 162,
        posX = hawkACard.posX,
        posY = bearBCard.posY,
        visual = ImageVisual("hawkB.PNG")
    ).apply {
        onMouseClicked = {selectCard(WildLifeType.HAWK, "B")}
    }

    private val hawkBLabel = Label(
        width = 250,
        height = 164,
        posX = hawkBCard.posX -1,
        posY = hawkBCard.posY -1,
        visual = ColorVisual (darkGrey)
    )

    private val elkACard = Button(
        width = 248,
        height = 162,
        posX = hawkACard.posX - 248 - 75,
        posY = bearACard.posY ,
        visual = ImageVisual("elkA.PNG")
    ).apply {
        onMouseClicked = {selectCard(WildLifeType.ELK, "A")}
    }

    private val elkALabel = Label(
        width = 250,
        height = 164,
        posX = elkACard.posX -1,
        posY = elkACard.posY -1,
        visual = ColorVisual (darkGrey)
    )

    private val elkBCard = Button(
        width = 248,
        height = 162,
        posX = elkACard.posX,
        posY = bearBCard.posY,
        visual = ImageVisual("elkB.PNG")
    ).apply {
        onMouseClicked = {selectCard(WildLifeType.ELK, "B")}
    }

    private val elkBLabel = Label(
        width = 250,
        height = 164,
        posX = elkBCard.posX -1,
        posY = elkBCard.posY -1,
        visual = ColorVisual (darkGrey)
    )

    private val salmonACard = Button(
        width = 248,
        height = 162,
        posX = bearACard.posX + 248 + 75,
        posY = bearACard.posY ,
        visual = ImageVisual("salmonA.PNG")
    ).apply {
        onMouseClicked = {selectCard(WildLifeType.SALMON, "A")}
    }

    private val salmonALabel = Label(
        width = 250,
        height = 164,
        posX = salmonACard.posX -1,
        posY = salmonACard.posY -1,
        visual = ColorVisual (darkGrey)
    )

    private val salmonBCard = Button(
        width = 248,
        height = 162,
        posX = salmonACard.posX,
        posY = bearBCard.posY,
        visual =ImageVisual("salmonB.PNG")
    ).apply {
        onMouseClicked = {selectCard(WildLifeType.SALMON, "B")}
    }

    private val salmonBLabel = Label(
        width = 250,
        height = 164,
        posX = salmonBCard.posX -1,
        posY = salmonBCard.posY -1,
        visual = ColorVisual (darkGrey)
    )

    private val foxACard = Button(
        width = 248,
        height = 162,
        posX = salmonACard.posX + 248 + 75,
        posY = bearACard.posY ,
        visual = ImageVisual("foxA.PNG")
    ).apply {
        onMouseClicked = {selectCard(WildLifeType.FOX, "A")}
    }

    private val foxALabel = Label(
        width = 250,
        height = 164,
        posX = foxACard.posX -1,
        posY = foxACard.posY -1,
        visual = ColorVisual (darkGrey)
    )

    private val foxBCard = Button(
        width = 248,
        height = 162,
        posX = foxACard.posX,
        posY = bearBCard.posY,
        visual = ImageVisual("foxB.PNG")
    ).apply {
        onMouseClicked = {selectCard(WildLifeType.FOX, "B")}
    }

    private val foxBLabel = Label(
        width = 250,
        height = 164,
        posX = foxBCard.posX -1,
        posY = foxBCard.posY -1,
        visual = ColorVisual (darkGrey)
    )

    private val randomizeButton = Button(
        text = "Randomize",
        font = Font(30, Color.WHITE, "DynaPuff"),
        width = 300,
        height = 70,
        posX = overlayPane.posX + overlayPane.width / 4 ,
        posY = overlayPane.posY + overlayPane.height - 100 -10,
        visual = ColorVisual(greyRed)
    ).apply {
        onMouseClicked = {selectRandomCard()}
    }

    private val selectButton = Button(
        text = "Select",
        font = Font(30, Color.WHITE, "DynaPuff" ),
        width = 300,
        height = 70,
        posX = overlayPane.posX + overlayPane.width / 4 + overlayPane.width/2 -300,
        posY = randomizeButton.posY,
        visual = ColorVisual(greyRed)
    ).apply {
        onMouseClicked = {chooseScoringCards()}
    }


    init {
        ImageVisual("Cascadia-Brettspiel-Kosmos-Review-Regeln.jpg").apply {
            opacity = 0.3 // Bild abdunkeln (0.0 = unsichtbar, 1.0 = vollständig sichtbar)
        }
        addComponents(overlayPane, instructionText, elkALabel, elkBLabel, bearALabel, bearBLabel, hawkALabel,
            hawkBLabel, salmonALabel, salmonBLabel, foxALabel, foxBLabel, bearACard, bearBCard, hawkACard, hawkBCard,
            elkACard, elkBCard,
            salmonACard, salmonBCard, foxACard, foxBCard, randomizeButton, selectButton)
    }

//    private var elkCard = ScoringCard(isA = true, WildLifeType.ELK)
//    private var hawkCard = ScoringCard(isA = true, WildLifeType.HAWK)
//    private var bearCard = ScoringCard(isA = true, WildLifeType.BEAR)
//    private var salmonCard = ScoringCard(isA = true, WildLifeType.SALMON)
//    private var foxCard = ScoringCard(isA = true, WildLifeType.FOX)

    private var elkA = true
    private var hawkA = true
    private var bearA = true
    private var salmonA = true
    private var foxA = true

    private fun updateVisuals(labelA: Label, labelB: Label, isASelected: Boolean) {
        if (isASelected) {
            labelA.visual = ColorVisual(selectedCoordinateOrange)
            labelB.visual = ColorVisual(ingameSubMenuGreen)
        } else {
            labelA.visual = ColorVisual(ingameSubMenuGreen)
            labelB.visual = ColorVisual(selectedCoordinateOrange)
        }
    }

    private fun selectCard(type: WildLifeType, number: String) {

        when (type) {
            WildLifeType.ELK -> {
                updateVisuals(elkALabel, elkBLabel, number == "A")
                elkA = (number == "A")
            }
            WildLifeType.HAWK -> {
                updateVisuals(hawkALabel, hawkBLabel, number == "A")
                hawkA = (number == "A")
            }
            WildLifeType.BEAR -> {
                updateVisuals(bearALabel, bearBLabel, number == "A")
                bearA = (number == "A")
            }
            WildLifeType.SALMON -> {
                updateVisuals(salmonALabel, salmonBLabel, number == "A")
                salmonA = (number == "A")
            }
            WildLifeType.FOX -> {
                updateVisuals(foxALabel, foxBLabel, number == "A")
                foxA = (number == "A")
            }
        }
    }



    private fun selectRandomCard() {
        val options = arrayOf("A", "B")
        options.shuffle()
        selectCard(WildLifeType.ELK, options[0])
        options.shuffle()
        selectCard(WildLifeType.HAWK, options[0])
        options.shuffle()
        selectCard(WildLifeType.BEAR, options[0])
        options.shuffle()
        selectCard(WildLifeType.SALMON, options[0])
        options.shuffle()
        selectCard(WildLifeType.FOX, options[0])
    }

    private fun chooseScoringCards() {
        val elkCard = ScoringCard(elkA, WildLifeType.ELK)
        val hawkCard = ScoringCard(hawkA, WildLifeType.HAWK)
        val bearCard = ScoringCard(bearA, WildLifeType.BEAR)
        val salmonCard = ScoringCard(salmonA, WildLifeType.SALMON)
        val foxCard = ScoringCard(foxA, WildLifeType.FOX)
        rootService.playerActionService.onAllRefreshables { refreshAfterSelectedScoreCards(elkCard, hawkCard,
            bearCard, salmonCard, foxCard) }
    }
}