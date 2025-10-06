package gui

import service.RootService
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.UIComponent
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual
import java.awt.Color

/**
 * Class for choosing an action after using a nature token.
 */
class UseNatureMenuScene (val rootService: RootService) : MenuScene(1920, 1080), Refreshable {
    private val indicesForActionTwo : MutableList<Int> = mutableListOf()
    private var selectedToken : TokenView? = null
    private var selectedTokenFlag = false

    private val actionSelectPane = Pane<UIComponent> (
        width = 700,
        height = 900,
        posX = 1920 / 2 - 700 / 2,
        posY = 1080 / 2 - 900 / 2,
        visual = ColorVisual(darkGrey)
    )
    private var wildLifeTokens: LinearLayout<TokenView> = LinearLayout<TokenView>(
        height = 200,
        width = 600,
        posX = 50,
        posY = 450,
        spacing = 200,
    ).apply {
        isVisible = false
        rotation = 90.0 }

    private val actioneOne = Button(
        width = 240,
        height = 50,
        posX = 700 / 2 - 240 / 2,
        posY = 900 / 2 - 50 / 2,
        text = "Action One",
        font = Font(color = Color.WHITE, family = "DynaPuff"),
        visual = ColorVisual(greyRed)
    ).apply {
        onMouseClicked = {
            println("ACTION ONE")
            val game = rootService.currentGame
            checkNotNull(game)
            rootService.gameService.executeActionOne()
        } }

    private val actioneTwo = Button(
        width = 240,
        height = 50,
        posX = 700 / 2 - 240 / 2,
        posY = 900 / 1.5 - 50 / 2,
        text = "Action Two",
        font = Font(color = Color.WHITE, family = "DynaPuff"),
        visual = ColorVisual(actionTwoOrange)
    ).apply {
        onMouseClicked = {
            println("ACTION TWO")
            val game = rootService.currentGame
            checkNotNull(game)
            rootService.gameService.executeActionTwo(indicesForActionTwo)
        }
    }
    init {
        actionSelectPane.add(actioneOne)
        actionSelectPane.add(actioneTwo)


        addComponents(actionSelectPane)
    }

    private fun selectedToken (wildLifeToken : TokenView, path : String){
        val game = rootService.currentGame
        checkNotNull(game)
        if (!selectedTokenFlag){
            selectedTokenFlag = true
            selectedToken = wildLifeToken
            indicesForActionTwo.add(wildLifeTokens.indexOf(wildLifeToken))
            println("selected wildLifeToken")
            refreshAfterSelectingToken( wildLifeToken, path)

        }else{
            selectedTokenFlag = false
            selectedToken = null
            indicesForActionTwo.remove(wildLifeTokens.indexOf(wildLifeToken))
            println("not selected")
            refreshAfterSelectingToken(wildLifeToken, path)
        }
    }

    override fun refreshAfterUseNature() {
        val game = rootService.currentGame
        checkNotNull(game)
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
    }
}