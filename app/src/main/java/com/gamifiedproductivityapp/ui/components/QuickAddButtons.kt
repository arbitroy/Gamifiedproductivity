package com.gamifiedproductivityapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamifiedproductivityapp.data.model.Priority
import com.gamifiedproductivityapp.ui.theme.*

private data class QuickTask(val label: String, val title: String, val priority: Priority, val emoji: String)

private val QUICK_TASKS = listOf(
    QuickTask("Morning workout", "Morning workout 💪", Priority.HIGH, "🏋️"),
    QuickTask("Read 20 pages", "Read 20 pages 📖", Priority.MEDIUM, "📚"),
    QuickTask("Meditate", "Meditate 10 min 🧘", Priority.LOW, "🧘"),
    QuickTask("Drink water", "Drink 8 glasses 💧", Priority.LOW, "💧"),
)

@Composable
fun QuickAddButtons(onAddTask: (String, Priority) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Quick Add",
            color = Color(0xFF6B7280),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        // Two rows of two chips each to avoid overflow
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QUICK_TASKS.take(2).forEach { quick ->
                AssistChip(
                    onClick = { onAddTask(quick.title, quick.priority) },
                    label = { Text("${quick.emoji} ${quick.label}", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = Purple50,
                        labelColor = Purple700
                    )
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QUICK_TASKS.drop(2).forEach { quick ->
                AssistChip(
                    onClick = { onAddTask(quick.title, quick.priority) },
                    label = { Text("${quick.emoji} ${quick.label}", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = Purple50,
                        labelColor = Purple700
                    )
                )
            }
        }
    }
}
