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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AuctionLog

@Composable
fun AuctionLogDrawer(
    history: List<AuctionLog>,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    if (history.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0A0C16))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                tint = Color(0xFF60A5FA),
                modifier = Modifier.height(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isArabic) "سجل المزادات السابقة" else "AUCTION HISTORY",
                fontWeight = FontWeight.Black,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = Color.LightGray
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(history) { log ->
                val winnerColor = when (log.winnerPlayer) {
                    1 -> Color(0xFF3B82F6)
                    2 -> Color(0xFF8B5CF6)
                    else -> Color.Gray
                }

                val winnerText = when (log.winnerPlayer) {
                    1 -> if (isArabic) "لاعب 1" else "P1"
                    2 -> if (isArabic) "لاعب 2" else "P2"
                    else -> if (isArabic) "لم يُباع" else "Unsold"
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF141726)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.border(1.dp, winnerColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(winnerColor.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = winnerText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = winnerColor
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = if (isArabic) log.playerCard.nameAr else log.playerCard.nameEn,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = Color.White
                        )

                        if (log.winnerPlayer != null) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$${log.finalPriceM}M",
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                color = Color(0xFFFFD700)
                            )
                        }
                    }
                }
            }
        }
    }
}
