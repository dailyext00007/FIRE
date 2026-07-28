package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.model.PlayerCategory
import com.example.model.PlayerCard

@Composable
fun FUTCard(
    player: PlayerCard,
    isArabic: Boolean,
    modifier: Modifier = Modifier,
    isMini: Boolean = false
) {
    // Card background brush depending on category
    val cardGradient = when (player.category) {
        PlayerCategory.ICON -> Brush.verticalGradient(
            colors = listOf(Color(0xFFFFFAEE), Color(0xFFE8D298), Color(0xFFB59345))
        )
        PlayerCategory.SPECIAL -> Brush.verticalGradient(
            colors = listOf(Color(0xFF2C1052), Color(0xFF6B118C), Color(0xFFE040FB))
        )
        PlayerCategory.GOLD_RARE -> Brush.verticalGradient(
            colors = listOf(Color(0xFFFBE8A6), Color(0xFFD4AF37), Color(0xFF8C6B13))
        )
    }

    val textColor = when (player.category) {
        PlayerCategory.SPECIAL -> Color.White
        else -> Color(0xFF231B0C)
    }

    val borderColor = when (player.category) {
        PlayerCategory.ICON -> Color(0xFFFFF0C4)
        PlayerCategory.SPECIAL -> Color(0xFFEA80FC)
        PlayerCategory.GOLD_RARE -> Color(0xFFFFF3A1)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
            .background(cardGradient)
            .padding(if (isMini) 6.dp else 12.dp)
    ) {
        if (isMini) {
            // Compact pitch view
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = player.rating.toString(),
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = textColor
                    )
                    Text(
                        text = player.primaryPositionCode,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = textColor
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(player.photoUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = player.nameEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        error = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = textColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = if (isArabic) player.nameAr else player.nameEn,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Full Featured Auction Card
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Top Rating & Position Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = player.rating.toString(),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 32.sp,
                            color = textColor
                        )
                        Text(
                            text = player.primaryPositionCode,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = textColor.copy(alpha = 0.85f)
                        )
                    }

                    // Category Tag Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.3f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = player.category.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Player Photo Frame
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .border(3.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                        .background(Color.Black.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(player.photoUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = player.nameEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        error = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = textColor,
                                modifier = Modifier.size(60.dp)
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Name Plate
                Text(
                    text = if (isArabic) player.nameAr else player.nameEn,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Club & Nation
                Text(
                    text = "${player.club} • ${player.nation}",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = textColor.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Stat Grid (Pace, Shooting, Passing, Dribbling, Defending, Physical)
                if (player.primaryPositionCode != "MGR") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            StatItem("PAC", player.pace, textColor)
                            StatItem("SHO", player.shooting, textColor)
                            StatItem("PAS", player.passing, textColor)
                            StatItem("DRI", player.dribbling, textColor)
                            StatItem("DEF", player.defending, textColor)
                            StatItem("PHY", player.physical, textColor)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Base Value
                Text(
                    text = if (isArabic) "القيمة الأساسية: $${player.baseValueM}M" else "Base Value: $${player.baseValueM}M",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = textColor.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = color.copy(alpha = 0.7f))
        Text(text = value.toString(), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = color)
    }
}
