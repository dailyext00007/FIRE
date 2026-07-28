package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AuctionLogDrawer
import com.example.ui.components.BiddingControls
import com.example.ui.components.FUTCard
import com.example.ui.components.HeaderSection
import com.example.ui.components.TacticalPitchView
import com.example.ui.components.WinnerDialog
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AuctionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color(0xFF05060A)
                ) { innerPadding ->
                    SquadAuctionGameScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun SquadAuctionGameScreen(
    modifier: Modifier = Modifier,
    viewModel: AuctionViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF05060A), Color(0xFF0A0C16), Color(0xFF05060A))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // 1. Top Header (Budgets, Turn, Language)
            HeaderSection(
                p1BudgetM = state.player1BudgetM,
                p2BudgetM = state.player2BudgetM,
                p1Score = state.p1TotalScore,
                p2Score = state.p2TotalScore,
                activeTurnPlayer = state.activeTurnPlayer,
                isArabic = state.isArabicLanguage,
                onToggleLanguage = { viewModel.toggleLanguage() },
                onRestartGame = { viewModel.startNewGame() }
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                // 2. Current Auction Card Section
                val currentCard = state.currentCard
                if (currentCard != null && !state.isGameOver) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (state.isArabicLanguage) "الكرت المعروض بالمزاد (${state.currentCardIndex + 1}/${state.auctionDeck.size})"
                            else "CURRENT AUCTION CARD (${state.currentCardIndex + 1}/${state.auctionDeck.size})",
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                        )
                    }

                    // Card with subtle ambient glow backdrop
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        // Ambient radial glow behind card
                        Box(
                            modifier = Modifier
                                .width(220.dp)
                                .height(280.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            if (state.activeTurnPlayer == 1) Color(0x403B82F6) else Color(0x408B5CF6),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )

                        FUTCard(
                            player = currentCard,
                            isArabic = state.isArabicLanguage,
                            isMini = false,
                            modifier = Modifier.width(260.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3. Bidding Controls
                    BiddingControls(
                        currentBidM = state.currentBidM,
                        highestBidder = state.highestBidder,
                        activeTurnPlayer = state.activeTurnPlayer,
                        p1Passed = state.p1PassedCurrentRound,
                        p2Passed = state.p2PassedCurrentRound,
                        isArabic = state.isArabicLanguage,
                        onBidIncrement = { inc -> viewModel.placeBidIncrement(inc) },
                        onPass = { viewModel.passTurn() }
                    )
                } else if (state.isGameOver) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF141726))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (state.isArabicLanguage) "انتهى المزاد! اضغط للبدء من جديد" else "Auction Finished! Restart to play again",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = Color(0xFFFFD700),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 4. Recent Auctions History Log
                AuctionLogDrawer(
                    history = state.auctionHistory,
                    isArabic = state.isArabicLanguage
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 5. 4-3-3 Tactical Pitch View
                TacticalPitchView(
                    player1Formation = state.player1Formation,
                    player2Formation = state.player2Formation,
                    activeTab = state.activePitchTab,
                    onTabSelected = { tab -> viewModel.switchPitchTab(tab) },
                    isArabic = state.isArabicLanguage
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // 6. Winner Celebration Dialog Modal
        if (state.isGameOver) {
            WinnerDialog(
                winnerPlayer = state.winnerPlayer,
                p1Score = state.p1TotalScore,
                p2Score = state.p2TotalScore,
                p1BudgetM = state.player1BudgetM,
                p2BudgetM = state.player2BudgetM,
                isArabic = state.isArabicLanguage,
                onRestartGame = { viewModel.startNewGame() }
            )
        }
    }
}
