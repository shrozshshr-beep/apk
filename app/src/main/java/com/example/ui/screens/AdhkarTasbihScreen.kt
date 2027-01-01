package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.TasbihCounterEntity
import com.example.data.model.AdhkarData
import com.example.data.model.DhikrCategory
import com.example.data.model.UserPreferences
import com.example.ui.components.EmeraldOutlinedButton
import com.example.ui.components.GoldOrnamentDivider
import com.example.ui.components.MihrabCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldAbyss
import com.example.ui.theme.EmeraldCanopy
import com.example.ui.theme.EmeraldChamber
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldImperial
import com.example.ui.theme.GoldLuminous
import com.example.ui.theme.IvoryLight
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.SageMuted
import com.example.ui.theme.SuccessJade

@Composable
fun AdhkarTasbihScreen(
    prefs: UserPreferences,
    selectedCategoryId: String?,
    dhikrProgress: Map<String, Int>,
    tasbihCounters: Map<String, TasbihCounterEntity>,
    onOpenCategory: (String) -> Unit,
    onCloseCategory: () -> Unit,
    onIncrementDhikr: (String, Int) -> Unit,
    onResetCategory: (String) -> Unit,
    onSelectTasbihPreset: (String, Int) -> Unit,
    onSetTasbihTarget: (Int) -> Unit,
    onIncrementTasbih: (String) -> Unit,
    onResetTasbih: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by rememberSaveable { mutableIntStateOf(0) } // 0 = Adhkar, 1 = Tasbih

    val openCategory = selectedCategoryId?.let { id ->
        AdhkarData.categories.firstOrNull { it.id == id }
    }

    if (openCategory != null && mode == 0) {
        BackHandler(onBack = onCloseCategory)
        DhikrCategoryReader(
            category = openCategory,
            progress = dhikrProgress,
            onBack = onCloseCategory,
            onIncrement = onIncrementDhikr,
            onReset = { onResetCategory(openCategory.id) },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 12.dp)
            .testTag("adhkar_tasbih_screen")
    ) {
        Text(
            text = if (mode == 0) "الأذكار اليومية" else "المسبحة الإلكترونية",
            style = MaterialTheme.typography.headlineLarge,
            color = GoldLuminous,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(EmeraldNight)
                .border(1.dp, GoldBorderSubtle, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SegmentedTabButton(
                label = "الأذكار",
                selected = mode == 0,
                onClick = { mode = 0 },
                modifier = Modifier.weight(1f).testTag("mode_adhkar_tab")
            )
            SegmentedTabButton(
                label = "المسبحة",
                selected = mode == 1,
                onClick = { mode = 1 },
                modifier = Modifier.weight(1f).testTag("mode_tasbih_tab")
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (mode == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(AdhkarData.categories, key = { it.id }) { category ->
                    val completedItems = category.items.count { item ->
                        (dhikrProgress[item.id] ?: 0) >= item.targetCount
                    }
                    val totalItems = category.items.size
                    val ratio = if (totalItems > 0) completedItems.toFloat() / totalItems else 0f

                    MihrabCard(
                        highlighted = completedItems == totalItems && totalItems > 0,
                        onClick = { onOpenCategory(category.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dhikr_category_${category.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = category.title,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = AmiriFontFamily),
                                    color = GoldLuminous
                                )
                                Text(
                                    text = category.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ParchmentMuted
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (completedItems == totalItems) SuccessJade else EmeraldAbyss,
                                border = BorderStroke(1.dp, if (completedItems == totalItems) SuccessJade else GoldBorderSubtle)
                            ) {
                                Text(
                                    text = "$completedItems / $totalItems",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (completedItems == totalItems) EmeraldAbyss else GoldLuminous,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape),
                            color = if (completedItems == totalItems) SuccessJade else GoldImperial,
                            trackColor = EmeraldGlow.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        } else {
            TasbihView(
                prefs = prefs,
                counters = tasbihCounters,
                onSelectPreset = onSelectTasbihPreset,
                onSetTarget = onSetTasbihTarget,
                onIncrement = onIncrementTasbih,
                onReset = onResetTasbih,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun DhikrCategoryReader(
    category: DhikrCategory,
    progress: Map<String, Int>,
    onBack: () -> Unit,
    onIncrement: (String, Int) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("dhikr_reader_screen")
    ) {
        Surface(
            color = EmeraldNight,
            border = BorderStroke(1.dp, GoldBorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = GoldLuminous
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily),
                        color = GoldLuminous
                    )
                    Text(
                        text = "اضغط على البطاقة للتسبيح والعد",
                        style = MaterialTheme.typography.labelSmall,
                        color = SageMuted
                    )
                }
                IconButton(onClick = onReset) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_reset_counter),
                        tint = GoldImperial
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(category.items, key = { it.id }) { item ->
                val count = progress[item.id] ?: 0
                val isDone = count >= item.targetCount
                MihrabCard(
                    highlighted = isDone,
                    onClick = {
                        if (!isDone) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onIncrement(item.id, item.targetCount)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.text,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 21.sp,
                            lineHeight = 36.sp
                        ),
                        color = IvoryLight,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.virtue,
                        style = MaterialTheme.typography.bodySmall,
                        color = ParchmentMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GoldOrnamentDivider(color = GoldBorderSubtle.copy(alpha = 0.35f), diamondSize = 5.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = item.reference,
                            style = MaterialTheme.typography.labelSmall,
                            color = SageMuted
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isDone) SuccessJade else GoldImperial
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.TouchApp,
                                    contentDescription = null,
                                    tint = EmeraldAbyss,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isDone) "تم الذكر" else "$count / ${item.targetCount}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = EmeraldAbyss
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TasbihView(
    prefs: UserPreferences,
    counters: Map<String, TasbihCounterEntity>,
    onSelectPreset: (String, Int) -> Unit,
    onSetTarget: (Int) -> Unit,
    onIncrement: (String) -> Unit,
    onReset: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var showResetConfirm by remember { mutableStateOf(false) }

    val selectedPreset = AdhkarData.tasbihPresets.firstOrNull { it.id == prefs.selectedTasbihId }
        ?: AdhkarData.tasbihPresets.first()
    val counter = counters[selectedPreset.id]
    val currentCount = counter?.currentCount ?: 0
    val totalForSelected = counter?.totalCount ?: 0L
    val grandTotal = counters.values.sumOf { it.totalCount }
    val target = prefs.tasbihTarget.coerceAtLeast(1)
    val cycleProgress = (currentCount % target).toFloat() / target.toFloat()
    val sweepTarget = if (currentCount > 0 && currentCount % target == 0) 360f else cycleProgress * 360f
    val animatedSweep by animateFloatAsState(
        targetValue = sweepTarget,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tasbih_sweep"
    )
    val completedRounds = currentCount / target

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = EmeraldChamber,
            titleContentColor = GoldLuminous,
            textContentColor = IvoryLight,
            title = { Text("إعادة ضبط العداد؟") },
            text = { Text("سيتم تصفير العداد الحالي مع الاحتفاظ بإجمالي التسبيحات التراكمي.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onReset(selectedPreset.id)
                    }
                ) {
                    Text("إعادة ضبط", color = GoldLuminous, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("إلغاء", color = ParchmentMuted)
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Horizontal Dhikr Presets
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(AdhkarData.tasbihPresets, key = { it.id }) { preset ->
                    val selected = preset.id == selectedPreset.id
                    Surface(
                        onClick = { onSelectPreset(preset.id, preset.defaultTarget) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) GoldImperial else EmeraldChamber,
                        border = BorderStroke(1.dp, if (selected) GoldLuminous else GoldBorderSubtle),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Text(
                                text = preset.arabicText,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) EmeraldAbyss else IvoryLight,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Active Dhikr Text Card
        item {
            MihrabCard(
                highlighted = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = selectedPreset.arabicText,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 27.sp
                    ),
                    color = GoldLuminous,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "الجولة $completedRounds • إجمالي هذا الذكر: $totalForSelected",
                    style = MaterialTheme.typography.bodySmall,
                    color = ParchmentMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Tactile Circular Gold Bead Counter
        item {
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .clip(CircleShape)
                    .clickable {
                        val willCompleteRound = (currentCount + 1) % target == 0
                        haptics.performHapticFeedback(
                            if (willCompleteRound) HapticFeedbackType.LongPress
                            else HapticFeedbackType.TextHandleMove
                        )
                        onIncrement(selectedPreset.id)
                    }
                    .testTag("tasbih_tap_button"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    val strokeW = 14.dp.toPx()
                    val inset = strokeW / 2f
                    val arcSize = Size(size.width - strokeW, size.height - strokeW)
                    val topLeft = Offset(inset, inset)

                    // Inner medallion gradient
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(EmeraldCanopy, EmeraldChamber, EmeraldAbyss)
                        ),
                        radius = (size.minDimension / 2f) - strokeW
                    )

                    // Background track ring
                    drawArc(
                        color = EmeraldGlow.copy(alpha = 0.45f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )

                    // Luminous gold progress arc
                    if (animatedSweep > 0f) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(GoldImperial, GoldLuminous, GoldImperial)
                            ),
                            startAngle = -90f,
                            sweepAngle = animatedSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$currentCount",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 54.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = GoldLuminous
                    )
                    Text(
                        text = "من $target",
                        style = MaterialTheme.typography.titleMedium,
                        color = ParchmentMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "اضغط للتسبيح",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldImperial
                    )
                }
            }
        }

        // Target Selector Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(33, 34, 99, 100).forEach { presetTarget ->
                    val selected = target == presetTarget
                    Surface(
                        onClick = { onSetTarget(presetTarget) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) GoldImperial else EmeraldChamber,
                        border = BorderStroke(1.dp, if (selected) GoldLuminous else GoldBorderSubtle),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$presetTarget",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) EmeraldAbyss else IvoryLight
                            )
                        }
                    }
                }
            }
        }

        // Reset + Lifetime Total
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "الإجمالي الكلي المحفوظ",
                        style = MaterialTheme.typography.labelSmall,
                        color = SageMuted
                    )
                    Text(
                        text = "$grandTotal تسبيحة",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = GoldLuminous
                    )
                }
                EmeraldOutlinedButton(
                    text = "إعادة ضبط",
                    icon = Icons.Rounded.Refresh,
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.testTag("tasbih_reset_button")
                )
            }
        }
    }
}
