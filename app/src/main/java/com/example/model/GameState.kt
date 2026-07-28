package com.example.model

data class AuctionLog(
    val playerCard: PlayerCard,
    val winnerPlayer: Int?, // 1, 2, or null if unsold/skipped
    val finalPriceM: Int,
    val timestampMs: Long = System.currentTimeMillis()
)

data class GameState(
    val player1BudgetM: Int = 200,
    val player2BudgetM: Int = 200,
    val player1Formation: Map<PitchPosition, PlayerCard?> = emptyFormationMap(),
    val player2Formation: Map<PitchPosition, PlayerCard?> = emptyFormationMap(),
    val auctionDeck: List<PlayerCard> = emptyList(),
    val currentCardIndex: Int = 0,
    val currentBidM: Int = 0,
    val highestBidder: Int? = null, // 1 or 2
    val activeTurnPlayer: Int = 1, // 1 or 2
    val p1PassedCurrentRound: Boolean = false,
    val p2PassedCurrentRound: Boolean = false,
    val auctionHistory: List<AuctionLog> = emptyList(),
    val isGameOver: Boolean = false,
    val winnerPlayer: Int? = null, // 1 or 2 or 0 (Tie)
    val p1TotalScore: Int = 0,
    val p2TotalScore: Int = 0,
    val activePitchTab: Int = 1, // 1 for P1, 2 for P2
    val isArabicLanguage: Boolean = true
) {
    val currentCard: PlayerCard?
        get() = auctionDeck.getOrNull(currentCardIndex)

    companion object {
        fun emptyFormationMap(): Map<PitchPosition, PlayerCard?> {
            return PitchPosition.entries.associateWith { null }
        }
    }
}
