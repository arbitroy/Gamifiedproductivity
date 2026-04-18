package com.gamifiedproductivityapp.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamifiedproductivityapp.ui.theme.*

@Composable
fun AuthScreen(
    onGetStarted: () -> Unit,
    onTryDemo: () -> Unit
) {
    val gradientBrush = Brush.linearGradient(listOf(Purple600, Pink600, Purple700))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradientBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(48.dp))

            // ── Logo ──────────────────────────────────────────────────────────
            val infiniteTransition = rememberInfiniteTransition(label = "logo")
            val scale by infiniteTransition.animateFloat(
                initialValue = 1f, targetValue = 1.08f,
                animationSpec = infiniteRepeatable(
                    tween(900, easing = FastOutSlowInEasing),
                    RepeatMode.Reverse
                ), label = "scale"
            )
            Box(
                modifier = Modifier
                    .size((80 * scale).dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null,
                    tint = Purple600, modifier = Modifier.size(40.dp))
            }

            Spacer(Modifier.height(24.dp))

            // ── Headline ──────────────────────────────────────────────────────
            Text(
                "Turn tasks into a game\nand level up your life",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                lineHeight = 34.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Earn XP, build streaks, and stay consistent without burnout",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Join 10,000+ users staying consistent",
                color = Yellow400,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(24.dp))

            // ── Feature grid ──────────────────────────────────────────────────
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Bolt,
                    text = "Complete tasks to earn XP and unlock new levels"
                )
                FeatureCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.EmojiEvents,
                    text = "Build streaks or lose progress — your call"
                )
            }

            Spacer(Modifier.height(20.dp))

            // ── How it works ──────────────────────────────────────────────────
            HowItWorksCard()

            Spacer(Modifier.height(24.dp))

            // ── CTA buttons ───────────────────────────────────────────────────
            Button(
                onClick = onGetStarted,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Purple600)
            ) {
                Icon(Icons.Filled.RocketLaunch, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Get started free", fontWeight = FontWeight.Black, fontSize = 16.sp)
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = onTryDemo,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(2.dp, Color.White)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Try demo", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "✓ No credit card required  ✓ Free forever  ✓ 2 min setup",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun FeatureCard(modifier: Modifier, icon: ImageVector, text: String) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.15f)
    ) {
        Column(Modifier.padding(12.dp)) {
            Icon(icon, contentDescription = null, tint = Yellow400, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(8.dp))
            Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun HowItWorksCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.15f)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("How it works", color = Color.White, fontWeight = FontWeight.Black,
                fontSize = 16.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GameStep(icon = Icons.Filled.CheckCircle, label = "Add Task", tint = Purple600)
                StepArrow()
                GameStep(icon = Icons.Filled.Bolt, label = "Complete", tint = Green500)
                StepArrow()
                GameStep(icon = Icons.Filled.AutoAwesome, label = "Earn XP", tint = Yellow400, filled = true)
                StepArrow()
                GameStep(icon = Icons.Filled.TrendingUp, label = "Level Up", tint = Color.White, filled = true, bg = Purple600)
            }
        }
    }
}

@Composable
private fun GameStep(
    icon: ImageVector,
    label: String,
    tint: Color,
    filled: Boolean = false,
    bg: Color = Color.White
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun StepArrow() {
    Icon(Icons.Filled.ArrowForward, contentDescription = null,
        tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
}
