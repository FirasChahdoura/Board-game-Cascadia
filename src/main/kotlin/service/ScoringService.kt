package service
import entity.HabitatTile
import entity.HabitatType
import entity.Player
import entity.WildLifeType

/**
 * Service Class that handles the scoring for the [Player] at the end of the game.
 *
 */
class ScoringService  : AbstractRefreshingService() {
    private val directions =  mutableListOf( // top-right, right, bottom-right, bottom-left, left, top-left
        Pair(1, -1), Pair(1, 0), Pair(0, 1), Pair(-1, 1), Pair(-1, 0), Pair(0, -1),
    )

    private fun findWildLifeGroup(player: Player, currentTile: HabitatTile, group : MutableList<HabitatTile>,
                                  wildLifeType: WildLifeType){
        if (!group.contains(currentTile)){
            group.add(currentTile)
            for (direction in directions) {
                var coordinate = currentTile.coordinate
                checkNotNull(coordinate)
                coordinate = Pair(coordinate.first + direction.first, coordinate.second + direction.second)
                findWildLifeGroupHelper(player, coordinate, group, wildLifeType)
            }
        }
    }

    private fun findWildLifeGroupHelper(player: Player, coordinate: Pair<Int,Int>, group: MutableList<HabitatTile>,
                                        wildLifeType: WildLifeType){
        if (player.playerBoard.find { it.coordinate == coordinate } != null){
            val nextTile = player.playerBoard.find { it.coordinate == coordinate }
            checkNotNull(nextTile)
            if (nextTile.containedToken == wildLifeType && !group.contains(nextTile)){
                findWildLifeGroup(player, nextTile, group, wildLifeType)
            }
        }
    }

    /**
     * Calculates the score for the [WildLifeType] Bear, under ruleset A.
     *
     * @param player The [Player] for whom the score is calculated.
     *
     * @return The score the [Player] gets.
     */
    fun calculateBearsA(player: Player) : Int{
        var count = 0
        val checkedTiles = mutableListOf<HabitatTile>()
        for (i in 0 until player.playerBoard.size){
            val currentTile = player.playerBoard[i]
            if (currentTile.containedToken == WildLifeType.BEAR && !checkedTiles.contains(currentTile)){
                val group = mutableListOf<HabitatTile>()
                findWildLifeGroup(player, currentTile, group, WildLifeType.BEAR)
                // group should now contain all bears that are connected to currentTile
                if (group.size == 2) {
                    count++
                }
                checkedTiles.addAll(group)
                group.clear()
            }
        }

        return when(count){
            0 -> 0
            1 -> 4
            2 -> 11
            3 -> 19
            else -> 27
        }
    }


    /**
     * Calculates the score for the [WildLifeType] Bear, under ruleset B.
     *
     * @param player The [Player] for whom the score is calculated.
     *
     * @return The score the [Player] gets.
     */
    fun calculateBearsB(player: Player): Int{
        var count = 0
        val checkedTiles = mutableListOf<HabitatTile>()
        for (i in 0 until player.playerBoard.size){
            val currentTile = player.playerBoard[i]
            if (currentTile.containedToken == WildLifeType.BEAR && !checkedTiles.contains(currentTile)){
                val group = mutableListOf<HabitatTile>()
                findWildLifeGroup(player, currentTile, group, WildLifeType.BEAR)
                // group should now contain all bears that are connected to currentTile
                if (group.size == 3) {
                    count++
                }
                checkedTiles.addAll(group)
                group.clear()
            }
        }
        return count * 10
    }

    /**
     * Calculates the score for the [WildLifeType] Elk.
     *
     * @param player The [Player] for whom the score is calculated.
     * @param isA Is true when Scorecard A is used.
     *
     * @return The score the [Player] gets.
     */
    fun calculateElk(player: Player, isA: Boolean) : Int{
        var elkScore = 0
        val checkedTiles = mutableListOf<HabitatTile>()
        for (i in 0 until player.playerBoard.size){
            val currentTile = player.playerBoard[i]
            if (currentTile.containedToken == WildLifeType.ELK && !checkedTiles.contains(currentTile)){
                val group = mutableListOf<HabitatTile>()
                findWildLifeGroup(player, currentTile, group, WildLifeType.ELK)
                // group should now contain all elks that are connected to currentTile
                val max = calculateElkHelper(group, isA)
                checkedTiles.addAll(group)
                group.clear()
                elkScore += max
            }
        }
        return elkScore
    }

    private fun calculateElkHelper(group: MutableList<HabitatTile>, isA: Boolean): Int{
        var max = 0
        if (isA){
            for (tile in group){
                val current = findMostPointsElkA(tile, group)
                if (current > max) max = current
            }
        }else{
            for (tile in group){
                val current = findMostPointsElkB(tile, group)
                if (current > max) max = current
            }
        }
        return max
    }


    private fun findMostPointsElkA(currentTile: HabitatTile, group: MutableList<HabitatTile>): Int{
        var max = 0
        val biggestGroup = mutableListOf<HabitatTile>()
        biggestGroup.add(currentTile)
        findBiggestGroupElkA(currentTile, group, biggestGroup)
        val points = when(biggestGroup.size){
            4 -> 13
            3 -> 9
            2 -> 5
            else -> 2
        }
        val remaining = mutableListOf<HabitatTile>()
        for (tile in group){
            if (!biggestGroup.contains(tile)){
                remaining.add(tile)
            }
        }
        if (remaining.size > 0){
            for (tile in remaining){
                val current = points + findMostPointsElkA(tile, remaining)
                if (max < current) max = current
            }
            return max
        }else{
            return points
        }
    }

    private fun findBiggestGroupElkA(currentTile: HabitatTile, group: MutableList<HabitatTile>,
                                     biggestGroup: MutableList<HabitatTile>){
        for (direction in directions){
            val temp = mutableListOf<HabitatTile>()
            temp.add(currentTile)
            var coordinate = currentTile.coordinate
            checkNotNull(coordinate)
            coordinate = Pair(coordinate.first + direction.first, coordinate.second + direction.second)
            if (group.find { it.coordinate == coordinate } != null){
                val nextTile = group.find { it.coordinate == coordinate }
                checkNotNull(nextTile)
                elkASize(nextTile, group, direction, temp)
            }
            if (temp.size > biggestGroup.size){
                biggestGroup.clear()
                biggestGroup.addAll(temp)
            }
            temp.clear()
        }
    }

    private fun elkASize(currentTile: HabitatTile, group: MutableList<HabitatTile>, direction: Pair<Int,Int>,
                         temp: MutableList<HabitatTile>){
        if (temp.size != 4) {
            temp.add(currentTile)
            var coordinate = currentTile.coordinate
            checkNotNull(coordinate)
            coordinate = Pair(coordinate.first + direction.first, coordinate.second + direction.second)
            if (group.find { it.coordinate == coordinate } != null) {
                val nextTile = group.find { it.coordinate == coordinate }
                checkNotNull(nextTile)
                elkASize(nextTile, group, direction, temp)
            }
        }
    }


    private fun findMostPointsElkB(currentTile: HabitatTile, group : MutableList<HabitatTile>): Int{
        val biggestGroup = mutableListOf<HabitatTile>()
        biggestGroup.add(currentTile)
        val surroundingTiles = arrayOfNulls<HabitatTile>(6)
        findSurroundingTilesElkB(currentTile, group, surroundingTiles)
        for (i in 0 until 6){
            // you can find a group of 4 with the currentTile
            if (surroundingTiles[i] != null && surroundingTiles[(i+1) % 6] != null
                && surroundingTiles[(i+2) % 6] != null){
                biggestGroup.add(surroundingTiles[i]!!)
                biggestGroup.add(surroundingTiles[(i+1)%6]!!)
                biggestGroup.add(surroundingTiles[(i+2)%6]!!)
                return addPointsElkB(group, biggestGroup)
            }
        }
        for (i in 0 until 6){
            // you can find a group of 3 with the currentTile
            if (surroundingTiles[i] != null && surroundingTiles[(i+1) % 6] != null){
                biggestGroup.add(surroundingTiles[i]!!)
                biggestGroup.add(surroundingTiles[(i+1)%6]!!)
                return addPointsElkB(group, biggestGroup)
            }
        }
        for (i in 0 until 6){
            // you can find a group of 2 with the currentTile
            if (surroundingTiles[i] != null){
                biggestGroup.add(surroundingTiles[i]!!)
                return addPointsElkB(group, biggestGroup)
            }
        }
        // you only have a group of 1 with the currentTile
        return addPointsElkB(group, biggestGroup)
    }

    private fun findSurroundingTilesElkB(currentTile: HabitatTile, group: MutableList<HabitatTile>,
                                     surroundingTiles: Array<HabitatTile?>){
        for (index in 0 until directions.size) {
            var coordinate = currentTile.coordinate
            checkNotNull(coordinate)
            coordinate = Pair(coordinate.first + directions[index].first, coordinate.second + directions[index].second)
            if (group.find { it.coordinate == coordinate } != null){
                val nextTile = group.find { it.coordinate == coordinate }
                checkNotNull(nextTile)
                // add all neighbours that exist to the array
                surroundingTiles[index] = nextTile
            }
        }
    }

    private fun addPointsElkB(group: MutableList<HabitatTile>, biggestGroup: MutableList<HabitatTile>): Int{
        val remaining = mutableListOf<HabitatTile>()
        var max = 0
        val points = when(biggestGroup.size){
            4 -> 13
            3-> 9
            2 -> 5
            else -> 2
        }
        for (tile in group){
            if (!biggestGroup.contains(tile)){
                remaining.add(tile)
            }
        }
        if (remaining.size > 0){
            for (tile in remaining){
                val current = points + findMostPointsElkB(tile, remaining)
                if (max < current) max = current
            }
            return max
        }else{
            return points
        }
    }

    /**
     * Calculates the score for the [WildLifeType] Salmon.
     *
     * @param player The [Player] for whom the score is calculated.
     * @param isA Is true when Scorecard A is used.
     *
     * @return The score the [Player] gets.
     */
    fun calculateSalmon(player: Player, isA: Boolean) : Int{

        var salmonScore = 0
        val neighbours = mutableListOf<HabitatTile>()
        val checkedTiles = mutableListOf<HabitatTile>()

        for (i in 0 until player.playerBoard.size) {
            val currentTile = player.playerBoard[i]
            if (currentTile.containedToken == WildLifeType.SALMON && !checkedTiles.contains(currentTile)) {
                calculateSalmonHelper(player, currentTile, neighbours)
                checkedTiles.add(currentTile)
                if (neighbours.size <= 2){
                    salmonScore += addPointsSalmon(player, isA, neighbours, checkedTiles)
                }
                neighbours.clear()
            }
        }
        return salmonScore
    }

    private fun calculateSalmonHelper(player: Player, currentTile: HabitatTile, neighbours: MutableList<HabitatTile>){
        for (direction in directions) {
            var coordinate = currentTile.coordinate
            checkNotNull(coordinate)
            coordinate = Pair(coordinate.first + direction.first, coordinate.second + direction.second)
            if (player.playerBoard.find { it.coordinate == coordinate } != null) {
                val nextTile = player.playerBoard.find { it.coordinate == coordinate }
                checkNotNull(nextTile)
                if (nextTile.containedToken == WildLifeType.SALMON ) {
                    neighbours.add(nextTile)
                }
            }
        }
    }

    private fun addPointsSalmon(player: Player, isA: Boolean, neighbours: MutableList<HabitatTile>,
                                checkedTiles: MutableList<HabitatTile>): Int{
        var count = 1
        for (neighbour in neighbours){
            count += checkFlowLength(player, neighbour, checkedTiles)
        }
        return if (isA){
            addPointsSalmonA(count)
        }else{
            addPointsSalmonB(count)
        }
    }

    private fun addPointsSalmonA(count: Int): Int{
        return when(count){
            1 -> 2
            2 -> 5
            3 -> 8
            4 -> 12
            5 -> 16
            6 -> 20
            else -> 25
        }
    }

    private fun addPointsSalmonB(count: Int): Int{
        return when(count){
            1 -> 2
            2 -> 4
            3 -> 9
            4 -> 11
            else -> 17
        }
    }

    private fun checkFlowLength(player: Player, currentTile: HabitatTile, checkedTiles: MutableList<HabitatTile>): Int {
        val neighbours = mutableListOf<HabitatTile>()
        for (direction in directions) {
            var coordinate = currentTile.coordinate
            checkNotNull(coordinate)
            coordinate = Pair(coordinate.first + direction.first, coordinate.second + direction.second)
            if (player.playerBoard.find { it.coordinate == coordinate } != null) {
                val nextTile = player.playerBoard.find { it.coordinate == coordinate }
                checkNotNull(nextTile)
                if (nextTile.containedToken == WildLifeType.SALMON) {
                    neighbours.add(nextTile)
                }
            }
        }
        checkedTiles.add(currentTile)
        return if (neighbours.size >2){
            0
        }else if (neighbours.isEmpty()){
            1
        }else if (!checkedTiles.contains(neighbours[0])){
            1 + checkFlowLength(player, neighbours[0], checkedTiles)
        }else if (neighbours.size <= 2){
            1
        }else{
            0
        }
    }

    /**
     * Calculates the score for the [WildLifeType] Hawk, under ruleset A.
     *
     * @param player The [Player] for whom the score is calculated.
     *
     * @return The score the [Player] gets.
     */
    fun calculateHawkA(player: Player) : Int{
        var count = 0

        for (i in 0 until player.playerBoard.size) {
            val currentTile = player.playerBoard[i]
            if (currentTile.containedToken == WildLifeType.HAWK && calculateHawkHelper(player, currentTile)) {
            count++
            }
        }
        return when(count){
            0 -> 0
            1 -> 2
            2 -> 5
            3 -> 8
            4 -> 11
            5 -> 14
            6 -> 18
            7 -> 22
            else -> 26
        }
    }

    private fun calculateHawkHelper(player: Player, currentTile: HabitatTile): Boolean{
        for (direction in directions) {
            var coordinate = currentTile.coordinate
            checkNotNull(coordinate)
            coordinate = Pair(coordinate.first + direction.first, coordinate.second + direction.second)
            if (player.playerBoard.find { it.coordinate == coordinate } != null) {
                val nextTile = player.playerBoard.find { it.coordinate == coordinate }
                checkNotNull(nextTile)
                if (nextTile.containedToken == WildLifeType.HAWK) {
                    return false
                }
            }
        }
        return true
    }

    /**
     * Calculates the score for the [WildLifeType] Hawk, under ruleset B.
     *
     * @param player The [Player] for whom the score is calculated.
     *
     * @return The score the [Player] gets.
     */
    fun calculateHawkB(player: Player) : Int{
        var count = 0
        val hawkCoordinates = mutableListOf<HabitatTile>()

        for (i in 0 until player.playerBoard.size) {
            if (player.playerBoard[i].containedToken == WildLifeType.HAWK) {
                val hawkTile = player.playerBoard[i]
                hawkCoordinates.add(hawkTile)
            }
        }

        for (hawk in hawkCoordinates){
            if (calculateHawkHelper(player, hawk)){
                count += calculateHawkBSecondPart(hawk, hawkCoordinates)
            }
        }
        return when(count){
            0 -> 0
            1 -> 0
            2 -> 5
            3 -> 9
            4 -> 12
            5 -> 16
            6 -> 20
            7 -> 24
            else -> 28
        }
    }

    private fun calculateHawkBSecondPart(hawk: HabitatTile, hawkCoordinates: MutableList<HabitatTile>): Int{
        for (hawk2 in hawkCoordinates){
            if (checkLoSHawkB(hawk, hawk2)){
                return 1
            }
        }
        return 0
    }

    private fun checkLoSHawkB(hawk: HabitatTile, hawk2: HabitatTile): Boolean{
        if (hawk.coordinate != hawk2.coordinate){
            // coordinate q is the same
            if (hawk.coordinate?.first == hawk2.coordinate?.first){
                return true
            }

            // coordinate r is the same
            if (hawk.coordinate?.second == hawk2.coordinate?.second){
                return true
            }

            // coordinate s is the same
            val s = -hawk.coordinate?.first!! - hawk.coordinate?.second!!
            val s2 = -hawk2.coordinate?.first!! - hawk2.coordinate?.second!!
            if (s == s2){
                return true
            }
        }
        return false
    }

    /**
     * Calculates the score for the [WildLifeType] Fox, under ruleset A.
     *
     * @param player The [Player] for whom the score is calculated.
     *
     * @return The score the [Player] gets.
     */
    fun calculateFoxA(player: Player) : Int {
        var foxAScore = 0
        for (i in 0 until player.playerBoard.size) {
            val currentTile = player.playerBoard[i]
            val surroundedTiles = mutableListOf<WildLifeType>()
            if (currentTile.containedToken == WildLifeType.FOX) {
                calculateFoxAHelper(player, currentTile, surroundedTiles)
                foxAScore += surroundedTiles.size
                surroundedTiles.clear()
            }
        }
        return foxAScore
    }

    private fun calculateFoxAHelper(player: Player, currentTile: HabitatTile,
                                    surroundedTiles: MutableList<WildLifeType>){
        for (direction in directions) {
            var coordinate = currentTile.coordinate
            checkNotNull(coordinate)
            coordinate = Pair(coordinate.first + direction.first, coordinate.second + direction.second)
            if (player.playerBoard.find { it.coordinate == coordinate } != null) {
                val nextTile = player.playerBoard.find { it.coordinate == coordinate }
                checkNotNull(nextTile)
                calculateFoxAHelperSecondPart(nextTile, surroundedTiles)

            }
        }
    }

    private fun calculateFoxAHelperSecondPart(nextTile: HabitatTile, surroundedTiles: MutableList<WildLifeType>){
        if (nextTile.containedToken != null) {
            if (!surroundedTiles.contains(nextTile.containedToken)) {
                surroundedTiles.add(nextTile.containedToken!!)
            }
        }
    }

    /**
     * Calculates the score for the [WildLifeType] Fox, under ruleset B.
     *
     * @param player The [Player] for whom the score is calculated.
     *
     * @return The score the [Player] gets.
     */
    fun calculateFoxB(player: Player) : Int{
        var foxBScore = 0
        for (i in 0 until player.playerBoard.size) {
            val currentTile = player.playerBoard[i]
            val surroundedTiles = mutableListOf<Int>()
            val countArray = IntArray(4)

            if (currentTile.containedToken == WildLifeType.FOX) {
                calculateFoxBHelper(player, currentTile, countArray)
                val count  = foxBCalculatePairs(countArray)

                foxBScore += when(count){
                    1 -> 3
                    2 -> 5
                    3 -> 7
                    else -> 0
                }
                surroundedTiles.clear()
            }
        }
        return foxBScore
    }

    private fun calculateFoxBHelper(player: Player, currentTile: HabitatTile, countArray: IntArray){
        for (direction in directions) {
            var coordinate = currentTile.coordinate
            checkNotNull(coordinate)
            coordinate = Pair(coordinate.first + direction.first, coordinate.second + direction.second)
            if (player.playerBoard.find { it.coordinate == coordinate } != null) {
                val nextTile = player.playerBoard.find { it.coordinate == coordinate }
                checkNotNull(nextTile)
                calculateFoxBHelperSecondPart(nextTile, countArray)
            }
        }
    }

    private fun calculateFoxBHelperSecondPart(nextTile: HabitatTile, countArray: IntArray){
        if (nextTile.containedToken != WildLifeType.FOX && nextTile.containedToken != null) {
            when(nextTile.containedToken){
                WildLifeType.HAWK -> countArray[0]++
                WildLifeType.SALMON -> countArray[1]++
                WildLifeType.BEAR -> countArray[2]++
                else -> countArray[3]++
            }
        }
    }

    private fun foxBCalculatePairs(countArray: IntArray): Int{
        var count = 0
        for(countPairs in countArray){
            if(countPairs >= 2 ){
                count++
            }
        }
        return count
    }

    /**
     * Calculates the score for all the [HabitatTile] for the specified [Player].
     *
     * @param player The [Player] for whom the score is calculated.
     * @param habitatType The [HabitatType] whose score is being calculated.
     *
     * @return How many [HabitatTile] of the same [HabitatType] are connected.
     */
    fun calculateHabitatTiles(player: Player, habitatType: HabitatType) : Int{
        val checkedTiles = mutableListOf<HabitatTile>()
        var max = 0
        for (index in 0 until player.playerBoard.size){
            var count = 0
            val currentTile = player.playerBoard[index]
            val surroundedTiles = mutableListOf<HabitatTile>()
            if (currentTile.habitatType.contains(habitatType) && !checkedTiles.contains(currentTile)){
                calculateHabitatTilesHelper(player, currentTile, habitatType, surroundedTiles)
                checkedTiles.add(currentTile)
                count++
                for (neighbour in surroundedTiles){
                    count += checkHabitatSize(player, neighbour, checkedTiles, habitatType)
                }
                if (count > max){
                    max = count
                }
            }
        }
        return max
    }

    private fun calculateHabitatTilesHelper(player: Player, currentTile: HabitatTile, habitatType: HabitatType,
                                            surroundedTiles: MutableList<HabitatTile>){
        for (i in 0 until currentTile.habitatType.size) {
            if (currentTile.habitatType[i] == habitatType){
                val direction = (i + currentTile.rotation).mod(6)
                var coordinate = currentTile.coordinate
                checkNotNull(coordinate)
                coordinate = Pair(coordinate.first + directions[direction].first,
                    coordinate.second + directions[direction].second)
                if (player.playerBoard.find { it.coordinate == coordinate } != null) {
                    val nextTile = player.playerBoard.find { it.coordinate == coordinate }
                    checkNotNull(nextTile)
                    calculateHabitatTilesHelperSecondPart(nextTile, habitatType, direction, surroundedTiles)
                }
            }
        }
    }

    private fun calculateHabitatTilesHelperSecondPart(nextTile: HabitatTile, habitatType: HabitatType, direction: Int,
                                                      surroundedTiles: MutableList<HabitatTile>){
        if (nextTile.habitatType.contains(habitatType)) {
            val nextTileDirection = (direction + 3).mod(6)
            if (nextTile.habitatType[(nextTileDirection - nextTile.rotation).mod(6)]
                == habitatType){
                surroundedTiles.add(nextTile)
            }
        }
    }

    private fun checkHabitatSize(player: Player, currentTile: HabitatTile, checkedTiles: MutableList<HabitatTile>,
                                 habitatType: HabitatType) : Int {
        if(!checkedTiles.contains(currentTile)){
            val surroundedTiles = mutableListOf<HabitatTile>()
            checkHabitatSizeHelper(player, currentTile, habitatType, checkedTiles, surroundedTiles)
            checkedTiles.add(currentTile)
            var count = 1
            if (surroundedTiles.isEmpty()){
                return 1
            }else{
                for (neighbour in surroundedTiles){
                    count += checkHabitatSize(player, neighbour, checkedTiles, habitatType)
                }
                return count
            }
        }else{
            return 0
        }
    }

    private fun checkHabitatSizeHelper(player: Player, currentTile: HabitatTile, habitatType: HabitatType,
                                       checkedTiles: MutableList<HabitatTile>,
                                       surroundedTiles: MutableList<HabitatTile>){
        for (i in 0 until currentTile.habitatType.size) {
            if (currentTile.habitatType[i] == habitatType){
                val direction = (i + currentTile.rotation).mod(6)
                var coordinate = currentTile.coordinate
                checkNotNull(coordinate)
                coordinate = Pair(coordinate.first + directions[direction].first,
                    coordinate.second + directions[direction].second)
                if (player.playerBoard.find { it.coordinate == coordinate } != null) {
                    val nextTile = player.playerBoard.find { it.coordinate == coordinate }
                    checkNotNull(nextTile)
                    checkHabitatSizeHelperSecondPart(nextTile, habitatType, checkedTiles, direction, surroundedTiles)
                }
            }
        }
    }

    private fun checkHabitatSizeHelperSecondPart(nextTile: HabitatTile, habitatType: HabitatType,
                                                 checkedTiles: MutableList<HabitatTile>, direction: Int,
                                                 surroundedTiles: MutableList<HabitatTile>){
        if (nextTile.habitatType.contains(habitatType) && !checkedTiles.contains(nextTile)) {
            val nextTileDirection = (direction + 3).mod(6)
            if (nextTile.habitatType[(nextTileDirection - nextTile.rotation).mod(6)]
                == habitatType){
                surroundedTiles.add(nextTile)
            }
        }
    }
}
