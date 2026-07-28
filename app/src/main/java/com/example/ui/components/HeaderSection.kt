package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HeaderSection(
    p1BudgetM: Int,
    p2BudgetM: Int,
    p1Score: Int,
    p2Score: Int,
    activeTurnPlayer: Int,
    isArabic: Boolean,
    onToggleLanguage: () -> Unit,
    onRestartGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0A0C16))
            .border(1.dp, Color.White.copy(alpha = 0.1f))
            .padding(bottom = 8.dp)
    ) {
        // App Title Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.SportsSoccer,
                    contentDescription = null,
                    tint = Color(0xFF3B82F6),
                    modifier = Modifier
                        .size(22.dp)
                        .padding(end = 6.dp)
                )
                Text(
                    text = if (isArabic) "مزاد التشكيلات" else "SQUAD AUCTION",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    letterSpacing = 1.sp,
                    color = Color.White
                )
            }

            Row {
                IconButton(onClick = onToggleLanguage, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Language",
                        tint = Color(0xFF60A5FA),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                IconButton(onClick = onRestartGame, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Restart Game",
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Budget split grid (Immersive UI style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.08f))
        ) {
            // Player 1 Header Box
            PlayerHeaderGridBox(
                playerNumber = 1,
                budgetM = p1BudgetM,
                score = p1Score,
                isActive = activeTurnPlayer == 1,
                accentColor = Color(0xFF3B82F6),
                isArabic = isArabic,
                modifier = Modifier.weight(1f)
            )

            // Divider line
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(64.dp)
                    .background(Color.White.copy(alpha = 0.1f))
            )

            // Player 2 Header Box
            PlayerHeaderGridBox(
                playerNumber = 2,
                budgetM = p2BudgetM,
                score = p2Score,
                isActive = activeTurnPlayer == 2,
                accentColor = Color(0xFF8B5CF6),
                isArabic = isArabic,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PlayerHeaderGridBox(
    playerNumber: Int,
    budgetM: Int,
    score: Int,
    isActive: Boolean,
    accentColor: Color,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (isActive) Color(0xFF0F1424) else Color(0xFF0A0C16)

    Column(
        modifier = modifier
            .background(bg)
            .padding(vertical = 10.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isActive) accentColor else Color.Gray.copy(alpha = 0.4f))
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isArabic) "لاعب $playerNumber" else "PLAYER $playerNumber",
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                color = if (isActive) accentColor else Color.LightGray.copy(alpha = 0.7f)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "$$budgetM M",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            fontFamily = FontFamily.Monospace,
            color = if (isActive) accentColor else Color.White
        )

        Text(
            text = if (isArabic) "التقييم: $score" else "OVR: $score",
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            color = Color.Gray
        )
    }
}
