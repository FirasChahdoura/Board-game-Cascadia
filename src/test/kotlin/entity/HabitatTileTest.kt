package entity

import kotlin.test.*

/**
 * Test class for testing the entity [HabitatTile].
 */
class HabitatTileTest {

    /**
     *  This method test initialization of a [HabitatTile]. It tests that the rotation, containsToken and coordinates
     *  can be changed.
     */
    @Test
    fun testHabitatTile(){
        val habitatTile = HabitatTile(1, false, habitatType = listOf(), wildLifeType = listOf())

        assertEquals(1, habitatTile.id)
        assertEquals(false, habitatTile.isKeyStone)
        assertEquals(0, habitatTile.rotation)
        assertEquals(null, habitatTile.containedToken)

        habitatTile.rotation = 2
        habitatTile.containedToken = WildLifeType.BEAR
        habitatTile.coordinate = Pair(1,2)

        assertEquals(2, habitatTile.rotation)
        assertEquals(WildLifeType.BEAR, habitatTile.containedToken)
        assertEquals(Pair(1,2), habitatTile.coordinate)
    }
}