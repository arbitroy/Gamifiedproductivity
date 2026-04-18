package com.gamifiedproductivityapp.ui.dialogs

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gamifiedproductivityapp.ui.theme.*

@Composable
fun LevelUpDialog(level: Int, onDismiss: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "lvl")
    val scale by infiniteTransition.animateFloat(
        1f, 1.08f,
        infiniteRepeatable(tween(600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "scale"
    )
    val rotation by infiniteTransition.animateFloat(
        0f, 360f,
        infiniteRepeatable(tween(3000, easing = LinearEasing)),
        label = "rot"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .wrapContentHeight()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Purple600, Blue600)))
                .padding(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Animated level badge
                Box(
                    modifier = Modifier
                        .size((100 * scale).dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Yellow400, Orange400))),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("👑", fontSize = 28.sp)
                        Text("$level", color = Color.White, fontWeight = FontWeight.Black, fontSize = 28.sp)
                    }
                }

                Text(
                    "LEVEL UP!",
                    color = Yellow400,
                    fontWeight = FontWeight.Black,
                    fontSize = 32.sp,
                    letterSpacing = 3.sp
                )
                Text(
                    "You've reached Level $level!\nKeep up the amazing work!",
                    color = Color.White.copy(0.9f),
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                // Milestone message
                val milestone = when {
                    level % 10 == 0 -> "🏆 Incredible! A new decade of power!"
                    level % 5 == 0 -> "⚡ Halfway milestone achieved!"
                    level >= 10 -> "🚀 You're a seasoned adventurer!"
                    else -> "🌟 Every level brings new challenges!"
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(0.15f)
                ) {
                    Text(
                        milestone,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        color = Color.White,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Yellow400,
                        contentColor = Purple700
                    )
                ) {
                    Text("Awesome! 🎉", fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
            }
        }
    }
}
