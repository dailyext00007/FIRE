package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.AuctionLog
import com.example.model.GameState
import com.example.model.PitchPosition
import com.example.model.PitchPositionGroup
import com.example.model.PlayerCard
import com.example.model.PlayerDeck
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AuctionViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GameState())
    val uiState: StateFlow<GameState> = _uiState.asStateFlow()

    init {
        startNewGame()
    }

    fun startNewGame() {
        val shuffledDeck = PlayerDeck.initialDeck.shuffled()
        _uiState.value = GameState(
            player1BudgetM = 200,
            player2BudgetM = 200,
            player1Formation = GameState.emptyFormationMap(),
            player2Formation = GameState.emptyFormationMap(),
            auctionDeck = shuffledDeck,
            currentCardIndex = 0,
            currentBidM = 0,
            highestBidder = null,
            activeTurnPlayer = 1,
            p1PassedCurrentRound = false,
            p2PassedCurrentRound = false,
            auctionHistory = emptyList(),
            isGameOver = false,
            winnerPlayer = null,
            p1TotalScore = 0,
            p2TotalScore = 0,
            activePitchTab = 1
        )
    }

    fun placeBidIncrement(incrementM: Int) {
        val state = _uiState.value
        if (state.isGameOver || state.currentCard == null) return

        val activePlayer = state.activeTurnPlayer
        val currentBudget = if (activePlayer == 1) state.player1BudgetM else state.player2BudgetM
        val newBid = state.currentBidM + incrementM

        if (newBid > currentBudget) return // Cannot exceed budget

        val otherPlayer = if (activePlayer == 1) 2 else 1
        val otherPassed = if (otherPlayer == 1) state.p1PassedCurrentRound else state.p2PassedCurrentRound

        _uiState.update { curr ->
            curr.copy(
                currentBidM = newBid,
                highestBidder = activePlayer,
                // If the other player previously passed, reset their pass so they can respond to higher bid
                p1PassedCurrentRound = if (activePlayer == 1) false else if (otherPassed) false else curr.p1PassedCurrentRound,
                p2PassedCurrentRound = if (activePlayer == 2) false else if (otherPassed) false else curr.p2PassedCurrentRound,
                // Switch turn to other player if not passed
                activeTurnPlayer = if (!otherPassed) otherPlayer else activePlayer
            )
        }
    }

    fun placeCustomBid(totalAmountM: Int) {
        val state = _uiState.value
        if (state.isGameOver || state.currentCard == null) return
        if (totalAmountM <= state.currentBidM) return

        val activePlayer = state.activeTurnPlayer
        val currentBudget = if (activePlayer == 1) state.player1BudgetM else state.player2BudgetM

        if (totalAmountM > currentBudget) return

        val otherPlayer = if (activePlayer == 1) 2 else 1

        _uiState.update { curr ->
            curr.copy(
                currentBidM = totalAmountM,
                highestBidder = activePlayer,
                p1PassedCurrentRound = false,
                p2PassedCurrentRound = false,
                activeTurnPlayer = otherPlayer
            )
        }
    }

    fun passTurn() {
        val state = _uiState.value
        if (state.isGameOver || state.currentCard == null) return

        val activePlayer = state.activeTurnPlayer

        val nextP1Passed = if (activePlayer == 1) true else state.p1PassedCurrentRound
        val nextP2Passed = if (activePlayer == 2) true else state.p2PassedCurrentRound

        val otherPlayer = if (activePlayer == 1) 2 else 1

        // Check if round finishes because either:
        // 1. Both players passed
        // 2. One player passed and the other player is already the highest bidder
        val roundEnded = (nextP1Passed && nextP2Passed) ||
                (nextP1Passed && state.highestBidder == 2) ||
                (nextP2Passed && state.highestBidder == 1)

        if (roundEnded) {
            resolveRound(nextP1Passed, nextP2Passed)
        } else {
            // Just switch turn to the other player who hasn't passed
            _uiState.update { curr ->
                curr.copy(
                    p1PassedCurrentRound = nextP1Passed,
                    p2PassedCurrentRound = nextP2Passed,
                    activeTurnPlayer = otherPlayer
                )
            }
        }
    }

    private fun resolveRound(p1Passed: Boolean, p2Passed: Boolean) {
        val state = _uiState.value
        val card = state.currentCard ?: return

        val winner = state.highestBidder
        val price = state.currentBidM

        var newP1Budget = state.player1BudgetM
        var newP2Budget = state.player2BudgetM

        val newP1Formation = state.player1Formation.toMutableMap()
        val newP2Formation = state.player2Formation.toMutableMap()

        if (winner == 1) {
            newP1Budget = (newP1Budget - price).coerceAtLeast(0)
            assignCardToFormation(card, newP1Formation)
        } else if (winner == 2) {
            newP2Budget = (newP2Budget - price).coerceAtLeast(0)
            assignCardToFormation(card, newP2Formation)
        }

        val log = AuctionLog(
            playerCard = card,
            winnerPlayer = winner,
            finalPriceM = price
        )

        val nextCardIndex = state.currentCardIndex + 1

        // Check game over conditions:
        // 1. All cards in deck auctioned
        // 2. Both squads are fully filled (all 12 positions)
        // 3. Both players have $0 budget
        val p1Full = isFormationFull(newP1Formation)
        val p2Full = isFormationFull(newP2Formation)
        val noBudgets = newP1Budget <= 0 && newP2Budget <= 0

        val isOver = nextCardIndex >= state.auctionDeck.size || (p1Full && p2Full) || noBudgets

        val p1Score = calculateSquadOverall(newP1Formation, newP1Budget)
        val p2Score = calculateSquadOverall(newP2Formation, newP2Budget)

        val gameWinner = if (isOver) {
            when {
                p1Score > p2Score -> 1
                p2Score > p1Score -> 2
                else -> 0 // Tie
            }
        } else null

        // Next turn starts with the player who lost the previous auction or player 1
        val nextStartTurn = if (winner == 1) 2 else 1

        _uiState.update { curr ->
            curr.copy(
                player1BudgetM = newP1Budget,
                player2BudgetM = newP2Budget,
                player1Formation = newP1Formation,
                player2Formation = newP2Formation,
                currentCardIndex = nextCardIndex,
                currentBidM = 0,
                highestBidder = null,
                activeTurnPlayer = nextStartTurn,
                p1PassedCurrentRound = false,
                p2PassedCurrentRound = false,
                auctionHistory = listOf(log) + curr.auctionHistory,
                isGameOver = isOver,
                winnerPlayer = gameWinner,
                p1TotalScore = p1Score,
                p2TotalScore = p2Score,
                // Automatically switch pitch tab to winner if won
                activePitchTab = if (winner != null) winner else curr.activePitchTab
            )
        }
    }

    private fun assignCardToFormation(card: PlayerCard, formation: MutableMap<PitchPosition, PlayerCard?>) {
        // Find best matching slot
        val targetSlot = when (card.positionGroup) {
            PitchPositionGroup.GK -> PitchPosition.GK
            PitchPositionGroup.MANAGER -> PitchPosition.MANAGER
            PitchPositionGroup.DEFENDER -> {
                when (card.primaryPositionCode) {
                    "LB" -> if (formation[PitchPosition.LB] == null) PitchPosition.LB else findOpenSlot(formation, listOf(PitchPosition.CB1, PitchPosition.CB2, PitchPosition.RB))
                    "RB" -> if (formation[PitchPosition.RB] == null) PitchPosition.RB else findOpenSlot(formation, listOf(PitchPosition.CB1, PitchPosition.CB2, PitchPosition.LB))
                    else -> findOpenSlot(formation, listOf(PitchPosition.CB1, PitchPosition.CB2, PitchPosition.LB, PitchPosition.RB))
                }
            }
            PitchPositionGroup.MIDFIELDER -> {
                findOpenSlot(formation, listOf(PitchPosition.CM1, PitchPosition.CM2, PitchPosition.CM3))
            }
            PitchPositionGroup.ATTACKER -> {
                when (card.primaryPositionCode) {
                    "LW" -> if (formation[PitchPosition.LW] == null) PitchPosition.LW else findOpenSlot(formation, listOf(PitchPosition.ST, PitchPosition.RW))
                    "ST" -> if (formation[PitchPosition.ST] == null) PitchPosition.ST else findOpenSlot(formation, listOf(PitchPosition.LW, PitchPosition.RW))
                    "RW" -> if (formation[PitchPosition.RW] == null) PitchPosition.RW else findOpenSlot(formation, listOf(PitchPosition.ST, PitchPosition.LW))
                    else -> findOpenSlot(formation, listOf(PitchPosition.ST, PitchPosition.LW, PitchPosition.RW))
                }
            }
        } ?: findAnyOpenSlot(formation)

        if (targetSlot != null) {
            formation[targetSlot] = card
        }
    }

    private fun findOpenSlot(formation: Map<PitchPosition, PlayerCard?>, candidates: List<PitchPosition>): PitchPosition? {
        return candidates.firstOrNull { formation[it] == null }
    }

    private fun findAnyOpenSlot(formation: Map<PitchPosition, PlayerCard?>): PitchPosition? {
        return PitchPosition.entries.firstOrNull { formation[it] == null }
    }

    private fun isFormationFull(formation: Map<PitchPosition, PlayerCard?>): Boolean {
        return formation.values.all { it != null }
    }

    fun calculateSquadOverall(formation: Map<PitchPosition, PlayerCard?>, remainingBudgetM: Int): Int {
        val filled = formation.values.filterNotNull()
        if (filled.isEmpty()) return 0

        val sumRating = filled.sumOf { it.rating }
        val mgrBonus = (formation[PitchPosition.MANAGER]?.rating ?: 80) / 10

        // Chemistry bonus for same club/nation links
        var chemBonus = 0
        val clubs = filled.map { it.club }
        val nations = filled.map { it.nation }

        for (c in clubs.toSet()) {
            val count = clubs.count { it == c }
            if (count >= 2) chemBonus += count * 2
        }
        for (n in nations.toSet()) {
            val count = nations.count { it == n }
            if (count >= 2) chemBonus += count * 2
        }

        val budgetBonus = remainingBudgetM / 10

        return sumRating + mgrBonus + chemBonus + budgetBonus
    }

    fun switchPitchTab(tab: Int) {
        _uiState.update { it.copy(activePitchTab = tab) }
    }

    fun toggleLanguage() {
        _uiState.update { it.copy(isArabicLanguage = !it.isArabicLanguage) }
    }
}
