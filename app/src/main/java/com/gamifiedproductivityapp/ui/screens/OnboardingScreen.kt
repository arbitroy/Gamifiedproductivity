package com.gamifiedproductivityapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamifiedproductivityapp.ui.theme.*

private data class OnboardingPage(
    val icon: String,
    val title: String,
    val description: String
)

private val PAGES = listOf(
    OnboardingPage("🎯", "Welcome, Hero!", "Your productivity journey starts here. Turn every task into an epic quest."),
    OnboardingPage("⚡", "Earn XP & Level Up", "Complete tasks to earn experience points. Easy tasks give 10 XP, Medium 20 XP, and Hard tasks give 30 XP!"),
    OnboardingPage("🔥", "Build Your Streak", "Complete at least one task every day to maintain your streak. Miss a day and it resets!"),
    OnboardingPage("🏆", "Unlock Achievements", "Discover hidden achievements as you progress. Each one is a badge of your dedication!"),
    OnboardingPage("🚀", "You're Ready!", "Start adding your first quests and embark on your productivity adventure. Good luck, hero!")
)

@Composable
fun OnboardingScreen(userName: String, onComplete: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val currentPage = PAGES[page]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Purple600, Blue600))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(Modifier.height(32.dp))

            // Icon
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(currentPage.icon, fontSize = 48.sp)
            }

            // Title
            Text(
                if (page == 0) "Welcome, $userName!" else currentPage.title,
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 28.sp,
                textAlign = TextAlign.Center
            )

            // Description
            Text(
                currentPage.description,
                color = Color.White.copy(0.9f),
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )

            Spacer(Modifier.weight(1f))

            // Page dots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PAGES.indices.forEach { i ->
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (i == page) 24.dp else 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (i == page) Yellow400 else Color.White.copy(0.4f))
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Buttons
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (page > 0) {
                    OutlinedButton(
                        onClick = { page-- },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(2.dp, Color.White)
                    ) {
                        Text("Back", fontWeight = FontWeight.Bold)
                    }
                }
                Button(
                    onClick = {
                        if (page < PAGES.size - 1) page++
                        else onComplete()
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Yellow400, contentColor = Purple700)
                ) {
                    Text(
                        if (page < PAGES.size - 1) "Next" else "Let's Go! 🚀",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                }
            }

            // Skip
            if (page < PAGES.size - 1) {
                TextButton(onClick = onComplete) {
                    Text("Skip intro", color = Color.White.copy(0.6f), fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
