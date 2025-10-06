package gui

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
 * Class for GameModeOverlayScene
 */
class GameModeOverlayScene (val rootService: RootService): MenuScene(1920, 1080,
    ImageVisual("Cascadia-Brettspiel-Kosmos-Review-Regeln.jpg")), Refreshable {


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

    private val xButton = Label(
        visual = ImageVisual("close_24dp_000000_FILL0_wght400_GRAD0_opsz24(1).png"),
        width = 50,
        height = 50,
        posY = 20,
        posX = 20
    ).apply {
        onMouseClicked = { exitProcess(0) }
    }

    private var selectedMode = String()

    private val localButton = Button(
        text = "local",
        font = Font(46, Color.BLACK, "DynaPuff"),
        width = 300,
        height = 100,
        alignment = Alignment.CENTER,
        visual = ColorVisual(darkGrey),  //wenn nicht ausgewählt grau
        posX = 1680 / 2 - 300 - 5,
        posY = 840 / 2 - 50
    ).apply {
        onMouseClicked = {
            refreshAfterClickedLocal()
        }
    }

    private val onlineButton = Button(
        text = "online",
        font = Font(46, Color.BLACK, "DynaPuff"),
        width = 300,
        height = 100,
        alignment = Alignment.CENTER,
        visual = ColorVisual(darkGrey),  //wenn nicht ausgewählt grau
        posY = localButton.posY,
        posX = localButton.posX + 300 + 10
    ).apply {
        onMouseClicked = {
            refreshAfterClickedOnline()
        }
    }

    private val startGameButton = Button(
        text = "Start Game",
        width = 300,
        height = 70,
        posX = 1680 / 2 - 150,
        posY = 840 - 70 - 75,
        visual = ColorVisual(startButtonGreen),
        font = Font(30, Color.WHITE, "DynaPuff"),
        alignment = Alignment.CENTER
    ).apply {
        onMouseClicked = {
            refreshAfterClickedStart()
        }
    }

    init {
        ImageVisual("Cascadia-Brettspiel-Kosmos-Review-Regeln.jpg").apply {
            opacity = 0.3 // Bild abdunkeln (0.0 = unsichtbar, 1.0 = vollständig sichtbar)
        }

        overlayPane.addAll(gameTitle, xButton, localButton, onlineButton, startGameButton)
        addComponents(overlayPane)

        println(gameTitle.font.family)
    }


    private fun refreshAfterClickedLocal() {
        localButton.visual = ColorVisual(selectedButton)
        selectedMode = localButton.text

        onlineButton.visual = ColorVisual(darkGrey)
    }

    private fun refreshAfterClickedOnline() {
        onlineButton.visual = ColorVisual(selectedButton)
        selectedMode = onlineButton.text

        localButton.visual = ColorVisual(darkGrey)
    }



    private fun refreshAfterClickedStart() {
        //println(selectedMode)
        if (selectedMode == "local" || selectedMode == "online") {
           // println("Game Mode selected: $selectedMode")
            rootService.gameService.onAllRefreshables { refreshAfterGameModeSelected(selectedMode)}
            //println("hier")
        } else {
            println("no game mode selected")
        }
    }
}