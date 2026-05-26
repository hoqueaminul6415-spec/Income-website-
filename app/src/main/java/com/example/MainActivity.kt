package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Task
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    WorkspaceScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

enum class ActiveTab(val label: String, val testTag: String) {
    FOCUS("Focus Timer", "tab_focus"),
    TASKS("Task Board", "tab_tasks"),
    AI_BRAIN("AI Advisor", "tab_ai")
}

@Composable
fun WorkspaceScreen(
    modifier: Modifier = Modifier,
    viewModel: TaskViewModel = viewModel()
) {
    var selectedTab by remember { mutableStateOf(ActiveTab.FOCUS) }

    // Cosmic theme gradient
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F0B26),
            Color(0xFF140E36),
            Color(0xFF1D144A)
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundGradient)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Title Block
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "ORBIT WORKSPACE",
                        color = Color(0xFFA197E6),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Focus & Tasks",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                
                // Focus counter badge
                val focusCount by viewModel.focusCount.collectAsState()
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color(0x3F7C4DFF))
                        .border(1.dp, Color(0x7F7C4DFF), RoundedCornerShape(32.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Sessions: $focusCount",
                        color = Color(0xFFB39DDB),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Premium segmented Tab Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x1F221D42))
                    .border(1.dp, Color(0x1F7C4DFF), RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ActiveTab.values().forEach { tab ->
                    val isSelected = selectedTab == tab
                    val tabColor by animateColorAsState(
                        targetValue = if (isSelected) Color(0xFF7C4DFF) else Color.Transparent,
                        animationSpec = tween(durationMillis = 200)
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) Color.White else Color(0x8DFFFFFF),
                        animationSpec = tween(durationMillis = 200)
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(tabColor)
                            .clickable { selectedTab = tab }
                            .padding(vertical = 10.dp)
                            .testTag(tab.testTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            color = contentColor,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Body Area (Dynamic Tabs)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (selectedTab) {
                    ActiveTab.FOCUS -> FocusTimerSection(viewModel = viewModel)
                    ActiveTab.TASKS -> TaskBoardSection(viewModel = viewModel)
                    ActiveTab.AI_BRAIN -> AIBrainstormSection(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun FocusTimerSection(viewModel: TaskViewModel) {
    val isTimerActive by viewModel.timerActive.collectAsState()
    val secondsLeft by viewModel.timerSecondsLeft.collectAsState()
    val totalSeconds by viewModel.timerTotalSeconds.collectAsState()

    val breathingState by viewModel.breathingState.collectAsState()
    val breathingAmount by viewModel.breathingProgress.collectAsState()

    // Smooth graphic breathing animation scaling
    val scaleAnimate by animateFloatAsState(
        targetValue = breathingAmount,
        animationSpec = tween(durationMillis = 1000)
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Space Breathing Canvas
        Box(
            modifier = Modifier
                .size(240.dp)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Cosmic dust background circles
            Canvas(modifier = Modifier.fillMaxSize()) {
                val baseRadius = size.minDimension / 2.3f
                // Orbit path guidelines
                drawCircle(
                    color = Color(0x137C4DFF),
                    radius = baseRadius * 1.8f,
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = Color(0x3B673AB7),
                    radius = baseRadius * 1.0f,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Expanding Breathing Canvas Ring
            Box(
                modifier = Modifier
                    .size(110.dp * scaleAnimate)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xEE7C4DFF),
                                Color(0x66512DA8),
                                Color.Transparent
                            )
                        )
                    )
                    .border(2.dp, Color(0xFFD1C4E9), CircleShape)
            )

            // Dynamic digital stats overlays
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val minStr = (secondsLeft / 60).toString().padStart(2, '0')
                val secStr = (secondsLeft % 60).toString().padStart(2, '0')
                Text(
                    text = "$minStr:$secStr",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.testTag("digital_clock")
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = breathingState,
                    color = Color(0xFFE040FB),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Adjustable Timer Settings Panel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0x1F221D42)),
            border = borderStroke()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "TARGET FOCUS INTERVAL",
                    color = Color(0x99FFFFFF),
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val intervals = listOf(15, 25, 45, 60)
                    intervals.forEach { mins ->
                        val isSel = (totalSeconds / 60) == mins
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) Color(0xFF651FFF) else Color(0x14FFFFFF))
                                .clickable { viewModel.updateTimerDuration(mins) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("interval_btn_$mins"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${mins}M",
                                color = if (isSel) Color.White else Color(0xBBFFFFFF),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Clock controllers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.stopTimer() },
                modifier = Modifier
                    .size(52.dp)
                    .border(1.dp, Color(0x4DFFFFFF), CircleShape)
                    .testTag("reset_focus_btn"),
                colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0x14FFFFFF))
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reset countdown",
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(24.dp))

            // Main Play/Pause circular controller
            Button(
                onClick = {
                    if (isTimerActive) viewModel.pauseTimer() else viewModel.startTimer()
                },
                modifier = Modifier
                    .size(76.dp)
                    .testTag("toggle_focus_btn"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isTimerActive) Color(0xFFD500F9) else Color(0xFF651FFF)
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) {
                if (isTimerActive) {
                    // Pause symbol (clean side-by-side indicator bar layouts)
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(modifier = Modifier.size(6.dp, 22.dp), color = Color.White, shape = RoundedCornerShape(2.dp)) {}
                        Spacer(modifier = Modifier.width(5.dp))
                        Surface(modifier = Modifier.size(6.dp, 22.dp), color = Color.White, shape = RoundedCornerShape(2.dp)) {}
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Start meditation focus count",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TaskBoardSection(viewModel: TaskViewModel) {
    val tasks by viewModel.allTasks.collectAsState()
    var newTaskTitle by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf("Medium") }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Form Input Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0x14221D42)),
            border = borderStroke()
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        placeholder = { Text("What is your next target?", color = Color(0x66FFFFFF), fontSize = 13.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("task_input_field"),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0x0FFFFFFF),
                            unfocusedContainerColor = Color(0x05FFFFFF),
                            focusedIndicatorColor = Color(0xFF7C4DFF),
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (newTaskTitle.isNotBlank()) {
                                viewModel.addTask(newTaskTitle, selectedPriority)
                                newTaskTitle = ""
                                focusManager.clearFocus()
                            }
                        },
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .testTag("add_task_btn"),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color(0xFF651FFF),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Goal Item")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Priority segmented Selector Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Priority:",
                        color = Color(0xA9FFFFFF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    
                    val priorities = listOf("Low", "Medium", "High")
                    priorities.forEach { rank ->
                        val isRankSel = selectedPriority == rank
                        val rankColor = when (rank) {
                            "High" -> Color(0xFFFF1744)
                            "Medium" -> Color(0xFFFFD600)
                            else -> Color(0xFF00E676)
                        }

                        Box(
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .clip(RoundedCornerShape(32.dp))
                                .background(if (isRankSel) rankColor.copy(alpha = 0.25f) else Color(0x08FFFFFF))
                                .border(1.dp, if (isRankSel) rankColor else Color.Transparent, RoundedCornerShape(32.dp))
                                .clickable { selectedPriority = rank }
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                                .testTag("priority_chip_$rank"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = rank,
                                color = if (isRankSel) rankColor else Color(0x8DFFFFFF),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Task Checklist Stream
        if (tasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.List,
                        contentDescription = "Notebook Empty state icon descriptor",
                        tint = Color(0x4DFFFFFF),
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Workspace Checklist empty.\nSet priorities above to populate tasks or seek inspiration via AI Brainstorm tab.",
                        textAlign = TextAlign.Center,
                        color = Color(0x4DFFFFFF),
                        lineHeight = 18.sp,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("task_scroller_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tasks) { task ->
                    TaskRow(
                        task = task,
                        onToggle = { viewModel.toggleTask(task) },
                        onDelete = { viewModel.deleteTask(task) }
                    )
                }
            }
        }
    }
}

@Composable
fun TaskRow(
    task: Task,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val rankColor = when (task.priority) {
        "High" -> Color(0xFFFF1744)
        "Medium" -> Color(0xFFFFD600)
        else -> Color(0xFF00E676)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_item_${task.id}"),
        colors = CardDefaults.cardColors(containerColor = Color(0x1A2A2254)),
        border = BorderStrokeCustom(if (task.completed) Color(0x277C4DFF) else Color(0x4D7C4DFF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = task.completed,
                    onCheckedChange = { onToggle() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = Color(0xFF7C4DFF),
                        uncheckedColor = Color(0x66FFFFFF),
                        checkmarkColor = Color.White
                    ),
                    modifier = Modifier.testTag("checkbox_${task.id}")
                )
                
                Spacer(modifier = Modifier.width(8.dp))

                Column {
                    Text(
                        text = task.title,
                        color = if (task.completed) Color(0x4DFFFFFF) else Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                    )
                    
                    Spacer(modifier = Modifier.height(2.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Tiny level color point
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(rankColor)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = task.priority,
                            color = rankColor.copy(alpha = 0.85f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("delete_${task.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete item",
                    tint = Color(0xFFCF6679),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun AIBrainstormSection(viewModel: TaskViewModel) {
    val loading by viewModel.aiLoading.collectAsState()
    val suggestionText by viewModel.aiSuggestions.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "AI ADVISOR",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFA197E6),
                letterSpacing = 1.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "Get Instant task feedback or focus suggestions from Gemini Flash 3.5 designed exclusively for your active stack.",
                fontSize = 12.sp,
                color = Color(0xAAFFFFFF),
                lineHeight = 16.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )

            // Dynamic Suggestion Card Output
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0x1F221D42)),
                border = borderStroke()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    if (loading) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Contacting Gemini Space Service...",
                                color = Color(0xFFC084FC),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            // Simple visual progress indicator bar
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth(0.5f)
                                    .height(4.dp),
                                color = Color(0x17FFFFFF),
                                shape = RoundedCornerShape(2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFF7C4DFF), Color(0xFFE040FB))
                                            )
                                        )
                                )
                            }
                        }
                    } else if (suggestionText.isNotBlank()) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            item {
                                Text(
                                    text = suggestionText,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    modifier = Modifier.testTag("ai_output_label")
                                )
                            }
                        }
                    } else {
                        // Empty State Visual Representation
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Alert placeholder icon",
                                tint = Color(0x33FFFFFF),
                                modifier = Modifier.size(42.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tap the launch brain button below, and Gemini will analyze your active task board to draft actionable feedback.",
                                color = Color(0x4DFFFFFF),
                                textAlign = TextAlign.Center,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Trigger / Request button
        Button(
            onClick = { viewModel.fetchAISuggestions() },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .height(52.dp)
                .testTag("request_suggestions_btn"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF7C4DFF),
                disabledContainerColor = Color(0x2E7C4DFF),
                contentColor = Color.White,
                disabledContentColor = Color(0x66FFFFFF)
            )
        ) {
            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (loading) "Syncing..." else "Brainstorm Stack with Gemini AI",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

// Global border design utility function
@Composable
fun borderStroke() = androidx.compose.foundation.BorderStroke(
    width = 1.dp,
    color = Color(0x2B7C4DFF)
)

fun BorderStrokeCustom(color: Color) = androidx.compose.foundation.BorderStroke(
    width = 1.dp,
    color = color
)
