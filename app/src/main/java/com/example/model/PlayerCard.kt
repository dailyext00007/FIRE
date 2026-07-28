package com.example.model

enum class PitchPosition(val code: String, val displayNameEn: String, val displayNameAr: String) {
    GK("GK", "Goalkeeper", "حارس مرمى"),
    LB("LB", "Left Back", "ظهير أيسر"),
    CB1("CB1", "Center Back 1", "قلب دفاع 1"),
    CB2("CB2", "Center Back 2", "قلب دفاع 2"),
    RB("RB", "Right Back", "ظهير أيمن"),
    CM1("CM1", "Central Mid 1", "وسط 1"),
    CM2("CM2", "Central Mid 2", "وسط 2"),
    CM3("CM3", "Central Mid 3", "وسط 3"),
    LW("LW", "Left Wing", "جناح أيسر"),
    ST("ST", "Striker", "مهاجم"),
    RW("RW", "Right Wing", "جناح أيمن"),
    MANAGER("MGR", "Manager", "مدرب")
}

enum class PlayerCategory {
    ICON, GOLD_RARE, SPECIAL
}

data class PlayerCard(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val rating: Int,
    val positionGroup: PitchPositionGroup,
    val primaryPositionCode: String,
    val club: String,
    val nation: String,
    val photoUrl: String,
    val baseValueM: Int,
    val category: PlayerCategory = PlayerCategory.GOLD_RARE,
    val pace: Int = 85,
    val shooting: Int = 80,
    val passing: Int = 82,
    val dribbling: Int = 84,
    val defending: Int = 60,
    val physical: Int = 78
)

enum class PitchPositionGroup(val displayNameEn: String, val displayNameAr: String) {
    GK("GK", "حراسة المرمى"),
    DEFENDER("DEF", "الدفاع"),
    MIDFIELDER("MID", "الوسط"),
    ATTACKER("ATT", "الهجوم"),
    MANAGER("MGR", "المدرب")
}
