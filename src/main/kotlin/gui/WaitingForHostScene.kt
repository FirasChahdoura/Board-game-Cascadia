package gui

import service.RootService
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.UIComponent
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual
import java.awt.Color
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Alignment

/**
 * Class for WaitingForHostScene
 */
class WaitingForHostScene(val rootService: RootService): MenuScene(1920,1080,
    ImageVisual("Cascadia-Brettspiel-Kosmos-Review-Regeln.jpg")), Refreshable {

    private val overlayPane = Pane<UIComponent>(
        posX = 1920/2 - 1680/2,
        posY = 1080/2-840/2,
        width = 1680,
        height= 840,
        visual= ColorVisual(menuBackroundGreen)
    )

        private val textLabel = Label(
            text = "Waiting for the host to start the game...",
            width = 1680,
            height = 600,
            posX = overlayPane.posX,
            posY = overlayPane.posY + overlayPane.height / 2 - 300,
            font = Font(70, Color.WHITE, "DynaPuff"),
            isWrapText = true,
            alignment = Alignment.CENTER
        )

    init {

        ImageVisual("Cascadia-Brettspiel-Kosmos-Review-Regeln.jpg").apply {
            opacity = 0.3 // Bild abdunkeln (0.0 = unsichtbar, 1.0 = vollständig sichtbar)
        }

        addComponents(overlayPane, textLabel)
    }
}