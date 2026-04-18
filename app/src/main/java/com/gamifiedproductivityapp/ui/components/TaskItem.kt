package com.gamifiedproductivityapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamifiedproductivityapp.data.model.AccessibilitySettings
import com.gamifiedproductivityapp.data.model.Priority
import com.gamifiedproductivityapp.data.model.Task
import com.gamifiedproductivityapp.ui.theme.*

private data class PriorityStyle(
    val bgColor: Color,
    val borderColor: Color,
    val badgeBg: Color,
    val badgeText: Color,
    val xpLabel: String
)

private val PRIORITY_STYLES = mapOf(
    Priority.LOW to PriorityStyle(Green50, Green200, Green100, Green700, "+10 XP · Easy"),
    Priority.MEDIUM to PriorityStyle(Yellow100, Color(0xFFFDE68A), Color(0xFFFEF3C7), Yellow700, "+20 XP · Medium"),
    Priority.HIGH to PriorityStyle(Red50, Red200, Red100, Red700, "+30 XP · Hard")
)

@Composable
fun TaskItem(
    task: Task,
    onToggle: (String) -> Unit,
    onDelete: (String) -> Unit,
    accessibilitySettings: AccessibilitySettings
) {
    val hc = accessibilitySettings.highContrast
    val style = PRIORITY_STYLES[task.priority]!!

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (hc) Color.Black else style.bgColor)
            .then(
                if (hc) Modifier.border(3.dp, Yellow400, RoundedCornerShape(16.dp)) else Modifier
            )
            .alpha(if (task.completed) 0.6f else 1f)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ── Checkbox ─────────────────────────────────────────────────────────
        IconButton(
            onClick = { if (!task.completed) onToggle(task.id) },
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .then(
                    when {
                        task.completed && hc ->
                            Modifier.background(Yellow400)
                        task.completed ->
                            Modifier.background(Brush.linearGradient(listOf(Purple600, Blue600)))
                        else ->
                            Modifier.background(Color.Transparent)
                    }
                )
                .border(
                    2.dp,
                    color = when {
                        hc -> Yellow400
                        task.completed -> Color.Transparent
                        else -> Color.LightGray
                    },
                    shape = CircleShape
                )
        ) {
            if (task.completed) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = "Completed",
                    tint = if (hc) Color.Black else Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // ── Title + badge ─────────────────────────────────────────────────────
        Column(Modifier.weight(1f)) {
            Text(
                task.title,
                color = if (hc) Yellow400 else Color(0xFF1F2937),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
            )
            if (!task.completed) {
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (hc) Yellow400 else style.badgeBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        style.xpLabel,
                        color = if (hc) Color.Black else style.badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // ── Delete button ─────────────────────────────────────────────────────
        IconButton(
            onClick = { onDelete(task.id) },
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                Icons.Filled.Delete,
                contentDescription = "Delete quest",
                tint = if (hc) Yellow400 else Color.LightGray,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
