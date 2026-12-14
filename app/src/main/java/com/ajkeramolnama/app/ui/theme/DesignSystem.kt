package com.ajkeramolnama.app.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class AmolJewelTheme(
    val gradientStart: Color,
    val gradientEnd: Color,
    val lightBgTint: Color,
    val darkBgTint: Color,
    val lightBorder: Color,
    val darkBorder: Color,
    val lightText: Color,
    val darkText: Color
) {
    EMERALD(
        gradientStart = RoyalGreen,
        gradientEnd = EmeraldAccent,
        lightBgTint = Color(0xFFECFDF5),
        darkBgTint = Color(0xFF0C2E22),
        lightBorder = Color(0xFFA7F3D0),
        darkBorder = Color(0xFF1A5A42),
        lightText = RoyalGreen,
        darkText = Color(0xFF6EE7B7)
    ),
    GOLDEN(
        gradientStart = GoldDeep,
        gradientEnd = GoldenYellow,
        lightBgTint = Color(0xFFFFFBEB),
        darkBgTint = Color(0xFF2B1D07),
        lightBorder = Color(0xFFFDE68A),
        darkBorder = Color(0xFF6B4710),
        lightText = GoldDeep,
        darkText = Color(0xFFFCD34D)
    ),
    TURQUOISE(
        gradientStart = TurquoiseDeep,
        gradientEnd = TurquoiseBright,
        lightBgTint = Color(0xFFF0FDFA),
        darkBgTint = Color(0xFF092B29),
        lightBorder = Color(0xFF99F6E4),
        darkBorder = Color(0xFF175753),
        lightText = TurquoiseDeep,
        darkText = Color(0xFF5EEAD4)
    ),
    SKY_BLUE(
        gradientStart = SkyBlueDeep,
        gradientEnd = SkyBlueBright,
        lightBgTint = Color(0xFFF0F9FF),
        darkBgTint = Color(0xFF0A243B),
        lightBorder = Color(0xFFBAE6FD),
        darkBorder = Color(0xFF174A73),
        lightText = SkyBlueDeep,
        darkText = Color(0xFF7DD3FC)
    ),
    PURPLE(
        gradientStart = PurpleDeep,
        gradientEnd = PurpleBright,
        lightBgTint = Color(0xFFF5F3FF),
        darkBgTint = Color(0xFF1E113A),
        lightBorder = Color(0xFFDDD6FE),
        darkBorder = Color(0xFF42277A),
        lightText = PurpleDeep,
        darkText = Color(0xFFC4B5FD)
    ),
    SOFT_PINK(
        gradientStart = SoftPinkDeep,
        gradientEnd = SoftPinkBright,
        lightBgTint = Color(0xFFFDF2F8),
        darkBgTint = Color(0xFF330F23),
        lightBorder = Color(0xFFFBCFE8),
        darkBorder = Color(0xFF6B2049),
        lightText = SoftPinkDeep,
        darkText = Color(0xFFF9A8D4)
    );

    fun headerBrush(): Brush = Brush.linearGradient(listOf(gradientStart, gradientEnd))

    fun badgeBrush(): Brush = Brush.linearGradient(listOf(gradientStart, gradientEnd))

    @Composable
    fun cardContainer(): Color = if (LocalIsDarkTheme.current) DarkPineCard else CardWhite

    @Composable
    fun tintedSurface(): Color = if (LocalIsDarkTheme.current) darkBgTint else lightBgTint

    @Composable
    fun borderColor(): Color = if (LocalIsDarkTheme.current) darkBorder else lightBorder

    @Composable
    fun accentText(): Color = if (LocalIsDarkTheme.current) darkText else lightText
}

@Composable
fun IslamicPatternOverlay(
    modifier: Modifier = Modifier,
    lineColor: Color = GoldBright.copy(alpha = 0.08f)
) {
    Canvas(modifier = modifier) {
        val step = 110f
        val cols = (size.width / step).toInt() + 2
        val rows = (size.height / step).toInt() + 2
        for (r in 0..rows) {
            for (c in 0..cols) {
                drawCircle(
                    color = lineColor,
                    radius = step * 0.44f,
                    center = Offset(c * step, r * step),
                    style = Stroke(width = 1.2f)
                )
            }
        }
    }
}

@Composable
fun PremiumHeaderBox(
    gradientColors: List<Color>,
    modifier: Modifier = Modifier,
    roundedBottom: Dp = 28.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = roundedBottom, bottomEnd = roundedBottom))
            .background(Brush.linearGradient(gradientColors))
    ) {
        IslamicPatternOverlay(
            modifier = Modifier.matchParentSize(),
            lineColor = Color.White.copy(alpha = 0.08f)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            content = content
        )
    }
}

@Composable
fun JewelIconMedallion(
    icon: ImageVector,
    theme: AmolJewelTheme,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    contentDescription: String? = null
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(theme.badgeBrush()),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun PremiumJewelCard(
    theme: AmolJewelTheme = AmolJewelTheme.EMERALD,
    modifier: Modifier = Modifier,
    tinted: Boolean = false,
    cornerRadius: Dp = 22.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val bg = if (tinted) theme.tintedSurface() else theme.cardContainer()
    val border = BorderStroke(1.dp, theme.borderColor().copy(alpha = if (tinted) 0.9f else 0.65f))
    val shape = RoundedCornerShape(cornerRadius)
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = bg),
            content = content
        )
    } else {
        Card(
            modifier = modifier,
            shape = shape,
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = bg),
            content = content
        )
    }
}
