package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmeraldAbyss
import com.example.ui.theme.EmeraldCanopy
import com.example.ui.theme.EmeraldChamber
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldImperial
import com.example.ui.theme.GoldLuminous
import com.example.ui.theme.GoldMist
import com.example.ui.theme.IvoryLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a subtle repeating 8-pointed Islamic star lattice over a deep emerald gradient.
 */
@Composable
fun IslamicPatternBackground(
    modifier: Modifier = Modifier,
    patternAlpha: Float = 0.06f,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(EmeraldAbyss, EmeraldNight, EmeraldAbyss)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellSize = 110.dp.toPx()
            val cols = (size.width / cellSize).toInt() + 2
            val rows = (size.height / cellSize).toInt() + 2
            val strokeColor = GoldImperial.copy(alpha = patternAlpha)
            val stroke = Stroke(width = 1.dp.toPx())

            for (row in -1..rows) {
                for (col in -1..cols) {
                    val cx = col * cellSize + if (row % 2 == 0) 0f else cellSize / 2f
                    val cy = row * cellSize
                    val rOuter = cellSize * 0.32f
                    val rInner = rOuter * 0.48f
                    val path = Path()
                    val points = 16
                    for (i in 0 until points) {
                        val angle = (i * 2.0 * PI / points) - PI / 2.0
                        val r = if (i % 2 == 0) rOuter else rInner
                        val x = cx + (r * cos(angle)).toFloat()
                        val y = cy + (r * sin(angle)).toFloat()
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    path.close()
                    drawPath(path, color = strokeColor, style = stroke)
                }
            }

            // Soft radial sanctuary glow at the top
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GoldImperial.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(size.width * 0.5f, 0f),
                    radius = size.width * 0.9f
                ),
                radius = size.width * 0.9f,
                center = Offset(size.width * 0.5f, 0f)
            )
        }
        content()
    }
}

/**
 * Refined gilded architectural card with subtle emerald depth and antique gold border.
 */
@Composable
fun MihrabCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val borderColor = if (highlighted) GoldImperial.copy(alpha = 0.72f) else GoldBorderSubtle
    val bgBrush = if (highlighted) {
        Brush.linearGradient(listOf(EmeraldCanopy, EmeraldChamber, EmeraldNight))
    } else {
        Brush.linearGradient(listOf(EmeraldChamber.copy(alpha = 0.94f), EmeraldNight.copy(alpha = 0.96f)))
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .clip(shape)
            .border(BorderStroke(1.dp, borderColor), shape)
            .then(clickableModifier),
        shape = shape,
        color = Color.Transparent,
        tonalElevation = if (highlighted) 4.dp else 1.dp
    ) {
        Column(
            modifier = Modifier
                .background(bgBrush)
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Gold ornamental divider with a centered diamond emblem.
 */
@Composable
fun GoldOrnamentDivider(
    modifier: Modifier = Modifier,
    color: Color = GoldImperial.copy(alpha = 0.55f),
    diamondSize: Dp = 7.dp
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(diamondSize + 4.dp)
    ) {
        val cy = size.height / 2f
        val cx = size.width / 2f
        val d = diamondSize.toPx() / 2f
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, color),
                startX = 0f,
                endX = cx - d - 8f
            ),
            start = Offset(0f, cy),
            end = Offset(cx - d - 8f, cy),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(color, Color.Transparent),
                startX = cx + d + 8f,
                endX = size.width
            ),
            start = Offset(cx + d + 8f, cy),
            end = Offset(size.width, cy),
            strokeWidth = 1.dp.toPx()
        )
        val path = Path().apply {
            moveTo(cx, cy - d)
            lineTo(cx + d, cy)
            lineTo(cx, cy + d)
            lineTo(cx - d, cy)
            close()
        }
        drawPath(path, color = color)
    }
}

/**
 * Primary luxury gold CTA button — guarantees zero default white button styling.
 */
@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    ElevatedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.elevatedButtonColors(
            containerColor = GoldImperial,
            contentColor = EmeraldAbyss,
            disabledContainerColor = EmeraldGlow.copy(alpha = 0.5f),
            disabledContentColor = IvoryLight.copy(alpha = 0.5f)
        ),
        elevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = 3.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Secondary emerald button framed in antique gold.
 */
@Composable
fun EmeraldOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (enabled) GoldImperial.copy(alpha = 0.65f) else EmeraldGlow),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = EmeraldChamber.copy(alpha = 0.8f),
            contentColor = GoldLuminous,
            disabledContainerColor = EmeraldNight.copy(alpha = 0.5f),
            disabledContentColor = IvoryLight.copy(alpha = 0.4f)
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Circular gilded badge for ayah numbers, surah numbers, and counts.
 */
@Composable
fun OrnateNumberBadge(
    numberText: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val rOuter = minOf(cx, cy) * 0.94f
            val rInner = rOuter * 0.78f
            val path = Path()
            for (i in 0 until 16) {
                val angle = (i * 2.0 * PI / 16.0) - PI / 2.0
                val r = if (i % 2 == 0) rOuter else rInner
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = GoldMist)
            drawPath(path, color = GoldImperial.copy(alpha = 0.85f), style = Stroke(width = 1.2.dp.toPx()))
        }
        Text(
            text = numberText,
            style = MaterialTheme.typography.labelMedium.copy(
                color = GoldLuminous,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
    }
}

/**
 * Clean section header with gold accent bar.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(GoldLuminous, GoldAntique)))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = GoldLuminous
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Surface(
                onClick = onActionClick,
                color = Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldSoftColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                )
            }
        }
    }
}

private val GoldSoftColor = GoldImperial
