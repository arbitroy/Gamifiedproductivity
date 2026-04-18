package com.gamifiedproductivityapp.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.gamifiedproductivityapp.data.model.Friend
import com.gamifiedproductivityapp.data.model.UserProfile
import com.gamifiedproductivityapp.data.model.UserStats
import com.gamifiedproductivityapp.ui.theme.*

@Composable
fun FriendsDialog(
    friends: List<Friend>,
    currentUserStats: UserStats,
    currentUserProfile: UserProfile,
    onDismiss: () -> Unit,
    onAddFriend: (Friend) -> Unit,
    onRemoveFriend: (String) -> Unit,
    onUpdateSharedStreak: (String, Int) -> Unit
) {
    var showAddForm by remember { mutableStateOf(false) }
    var friendName by remember { mutableStateOf("") }
    var friendAvatar by remember { mutableStateOf("🦸") }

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
            Column {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Green500, Blue600)))
                        .padding(16.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Friends", color = Color.White,
                                fontWeight = FontWeight.Black, fontSize = 20.sp)
                            Text("${friends.size} adventurers",
                                color = Color.White.copy(0.8f), fontSize = 13.sp)
                        }
                        Row {
                            IconButton(onClick = { showAddForm = !showAddForm }) {
                                Icon(
                                    if (showAddForm) Icons.Filled.Close else Icons.Filled.PersonAdd,
                                    null, tint = Color.White
                                )
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Filled.Close, null, tint = Color.White)
                            }
                        }
                    }
                }

                // Add friend form
                if (showAddForm) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF0FDF4))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Add Friend", fontWeight = FontWeight.Bold, color = Color(0xFF166534))
                        OutlinedTextField(
                            value = friendName,
                            onValueChange = { friendName = it },
                            placeholder = { Text("Friend's name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                if (friendName.isNotBlank()) {
                                    onAddFriend(Friend(
                                        id = System.currentTimeMillis().toString(),
                                        name = friendName.trim(),
                                        avatar = friendAvatar,
                                        level = (1..10).random(),
                                        xp = (50..500).random(),
                                        tasksCompleted = (5..100).random(),
                                        currentStreak = (0..15).random(),
                                        lastActive = System.currentTimeMillis() - (0..86400000L).random()
                                    ))
                                    friendName = ""
                                    showAddForm = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Green500)
                        ) {
                            Text("Add Friend", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Current user card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = Purple50
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(44.dp).clip(CircleShape).background(Purple100),
                            contentAlignment = Alignment.Center
                        ) { Text(currentUserProfile.avatar, fontSize = 20.sp) }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(currentUserProfile.name, fontWeight = FontWeight.Bold, color = Purple700)
                                Spacer(Modifier.width(6.dp))
                                Text("(You)", fontSize = 11.sp, color = Purple600)
                            }
                            Text("Level ${currentUserStats.level} · ${currentUserStats.xp} XP",
                                fontSize = 12.sp, color = Purple600)
                        }
                    }
                }

                if (friends.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("👥", fontSize = 48.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("No friends yet", color = Color.Gray)
                            Text("Add some adventurers!", color = Color.LightGray, fontSize = 13.sp)
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(friends, key = { it.id }) { friend ->
                            FriendItem(friend = friend, onRemove = { onRemoveFriend(friend.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FriendItem(friend: Friend, onRemove: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF9FAFB)
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(Blue100),
                contentAlignment = Alignment.Center
            ) { Text(friend.avatar, fontSize = 20.sp) }
            Column(Modifier.weight(1f)) {
                Text(friend.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("Level ${friend.level} · ${friend.currentStreak}🔥 streak",
                    fontSize = 12.sp, color = Color.Gray)
            }
            IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.PersonRemove, null, tint = Color.LightGray, modifier = Modifier.size(18.dp))
            }
        }
    }
}
