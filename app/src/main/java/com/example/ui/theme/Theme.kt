package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class FinanceColors(
    val income: Color,
    val incomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val savings: Color,
    val savingsContainer: Color,
    val heroCardStart: Color,
    val heroCardEnd: Color,
    val heroCardText: Color
)

private val LightFinanceColors = FinanceColors(
    income = IncomeGreenLight,
    incomeContainer = IncomeGreenContainerLight,
    expense = ExpenseRedLight,
    expenseContainer = ExpenseRedContainerLight,
    warning = WarningAmberLight,
    warningContainer = WarningAmberContainerLight,
    savings = GoldBrushed,
    savingsContainer = GoldLightContainer,
    heroCardStart = Color(0xFF083B32),
    heroCardEnd = Color(0xFF0F6255),
    heroCardText = Color(0xFFF3FAF8)
)

private val DarkFinanceColors = FinanceColors(
    income = IncomeGreenDark,
    incomeContainer = IncomeGreenContainerDark,
    expense = ExpenseRedDark,
    expenseContainer = ExpenseRedContainerDark,
    warning = WarningAmberDark,
    warningContainer = WarningAmberContainerDark,
    savings = GoldLuminous,
    savingsContainer = GoldDarkContainer,
    heroCardStart = Color(0xFF0E2C26),
    heroCardEnd = Color(0xFF14453C),
    heroCardText = Color(0xFFEAF6F3)
)

val LocalFinanceColors = staticCompositionLocalOf { LightFinanceColors }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = EmeraldLightContainer,
    onPrimaryContainer = Color(0xFF042D26),
    secondary = GoldBrushed,
    onSecondary = Color.White,
    secondaryContainer = GoldLightContainer,
    onSecondaryContainer = Color(0xFF362100),
    tertiary = SlateTeal,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = ExpenseRedLight,
    errorContainer = ExpenseRedContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldBright,
    onPrimary = Color(0xFF032821),
    primaryContainer = EmeraldDarkContainer,
    onPrimaryContainer = Color(0xFFB8F3E1),
    secondary = GoldLuminous,
    onSecondary = Color(0xFF2D1E00),
    secondaryContainer = GoldDarkContainer,
    onSecondaryContainer = Color(0xFFFCE4A6),
    tertiary = SkySlate,
    onTertiary = Color(0xFF0A233A),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = ExpenseRedDark,
    errorContainer = ExpenseRedContainerDark
)

val JehmanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun JehmanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val financeColors = if (darkTheme) DarkFinanceColors else LightFinanceColors

    CompositionLocalProvider(LocalFinanceColors provides financeColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = JehmanTypography,
            shapes = JehmanShapes,
            content = content
        )
    }
}
