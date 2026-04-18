package com.gamifiedproductivityapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamifiedproductivityapp.data.model.AccessibilitySettings
import com.gamifiedproductivityapp.data.model.Task
import com.gamifiedproductivityapp.ui.theme.Yellow400
import androidx.compose.ui.graphics.Color

@Composable
fun TaskList(
    tasks: List<Task>,
    accessibilitySettings: AccessibilitySettings,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    val hc = accessibilitySettings.highContrast
    val sectionColor = if (hc) Yellow400 else Color(0xFF374151)

    val activeTasks = tasks.filter { !it.completed }
    val completedTasks = tasks.filter { it.completed }.take(5)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (activeTasks.isNotEmpty()) {
            Text(
                "Active Quests (${activeTasks.size})",
                color = sectionColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            activeTasks.forEach { task ->
                TaskItem(task, onToggleTask, onDeleteTask, accessibilitySettings)
            }
        } else {
            EmptyState()
        }

        if (completedTasks.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(
                "Recently Completed",
                color = sectionColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            completedTasks.forEach { task ->
                TaskItem(task, onToggleTask, onDeleteTask, accessibilitySettings)
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🎯", fontSize = 48.sp)
        Spacer(Modifier.height(8.dp))
        Text("No active quests", color = Color.Gray, fontSize = 15.sp)
        Text("Create one to start earning XP!", color = Color.LightGray, fontSize = 13.sp)
    }
}
