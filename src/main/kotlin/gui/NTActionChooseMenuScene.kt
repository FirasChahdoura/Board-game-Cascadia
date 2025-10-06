package gui

import service.RootService
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.UIComponent
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.Visual
import tools.aqua.bgw.components.uicomponents.Button
import java.awt.Color
/**
 * Class for NTActionChooseMenuScene
 */
class NTActionChooseMenuScene (val rootService: RootService): MenuScene(1920,1080,
    Visual.EMPTY), Refreshable {

    private val overlayPane = Pane<UIComponent>(
        visual = ColorVisual(darkGrey),
        width = 900,
        height = 600,
        posX = 1920/2 -200,
        posY = 1080/2 - 300
    )

    private val playerName = Label(
        text = "Player 1", //test
        font = Font(40, Color.WHITE, "DynaPuff"),
        alignment = Alignment.CENTER_LEFT,
        width = 250,
        height = 75,
        posX = overlayPane.posX + 20,
        posY = overlayPane.posY
    )


    private val chooseLabel = Label(
        text = "-Choose-",
        font = Font(50, Color.WHITE, "DynaPuff"),
        width = 500,
        height = 100,
        posX = overlayPane.posX + overlayPane.width/2 -250,
        posY = overlayPane.posY + overlayPane.height/3 -100
    )


    private val action1Button = Button(
        text = "Action 1",
        font = Font(40, Color.BLACK, "DynaPuff"),
        width = 700,
        height = 100,
        alignment = Alignment.CENTER,
        visual = ColorVisual(greyRed),
        posX = chooseLabel.posX + chooseLabel.width/2 - 350,
        posY = chooseLabel.posY + chooseLabel.height
    )

    private val action2Button = Button(
        text = "Action 2",
        font = Font(40, Color.BLACK, "DynaPuff"),
        width = 700,
        height = 100,
        alignment = Alignment.CENTER,
        visual = ColorVisual(actionTwoOrange),
        posX = action1Button.posX,
        posY = action1Button.posY + 100 +50
    )
    init {
        addComponents(overlayPane, playerName, chooseLabel, action2Button, action1Button)
    }
}