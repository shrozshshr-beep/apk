package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import com.example.alarm.PrayerAlarmScheduler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AsrMadhab
import com.example.data.model.CalculationMethod
import com.example.data.model.PrayerName
import com.example.data.model.PrayerTimesResult
import com.example.data.model.UserPreferences
import com.example.domain.HijriDateFormatter
import com.example.domain.PrayerCalculator
import com.example.ui.components.EmeraldOutlinedButton
import com.example.ui.components.GoldOrnamentDivider
import com.example.ui.components.MihrabCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldAbyss
import com.example.ui.theme.EmeraldCanopy
import com.example.ui.theme.EmeraldChamber
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldImperial
import com.example.ui.theme.GoldLuminous
import com.example.ui.theme.GoldMist
import com.example.ui.theme.IvoryLight
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.SageMuted
import com.example.ui.theme.SuccessJade
import com.example.ui.viewmodel.DailyPrayerSummary
import java.util.Locale

@Composable
fun PrayerScreen(
    prefs: UserPreferences,
    prayerTimes: PrayerTimesResult,
    todayLogs: Map<String, Boolean>,
    weeklySummary: List<DailyPrayerSummary>,
    nowMillis: Long,
    gpsLoading: Boolean,
    onRequestGps: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onTogglePrayerCompleted: (PrayerName) -> Unit,
    onSetMethod: (CalculationMethod) -> Unit,
    onSetMadhab: (AsrMadhab) -> Unit,
    onSetAdhanEnabled: (Boolean) -> Unit,
    onTogglePrayerNotification: (PrayerName) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var dateOffset by remember { mutableIntStateOf(0) } // -1 = أمس, 0 = اليوم, +1 = غدًا

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) {
            onRequestGps()
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSetAdhanEnabled(true)
        }
    }

    val displayedResult = remember(prefs, dateOffset, nowMillis, prayerTimes) {
        if (dateOffset == 0) {
            prayerTimes
        } else {
            PrayerCalculator.calculateForDate(
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                timeZoneId = prefs.timeZoneId,
                cityName = prefs.cityName,
                method = prefs.calculationMethod,
                madhab = prefs.asrMadhab,
                nowMillis = nowMillis,
                targetDateMillis = nowMillis + dateOffset * 24L * 3_600_000L
            )
        }
    }

    val nextPrayer = prayerTimes.nextPrayer
    val remainingMillis = ((nextPrayer?.epochMillis ?: nowMillis) - nowMillis).coerceAtLeast(0L)
    val hijri = HijriDateFormatter.formatHijriArabic(
        nowMillis + dateOffset * 24L * 3_600_000L,
        prefs.timeZoneId
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("prayer_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Next Prayer Arch Card
        item {
            MihrabCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مواقيت الصلاة والأذان",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldImperial
                        )
                        Text(
                            text = prefs.cityName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = IvoryLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = hijri,
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentMuted
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldAbyss.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, GoldImperial.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = nextPrayer?.prayer?.arabicName ?: "الفجر",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily),
                                color = GoldLuminous
                            )
                            Text(
                                text = PrayerCalculator.formatCountdown(remainingMillis),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = IvoryLight
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EmeraldOutlinedButton(
                        text = if (gpsLoading) "جارٍ التحديد..." else "موقعي الحالي",
                        icon = Icons.Rounded.MyLocation,
                        enabled = !gpsLoading,
                        onClick = {
                            locationLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gps_locate_button")
                    )
                    EmeraldOutlinedButton(
                        text = "اختيار المدينة",
                        icon = Icons.Rounded.LocationCity,
                        onClick = onOpenCityPicker,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pick_city_button")
                    )
                }
                if (gpsLoading) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            color = GoldImperial,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "جارٍ قراءة إحداثيات GPS...",
                            style = MaterialTheme.typography.labelSmall,
                            color = ParchmentMuted
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = String.format(
                            Locale.US,
                            "الإحداثيات: %.4f° , %.4f° • %s",
                            prefs.latitude,
                            prefs.longitude,
                            prefs.timeZoneId
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = SageMuted
                    )
                }
            }
        }

        // Daily Prayer Schedule & Adhan toggles
        item {
            SectionHeader(title = "جدول الصلاة")
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(EmeraldNight)
                    .border(1.dp, GoldBorderSubtle, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SegmentedTabButton(
                    label = "أمس",
                    selected = dateOffset == -1,
                    onClick = { dateOffset = -1 },
                    modifier = Modifier.weight(1f)
                )
                SegmentedTabButton(
                    label = "اليوم",
                    selected = dateOffset == 0,
                    onClick = { dateOffset = 0 },
                    modifier = Modifier.weight(1f)
                )
                SegmentedTabButton(
                    label = "غدًا",
                    selected = dateOffset == 1,
                    onClick = { dateOffset = 1 },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            MihrabCard(modifier = Modifier.fillMaxWidth()) {
                displayedResult.times.forEachIndexed { idx, item ->
                    val isToday = dateOffset == 0
                    val isDone = isToday && todayLogs[item.prayer.id] == true
                    val isNextHighlight = isToday && item.isNext
                    val notifEnabled = prefs.adhanNotificationsEnabled &&
                        item.prayer.id in prefs.enabledAdhanPrayers

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isNextHighlight) GoldMist else Color.Transparent)
                            .clickable(enabled = isToday && item.prayer.isObligatory) {
                                onTogglePrayerCompleted(item.prayer)
                            }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = when {
                                    !item.prayer.isObligatory -> Icons.Rounded.WbSunny
                                    isDone -> Icons.Rounded.CheckCircle
                                    else -> Icons.Rounded.RadioButtonUnchecked
                                },
                                contentDescription = if (isDone) "تمت الصلاة" else item.prayer.arabicName,
                                tint = when {
                                    !item.prayer.isObligatory -> GoldImperial
                                    isDone -> SuccessJade
                                    isNextHighlight -> GoldLuminous
                                    else -> SageMuted
                                },
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = item.prayer.arabicName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isNextHighlight) GoldLuminous else IvoryLight
                                )
                                if (isNextHighlight) {
                                    Text(
                                        text = "الصلاة القادمة",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldImperial
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = item.formatted12h,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isNextHighlight) GoldLuminous else IvoryLight
                            )
                            if (item.prayer.isObligatory) {
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = { onTogglePrayerNotification(item.prayer) }
                                ) {
                                    Icon(
                                        imageVector = if (notifEnabled) {
                                            Icons.Rounded.NotificationsActive
                                        } else {
                                            Icons.Rounded.NotificationsOff
                                        },
                                        contentDescription = "تبديل إشعار ${item.prayer.arabicName}",
                                        tint = if (notifEnabled) GoldImperial else SageMuted.copy(alpha = 0.6f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.width(48.dp))
                            }
                        }
                    }

                    if (idx < displayedResult.times.lastIndex) {
                        GoldOrnamentDivider(
                            color = GoldBorderSubtle.copy(alpha = 0.3f),
                            diamondSize = 4.dp,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }
            }
        }

        // Weekly Consistency Strip
        if (weeklySummary.isNotEmpty()) {
            item {
                SectionHeader(title = "سجل الالتزام (آخر 7 أيام)")
                Spacer(modifier = Modifier.height(10.dp))
                MihrabCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        weeklySummary.forEach { day ->
                            val fraction = (day.completedCount / 5f).coerceIn(0.08f, 1f)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "${day.completedCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (day.completedCount == 5) GoldLuminous else ParchmentMuted
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(18.dp)
                                        .height(64.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(EmeraldAbyss),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height((64f * fraction).dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (day.completedCount > 0) {
                                                    Brush.verticalGradient(listOf(GoldLuminous, GoldImperial))
                                                } else {
                                                    Brush.verticalGradient(listOf(EmeraldGlow, EmeraldGlow))
                                                }
                                            )
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = day.dayLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (day.dayLabel == "اليوم") GoldLuminous else SageMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // Adhan Master Switch
        item {
            MihrabCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "إشعارات الأذان ومواقيت الصلاة",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryLight
                        )
                        Text(
                            text = "جدولة تنبيهات محلية يومية تلقائيًا عند حلول كل صلاة",
                            style = MaterialTheme.typography.bodySmall,
                            color = SageMuted
                        )
                    }
                    Switch(
                        checked = prefs.adhanNotificationsEnabled,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onSetAdhanEnabled(enable)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = EmeraldAbyss,
                            checkedTrackColor = GoldImperial,
                            uncheckedThumbColor = ParchmentMuted,
                            uncheckedTrackColor = EmeraldAbyss,
                            uncheckedBorderColor = GoldBorderSubtle
                        ),
                        modifier = Modifier.testTag("adhan_master_switch")
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                EmeraldOutlinedButton(
                    text = "تجربة إشعار الأذان الآن",
                    icon = Icons.Rounded.NotificationsActive,
                    onClick = {
                        val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                        } else {
                            true
                        }
                        if (!canNotify && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            PrayerAlarmScheduler.ensureNotificationChannel(context)
                            val sample = NotificationCompat.Builder(context, PrayerAlarmScheduler.CHANNEL_ID)
                                .setSmallIcon(R.mipmap.ic_launcher)
                                .setContentTitle("مِحراب النور • اختبار التنبيه")
                                .setContentText("تنبيهات الأذان تعمل بنجاح لمدينة ${prefs.cityName}.")
                                .setPriority(NotificationCompat.PRIORITY_HIGH)
                                .setAutoCancel(true)
                                .build()
                            runCatching { NotificationManagerCompat.from(context).notify(2999, sample) }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("test_adhan_button")
                )
            }
        }

        // Calculation Method & Asr Madhab
        item {
            SectionHeader(title = "طريقة الحساب والمذهب")
            Spacer(modifier = Modifier.height(10.dp))
            MihrabCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "مذهب حساب صلاة العصر",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldImperial
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AsrMadhab.entries.forEach { madhab ->
                        val selected = prefs.asrMadhab == madhab
                        Surface(
                            onClick = { onSetMadhab(madhab) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) GoldImperial else EmeraldAbyss,
                            border = BorderStroke(1.dp, if (selected) GoldLuminous else GoldBorderSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text(
                                    text = if (madhab == AsrMadhab.SHAFII) "الجمهور (الشافعي)" else "المذهب الحنفي",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) EmeraldAbyss else IvoryLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                GoldOrnamentDivider(color = GoldBorderSubtle.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "الهيئة المعتمدة للحساب",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldImperial
                )
                Spacer(modifier = Modifier.height(8.dp))
                CalculationMethod.entries.forEach { method ->
                    val selected = prefs.calculationMethod == method
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) GoldMist else Color.Transparent)
                            .clickable { onSetMethod(method) }
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = method.arabicName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selected) GoldLuminous else IvoryLight,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (selected) GoldLuminous else SageMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
