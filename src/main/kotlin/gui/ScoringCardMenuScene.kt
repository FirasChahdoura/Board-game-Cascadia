package gui

import entity.WildLifeType
import service.RootService
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.UIComponent
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.style.BackgroundRadius
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.CompoundVisual
import tools.aqua.bgw.visual.ImageVisual
import tools.aqua.bgw.visual.Visual
/**
 * Class for ScoringCardMenuScene
 */
class ScoringCardMenuScene (val rootService: RootService) : MenuScene(1920, 1080,
    Visual.EMPTY), Refreshable{

        private val roundedVisual = ColorVisual(menuBackroundGreen).apply {
            //borderRadius = BorderRadius(20)
            backgroundRadius = BackgroundRadius(20)

        }
        private val overlayPane = Pane<UIComponent>(
            posX = 1920/2 - 900,
            posY = 1080/2- 350,
            width = 1800,
            height= 700,
            visual= roundedVisual
        )


        private val bearScoringCard = Label(
            visual = ColorVisual(darkGrey),
            width = 248,
            height = 162,
            posX = overlayPane.posX + overlayPane.width / 2 - 124,
            posY = overlayPane.posY + overlayPane.height / 2 - 81,
        )

        private val hawkScoringCard = Label(
            visual = ColorVisual(darkGrey),
            width = 248,
            height = 162,
            posX = bearScoringCard.posX -248-75,
            posY = bearScoringCard.posY
        )

        private val elkScoringCard = Label(
            visual = ColorVisual(darkGrey),
            width = 248,
            height = 162,
            posX = hawkScoringCard.posX -248-75,
            posY = hawkScoringCard.posY
        )


        private val salmonScoringCard = Label(
            visual = ColorVisual(darkGrey),
            width = 248,
            height = 162,
            posX = bearScoringCard.posX +248+75,
            posY = bearScoringCard.posY
        )


        private val foxScoringCard = Label(
            visual = ColorVisual(darkGrey),
            width = 248,
            height = 162,
            posX = salmonScoringCard.posX +248+75,
            posY = salmonScoringCard.posY
        )



    private val closeButton = Button(
        visual = CompoundVisual(
            ColorVisual(greyRed),
            ImageVisual("close_24dp_000000_FILL0_wght400_GRAD0_opsz24(1).png")
        ),
        width = 50,
        height = 50,
        posX = overlayPane.posX + overlayPane.width / 2 - 25,
        //posY = bearScoringCard.posX + bearScoringCard.height + difference/2 -25
        posY = overlayPane.posY + overlayPane.height -50-25
    ).apply {
        onMouseClicked = {rootService.playerActionService.onAllRefreshables { refreshAfterCloseScoringCardMenu() }}
        isVisible = true
    }

    init {
        addComponents(overlayPane, bearScoringCard, foxScoringCard, hawkScoringCard, elkScoringCard, salmonScoringCard,
            closeButton)
    }

    override fun refreshAfterClickedSeeScoreCards() {
        val game = rootService.currentGame
        checkNotNull(game)

        val scoreCards = game.wildLifeScoring

        for (card in scoreCards)
            when (card.wildLifeType) {
                WildLifeType.ELK -> {
                    if (card.isA) {
                        elkScoringCard.visual = ImageVisual("elkA.PNG")
                    }
                    else{
                        elkScoringCard.visual = ImageVisual("elkB.PNG")
                    }
                }
                WildLifeType.SALMON -> {
                    if (card.isA) {
                        salmonScoringCard.visual = ImageVisual("salmonA.PNG")
                    }
                    else{
                        salmonScoringCard.visual = ImageVisual("salmonB.PNG")
                    }
                }
                WildLifeType.FOX -> {
                    if (card.isA) {
                        foxScoringCard.visual = ImageVisual("foxA.PNG")
                    }
                    else{
                        foxScoringCard.visual = ImageVisual("foxB.PNG")
                    }
                }
                WildLifeType.BEAR -> {

                    if (card.isA) {
                        bearScoringCard.visual = ImageVisual("bearA.PNG")
                    }
                    else{
                        bearScoringCard.visual = ImageVisual("bearB.PNG")
                    }
                }
                WildLifeType.HAWK -> {
                    if (card.isA) {
                        hawkScoringCard.visual = ImageVisual("hawkA.PNG")
                    }
                    else{
                        hawkScoringCard.visual = ImageVisual("hawkB.PNG")
                    }
                }
            }
    }
}