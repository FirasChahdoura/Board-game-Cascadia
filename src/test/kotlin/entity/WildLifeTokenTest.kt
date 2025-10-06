package entity

import kotlin.test.*

/**
 * Test class for testing the entity [WildLifeToken].
 */
class WildLifeTokenTest {


    /**
     *  This method tests the initialization of a [WildLifeToken].
     *  It tests if the given [WildLifeType] of an initialized object is correct.
     */
    @Test
    fun testWildLifeToken() {
        val hawkWT = WildLifeToken(WildLifeType.HAWK)
        val bearWT = WildLifeToken(WildLifeType.BEAR)
        val elkWT = WildLifeToken(WildLifeType.ELK)
        val salmonWT = WildLifeToken(WildLifeType.SALMON)
        val foxWT = WildLifeToken(WildLifeType.FOX)

        // test WildLifeTypes are equal
        assertEquals(hawkWT.wildLifeType, WildLifeType.HAWK)
        assertEquals(bearWT.wildLifeType, WildLifeType.BEAR)
        assertEquals(elkWT.wildLifeType, WildLifeType.ELK)
        assertEquals(salmonWT.wildLifeType, WildLifeType.SALMON)
        assertEquals(foxWT.wildLifeType, WildLifeType.FOX)

        //test different Types are not equal
        assertNotEquals(salmonWT.wildLifeType, WildLifeType.BEAR)
        assertNotEquals(foxWT.wildLifeType, hawkWT.wildLifeType)


        //test if tokens with the same Type are not equal but their types
        val hawk2WT = WildLifeToken(WildLifeType.HAWK)
        assertNotEquals(hawkWT, hawk2WT)
        assertEquals(hawkWT.wildLifeType, hawkWT.wildLifeType)

        //test if tokens with different types are not equal
        assertNotEquals(bearWT, foxWT)

        //test if an initialized Token is not null
        assertNotNull(hawkWT)
    }
}