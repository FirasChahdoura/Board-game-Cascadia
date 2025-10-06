package entity
import org.junit.jupiter.api.Test
import kotlin.test.*

/** Test class for the [ScoringCard] */
class TestScoringCard {

    @Test
    /** Tests the bool isA */
    fun testIsA(){
        val testCard = ScoringCard(true,WildLifeType.BEAR)
        assertTrue(testCard.isA)
        val testCard3 = ScoringCard(false,WildLifeType.BEAR)
        assertEquals(false, testCard3.isA)
    }

    @Test
    /** Tests, if the WildlifeType is set properly */
    fun testWildlifeType(){
        val testCard2 = ScoringCard(true,WildLifeType.BEAR)
        assertEquals(WildLifeType.BEAR , testCard2.wildLifeType)
        assertNotEquals(WildLifeType.FOX, testCard2.wildLifeType)
    }


}