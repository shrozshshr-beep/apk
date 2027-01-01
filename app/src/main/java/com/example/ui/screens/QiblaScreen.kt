package com.example.ui.screens

import android.Manifest
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.UserPreferences
import com.example.domain.QiblaCalculator
import com.example.domain.QiblaInfo
import com.example.sensor.CompassReading
import com.example.ui.components.EmeraldOutlinedButton
import com.example.ui.components.MihrabCard
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.EmeraldAbyss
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
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen(
    prefs: UserPreferences,
    qiblaInfo: QiblaInfo,
    compassReading: CompassReading,
    onStartSensor: () -> Unit,
    onStopSensor: () -> Unit,
    onRequestGps: () -> Unit,
    onOpenCityPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    DisposableEffect(Unit) {
        onStartSensor()
        onDispose { onStopSensor() }
    }

    val haptics = LocalHapticFeedback.current
    var wasAligned by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) onRequestGps()
    }

    val delta = QiblaCalculator.shortestAngleDelta(
        targetDeg = qiblaInfo.bearingFromTrueNorthDeg,
        currentHeadingDeg = compassReading.azimuthTrueNorthDeg.toDouble()
    )
    val isAligned = compassReading.sensorAvailable && abs(delta) <= 5.0

    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    val animatedNeedleRotation by animateFloatAsState(
        targetValue = delta.toFloat(),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "qibla_needle_rotation"
    )
    val animatedDialRotation by animateFloatAsState(
        targetValue = -compassReading.azimuthTrueNorthDeg,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "compass_dial_rotation"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("qibla_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "اتجاه القبلة",
                    style = MaterialTheme.typography.headlineLarge,
                    color = GoldLuminous
                )
                Text(
                    text = "${prefs.cityName} • نحو ${qiblaInfo.cardinalHintArabic}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ParchmentMuted
                )
            }
        }

        // Main Interactive Compass Dial
        item {
            val bgPreview = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_qibla_bg)
            } else null

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(horizontal = 8.dp)
                    .clip(CircleShape)
                    .border(
                        BorderStroke(
                            width = if (isAligned) 3.dp else 1.5.dp,
                            color = if (isAligned) SuccessJade else GoldImperial.copy(alpha = 0.7f)
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = R.drawable.img_qibla_bg,
                    contentDescription = stringResource(R.string.cd_qibla_bg),
                    placeholder = bgPreview,
                    error = bgPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    if (isAligned) SuccessJade.copy(alpha = 0.16f) else EmeraldChamber.copy(alpha = 0.40f),
                                    EmeraldAbyss.copy(alpha = 0.78f)
                                )
                            )
                        )
                )

                // Precision Rotating Degree Ring + Qibla Needle
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = minOf(cx, cy)

                    // Outer gilded ring
                    drawCircle(
                        color = GoldImperial.copy(alpha = 0.55f),
                        radius = radius,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = EmeraldGlow.copy(alpha = 0.55f),
                        radius = radius * 0.80f,
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Degree ticks rotating with North
                    rotate(degrees = animatedDialRotation, pivot = Offset(cx, cy)) {
                        for (deg in 0 until 360 step 5) {
                            val rad = Math.toRadians(deg - 90.0)
                            val isMajor = deg % 30 == 0
                            val isCardinal = deg % 90 == 0
                            val innerR = radius * when {
                                isCardinal -> 0.82f
                                isMajor -> 0.87f
                                else -> 0.92f
                            }
                            drawLine(
                                color = when {
                                    deg == 0 -> GoldLuminous
                                    isCardinal -> GoldImperial
                                    isMajor -> ParchmentMuted
                                    else -> SageMuted.copy(alpha = 0.45f)
                                },
                                start = Offset(
                                    cx + (innerR * cos(rad)).toFloat(),
                                    cy + (innerR * sin(rad)).toFloat()
                                ),
                                end = Offset(
                                    cx + (radius * 0.97f * cos(rad)).toFloat(),
                                    cy + (radius * 0.97f * sin(rad)).toFloat()
                                ),
                                strokeWidth = if (isCardinal) 3.dp.toPx() else if (isMajor) 2.dp.toPx() else 1.dp.toPx()
                            )
                        }

                        // True North Gold Triangle Marker
                        val northPath = Path().apply {
                            moveTo(cx, cy - radius * 0.98f)
                            lineTo(cx - 8.dp.toPx(), cy - radius * 0.84f)
                            lineTo(cx + 8.dp.toPx(), cy - radius * 0.84f)
                            close()
                        }
                        drawPath(northPath, color = GoldLuminous)

                        // Arabic cardinal direction markers (North, East, South, West)
                        val cardinals = listOf(0 to "ش", 90 to "ق", 180 to "ج", 270 to "غ")
                        val textPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                            color = android.graphics.Color.parseColor("#F0D57E")
                            textSize = 15.dp.toPx()
                            textAlign = android.graphics.Paint.Align.CENTER
                            isFakeBoldText = true
                        }
                        val labelR = radius * 0.70f
                        cardinals.forEach { (deg, label) ->
                            val rad = Math.toRadians(deg - 90.0)
                            val lx = cx + (labelR * cos(rad)).toFloat()
                            val ly = cy + (labelR * sin(rad)).toFloat() + 5.dp.toPx()
                            drawContext.canvas.nativeCanvas.drawText(label, lx, ly, textPaint)
                        }
                    }

                    // Rotating Qibla Pointer Arrow
                    val targetAngle = if (compassReading.sensorAvailable) {
                        animatedNeedleRotation
                    } else {
                        qiblaInfo.bearingFromTrueNorthDeg.toFloat()
                    }
                    rotate(degrees = targetAngle, pivot = Offset(cx, cy)) {
                        val arrowPath = Path().apply {
                            moveTo(cx, cy - radius * 0.72f)
                            lineTo(cx + 12.dp.toPx(), cy + 6.dp.toPx())
                            lineTo(cx, cy - 6.dp.toPx())
                            lineTo(cx - 12.dp.toPx(), cy + 6.dp.toPx())
                            close()
                        }
                        drawPath(
                            arrowPath,
                            color = if (isAligned) SuccessJade else GoldImperial
                        )

                        // Tail counterweight
                        val tailPath = Path().apply {
                            moveTo(cx, cy + radius * 0.46f)
                            lineTo(cx + 7.dp.toPx(), cy + 10.dp.toPx())
                            lineTo(cx - 7.dp.toPx(), cy + 10.dp.toPx())
                            close()
                        }
                        drawPath(tailPath, color = EmeraldGlow)

                        // Stylized golden Kaaba cube emblem near tip
                        val cubeSize = 18.dp.toPx()
                        drawRect(
                            color = EmeraldAbyss,
                            topLeft = Offset(cx - cubeSize / 2f, cy - radius * 0.76f - cubeSize),
                            size = androidx.compose.ui.geometry.Size(cubeSize, cubeSize)
                        )
                        drawRect(
                            color = GoldLuminous,
                            topLeft = Offset(cx - cubeSize / 2f, cy - radius * 0.76f - cubeSize),
                            size = androidx.compose.ui.geometry.Size(cubeSize, cubeSize),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawLine(
                            color = GoldLuminous,
                            start = Offset(cx - cubeSize / 2f, cy - radius * 0.76f - cubeSize * 0.68f),
                            end = Offset(cx + cubeSize / 2f, cy - radius * 0.76f - cubeSize * 0.68f),
                            strokeWidth = 2.dp.toPx()
                        )
                    }

                    // Center pivot medallion
                    drawCircle(color = GoldImperial, radius = 9.dp.toPx(), center = Offset(cx, cy))
                    drawCircle(color = EmeraldAbyss, radius = 4.dp.toPx(), center = Offset(cx, cy))
                }

                // Alignment badge at bottom center of dial
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isAligned) SuccessJade else EmeraldAbyss.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, if (isAligned) SuccessJade else GoldBorderSubtle),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 26.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isAligned) Icons.Rounded.CheckCircle else Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = if (isAligned) EmeraldAbyss else GoldLuminous,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                !compassReading.sensorAvailable -> "لا يتوفر مستشعر بوصلة"
                                isAligned -> "أنت الآن باتجاه القبلة"
                                delta > 0 -> "أدر الهاتف لليمين ${abs(delta).roundToInt()}°"
                                else -> "أدر الهاتف لليسار ${abs(delta).roundToInt()}°"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isAligned) EmeraldAbyss else IvoryLight
                        )
                    }
                }
            }
        }

        // Key Qibla Metrics
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricBox(
                    label = "زاوية القبلة",
                    value = String.format(Locale.US, "%.1f°", qiblaInfo.bearingFromTrueNorthDeg),
                    subtitle = "عن الشمال الحقيقي",
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "المسافة للكعبة",
                    value = "${qiblaInfo.distanceKm.roundToInt()} كم",
                    subtitle = "مكة المكرمة",
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "اتجاه الجهاز",
                    value = if (compassReading.sensorAvailable) {
                        "${compassReading.azimuthTrueNorthDeg.roundToInt()}°"
                    } else {
                        "—"
                    },
                    subtitle = String.format(Locale.US, "انحراف %.1f°", compassReading.declinationDeg),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Sensor Accuracy & Calibration Notice
        item {
            val accuracyLabel = when {
                !compassReading.sensorAvailable -> "مستشعر البوصلة غير متاح على هذا الجهاز. الزاوية المعروضة تمثل اتجاه القبلة من الشمال الحقيقي."
                compassReading.accuracy == SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "دقة البوصلة: عالية وممتازة (الشمال الحقيقي مفعّل)."
                compassReading.accuracy == SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "دقة البوصلة: متوسطة. يُفضل الابتعاد عن المعادن."
                else -> "يرجى معايرة البوصلة بتحريك الهاتف على شكل رقم (8) في الهواء بعيدًا عن المغناطيس."
            }
            val isGood = compassReading.sensorAvailable &&
                compassReading.accuracy >= SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM

            MihrabCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isGood) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = if (isGood) SuccessJade else AmberWarm,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = accuracyLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryLight,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Location actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EmeraldOutlinedButton(
                    text = "تحديث الموقع",
                    icon = Icons.Rounded.MyLocation,
                    onClick = {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                EmeraldOutlinedButton(
                    text = "تغيير المدينة",
                    icon = Icons.Rounded.Explore,
                    onClick = onOpenCityPicker,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    MihrabCard(
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SageMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = GoldLuminous,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ParchmentMuted,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
