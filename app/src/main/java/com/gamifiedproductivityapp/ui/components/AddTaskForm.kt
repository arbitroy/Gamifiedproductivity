package com.gamifiedproductivityapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamifiedproductivityapp.data.model.AccessibilitySettings
import com.gamifiedproductivityapp.data.model.Priority
import com.gamifiedproductivityapp.ui.theme.*

@Composable
fun AddTaskForm(
    accessibilitySettings: AccessibilitySettings,
    onAddTask: (String, Priority) -> Unit
) {
    val hc = accessibilitySettings.highContrast
    var showForm by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }
    val focusRequester = remember { FocusRequester() }

    if (!showForm) {
        Button(
            onClick = { showForm = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (hc) Yellow400 else Color.Transparent,
                contentColor = if (hc) Color.Black else Color.White
            ),
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (!hc) Modifier.background(
                            Brush.horizontalGradient(listOf(Purple600, Blue600)),
                            RoundedCornerShape(16.dp)
                        ) else Modifier
                    ),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add New Quest", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    } else {
        LaunchedEffect(Unit) { focusRequester.requestFocus() }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(if (hc) Color.Black else Color.White)
                .then(if (hc) Modifier.border(3.dp, Yellow400, RoundedCornerShape(16.dp)) else Modifier)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("What's your quest?") },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (title.isNotBlank()) {
                        onAddTask(title.trim(), priority)
                        title = ""; priority = Priority.MEDIUM; showForm = false
                    }
                }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (hc) Yellow400 else Purple600,
                    unfocusedBorderColor = if (hc) Yellow400 else Color.LightGray,
                    focusedTextColor = if (hc) Yellow400 else Color.Unspecified,
                    unfocusedTextColor = if (hc) Yellow400 else Color.Unspecified,
                    cursorColor = if (hc) Yellow400 else Purple600
                )
            )

            // ── Priority selector ─────────────────────────────────────────────
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Priority.values().forEach { p ->
                    PriorityButton(
                        modifier = Modifier.weight(1f),
                        label = p.label,
                        xpLabel = "+${p.xp} XP",
                        selected = priority == p,
                        highContrast = hc,
                        selectedColor = when (p) {
                            Priority.LOW -> Color(0xFF16A34A)
                            Priority.MEDIUM -> Color(0xFFD97706)
                            Priority.HIGH -> Red500
                        },
                        onClick = { priority = p }
                    )
                }
            }

            // ── Action buttons ────────────────────────────────────────────────
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddTask(title.trim(), priority)
                            title = ""; priority = Priority.MEDIUM; showForm = false
                        }
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hc) Yellow400 else Color.Transparent,
                        contentColor = if (hc) Color.Black else Color.White
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize().then(
                            if (!hc) Modifier.background(
                                Brush.horizontalGradient(listOf(Purple600, Blue600)),
                                RoundedCornerShape(12.dp)
                            ) else Modifier
                        ),
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) {
                        Text("Create Quest", fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = { showForm = false; title = ""; priority = Priority.MEDIUM },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (hc) Yellow400 else Color.Gray
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, if (hc) Yellow400 else Color.LightGray
                    )
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}

@Composable
private fun PriorityButton(
    modifier: Modifier,
    label: String,
    xpLabel: String,
    selected: Boolean,
    highContrast: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = when {
                highContrast && selected -> Yellow400
                highContrast -> Color.Black
                selected -> selectedColor
                else -> selectedColor.copy(alpha = 0.12f)
            },
            contentColor = when {
                highContrast && selected -> Color.Black
                highContrast -> Yellow400
                selected -> Color.White
                else -> selectedColor
            }
        ),
        border = if (highContrast) androidx.compose.foundation.BorderStroke(2.dp, Yellow400) else null
    ) {
        Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text(xpLabel, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}
