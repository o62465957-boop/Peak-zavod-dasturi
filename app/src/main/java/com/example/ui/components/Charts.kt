package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.Strings
import com.example.domain.AppLang
import com.example.domain.FinanceProjection
import com.example.domain.StrategicBenchmarks
import com.example.ui.theme.LocalPeakColors
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

@Composable
fun PeakBarChart(
    values: List<Double>,
    labels: List<String>,
    decimals: Int = 2,
    modifier: Modifier = Modifier
) {
    val peak = LocalPeakColors.current
    val inkColor = MaterialTheme.colorScheme.onSurface
    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 550),
        label = "barAnim"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(172.dp)
    ) {
        if (values.isEmpty()) return@Canvas
        val lo = min(0.0, values.minOrNull() ?: 0.0)
        val hi = max(0.0, values.maxOrNull() ?: 1.0)
        val range = (hi - lo).takeIf { it > 0.0001 } ?: 1.0

        val topPad = 24.dp.toPx()
        val bottomPad = 26.dp.toPx()
        val chartH = (size.height - topPad - bottomPad).coerceAtLeast(20f)
        val zeroY = topPad + ((hi / range) * chartH).toFloat()

        // Zero baseline
        drawLine(
            color = peak.muted.copy(alpha = 0.3f),
            start = Offset(0f, zeroY),
            end = Offset(size.width, zeroY),
            strokeWidth = 1.dp.toPx()
        )

        val valuePaint = android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            textSize = 11.sp.toPx()
            color = inkColor.toArgb()
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        val labelPaint = android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            textSize = 11.sp.toPx()
            color = peak.muted.toArgb()
        }

        val slotW = size.width / values.size
        val barW = (slotW * 0.48f).coerceIn(16.dp.toPx(), 48.dp.toPx())

        values.forEachIndexed { i, v ->
            val rawBarH = ((abs(v) / range) * chartH).toFloat() * animProgress
            val barH = max(rawBarH, 2.dp.toPx())
            val x = i * slotW + (slotW - barW) / 2f
            val y = if (v >= 0) zeroY - barH else zeroY
            val barColor = if (v < 0) peak.bad else peak.ice

            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, y),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )

            val formatted = if (v % 1.0 == 0.0 && decimals == 0) {
                Strings.formatIntSpaced(v)
            } else {
                Strings.formatNum(v, decimals)
            }
            val valY = if (v >= 0) y - 6.dp.toPx() else y + barH + 14.dp.toPx()
            drawContext.canvas.nativeCanvas.drawText(
                formatted,
                x + barW / 2f,
                valY,
                valuePaint
            )

            val label = labels.getOrElse(i) { "" }
            drawContext.canvas.nativeCanvas.drawText(
                label,
                x + barW / 2f,
                size.height - 6.dp.toPx(),
                labelPaint
            )
        }
    }
}

@Composable
fun CvpBreakEvenChart(
    projection: FinanceProjection,
    priceUzs: Int,
    fixedPlusMktBn: Double,
    lang: AppLang,
    modifier: Modifier = Modifier
) {
    val peak = LocalPeakColors.current
    val maxVol = 8.0
    val maxY = max(35.0, max(maxVol * priceUzs / 1000.0, fixedPlusMktBn + maxVol * projection.variableCostPerUnit / 1000.0))

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            val leftPad = 28.dp.toPx()
            val rightPad = 14.dp.toPx()
            val topPad = 14.dp.toPx()
            val bottomPad = 24.dp.toPx()
            val w = (size.width - leftPad - rightPad).coerceAtLeast(40f)
            val h = (size.height - topPad - bottomPad).coerceAtLeast(40f)

            fun xFor(v: Double): Float = leftPad + ((v.coerceIn(0.0, maxVol) / maxVol) * w).toFloat()
            fun yFor(bn: Double): Float = topPad + h - ((bn.coerceIn(0.0, maxY) / maxY) * h).toFloat()

            // Axes
            drawLine(
                color = peak.muted.copy(alpha = 0.35f),
                start = Offset(leftPad, topPad),
                end = Offset(leftPad, topPad + h),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = peak.muted.copy(alpha = 0.35f),
                start = Offset(leftPad, topPad + h),
                end = Offset(leftPad + w, topPad + h),
                strokeWidth = 1.dp.toPx()
            )

            // Loss & Profit shaded triangles if break-even is in bounds
            val be = projection.breakEvenM
            if (be in 0.1..maxVol) {
                val beX = xFor(be)
                val beY = yFor(be * priceUzs / 1000.0)
                val lossPath = Path().apply {
                    moveTo(xFor(0.0), yFor(0.0))
                    lineTo(xFor(0.0), yFor(fixedPlusMktBn))
                    lineTo(beX, beY)
                    close()
                }
                drawPath(lossPath, color = peak.bad.copy(alpha = 0.10f))

                val profitPath = Path().apply {
                    moveTo(beX, beY)
                    lineTo(xFor(maxVol), yFor(maxVol * priceUzs / 1000.0))
                    lineTo(xFor(maxVol), yFor(fixedPlusMktBn + maxVol * projection.variableCostPerUnit / 1000.0))
                    close()
                }
                drawPath(profitPath, color = peak.ok.copy(alpha = 0.10f))

                // Break-even dashed line
                drawLine(
                    color = peak.muted,
                    start = Offset(beX, topPad),
                    end = Offset(beX, topPad + h),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            }

            // Revenue line (Ice Blue)
            drawLine(
                color = peak.ice,
                start = Offset(xFor(0.0), yFor(0.0)),
                end = Offset(xFor(maxVol), yFor(maxVol * priceUzs / 1000.0)),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Cost line (Amber)
            drawLine(
                color = peak.warn,
                start = Offset(xFor(0.0), yFor(fixedPlusMktBn)),
                end = Offset(xFor(maxVol), yFor(fixedPlusMktBn + maxVol * projection.variableCostPerUnit / 1000.0)),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Current operating point
            val curX = xFor(projection.volumeM)
            val curY = yFor(projection.revenueBn)
            drawCircle(
                color = peak.ice.copy(alpha = 0.30f),
                radius = 10.dp.toPx(),
                center = Offset(curX, curY)
            )
            drawCircle(
                color = peak.navy,
                radius = 5.5.dp.toPx(),
                center = Offset(curX, curY)
            )
            drawCircle(
                color = Color.White,
                radius = 2.dp.toPx(),
                center = Offset(curX, curY)
            )

            val axisPaint = android.graphics.Paint().apply {
                isAntiAlias = true
                textSize = 10.sp.toPx()
                color = peak.muted.toArgb()
            }
            drawContext.canvas.nativeCanvas.drawText(
                Strings.get("bn", lang),
                leftPad + 4.dp.toPx(),
                topPad + 10.dp.toPx(),
                axisPaint
            )
            axisPaint.textAlign = android.graphics.Paint.Align.RIGHT
            drawContext.canvas.nativeCanvas.drawText(
                "8.0 ${Strings.get("mu", lang)}",
                leftPad + w,
                size.height - 4.dp.toPx(),
                axisPaint
            )
        }

        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(peak.ice, Strings.get("rl", lang))
            LegendDot(peak.warn, Strings.get("cl", lang))
            val isLoss = projection.volumeM < projection.breakEvenM
            StatusPill(
                text = Strings.get(if (isLoss) "lz" else "pz", lang),
                tone = if (isLoss) PillTone.BAD else PillTone.OK
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = LocalPeakColors.current.muted
        )
    }
}

@Composable
fun LaunchGanttCard(lang: AppLang) {
    val peak = LocalPeakColors.current
    PeakCard {
        StrategicBenchmarks.launchTimelineRanges.forEachIndexed { idx, range ->
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                    text = Strings.get("tl$idx", lang),
                    style = MaterialTheme.typography.labelMedium,
                    color = peak.muted
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    (1..12).forEach { month ->
                        val active = month in range
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (active) peak.ice else peak.muted.copy(alpha = 0.2f)
                                )
                        )
                    }
                }
            }
        }
    }
}
