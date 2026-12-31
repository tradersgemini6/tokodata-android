package com.tokodata.analytics.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokodata.analytics.ui.theme.AccentAmber
import com.tokodata.analytics.ui.theme.ChannelLiveColor
import com.tokodata.analytics.ui.theme.ChannelMallColor
import com.tokodata.analytics.ui.theme.ChannelVideoColor
import com.tokodata.analytics.ui.theme.DeclineRed
import com.tokodata.analytics.ui.theme.GrowthGreen
import com.tokodata.analytics.util.Formatters
import kotlin.math.roundToInt

@Composable
fun AnalyticsCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else modifier
    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Box(
            modifier = Modifier
                .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            content()
        }
    }
}

@Composable
fun KpiMetricCard(
    label: String,
    value: String,
    growthPct: Double? = null,
    subtitle: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    AnalyticsCard(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (growthPct != null || subtitle != null) {
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (growthPct != null) GrowthChip(growthPct)
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GrowthChip(growthPct: Double, modifier: Modifier = Modifier) {
    val positive = growthPct >= 0
    val tint = if (positive) GrowthGreen else DeclineRed
    Surface(
        modifier = modifier,
        color = tint.copy(alpha = 0.14f),
        shape = RoundedCornerShape(6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (positive) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(12.dp)
            )
            Spacer(Modifier.width(2.dp))
            Text(
                text = Formatters.formatGrowth(growthPct),
                color = tint,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun RankBadge(rank: Int, modifier: Modifier = Modifier) {
    val bg = when (rank) {
        1 -> Color(0xFFF59E0B)
        2 -> Color(0xFF94A3B8)
        3 -> Color(0xFFD97706)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = if (rank <= 3) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        modifier = modifier
            .size(24.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$rank",
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TagPill(
    text: String,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.13f),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun FollowStarButton(
    isFollowed: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onToggle,
        modifier = modifier.size(34.dp)
    ) {
        Icon(
            imageVector = if (isFollowed) Icons.Rounded.Star else Icons.Rounded.StarOutline,
            contentDescription = if (isFollowed) "Berhenti mengikuti" else "Ikuti",
            tint = if (isFollowed) AccentAmber else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
fun DemoDataBanner(
    importedCount: Int,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onImportClick),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (importedCount > 0) {
                    "Data aktif: $importedCount CSV asli + dataset simulasi pasar. Ketuk untuk kelola."
                } else {
                    "100% Gratis • Dataset simulasi Indonesia. Ketuk untuk impor CSV data asli Anda."
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 2
            )
        }
    }
}

@Composable
fun SparklineChart(
    values: List<Double>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas
        val minVal = values.minOrNull() ?: 0.0
        val maxVal = values.maxOrNull() ?: 1.0
        val range = (maxVal - minVal).coerceAtLeast(0.001)
        val stepX = size.width / (values.size - 1)

        val linePath = Path()
        val fillPath = Path()
        values.forEachIndexed { i, v ->
            val x = i * stepX
            val norm = ((v - minVal) / range).toFloat()
            val y = size.height - norm * (size.height * 0.84f) - (size.height * 0.08f)
            if (i == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, size.height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.25f), Color.Transparent)
            )
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun TrendAreaChart(
    values: List<Double>,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    height: Dp = 160.dp,
    valueFormatter: (Double) -> String = { String.format("%.1f", it) },
    labelPrefix: String = "Hari",
    modifier: Modifier = Modifier
) {
    var selectedIdx by remember(values) { mutableIntStateOf((values.size - 1).coerceAtLeast(0)) }
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = modifier.fillMaxWidth()) {
        if (values.isNotEmpty()) {
            val safeIdx = selectedIdx.coerceIn(0, values.lastIndex)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$labelPrefix ${safeIdx + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = valueFormatter(values[safeIdx]),
                    style = MaterialTheme.typography.titleSmall,
                    color = lineColor
                )
            }
            Spacer(Modifier.height(6.dp))
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .pointerInput(values) {
                    detectTapGestures { offset ->
                        if (values.size > 1) {
                            val idx = ((offset.x / size.width) * (values.size - 1)).roundToInt()
                            selectedIdx = idx.coerceIn(0, values.lastIndex)
                        }
                    }
                }
                .pointerInput(values) {
                    detectHorizontalDragGestures { change, _ ->
                        if (values.size > 1) {
                            val idx = ((change.position.x / size.width) * (values.size - 1)).roundToInt()
                            selectedIdx = idx.coerceIn(0, values.lastIndex)
                        }
                    }
                }
        ) {
            if (values.size < 2) return@Canvas
            val padTop = 10.dp.toPx()
            val padBottom = 10.dp.toPx()
            val drawH = size.height - padTop - padBottom
            val minVal = (values.minOrNull() ?: 0.0) * 0.9
            val maxVal = (values.maxOrNull() ?: 1.0) * 1.05
            val range = (maxVal - minVal).coerceAtLeast(0.001)
            val stepX = size.width / (values.size - 1)

            // Horizontal dashed-feel grid lines
            for (g in 0..3) {
                val y = padTop + (drawH / 3f) * g
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            }

            val linePath = Path()
            val fillPath = Path()
            val points = values.mapIndexed { i, v ->
                val x = i * stepX
                val y = padTop + drawH * (1f - ((v - minVal) / range).toFloat())
                Offset(x, y)
            }

            points.forEachIndexed { i, p ->
                if (i == 0) {
                    linePath.moveTo(p.x, p.y)
                    fillPath.moveTo(p.x, size.height)
                    fillPath.lineTo(p.x, p.y)
                } else {
                    val prev = points[i - 1]
                    val midX = (prev.x + p.x) / 2f
                    linePath.cubicTo(midX, prev.y, midX, p.y, p.x, p.y)
                    fillPath.cubicTo(midX, prev.y, midX, p.y, p.x, p.y)
                }
            }
            fillPath.lineTo(size.width, size.height)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.02f))
                )
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Selected marker
            val sel = points[selectedIdx.coerceIn(0, points.lastIndex)]
            drawLine(
                color = lineColor.copy(alpha = 0.45f),
                start = Offset(sel.x, padTop),
                end = Offset(sel.x, size.height - padBottom),
                strokeWidth = 1.2.dp.toPx()
            )
            drawCircle(color = Color.White, radius = 6.dp.toPx(), center = sel)
            drawCircle(color = lineColor, radius = 4.dp.toPx(), center = sel)
        }
    }
}

@Composable
fun DualLineChart(
    seriesA: List<Double>,
    seriesB: List<Double>,
    colorA: Color = ChannelVideoColor,
    colorB: Color = ChannelLiveColor,
    labelA: String = "Penonton",
    labelB: String = "GMV",
    highlightIndices: Set<Int> = emptySet(),
    height: Dp = 155.dp,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(colorA, labelA)
            LegendDot(colorB, labelB)
            if (highlightIndices.isNotEmpty()) LegendDot(AccentAmber, "Key Moment")
        }
        Spacer(Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            val count = maxOf(seriesA.size, seriesB.size)
            if (count < 2) return@Canvas
            val pad = 10.dp.toPx()
            val drawH = size.height - pad * 2
            val stepX = size.width / (count - 1)

            for (g in 0..3) {
                val y = pad + (drawH / 3f) * g
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            }

            fun buildPath(data: List<Double>): Pair<Path, List<Offset>> {
                val maxV = (data.maxOrNull() ?: 1.0).coerceAtLeast(0.001)
                val path = Path()
                val pts = data.mapIndexed { i, v ->
                    val x = i * stepX
                    val y = pad + drawH * (1f - (v / maxV).toFloat())
                    Offset(x, y)
                }
                pts.forEachIndexed { i, p ->
                    if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
                }
                return path to pts
            }

            val (pathA, ptsA) = buildPath(seriesA)
            val (pathB, ptsB) = buildPath(seriesB)

            drawPath(pathA, colorA, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(pathB, colorB, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

            highlightIndices.forEach { idx ->
                ptsB.getOrNull(idx)?.let { p ->
                    drawCircle(AccentAmber.copy(alpha = 0.28f), radius = 9.dp.toPx(), center = p)
                    drawCircle(AccentAmber, radius = 4.5.dp.toPx(), center = p)
                }
                ptsA.getOrNull(idx)?.let { p ->
                    drawCircle(AccentAmber, radius = 3.dp.toPx(), center = p)
                }
            }
        }
    }
}

@Composable
fun ChannelMixBar(
    videoPct: Int,
    livePct: Int,
    mallPct: Int,
    showLegend: Boolean = true,
    modifier: Modifier = Modifier
) {
    val total = (videoPct + livePct + mallPct).coerceAtLeast(1)
    val vw = videoPct.toFloat() / total
    val lw = livePct.toFloat() / total
    val mw = mallPct.toFloat() / total

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(5.dp))
        ) {
            if (vw > 0f) Box(Modifier.weight(vw).height(9.dp).background(ChannelVideoColor))
            if (lw > 0f) Box(Modifier.weight(lw).height(9.dp).background(ChannelLiveColor))
            if (mw > 0f) Box(Modifier.weight(mw).height(9.dp).background(ChannelMallColor))
        }
        if (showLegend) {
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LegendDot(ChannelVideoColor, "Video $videoPct%")
                LegendDot(ChannelLiveColor, "Live $livePct%")
                LegendDot(ChannelMallColor, "Kartu $mallPct%")
            }
        }
    }
}

@Composable
fun DonutChannelChart(
    videoPct: Int,
    livePct: Int,
    mallPct: Int,
    centerTitle: String,
    centerValue: String,
    modifier: Modifier = Modifier
) {
    val total = (videoPct + livePct + mallPct).coerceAtLeast(1).toFloat()
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier.size(110.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(106.dp)) {
                val stroke = 15.dp.toPx()
                val inset = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val vSweep = (videoPct / total) * 360f
                val lSweep = (livePct / total) * 360f
                val mSweep = (mallPct / total) * 360f

                drawArc(ChannelVideoColor, -90f, vSweep, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                drawArc(ChannelLiveColor, -90f + vSweep, lSweep, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                drawArc(ChannelMallColor, -90f + vSweep + lSweep, mSweep, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(centerTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(centerValue, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChannelStatRow(ChannelVideoColor, "Video Pendek", "$videoPct%")
            ChannelStatRow(ChannelLiveColor, "Livestream", "$livePct%")
            ChannelStatRow(ChannelMallColor, "Kartu Produk / Mall", "$mallPct%")
        }
    }
}

@Composable
private fun ChannelStatRow(color: Color, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Column {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun HorizontalBarDistribution(
    items: List<Pair<String, Int>>,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val maxVal = (items.maxOfOrNull { it.second } ?: 100).coerceAtLeast(1)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { (label, value) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(72.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((value.toFloat() / maxVal).coerceIn(0.03f, 1f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(barColor)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "$value%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.width(34.dp)
                )
            }
        }
    }
}

@Composable
fun AiInsightBox(
    title: String,
    body: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .border(0.8.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun AvatarSquare(
    label: String,
    colorHex: Long,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val bg = Color(colorHex)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    listOf(bg, bg.copy(alpha = 0.72f))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label.take(3).uppercase(),
            color = Color.White,
            fontSize = if (size >= 48.dp) 13.sp else 11.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
