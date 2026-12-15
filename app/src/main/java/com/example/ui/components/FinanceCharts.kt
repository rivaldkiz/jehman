package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CurrencyCode
import com.example.model.ExpenseCategory
import com.example.model.MoneyFormatter
import com.example.ui.MonthlyTrendPoint
import com.example.ui.localization.DateFormatting
import com.example.ui.localization.LocalAppLanguage
import com.example.ui.localization.LocalAppResources
import com.example.ui.localization.expenseCategoryLabel
import com.example.ui.localization.str
import com.example.ui.theme.CatAdjustmentColor
import com.example.ui.theme.CatGroceriesColor
import com.example.ui.theme.CatHealthColor
import com.example.ui.theme.CatSchoolColor
import com.example.ui.theme.CatSubscriptionsColor
import com.example.ui.theme.CatTransportColor
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.MonoAmountStyle
import kotlin.math.max

fun expenseCategoryColor(category: ExpenseCategory): Color = when (category) {
    ExpenseCategory.GROCERIES -> CatGroceriesColor
    ExpenseCategory.SUBSCRIPTIONS -> CatSubscriptionsColor
    ExpenseCategory.TRANSPORT -> CatTransportColor
    ExpenseCategory.HEALTH -> CatHealthColor
    ExpenseCategory.SCHOOL -> CatSchoolColor
    ExpenseCategory.ADJUSTMENT -> CatAdjustmentColor
}

@Composable
fun ExpenseCategoryDonutChart(
    expensesByCategory: Map<ExpenseCategory, Double>,
    currency: CurrencyCode,
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    val resources = LocalAppResources.current
    val total = expensesByCategory.values.sum()

    if (total <= 0.0) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(150.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = str(R.string.no_expenses_month),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val slices = remember(expensesByCategory) {
        expensesByCategory.entries
            .filter { it.value > 0.0 }
            .sortedByDescending { it.value }
    }

    val sweepProgress = remember(slices) { Animatable(0f) }
    LaunchedEffect(slices) {
        sweepProgress.snapTo(0f)
        sweepProgress.animateTo(1f, animationSpec = tween(650, easing = FastOutSlowInEasing))
    }

    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(136.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(136.dp)) {
                val strokeWidth = 22.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )

                var startAngle = -90f
                val gapDegrees = if (slices.size > 1) 3f else 0f
                val totalGap = gapDegrees * slices.size
                val availableAngle = (360f - totalGap) * sweepProgress.value

                slices.forEach { (category, amount) ->
                    val fraction = (amount / total).toFloat()
                    val sweep = availableAngle * fraction
                    if (sweep > 0.5f) {
                        drawArc(
                            color = expenseCategoryColor(category),
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                    }
                    startAngle += sweep + gapDegrees * sweepProgress.value
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = str(R.string.expenses),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = MoneyFormatter.format(total, currency, language),
                    style = MonoAmountStyle.copy(
                        fontSize = MaterialTheme.typography.labelLarge.fontSize,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            slices.forEach { (category, amount) ->
                val pct = ((amount / total) * 100).toInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(expenseCategoryColor(category))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = resources.expenseCategoryLabel(category),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "$pct%",
                        style = MonoAmountStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun SixMonthCashFlowBarChart(
    points: List<MonthlyTrendPoint>,
    currency: CurrencyCode,
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    val financeColors = LocalFinanceColors.current
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val maxVal = remember(points) {
        max(1.0, points.maxOfOrNull { max(it.income, it.expenses) } ?: 1.0)
    }

    val heightAnim = remember(points) { Animatable(0f) }
    LaunchedEffect(points) {
        heightAnim.snapTo(0f)
        heightAnim.animateTo(1f, animationSpec = tween(650, easing = FastOutSlowInEasing))
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LegendChip(color = financeColors.income, label = str(R.string.incomes))
            LegendChip(color = financeColors.expense, label = str(R.string.expenses))
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            val chartHeight = size.height - 8.dp.toPx()
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

            for (i in 0..3) {
                val y = chartHeight * (i / 3f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = if (i < 3) dashEffect else null
                )
            }

            if (points.isNotEmpty()) {
                val groupWidth = size.width / points.size
                val barWidth = (groupWidth * 0.26f).coerceIn(8.dp.toPx(), 18.dp.toPx())
                val gap = 4.dp.toPx()
                val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                points.forEachIndexed { index, point ->
                    val centerX = groupWidth * index + groupWidth / 2f

                    val incRatio = (point.income / maxVal).toFloat().coerceIn(0f, 1f)
                    val incH = chartHeight * incRatio * heightAnim.value
                    if (incH > 1f) {
                        drawRoundRect(
                            color = financeColors.income,
                            topLeft = Offset(centerX - barWidth - gap / 2f, chartHeight - incH),
                            size = Size(barWidth, incH),
                            cornerRadius = corner
                        )
                    }

                    val expRatio = (point.expenses / maxVal).toFloat().coerceIn(0f, 1f)
                    val expH = chartHeight * expRatio * heightAnim.value
                    if (expH > 1f) {
                        drawRoundRect(
                            color = financeColors.expense,
                            topLeft = Offset(centerX + gap / 2f, chartHeight - expH),
                            size = Size(barWidth, expH),
                            cornerRadius = corner
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            points.forEach { point ->
                Text(
                    text = DateFormatting.formatShortMonth(point.yearMonth, language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (points.all { it.income == 0.0 && it.expenses == 0.0 }) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = MoneyFormatter.format(0.0, currency, language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LegendChip(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
