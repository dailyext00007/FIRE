package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WinnerDialog(
    winnerPlayer: Int?, // 1, 2, or 0 (Tie)
    p1Score: Int,
    p2Score: Int,
    p1BudgetM: Int,
    p2BudgetM: Int,
    isArabic: Boolean,
    onRestartGame: () -> Unit
) {
    val titleText = when (winnerPlayer) {
        1 -> if (isArabic) "🎉 فوز اللاعب 1!" else "🎉 Player 1 Wins!"
        2 -> if (isArabic) "🎉 فوز اللاعب 2!" else "🎉 Player 2 Wins!"
        else -> if (isArabic) "🤝 تعادل الفريقين!" else "🤝 It's a Tie!"
    }

    val winnerColor = when (winnerPlayer) {
        1 -> Color(0xFF4CAF50)
        2 -> Color(0xFF2196F3)
        else -> Color(0xFFFFD700)
    }

    AlertDialog(
        onDismissRequest = {},
        containerColor = Color(0xFF131D24),
        shape = RoundedCornerShape(20.dp),
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(winnerColor.copy(alpha = 0.2f))
                        .border(2.dp, winnerColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Trophy",
                        tint = winnerColor,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = titleText,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isArabic) "ملخص نتائج المزاد المباشر:" else "Squad Auction Final Results:",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = Color.LightGray
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ScoreCard(
                        playerNum = 1,
                        score = p1Score,
                        budget = p1BudgetM,
                        isWinner = winnerPlayer == 1,
                        color = Color(0xFF4CAF50),
                        isArabic = isArabic,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    ScoreCard(
                        playerNum = 2,
                        score = p2Score,
                        budget = p2BudgetM,
                        isWinner = winnerPlayer == 2,
                        color = Color(0xFF2196F3),
                        isArabic = isArabic,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onRestartGame,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "إعادة اللعبة" else "Play Again",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = Color.Black
                    )
                }
            }
        }
    )
}

@Composable
private fun ScoreCard(
    playerNum: Int,
    score: Int,
    budget: Int,
    isWinner: Boolean,
    color: Color,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isWinner) color.copy(alpha = 0.25f) else Color(0xFF1C2732)
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.border(
            width = if (isWinner) 2.dp else 1.dp,
            color = if (isWinner) color else Color(0xFF2C3E50),
            shape = RoundedCornerShape(14.dp)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isArabic) "لاعب $playerNum" else "Player $playerNum",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isWinner) Color.White else Color.LightGray
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$score",
                fontWeight = FontWeight.Black,
                fontSize = 24.sp,
                color = if (isWinner) color else Color.White
            )

            Text(
                text = if (isArabic) "تقييم التشكيلة" else "Team Rating",
                fontWeight = FontWeight.Normal,
                fontSize = 9.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isArabic) "متبقي: $$budget M" else "Left: $$budget M",
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                color = Color(0xFFFFD700)
            )
        }
    }
}
