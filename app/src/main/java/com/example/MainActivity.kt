package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.AppTab
import com.example.ui.components.IslamicPatternBackground
import com.example.ui.screens.AdhkarTasbihScreen
import com.example.ui.screens.CityPickerSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldAbyss
import com.example.ui.theme.EmeraldCanopy
import com.example.ui.theme.EmeraldChamber
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldImperial
import com.example.ui.theme.GoldLuminous
import com.example.ui.theme.IvoryLight
import com.example.ui.theme.MihrabAlNoorTheme
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.SageMuted
import com.example.ui.viewmodel.MihrabViewModel
import kotlinx.coroutines.delay

private data class NavItemSpec(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavItemSpec(AppTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    NavItemSpec(AppTab.QURAN, R.string.nav_quran, Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    NavItemSpec(AppTab.PRAYER, R.string.nav_prayer, Icons.Rounded.AccessTimeFilled, Icons.Outlined.AccessTime),
    NavItemSpec(AppTab.QIBLA, R.string.nav_qibla, Icons.Rounded.Explore, Icons.Outlined.Explore),
    NavItemSpec(AppTab.ADHKAR, R.string.nav_adhkar, Icons.Rounded.Spa, Icons.Outlined.Spa)
)

class MainActivity : ComponentActivity() {
    private val viewModel: MihrabViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MihrabAlNoorTheme {
                    MihrabRootApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun MihrabRootApp(viewModel: MihrabViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val prayerTimes by viewModel.prayerTimes.collectAsStateWithLifecycle()
    val todayPrayerLogs by viewModel.todayPrayerLogs.collectAsStateWithLifecycle()
    val weeklySummary by viewModel.weeklyPrayerSummary.collectAsStateWithLifecycle()
    val lastRead by viewModel.lastRead.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val surahIndexState by viewModel.surahIndexState.collectAsStateWithLifecycle()
    val selectedSurah by viewModel.selectedSurah.collectAsStateWithLifecycle()
    val surahAyahsState by viewModel.surahAyahsState.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val highlightAyah by viewModel.highlightAyahNumber.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val audioLoading by viewModel.audioLoading.collectAsStateWithLifecycle()
    val audioFetchError by viewModel.audioFetchError.collectAsStateWithLifecycle()
    val qiblaInfo by viewModel.qiblaInfo.collectAsStateWithLifecycle()
    val compassReading by viewModel.compassReading.collectAsStateWithLifecycle()
    val gpsLoading by viewModel.gpsLoading.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBannerMessage.collectAsStateWithLifecycle()
    val selectedDhikrCategory by viewModel.selectedDhikrCategoryId.collectAsStateWithLifecycle()
    val dhikrProgress by viewModel.todayDhikrProgress.collectAsStateWithLifecycle()
    val tasbihCounters by viewModel.tasbihCounters.collectAsStateWithLifecycle()

    var showSplash by rememberSaveable { mutableStateOf(true) }
    var showCitySheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        delay(1100L)
        showSplash = false
    }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    // Return to Home tab on back press when on another primary tab without an open reader
    BackHandler(enabled = currentTab != AppTab.HOME && selectedSurah == null && selectedDhikrCategory == null) {
        viewModel.selectTab(AppTab.HOME)
    }

    if (showCitySheet) {
        CityPickerSheet(
            currentCityId = prefs.cityId,
            onSelectCity = { viewModel.selectCity(it) },
            onDismiss = { showCitySheet = false }
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            prefs = prefs,
            onFontSizeChange = { viewModel.updateFontSize(it) },
            onSelectReciter = { viewModel.selectReciter(it) },
            onOpenCityPicker = { showCitySheet = true },
            onDismiss = { showSettingsSheet = false }
        )
    }

    IslamicPatternBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = EmeraldChamber,
                            contentColor = IvoryLight,
                            actionColor = GoldLuminous,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .border(BorderStroke(1.dp, GoldBorderSubtle), RoundedCornerShape(14.dp))
                        )
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        Surface(
                            color = EmeraldNight.copy(alpha = 0.97f),
                            border = BorderStroke(1.dp, GoldBorderSubtle.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            NavigationBar(
                                containerColor = Color.Transparent,
                                contentColor = IvoryLight,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                navItems.forEach { item ->
                                    val selected = currentTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = stringResource(item.labelRes)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(item.labelRes),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = EmeraldAbyss,
                                            selectedTextColor = GoldLuminous,
                                            indicatorColor = GoldImperial,
                                            unselectedIconColor = SageMuted,
                                            unselectedTextColor = SageMuted
                                        ),
                                        modifier = Modifier.testTag("nav_${item.tab.route}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = EmeraldNight.copy(alpha = 0.95f),
                            contentColor = IvoryLight,
                            modifier = Modifier
                                .fillMaxHeight()
                                .border(BorderStroke(1.dp, GoldBorderSubtle.copy(alpha = 0.4f)))
                        ) {
                            Spacer(modifier = Modifier.height(16.dp))
                            navItems.forEach { item ->
                                val selected = currentTab == item.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(item.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = EmeraldAbyss,
                                        selectedTextColor = GoldLuminous,
                                        indicatorColor = GoldImperial,
                                        unselectedIconColor = SageMuted,
                                        unselectedTextColor = SageMuted
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth()
                            .widthIn(max = 720.dp)

                        when (currentTab) {
                            AppTab.HOME -> HomeScreen(
                                prefs = prefs,
                                prayerTimes = prayerTimes,
                                todayLogs = todayPrayerLogs,
                                lastRead = lastRead,
                                nowMillis = nowMillis,
                                onNavigateTab = { viewModel.selectTab(it) },
                                onContinueReading = { s, a -> viewModel.openSurahByNumber(s, a) },
                                onTogglePrayer = { viewModel.togglePrayerCompleted(it) },
                                onOpenSettings = { showSettingsSheet = true },
                                modifier = contentModifier
                            )

                            AppTab.QURAN -> QuranScreen(
                                surahs = surahs,
                                surahIndexState = surahIndexState,
                                selectedSurah = selectedSurah,
                                ayahsState = surahAyahsState,
                                bookmarks = bookmarks,
                                lastRead = lastRead,
                                highlightAyah = highlightAyah,
                                fontSizeSp = prefs.quranFontSizeSp,
                                selectedReciter = prefs.selectedReciter,
                                audioState = audioState,
                                audioLoading = audioLoading,
                                audioFetchError = audioFetchError,
                                onRetryIndex = { viewModel.loadSurahIndex() },
                                onOpenSurah = { s, a -> viewModel.openSurah(s, a) },
                                onOpenSurahByNumber = { s, a -> viewModel.openSurahByNumber(s, a) },
                                onCloseReader = { viewModel.closeSurahReader() },
                                onMarkLastRead = { s, a -> viewModel.markLastRead(s, a) },
                                onToggleBookmark = { s, a -> viewModel.toggleBookmark(s, a) },
                                onRemoveBookmark = { viewModel.removeBookmark(it) },
                                onFontSizeChange = { viewModel.updateFontSize(it) },
                                onSelectReciter = { viewModel.selectReciter(it) },
                                onPlayAyah = { s, a -> viewModel.playAyah(s, a) },
                                onTogglePlayPause = { viewModel.toggleAudioPlayPause() },
                                onStopAudio = { viewModel.stopAudio() },
                                onClearAudioError = { viewModel.clearAudioError() },
                                modifier = contentModifier
                            )

                            AppTab.PRAYER -> PrayerScreen(
                                prefs = prefs,
                                prayerTimes = prayerTimes,
                                todayLogs = todayPrayerLogs,
                                weeklySummary = weeklySummary,
                                nowMillis = nowMillis,
                                gpsLoading = gpsLoading,
                                onRequestGps = { viewModel.fetchAndSaveGpsLocation() },
                                onOpenCityPicker = { showCitySheet = true },
                                onTogglePrayerCompleted = { viewModel.togglePrayerCompleted(it) },
                                onSetMethod = { viewModel.setCalculationMethod(it) },
                                onSetMadhab = { viewModel.setAsrMadhab(it) },
                                onSetAdhanEnabled = { viewModel.setAdhanEnabled(it) },
                                onTogglePrayerNotification = { viewModel.togglePrayerNotification(it) },
                                modifier = contentModifier
                            )

                            AppTab.QIBLA -> QiblaScreen(
                                prefs = prefs,
                                qiblaInfo = qiblaInfo,
                                compassReading = compassReading,
                                onStartSensor = { viewModel.startQiblaSensor() },
                                onStopSensor = { viewModel.stopQiblaSensor() },
                                onRequestGps = { viewModel.fetchAndSaveGpsLocation() },
                                onOpenCityPicker = { showCitySheet = true },
                                modifier = contentModifier
                            )

                            AppTab.ADHKAR -> AdhkarTasbihScreen(
                                prefs = prefs,
                                selectedCategoryId = selectedDhikrCategory,
                                dhikrProgress = dhikrProgress,
                                tasbihCounters = tasbihCounters,
                                onOpenCategory = { viewModel.openDhikrCategory(it) },
                                onCloseCategory = { viewModel.closeDhikrCategory() },
                                onIncrementDhikr = { id, target -> viewModel.incrementDhikr(id, target) },
                                onResetCategory = { viewModel.resetDhikrCategory(it) },
                                onSelectTasbihPreset = { id, t -> viewModel.selectTasbihPreset(id, t) },
                                onSetTasbihTarget = { viewModel.setTasbihTarget(it) },
                                onIncrementTasbih = { viewModel.incrementTasbih(it) },
                                onResetTasbih = { viewModel.resetTasbihCurrent(it) },
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }

        // Elegant Emerald & Gold Splash Screen Overlay
        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(EmeraldAbyss)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.Center
            ) {
                val logoPreview = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.ic_mihrab_icon)
                } else null
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AsyncImage(
                        model = R.drawable.ic_mihrab_icon,
                        contentDescription = stringResource(R.string.cd_app_logo),
                        placeholder = logoPreview,
                        error = logoPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .border(BorderStroke(2.dp, GoldImperial), CircleShape)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displayLarge.copy(fontFamily = AmiriFontFamily),
                        color = GoldLuminous
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "القرآن • مواقيت الصلاة • القبلة • الأذكار",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParchmentMuted
                    )
                }
            }
        }
    }
}
