package com.example.moodtracker.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    viewModel: MoodViewModel,
    onNavigateBack: () -> Unit
) {
    val moodData by remember { mutableStateOf(viewModel.getWeeklyMoodData()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Weekly Report") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                "Your Mood Distribution",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                "Last 7 Days",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    MoodBarChart(moodData)
                }
            }

            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(Modifier.padding(16.dp)) {

                    Text(
                        "Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    val total = moodData.values.sum()
                    Text(
                        "Total mood entries: $total",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    if (total > 0) {
                        val mood = moodData.maxByOrNull { it.value }
                        mood?.let {
                            Text(
                                "Most frequent mood: ${it.key} (${it.value} times)",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MoodBarChart(moodData: Map<String, Int>) {
    var animate by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animate = true }

    val maxValue = moodData.values.maxOrNull()?.toFloat() ?: 1f

    val moodColors = mapOf(
        "Happy 😊" to Color(0xFF81C784),
        "Calm 🙂" to Color(0xFF64B5F6),
        "Neutral 😐" to Color(0xFFFFD54F),
        "Sad 😟" to Color(0xFF9575CD),
        "Anxious 😬" to Color(0xFFFF8A65)
    )

    // Animate safely outside Canvas
    val heights = moodData.entries.mapIndexed { index, entry ->
        val animation by animateFloatAsState(
            targetValue = if (animate) entry.value / maxValue else 0f,
            animationSpec = tween(800, delayMillis = index * 120),
            label = "barAnim"
        )
        animation
    }

    Column(Modifier.fillMaxSize()) {

        // Chart area
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val chartWidth = size.width
                val chartHeight = size.height - 40.dp.toPx()

                val barWidth = chartWidth / (moodData.size * 2f)
                val spacing = barWidth / 2f

                moodData.entries.forEachIndexed { index, entry ->

                    val ratio = heights[index]
                    val barHeight = chartHeight * ratio

                    val x = spacing + index * (barWidth + spacing * 2)
                    val y = chartHeight - barHeight

                    val color = moodColors[entry.key] ?: Color.Gray

                    drawRoundRect(
                        color = color,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(8.dp.toPx())
                    )

                    // Text above bar (FIXED)
                    if (animate && entry.value > 0) {
                        drawIntoCanvas { canvas ->
                            val paint = android.graphics.Paint().apply {
                                textAlign = android.graphics.Paint.Align.CENTER
                                textSize = 36f

                            }

                            canvas.nativeCanvas.drawText(
                                entry.value.toString(),
                                x + barWidth / 2,
                                y - 12.dp.toPx(),
                                paint
                            )
                        }
                    }
                }
            }
        }

        // Bottom labels
        Row(
            Modifier
                .fillMaxWidth()
                .height(80.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            moodData.keys.forEach { mood ->
                Text(
                    mood.split(" ").first(),   // label only, no emoji
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.width(60.dp)
                )
            }
        }
    }
}
