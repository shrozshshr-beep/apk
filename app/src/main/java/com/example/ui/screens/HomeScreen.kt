package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppTab
import com.example.data.model.LastReadState
import com.example.data.model.PrayerName
import com.example.data.model.PrayerTimesResult
import com.example.data.model.UserPreferences
import com.example.domain.HijriDateFormatter
import com.example.domain.PrayerCalculator
import com.example.ui.components.GoldOrnamentDivider
import com.example.ui.components.GoldPrimaryButton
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

@Composable
fun HomeScreen(
    prefs: UserPreferences,
    prayerTimes: PrayerTimesResult,
    todayLogs: Map<String, Boolean>,
    lastRead: LastReadState?,
    nowMillis: Long,
    onNavigateTab: (AppTab) -> Unit,
    onContinueReading: (Int, Int) -> Unit,
    onTogglePrayer: (PrayerName) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hijriDate = HijriDateFormatter.formatHijriArabic(nowMillis, prefs.timeZoneId)
    val gregorianDate = HijriDateFormatter.formatGregorianArabic(nowMillis, prefs.timeZoneId)
    val nextPrayer = prayerTimes.nextPrayer
    val remainingMillis = ((nextPrayer?.epochMillis ?: nowMillis) - nowMillis).coerceAtLeast(0L)
    val completedCount = PrayerName.obligatoryPrayers.count { todayLogs[it.id] == true }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top header bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displayMedium,
                        color = GoldLuminous
                    )
                    if (hijriDate.isNotBlank()) {
                        Text(
                            text = hijriDate,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ParchmentMuted
                        )
                    }
                    Text(
                        text = gregorianDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = SageMuted
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(EmeraldChamber)
                        .border(1.dp, GoldBorderSubtle, CircleShape)
                        .testTag("open_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = GoldLuminous,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Architectural Hero Banner with Next Prayer Countdown
        item {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_mihrab_hero)
            } else null

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(BorderStroke(1.dp, GoldImperial.copy(alpha = 0.65f)), RoundedCornerShape(24.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_mihrab_hero,
                    contentDescription = stringResource(R.string.cd_mihrab_hero),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    EmeraldAbyss.copy(alpha = 0.45f),
                                    EmeraldAbyss.copy(alpha = 0.72f),
                                    EmeraldAbyss.copy(alpha = 0.94f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldAbyss.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, GoldBorderSubtle)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = GoldImperial,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = prefs.cityName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = IvoryLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = "الصلاة القادمة",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldLuminous
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = nextPrayer?.prayer?.arabicName ?: "الفجر",
                                style = MaterialTheme.typography.displayLarge,
                                color = GoldLuminous
                            )
                            Text(
                                text = nextPrayer?.formatted12h ?: "--:--",
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryLight
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "المتبقي",
                                style = MaterialTheme.typography.labelSmall,
                                color = ParchmentMuted
                            )
                            Text(
                                text = PrayerCalculator.formatCountdown(remainingMillis),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = GoldImperial
                            )
                        }
                    }
                }
            }
        }

        // Quick Actions Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    title = "القرآن",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    modifier = Modifier.weight(1f).testTag("quick_quran"),
                    onClick = { onNavigateTab(AppTab.QURAN) }
                )
                QuickActionTile(
                    title = "المواقيت",
                    icon = Icons.Rounded.AccessTimeFilled,
                    modifier = Modifier.weight(1f).testTag("quick_prayer"),
                    onClick = { onNavigateTab(AppTab.PRAYER) }
                )
                QuickActionTile(
                    title = "القبلة",
                    icon = Icons.Rounded.Explore,
                    modifier = Modifier.weight(1f).testTag("quick_qibla"),
                    onClick = { onNavigateTab(AppTab.QIBLA) }
                )
                QuickActionTile(
                    title = "الأذكار",
                    icon = Icons.Rounded.Spa,
                    modifier = Modifier.weight(1f).testTag("quick_adhkar"),
                    onClick = { onNavigateTab(AppTab.ADHKAR) }
                )
            }
        }

        // Continue Reading Quran Card
        item {
            MihrabCard(
                highlighted = true,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lastRead != null) "واصل القراءة" else "ابدأ رحلة التلاوة",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldImperial
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = lastRead?.surahName ?: "سُورَةُ ٱلْفَاتِحَةِ",
                            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = AmiriFontFamily),
                            color = IvoryLight
                        )
                        Text(
                            text = if (lastRead != null) {
                                "آخر موضع: الآية ${lastRead.ayahNumber}"
                            } else {
                                "تصفح سور القرآن الكريم مع التلاوة الصوتية"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentMuted
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    GoldPrimaryButton(
                        text = "قراءة",
                        onClick = {
                            if (lastRead != null) {
                                onContinueReading(lastRead.surahNumber, lastRead.ayahNumber)
                            } else {
                                onContinueReading(1, 1)
                            }
                        },
                        modifier = Modifier.testTag("continue_reading_button")
                    )
                }
            }
        }

        // Today's Prayer Checklist
        item {
            SectionHeader(
                title = "صلوات اليوم ($completedCount/5)",
                actionLabel = "التفاصيل",
                onActionClick = { onNavigateTab(AppTab.PRAYER) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            MihrabCard(modifier = Modifier.fillMaxWidth()) {
                LinearProgressIndicator(
                    progress = { completedCount / 5f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = GoldImperial,
                    trackColor = EmeraldGlow.copy(alpha = 0.45f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                PrayerName.obligatoryPrayers.forEachIndexed { idx, prayer ->
                    val item = prayerTimes.times.firstOrNull { it.prayer == prayer }
                    val done = todayLogs[prayer.id] == true
                    val isNext = item?.isNext == true
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isNext) GoldMist else Color.Transparent)
                            .clickable { onTogglePrayer(prayer) }
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = if (done) "تمت الصلاة" else "تحديد كمؤداة",
                                tint = if (done) SuccessJade else if (isNext) GoldLuminous else SageMuted,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = prayer.arabicName,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isNext) GoldLuminous else IvoryLight
                            )
                        }
                        Text(
                            text = item?.formatted12h ?: "--:--",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isNext) GoldLuminous else ParchmentMuted
                        )
                    }
                    if (idx < PrayerName.obligatoryPrayers.lastIndex) {
                        GoldOrnamentDivider(
                            color = GoldBorderSubtle.copy(alpha = 0.35f),
                            diamondSize = 5.dp,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }
            }
        }

        // Daily Reflection Quote Card
        item {
            val dailyVerse = com.example.data.model.DailyVerses.verseForDate(nowMillis, prefs.timeZoneId)
            MihrabCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "آية اليوم",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldImperial
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = dailyVerse.text,
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = AmiriFontFamily),
                    color = IvoryLight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dailyVerse.reference,
                    style = MaterialTheme.typography.bodySmall,
                    color = SageMuted
                )
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(BorderStroke(1.dp, GoldBorderSubtle), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = EmeraldChamber.copy(alpha = 0.9f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(EmeraldCanopy),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = GoldLuminous,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = IvoryLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
