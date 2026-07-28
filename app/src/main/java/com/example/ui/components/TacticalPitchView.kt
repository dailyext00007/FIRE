package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PitchPosition
import com.example.model.PlayerCard

@Composable
fun TacticalPitchView(
    player1Formation: Map<PitchPosition, PlayerCard?>,
    player2Formation: Map<PitchPosition, PlayerCard?>,
    activeTab: Int, // 1 for P1, 2 for P2
    onTabSelected: (Int) -> Unit,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val currentFormation = if (activeTab == 1) player1Formation else player2Formation

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF0A0C16))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
            .padding(12.dp)
    ) {
        // Top Header Row with Tabs and Formation label
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val p1Count = player1Formation.values.count { it != null }
            val p2Count = player2Formation.values.count { it != null }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PitchTabHeader(
                    title = if (isArabic) "تشكيلة لاعب 1 ($p1Count/12)" else "YOUR SQUAD ($p1Count/12)",
                    isSelected = activeTab == 1,
                    activeColor = Color(0xFF3B82F6),
                    onClick = { onTabSelected(1) }
                )
                PitchTabHeader(
                    title = if (isArabic) "تشكيلة لاعب 2 ($p2Count/12)" else "OPPONENT ($p2Count/12)",
                    isSelected = activeTab == 2,
                    activeColor = Color(0xFF8B5CF6),
                    onClick = { onTabSelected(2) }
                )
            }

            Text(
                text = "4-3-3 FORMATION",
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.5.sp,
                color = Color.Gray
            )
        }

        // 4-3-3 Pitch Grass Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
        ) {
            // Field Grass Background Image
            Image(
                painter = painterResource(id = R.drawable.img_pitch_background_1785196370365),
                contentDescription = "Football Pitch",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Semi-transparent dark overlay for clarity
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF05060A).copy(alpha = 0.5f))
            )

            // 4-3-3 Grid Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // ROW 1: ATTACKERS (LW - ST - RW)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    PositionSlot(PitchPosition.LW, currentFormation[PitchPosition.LW], isArabic)
                    PositionSlot(PitchPosition.ST, currentFormation[PitchPosition.ST], isArabic)
                    PositionSlot(PitchPosition.RW, currentFormation[PitchPosition.RW], isArabic)
                }

                // ROW 2: MIDFIELDERS (CM1 - CM2 - CM3)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    PositionSlot(PitchPosition.CM1, currentFormation[PitchPosition.CM1], isArabic)
                    PositionSlot(PitchPosition.CM2, currentFormation[PitchPosition.CM2], isArabic)
                    PositionSlot(PitchPosition.CM3, currentFormation[PitchPosition.CM3], isArabic)
                }

                // ROW 3: DEFENDERS (LB - CB1 - CB2 - RB)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    PositionSlot(PitchPosition.LB, currentFormation[PitchPosition.LB], isArabic)
                    PositionSlot(PitchPosition.CB1, currentFormation[PitchPosition.CB1], isArabic)
                    PositionSlot(PitchPosition.CB2, currentFormation[PitchPosition.CB2], isArabic)
                    PositionSlot(PitchPosition.RB, currentFormation[PitchPosition.RB], isArabic)
                }

                // ROW 4: GOALKEEPER & MANAGER
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Manager Badge on the left
                    PositionSlot(PitchPosition.MANAGER, currentFormation[PitchPosition.MANAGER], isArabic)

                    // Goalkeeper in center
                    PositionSlot(PitchPosition.GK, currentFormation[PitchPosition.GK], isArabic)

                    // Spacer for symmetry
                    Spacer(modifier = Modifier.width(60.dp))
                }
            }
        }
    }
}

@Composable
private fun PitchTabHeader(
    title: String,
    isSelected: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) activeColor.copy(alpha = 0.2f) else Color.Transparent
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.border(
            width = if (isSelected) 1.dp else 0.dp,
            color = if (isSelected) activeColor else Color.Transparent,
            shape = RoundedCornerShape(8.dp)
        )
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Black,
            fontSize = 11.sp,
            letterSpacing = 0.5.sp,
            color = if (isSelected) activeColor else Color.Gray,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun PositionSlot(
    position: PitchPosition,
    player: PlayerCard?,
    isArabic: Boolean
) {
    Box(
        modifier = Modifier
            .size(width = 62.dp, height = 76.dp),
        contentAlignment = Alignment.Center
    ) {
        if (player != null) {
            FUTCard(
                player = player,
                isArabic = isArabic,
                isMini = true,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Empty Position Marker
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SportsSoccer,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = position.code,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (isArabic) position.displayNameAr else position.displayNameEn,
                    fontWeight = FontWeight.Normal,
                    fontSize = 7.sp,
                    color = Color.LightGray,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}
