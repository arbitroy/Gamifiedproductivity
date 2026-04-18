package com.gamifiedproductivityapp.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gamifiedproductivityapp.data.model.Achievement
import com.gamifiedproductivityapp.data.model.Task
import com.gamifiedproductivityapp.data.model.UserProfile
import com.gamifiedproductivityapp.data.model.UserStats
import com.gamifiedproductivityapp.ui.theme.*

private val AVATARS = listOf("🎮", "🦸", "🧙", "🦊", "🐉", "⚔️", "🏆", "🌟", "🔥", "💎", "🚀", "🎯")

@Composable
fun ProfileDialog(
    profile: UserProfile,
    stats: UserStats,
    achievements: List<Achievement>,
    tasks: List<Task>,
    onDismiss: () -> Unit,
    onUpdateProfile: (UserProfile) -> Unit
) {
    var editingName by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf(profile.name) }
    var selectedAvatar by remember { mutableStateOf(profile.avatar) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
        ) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                // Header gradient
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Purple600, Pink600)))
                        .padding(20.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Filled.Close, null, tint = Color.White)
                            }
                        }
                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(selectedAvatar, fontSize = 36.sp)
                        }
                        Spacer(Modifier.height(12.dp))
                        // Name
                        if (editingName) {
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Color.White.copy(0.7f),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    cursorColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth(0.7f)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = {
                                    onUpdateProfile(profile.copy(name = nameInput, avatar = selectedAvatar))
                                    editingName = false
                                }) { Text("Save", color = Yellow400, fontWeight = FontWeight.Bold) }
                                TextButton(onClick = { editingName = false; nameInput = profile.name }) {
                                    Text("Cancel", color = Color.White.copy(0.7f))
                                }
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(profile.name, color = Color.White,
                                    fontWeight = FontWeight.Black, fontSize = 22.sp)
                                Spacer(Modifier.width(8.dp))
                                IconButton(onClick = { editingName = true }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Filled.Edit, null, tint = Color.White.copy(0.8f),
                                        modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Text("Level ${stats.level} · ${stats.xp} XP total",
                            color = Color.White.copy(0.8f), fontSize = 13.sp)
                    }
                }

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Avatar picker
                    Text("Choose Avatar", fontWeight = FontWeight.Bold, color = Color(0xFF374151))
                    androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                        columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(6),
                        modifier = Modifier.height(100.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(AVATARS.size) { idx ->
                            val av = AVATARS[idx]
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (av == selectedAvatar) Purple100 else Color(0xFFF3F4F6))
                                    .clickable {
                                        selectedAvatar = av
                                        onUpdateProfile(profile.copy(avatar = av))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(av, fontSize = 20.sp)
                            }
                        }
                    }

                    Divider(color = Color(0xFFE5E7EB))

                    // Stats summary
                    Text("Your Stats", fontWeight = FontWeight.Bold, color = Color(0xFF374151))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProfileStat(Modifier.weight(1f), "${stats.tasksCompleted}", "Tasks Done", "🎯")
                        ProfileStat(Modifier.weight(1f), "${stats.currentStreak}", "Day Streak", "🔥")
                        ProfileStat(Modifier.weight(1f), "${achievements.count { it.unlocked }}", "Badges", "🏆")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStat(modifier: Modifier, value: String, label: String, icon: String) {
    Surface(modifier, shape = RoundedCornerShape(12.dp), color = Purple50) {
        Column(
            Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 20.sp)
            Text(value, fontWeight = FontWeight.Black, fontSize = 20.sp, color = Purple700)
            Text(label, fontSize = 11.sp, color = Purple600)
        }
    }
}
