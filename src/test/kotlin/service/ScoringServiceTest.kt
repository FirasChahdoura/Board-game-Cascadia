package service
import entity.*
import kotlin.test.*

/** Tests the Service class [ScoringService] */
class ScoringServiceTest {

    private lateinit var rootService: RootService

    /** Method, that tests the score calculation for the [WildLifeType] Fox */
    @Test
    fun testFox(){
        rootService = RootService()

        val testTile1 = HabitatTile(1234, false,
            listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.FOX))
        testTile1.containedToken = WildLifeType.FOX
        testTile1.coordinate= Pair(0,0)

        val testTile2 = HabitatTile(1234, false,listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.BEAR))
        testTile2.containedToken = WildLifeType.BEAR
        testTile2.coordinate= Pair(0,1)

        val testTile3 = HabitatTile(1234, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.FOX))
        testTile3.containedToken = WildLifeType.FOX
        testTile3.coordinate= Pair(-1,1)

        val testTile4 = HabitatTile(1234, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile4.containedToken = WildLifeType.BEAR
        testTile4.coordinate= Pair(1,-1)

        val player1 = Player("player1",PlayerType.LOCAL)
        player1.playerBoard.addAll(listOf(testTile1, testTile2, testTile3, testTile4))

        // Test FoxA calculation
        player1.score = rootService.scoringService.calculateFoxA(player1)
        assertEquals(player1.score,4)

        //Reset score
        player1.score = 0

        //Add NonPair for FoxB
        val testTile5 = HabitatTile(1234, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.HAWK))
        testTile5.containedToken = WildLifeType.HAWK
        testTile5.coordinate= Pair(-1,0)

        player1.playerBoard.add(testTile5)

        player1.score = rootService.scoringService.calculateFoxB(player1)
        assertEquals(player1.score,3)

        // add hawk for second pair -> 5 points
        val testTile6 = HabitatTile(1234, false, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.HAWK))
        testTile6.containedToken = WildLifeType.HAWK
        testTile6.coordinate= Pair(1,0)
        player1.playerBoard.add(testTile6)

        player1.score = 0
        player1.score = rootService.scoringService.calculateFoxB(player1)
        assertEquals(player1.score,5)

        // add... -> 7 points

        // two bears
        testTile2.coordinate = Pair(1,-1)
        testTile4.coordinate = Pair(1,0)

        // two salmons
        testTile5.containedToken = WildLifeType.SALMON
        testTile5.coordinate = Pair(0,1)
        testTile6.containedToken = WildLifeType.SALMON
        testTile6.coordinate = Pair(-1,1)

        // two elks
        val testTile7 = HabitatTile(7, false,listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.FOX))
        testTile7.containedToken = WildLifeType.ELK
        testTile7.coordinate = Pair(-1,0)

        val testTile8 = HabitatTile(8, false,listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.FOX))
        testTile8.containedToken = WildLifeType.ELK
        testTile8.coordinate = Pair(0,-1)

        player1.playerBoard.clear()
        player1.playerBoard.addAll(listOf(testTile1, testTile2,  testTile4,
            testTile5, testTile6, testTile7, testTile8))

        player1.score = rootService.scoringService.calculateFoxB(player1)
        assertEquals(player1.score,7)

        // no pairs -> 0 points
        player1.playerBoard.clear()
        player1.playerBoard.add(testTile1)
        player1.score = 0
        player1.score = rootService.scoringService.calculateFoxB(player1)
        assertEquals(player1.score, 0)
    }

    /** Method, which tests the score calculation for the [WildLifeType] Hawk */
    @Suppress("LongMethod")
    @Test
    fun testHawk(){
        rootService = RootService()

        // hawkA
        // Hawk count = 0
        val testTile1 = HabitatTile(1234, false,
            listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.HAWK))
        testTile1.containedToken = WildLifeType.HAWK
        testTile1.coordinate= Pair(0,0)

        val testTile2 = HabitatTile(1234, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile2.containedToken = WildLifeType.BEAR
        testTile2.coordinate= Pair(1,0)

        val testTile3a = HabitatTile(1234, false, listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.HAWK))
        testTile3a.coordinate = Pair(0, 1)
        testTile3a.containedToken = WildLifeType.HAWK

        val player1 = Player("player1",PlayerType.LOCAL)
        player1.playerBoard.addAll(listOf(testTile1, testTile2, testTile3a))
        player1.score = 0
        player1.score = rootService.scoringService.calculateHawkA(player1)
        assertEquals(player1.score,0)

        // Test Hawk for count = 1; score = 2
        player1.playerBoard.clear()
        player1.playerBoard.add(testTile1)
        player1.score = 0
        player1.score = rootService.scoringService.calculateHawkA(player1)
        assertEquals(player1.score,2)
        // Test Hawk B count = 1; score = 0
        player1.score = rootService.scoringService.calculateHawkB(player1)
        assertEquals(player1.score, 0)

        // Test Hawk for count = 2; score = 5
        val testTile3 = HabitatTile(1234, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.HAWK))
        testTile3.containedToken = WildLifeType.HAWK
        testTile3.coordinate= Pair(2,0)
        player1.playerBoard.add(testTile3)
        player1.score = 0
        player1.score = rootService.scoringService.calculateHawkA(player1)
        assertEquals(player1.score,5) // 2 Hawks -> score 5

        // Test Hawk for count = 3; score = 8
        val testTile4 = HabitatTile(1234, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.HAWK))
        testTile4.containedToken = WildLifeType.HAWK
        testTile4.coordinate= Pair(0,2)
        player1.playerBoard.add(testTile4)
        player1.score = 0
        player1.score = rootService.scoringService.calculateHawkA(player1)
        assertEquals(player1.score,8)

        // Test Hawk for count = 4; score = 11
        val testTile5 = HabitatTile(1234, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.HAWK))
        testTile5.containedToken = WildLifeType.HAWK
        testTile5.coordinate = Pair(2,2)
        player1.playerBoard.add(testTile5)
        player1.score = 0
        player1.score = rootService.scoringService.calculateHawkA(player1)
        assertEquals(player1.score,11)

        // Test Hawk for count = 5; score = 14
        val testTile6 = HabitatTile(1234, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.HAWK))
        testTile6.containedToken = WildLifeType.HAWK
        testTile6.coordinate = Pair(-2,-2)
        player1.playerBoard.add(testTile6)
        player1.score = 0
        player1.score = rootService.scoringService.calculateHawkA(player1)
        assertEquals(player1.score,14)

        // Test Hawk for count = 6; score = 18
        val testTile7 = HabitatTile(1234, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.HAWK))
        testTile7.containedToken = WildLifeType.HAWK
        testTile7.coordinate= Pair(-3,3)
        player1.playerBoard.add(testTile7)
        player1.score = 0
        player1.score = rootService.scoringService.calculateHawkA(player1)
        assertEquals(player1.score,18)

        // Test Hawk for count = 7; score = 22
        val testTile8 = HabitatTile(1234, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.HAWK))
        testTile8.containedToken = WildLifeType.HAWK
        testTile8.coordinate= Pair(3,-3)
        player1.playerBoard.add(testTile8)
        player1.score = 0
        player1.score = rootService.scoringService.calculateHawkA(player1)
        assertEquals(player1.score,22)

        // Test Hawk for count = 8; score = 26
        val testTile9 = HabitatTile(1234, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.HAWK))
        testTile9.containedToken = WildLifeType.HAWK
        testTile9.coordinate= Pair(-3,-3)
        player1.playerBoard.add(testTile9)
        player1.score = 0
        player1.score = rootService.scoringService.calculateHawkA(player1)
        assertEquals(player1.score,26)

        // hawkB
        // HIER FEHLT 1 -> 0 !!!
        // Test for count = 0 (no line of sight)
        player1.playerBoard.clear()
        player1.playerBoard.add(testTile1)
        player1.score = rootService.scoringService.calculateHawkB(player1)
        assertEquals(player1.score, 0)

        // Test for count = 1 (one hawk with no line of sight)
        val testTile1B = HabitatTile(1234, false, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.HAWK))
        testTile1B.containedToken = WildLifeType.HAWK
        testTile1B.coordinate = Pair(0, 0)

        val testTile2B = HabitatTile(1234, false, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.HAWK))
        testTile2B.containedToken = WildLifeType.HAWK
        testTile2B.coordinate = Pair(3, 0)

        val testTile3B = HabitatTile(1234, false, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.HAWK))
        testTile3B.containedToken = WildLifeType.HAWK
        testTile3B.coordinate = Pair(0, 3)

        // Test score 5
        player1.playerBoard.clear()
        player1.playerBoard.addAll(listOf(testTile1B, testTile2B))
        player1.score = rootService.scoringService.calculateHawkB(player1)
        assertEquals(player1.score, 5)

        // Test for count = 3 (three hawks with two lines of sight)
        player1.playerBoard.add(testTile3B)
        player1.score = rootService.scoringService.calculateHawkB(player1)
        assertEquals(player1.score, 9)

        // Test for count = 4 (four hawks with lines of sight)
        val testTile4B = HabitatTile(1234, false, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.HAWK))
        testTile4B.containedToken = WildLifeType.HAWK
        testTile4B.coordinate = Pair(-3, 3)

        player1.playerBoard.add(testTile4B)
        player1.score = rootService.scoringService.calculateHawkB(player1)
        assertEquals(player1.score, 12)

        // Test for count = 5 (five hawks with lines of sight)
        val testTile5B = HabitatTile(1234, false, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.HAWK))
        testTile5B.containedToken = WildLifeType.HAWK
        testTile5B.coordinate = Pair(-3, 0)

        player1.playerBoard.add(testTile5B)
        player1.score = rootService.scoringService.calculateHawkB(player1)
        assertEquals(player1.score, 16)

        // Test for count = 6 (score = 20)
        val testTile6B = HabitatTile(1234, false, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.HAWK))
        testTile6B.containedToken = WildLifeType.HAWK
        testTile6B.coordinate = Pair(0, -3)

        player1.playerBoard.add(testTile6B)
        player1.score = rootService.scoringService.calculateHawkB(player1)
        assertEquals(player1.score, 20)

        // Test for count = 7 (score = 24)
        val testTile7B = HabitatTile(1234, false, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.HAWK))
        testTile7B.containedToken = WildLifeType.HAWK
        testTile7B.coordinate = Pair(3, -3)

        player1.playerBoard.add(testTile7B)
        player1.score = rootService.scoringService.calculateHawkB(player1)
        assertEquals(player1.score, 24)

        // Test for count = 8 (score = 28)
        val testTile8B = HabitatTile(1234, false, listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.HAWK))
        testTile8B.containedToken = WildLifeType.HAWK
        testTile8B.coordinate = Pair(-3, -3)

        player1.playerBoard.add(testTile8B)
        player1.score = rootService.scoringService.calculateHawkB(player1)
        assertEquals(player1.score, 28)
    }

    /** The method tests the score calculation for [WildLifeType] Bear */
    @Suppress("LongMethod")
    @Test
    fun testBear(){
        rootService = RootService()

        val testTile1 = HabitatTile(1233, false,
            listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.HAWK))
        testTile1.containedToken = WildLifeType.HAWK
        testTile1.coordinate= Pair(0,0)

        val testTile2 = HabitatTile(1234, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile2.containedToken = WildLifeType.BEAR
        testTile2.coordinate= Pair(0,1)

        val testTile3 = HabitatTile(1235, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile3.containedToken = WildLifeType.BEAR
        testTile3.coordinate= Pair(-1,1)

        val player1 = Player("player1",PlayerType.LOCAL)
        player1.playerBoard.addAll(listOf(testTile1, testTile2, testTile3))

        // 2 Bears
        player1.score = rootService.scoringService.calculateBearsA(player1)
        assertEquals(player1.score,4)

        val testTile4 = HabitatTile(1236, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile4.containedToken = WildLifeType.BEAR
        testTile4.coordinate= Pair(-1,2)
        player1.playerBoard.add(testTile4)

        // 3 Bears -> 0 points for A
        player1.score = 0
        player1.score = rootService.scoringService.calculateBearsA(player1)
        assertEquals(player1.score,0)

        // 3 Bears -> 10 points for B
        player1.score = rootService.scoringService.calculateBearsB(player1)
        assertEquals(player1.score,10)


        val testTile5 = HabitatTile(124, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile5.containedToken = WildLifeType.BEAR
        testTile5.coordinate = Pair(0,2)
        player1.playerBoard.add(testTile5)
        // group of 4 -> 0 points
        player1.score = 0
        player1.score = rootService.scoringService.calculateBearsB(player1)
        assertEquals(player1.score,0)

       //Bear
        val testTile6 = HabitatTile(1239, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile6.containedToken = WildLifeType.BEAR
        testTile6.coordinate= Pair(0,-1)

       //Bear
        val testTile7 = HabitatTile(1240, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile7.containedToken = WildLifeType.BEAR
        testTile7.coordinate= Pair(1,-1)

       //Filler
        val testTile8 = HabitatTile(1241, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.HAWK))
        testTile8.containedToken = WildLifeType.HAWK
        testTile8.coordinate= Pair(-1,0)

        //Bear
        val testTile9 = HabitatTile(1242, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile9.containedToken = WildLifeType.BEAR
        testTile9.coordinate= Pair(-2,0)

        //Bear
        val testTile10 = HabitatTile(1243, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile10.containedToken = WildLifeType.BEAR
        testTile10.coordinate= Pair(-3,-0)

        //Filler
        val testTile11 = HabitatTile(1244, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.HAWK))
        testTile11.containedToken = WildLifeType.HAWK
        testTile11.coordinate= Pair(1,0)

        //Bear
        val testTile12 = HabitatTile(1245, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile12.containedToken = WildLifeType.BEAR
        testTile12.coordinate= Pair(2,0)

        //Bear
        val testTile13 = HabitatTile(1246, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile13.containedToken = WildLifeType.BEAR
        testTile13.coordinate= Pair(3,0)

        player1.playerBoard.remove(testTile3)
        player1.playerBoard.remove(testTile4)

        player1.playerBoard.addAll(listOf(testTile6, testTile7))

        //Test for 2 Pairs of Bear's
        player1.score = 0
        player1.score = rootService.scoringService.calculateBearsA(player1)
        assertEquals(player1.score,11)

        //Test for 3 Pairs of Bear's
        player1.playerBoard.addAll(listOf(testTile8, testTile9,testTile10))
        player1.score = 0
        player1.score = rootService.scoringService.calculateBearsA(player1)
        assertEquals(player1.score,19)

        //Test for 4 Pairs of Bear's
        player1.playerBoard.addAll(listOf(testTile11, testTile12,testTile13))
        player1.score = 0
        player1.score = rootService.scoringService.calculateBearsA(player1)
        assertEquals(player1.score,27)

    }

    /** Tests score calculation for [WildLifeType] Salmon */
    @Suppress("LongMethod")
    @Test
    fun testSalmon(){
        rootService = RootService()

        val testTile1 = HabitatTile(1233, false,
            listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.SALMON))
        testTile1.containedToken = WildLifeType.SALMON
        testTile1.coordinate= Pair(0,0)

        val player1 = Player("player1",PlayerType.LOCAL)

        val testTile2 = HabitatTile(1234, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.SALMON))
        testTile2.containedToken = WildLifeType.SALMON
        testTile2.coordinate= Pair(-1,1)

        val testTile3 = HabitatTile(1235, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.SALMON))
        testTile3.containedToken = WildLifeType.SALMON
        testTile3.coordinate= Pair(1,0)

        val testTile4 = HabitatTile(1236, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.SALMON))
        testTile4.containedToken = WildLifeType.SALMON
        testTile4.coordinate= Pair(2,-1)

        player1.score = rootService.scoringService.calculateSalmon(player1, true)
        assertEquals(player1.score,0)

        player1.score = rootService.scoringService.calculateSalmon(player1, false)
        assertEquals(player1.score,0)
        player1.score = 0

        player1.playerBoard.add(testTile1)

        player1.score = rootService.scoringService.calculateSalmon(player1, true)
        assertEquals(player1.score,2)

        player1.score = rootService.scoringService.calculateSalmon(player1, false)
        assertEquals(player1.score,2)

        player1.playerBoard.addAll(listOf(testTile2, testTile3, testTile4))

        // flow of 4 A
        player1.score = rootService.scoringService.calculateSalmon(player1, true)
        assertEquals(player1.score,12)
        player1.score = 0
        // flow of 4 B
        player1.score = rootService.scoringService.calculateSalmon(player1, false)
        assertEquals(player1.score,11)


        val testTile5 = HabitatTile(1237, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.SALMON))
        testTile5.containedToken = WildLifeType.SALMON
        testTile5.coordinate = Pair(0,-1)
        player1.playerBoard.add(testTile5)
        player1.score = 0

        // disrupt the flow A
        player1.score = rootService.scoringService.calculateSalmon(player1, true)
        assertEquals(player1.score,9)
        // disrupt the flow B
        player1.score = 0
        player1.score = rootService.scoringService.calculateSalmon(player1, false)
        assertEquals(player1.score,8)


        player1.playerBoard.removeAll(listOf(testTile1, testTile2,testTile3,testTile4,testTile5))
        player1.score = 0

        val testTile6 = HabitatTile(1240, false,
            listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.SALMON))
        testTile6.containedToken = WildLifeType.SALMON
        testTile6.coordinate= Pair(0,0)

        val testTile7 = HabitatTile(1241, false,
            listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.SALMON))
        testTile7.containedToken = WildLifeType.SALMON
        testTile7.coordinate= Pair(1,0)

        val testTile8 = HabitatTile(1242, false,
            listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.SALMON))
        testTile8.containedToken = WildLifeType.SALMON
        testTile8.coordinate= Pair(2,0)

        //Salmon Type A and B test for 3
        player1.playerBoard.addAll(listOf(testTile6, testTile7, testTile8))
        player1.score = 0
        player1.score = rootService.scoringService.calculateSalmon(player1, true)
        assertEquals(player1.score,8)

        player1.score = 0
        player1.score = rootService.scoringService.calculateSalmon(player1, false)
        assertEquals(player1.score,9)


        val testTile9 = HabitatTile(1243, false,
            listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.SALMON))
        testTile9.containedToken = WildLifeType.SALMON
        testTile9.coordinate= Pair(3,0)



        val testTile10 = HabitatTile(1244, false,
            listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.SALMON))
        testTile10.containedToken = WildLifeType.SALMON
        testTile10.coordinate= Pair(4,0)

        //Salmon Type A and B test for 5
        player1.playerBoard.addAll(listOf(testTile9, testTile10))
        player1.score = 0
        player1.score = rootService.scoringService.calculateSalmon(player1, true)
        assertEquals(player1.score,16)

        player1.score = 0
        player1.score = rootService.scoringService.calculateSalmon(player1, false)
        assertEquals(player1.score,17)

        val testTile11 = HabitatTile(1245, false,
            listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.SALMON))
        testTile11.containedToken = WildLifeType.SALMON
        testTile11.coordinate= Pair(5,0)

        //Salmon Type A test for 6
        player1.playerBoard.addAll(listOf(testTile11))
        player1.score = 0
        player1.score = rootService.scoringService.calculateSalmon(player1, true)
        assertEquals(player1.score,20)



        val testTile12 = HabitatTile(1246, false,
            listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.SALMON))
        testTile12.containedToken = WildLifeType.SALMON
        testTile12.coordinate= Pair(6,0)

        //Salmon Type A test for 7
        player1.playerBoard.addAll(listOf(testTile12))
        player1.score = 0
        player1.score = rootService.scoringService.calculateSalmon(player1, true)
        assertEquals(player1.score,25)

    }

    /** Tests score calculation for [WildLifeType] Elk*/
    @Suppress("LongMethod")
    @Test
    fun testElk(){
        rootService = RootService()

        val testTile1 = HabitatTile(1, false,
            listOf(HabitatType.MOUNTAINS), listOf(WildLifeType.FOX))
        testTile1.containedToken = WildLifeType.ELK
        testTile1.coordinate= Pair(0,0)

        val testTile2 = HabitatTile(2, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile2.containedToken = WildLifeType.ELK
        testTile2.coordinate= Pair(-1,0)

        val testTile3 = HabitatTile(3, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.FOX))
        testTile3.containedToken = WildLifeType.ELK
        testTile3.coordinate= Pair(-1,1)

        val testTile4 = HabitatTile(4, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile4.containedToken = WildLifeType.ELK
        testTile4.coordinate= Pair(0,-1)

        val player1 = Player("player1",PlayerType.LOCAL)
        player1.playerBoard.addAll(listOf(testTile1, testTile2, testTile3, testTile4))

        // test with 4 A
        player1.score = rootService.scoringService.calculateElk(player1, true)
        assertEquals(player1.score,10)
        player1.score = 0
        // test with 4 B
        player1.score = rootService.scoringService.calculateElk(player1, false)
        assertEquals(player1.score,13)
        player1.score = 0

        val testTile5 = HabitatTile(5, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile5.containedToken = WildLifeType.ELK
        testTile5.coordinate= Pair(-2,2)

        val testTile6 = HabitatTile(6, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile6.containedToken = WildLifeType.ELK
        testTile6.coordinate= Pair(-1,2)

        player1.playerBoard.addAll(listOf(testTile5, testTile6))

        // test with 6 A
        player1.score = rootService.scoringService.calculateElk(player1, true)
        assertEquals(player1.score, 16)

        player1.score = 0
        // test with 6 B
        player1.score = rootService.scoringService.calculateElk(player1, false)
        assertEquals(player1.score, 18)
        player1.score = 0

        val testTile7 = HabitatTile(7, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile7.containedToken = WildLifeType.ELK
        testTile7.coordinate= Pair(0,-3)

        player1.playerBoard.add(testTile7)

        // test with 7 A
        player1.score = rootService.scoringService.calculateElk(player1, true)
        assertEquals(player1.score, 18)

        player1.score = 0
        // test with 7 B
        player1.score = rootService.scoringService.calculateElk(player1, false)
        assertEquals(player1.score, 20)
        player1.score = 0

        val testTile8 = HabitatTile(8, false,listOf(HabitatType.MOUNTAINS),
            listOf(WildLifeType.BEAR))
        testTile8.containedToken = WildLifeType.ELK
        testTile8.coordinate= Pair(1,-1)

        player1.playerBoard.add(testTile8)

        // test with 8 A
        player1.score = rootService.scoringService.calculateElk(player1, true)
        assertEquals(player1.score, 22)
    }

    /** Tests score calculation for biggest Habitat of each [HabitatType]*/
    @Suppress("LongMethod")
    @Test
    fun testHabitat(){
        rootService = RootService()
        val testTile1 = HabitatTile(1, false,
            listOf(HabitatType.MOUNTAINS,HabitatType.MOUNTAINS,HabitatType.MOUNTAINS,
                HabitatType.FORESTS,HabitatType.FORESTS,HabitatType.FORESTS),
            listOf(WildLifeType.FOX))
        testTile1.rotation = 0
        testTile1.coordinate= Pair(0,0)

        val testTile2 = HabitatTile(2, false,
            listOf(HabitatType.FORESTS,HabitatType.FORESTS,HabitatType.FORESTS,
                HabitatType.MOUNTAINS,HabitatType.MOUNTAINS,HabitatType.MOUNTAINS,
                ),
            listOf(WildLifeType.FOX))
        testTile2.rotation = 0
        testTile2.coordinate= Pair(1,0)

        val player1 = Player("player1",PlayerType.LOCAL)
        player1.playerBoard.addAll(listOf(testTile1, testTile2))

        player1.score = rootService.scoringService.calculateHabitatTiles(player1, HabitatType.MOUNTAINS)
        assertEquals(player1.score, 2)

        testTile2.rotation = 3
        player1.score = 0
        player1.score = rootService.scoringService.calculateHabitatTiles(player1,HabitatType.MOUNTAINS)
        assertEquals(player1.score, 1)

        testTile2.rotation = 3
        testTile1.rotation = 3
        player1.score = 0
        player1.score = rootService.scoringService.calculateHabitatTiles(player1, HabitatType.FORESTS)
        assertEquals(player1.score, 2)

        // add tile away from others
        val testTile3 = HabitatTile(3, false,
            listOf(HabitatType.FORESTS,HabitatType.FORESTS,HabitatType.FORESTS,
                HabitatType.MOUNTAINS,HabitatType.MOUNTAINS,HabitatType.MOUNTAINS,
            ),
            listOf(WildLifeType.FOX))
        testTile3.rotation = 0
        testTile3.coordinate= Pair(-3,0)

        player1.playerBoard.add(testTile3)

        player1.score = 0
        player1.score = rootService.scoringService.calculateHabitatTiles(player1, HabitatType.FORESTS)
        assertEquals(player1.score, 2)

        val testTile4 = HabitatTile(4, false,
            listOf(HabitatType.FORESTS,HabitatType.FORESTS,HabitatType.FORESTS,
                HabitatType.MOUNTAINS,HabitatType.MOUNTAINS,HabitatType.MOUNTAINS,
            ),
            listOf(WildLifeType.FOX))
        testTile4.rotation = 0
        testTile4.coordinate= Pair(-2,0)

        val testTile5 = HabitatTile(5, false,
            listOf(HabitatType.FORESTS,HabitatType.FORESTS,HabitatType.FORESTS,
                HabitatType.FORESTS,HabitatType.FORESTS,HabitatType.FORESTS,
            ),
            listOf(WildLifeType.FOX))

        testTile5.rotation = 0
        testTile5.coordinate= Pair(-2,-1)
        testTile4.rotation = 3
        player1.playerBoard.add(testTile5)
        player1.playerBoard.add(testTile4)

        player1.playerBoard.removeAll(listOf(testTile1,testTile2))
        player1.score = 0
        player1.score = rootService.scoringService.calculateHabitatTiles(player1, HabitatType.FORESTS)
        assertEquals(player1.score, 3)
    }

}

