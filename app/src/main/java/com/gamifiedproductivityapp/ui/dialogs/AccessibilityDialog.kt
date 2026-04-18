package com.gamifiedproductivityapp.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import com.gamifiedproductivityapp.data.model.AccessibilitySettings
import com.gamifiedproductivityapp.data.model.TextSize
import com.gamifiedproductivityapp.ui.theme.*

@Composable
fun AccessibilityDialog(
    settings: AccessibilitySettings,
    onDismiss: () -> Unit,
    onUpdate: (AccessibilitySettings) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .wrapContentHeight()
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
        ) {
            Column {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF0891B2), Blue600)))
                        .padding(16.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Accessibility", color = Color.White,
                            fontWeight = FontWeight.Black, fontSize = 20.sp)
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, null, tint = Color.White)
                        }
                    }
                }

                Column(
                    Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // High contrast
                    SettingRow(
                        title = "High Contrast",
                        description = "Black background with yellow text for maximum readability",
                        checked = settings.highContrast,
                        onCheckedChange = { onUpdate(settings.copy(highContrast = it)) }
                    )
                    Divider(color = Color(0xFFE5E7EB))

                    // Reduced motion
                    SettingRow(
                        title = "Reduced Motion",
                        description = "Minimize animations throughout the app",
                        checked = settings.reducedMotion,
                        onCheckedChange = { onUpdate(settings.copy(reducedMotion = it)) }
                    )
                    Divider(color = Color(0xFFE5E7EB))

                    // Focus mode
                    SettingRow(
                        title = "Focus Mode",
                        description = "Hide distracting elements while working",
                        checked = settings.focusMode,
                        onCheckedChange = { onUpdate(settings.copy(focusMode = it)) }
                    )
                    Divider(color = Color(0xFFE5E7EB))

                    // Text size
                    Text("Text Size", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text(settings.textSize.label, color = Color.Gray, fontSize = 13.sp)
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextSize.values().forEach { size ->
                            FilterChip(
                                selected = settings.textSize == size,
                                onClick = { onUpdate(settings.copy(textSize = size)) },
                                label = { Text(size.label, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(description, color = Color.Gray, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Purple600)
        )
    }
}
