package entity
/** Class which creates Scoring Cards
 *
 * @property wildLifeType, each scoring card needs a WildlifeType
 * @property isA, boolean which differs between scoring Card A or B of given wildlife
 */
data class ScoringCard(
    val isA: Boolean ,
    val wildLifeType: WildLifeType
)