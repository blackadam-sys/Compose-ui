package com.fabulouslife.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fabulouslife.app.ui.theme.*

@Composable
fun SunriseMark(modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = 58.dp) {
    Canvas(modifier.size(size)) {
        val c = center
        val r = size.toPx() * .31f
        drawCircle(color = PurpleSoft, radius = size.toPx() * .48f)
        drawArc(color = PeachSoft, startAngle = 180f, sweepAngle = 180f, useCenter = true,
            topLeft = Offset(c.x - r, c.y - r * .25f), size = androidx.compose.ui.geometry.Size(r * 2, r * 2))
        drawLine(color = Lavender, start = Offset(c.x - size.toPx() * .34f, c.y + r * .42f), end = Offset(c.x + size.toPx() * .34f, c.y + r * .42f), strokeWidth = size.toPx() * .07f, cap = StrokeCap.Round)
        drawLine(color = SageSoft, start = Offset(c.x - size.toPx() * .24f, c.y + r * .64f), end = Offset(c.x + size.toPx() * .24f, c.y + r * .64f), strokeWidth = size.toPx() * .06f, cap = StrokeCap.Round)
    }
}

@Composable
fun ProgressRing(progress: Float, modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = 116.dp, label: String = "") {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = this.size.minDimension * .09f
            drawArc(color = MaterialTheme.colorScheme.surfaceVariant, startAngle = -90f, sweepAngle = 360f, useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = StrokeCap.Round))
            drawArc(color = MaterialTheme.colorScheme.primary, startAngle = -90f, sweepAngle = 360f * progress.coerceIn(0f, 1f), useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${(progress.coerceIn(0f, 1f) * 100).toInt()}%", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            if (label.isNotBlank()) Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SectionTitle(title: String, subtitle: String? = null, action: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (action != null) action()
    }
}

@Composable
fun SoftCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(Modifier.padding(18.dp), content = content)
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(onClick = onClick, modifier = modifier.heightIn(min = 52.dp), enabled = enabled, shape = RoundedCornerShape(18.dp)) {
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

@Composable
fun ChoicePill(text: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(text) }, shape = RoundedCornerShape(50))
}

@Composable
fun WeeklyBarChart(values: List<Int>, modifier: Modifier = Modifier) {
    val days = (6 downTo 0).map { java.time.LocalDate.now().minusDays(it.toLong()).dayOfWeek.getDisplayName(java.time.format.TextStyle.NARROW, java.util.Locale.getDefault()) }
    val max = (values.maxOrNull() ?: 0).coerceAtLeast(1)
    Row(modifier.fillMaxWidth().height(118.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
        values.take(7).forEachIndexed { index, value ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom, modifier = Modifier.weight(1f).fillMaxHeight()) {
                Text(if (value > 0) value.toString() else "", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Box(Modifier.weight(1f).width(18.dp), contentAlignment = Alignment.BottomCenter) {
                    Box(Modifier.fillMaxWidth().fillMaxHeight((value.toFloat() / max).coerceAtLeast(if (value == 0) 0f else .08f)).background(if (value == 0) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary.copy(alpha = .78f), RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)))
                }
                Spacer(Modifier.height(7.dp))
                Text(days[index], style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
