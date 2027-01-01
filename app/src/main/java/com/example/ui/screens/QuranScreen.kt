package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.ui.components.EmeraldOutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.data.local.BookmarkEntity
import com.example.data.model.LastReadState
import com.example.data.model.LoadState
import com.example.data.model.QuranAyah
import com.example.data.model.QuranReciter
import com.example.data.model.QuranSurahSummary
import com.example.ui.components.GoldOrnamentDivider
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.MihrabCard
import com.example.ui.components.OrnateNumberBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CrimsonSoft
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

@Composable
fun QuranScreen(
    surahs: List<QuranSurahSummary>,
    surahIndexState: LoadState<Unit>,
    selectedSurah: QuranSurahSummary?,
    ayahsState: LoadState<List<QuranAyah>>,
    bookmarks: List<BookmarkEntity>,
    lastRead: LastReadState?,
    highlightAyah: Int?,
    fontSizeSp: Float,
    selectedReciter: QuranReciter,
    audioState: AudioPlaybackState,
    audioLoading: Boolean,
    audioFetchError: String?,
    onRetryIndex: () -> Unit,
    onOpenSurah: (QuranSurahSummary, Int?) -> Unit,
    onOpenSurahByNumber: (Int, Int?) -> Unit,
    onCloseReader: () -> Unit,
    onMarkLastRead: (QuranSurahSummary, Int) -> Unit,
    onToggleBookmark: (QuranSurahSummary, QuranAyah) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onSelectReciter: (QuranReciter) -> Unit,
    onPlayAyah: (Int, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onStopAudio: () -> Unit,
    onClearAudioError: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (selectedSurah != null) {
        BackHandler(onBack = onCloseReader)
        QuranReaderView(
            surah = selectedSurah,
            ayahsState = ayahsState,
            bookmarks = bookmarks,
            highlightAyah = highlightAyah,
            fontSizeSp = fontSizeSp,
            selectedReciter = selectedReciter,
            audioState = audioState,
            audioLoading = audioLoading,
            audioFetchError = audioFetchError,
            onBack = onCloseReader,
            onRetry = { onOpenSurah(selectedSurah, highlightAyah) },
            onMarkLastRead = { ayahNum -> onMarkLastRead(selectedSurah, ayahNum) },
            onToggleBookmark = { ayah -> onToggleBookmark(selectedSurah, ayah) },
            onFontSizeChange = onFontSizeChange,
            onSelectReciter = onSelectReciter,
            onPlayAyah = { ayahNum -> onPlayAyah(selectedSurah.number, ayahNum) },
            onOpenSurahByNumber = { num -> onOpenSurahByNumber(num, 1) },
            onTogglePlayPause = onTogglePlayPause,
            onStopAudio = onStopAudio,
            onClearAudioError = onClearAudioError,
            modifier = modifier
        )
    } else {
        QuranIndexView(
            surahs = surahs,
            surahIndexState = surahIndexState,
            bookmarks = bookmarks,
            lastRead = lastRead,
            onRetryIndex = onRetryIndex,
            onOpenSurah = { s -> onOpenSurah(s, null) },
            onOpenSurahByNumber = onOpenSurahByNumber,
            onRemoveBookmark = onRemoveBookmark,
            modifier = modifier
        )
    }
}

@Composable
private fun QuranIndexView(
    surahs: List<QuranSurahSummary>,
    surahIndexState: LoadState<Unit>,
    bookmarks: List<BookmarkEntity>,
    lastRead: LastReadState?,
    onRetryIndex: () -> Unit,
    onOpenSurah: (QuranSurahSummary) -> Unit,
    onOpenSurahByNumber: (Int, Int?) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var subTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Surahs, 1 = Bookmarks

    val filteredSurahs = remember(surahs, searchQuery) {
        if (searchQuery.isBlank()) surahs
        else surahs.filter {
            it.name.contains(searchQuery.trim(), ignoreCase = true) ||
                it.englishName.contains(searchQuery.trim(), ignoreCase = true) ||
                it.number.toString() == searchQuery.trim()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("quran_index_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Manuscript Banner
        item {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_quran_banner)
            } else null
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, GoldImperial.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_quran_banner,
                    contentDescription = stringResource(R.string.cd_quran_banner),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7.5f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(EmeraldAbyss.copy(alpha = 0.52f))
                )
                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "القرآن الكريم",
                        style = MaterialTheme.typography.displayMedium.copy(fontFamily = AmiriFontFamily),
                        color = GoldLuminous
                    )
                    Text(
                        text = "الرسم العثماني • تلاوة صوتية • علامات مرجعية",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryLight
                    )
                }
            }
        }

        // Last Read card
        if (lastRead != null) {
            item {
                MihrabCard(
                    highlighted = true,
                    onClick = { onOpenSurahByNumber(lastRead.surahNumber, lastRead.ayahNumber) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "آخر موضع قراءة",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldImperial
                            )
                            Text(
                                text = "${lastRead.surahName} • الآية ${lastRead.ayahNumber}",
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily),
                                color = IvoryLight
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GoldImperial
                        ) {
                            Text(
                                text = "متابعة",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldAbyss,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Segmented toggle: Surahs vs Bookmarks
        item {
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
                    label = "السور (114)",
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    modifier = Modifier.weight(1f).testTag("tab_surahs")
                )
                SegmentedTabButton(
                    label = "العلامات (${bookmarks.size})",
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    modifier = Modifier.weight(1f).testTag("tab_bookmarks")
                )
            }
        }

        if (subTab == 0) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            "ابحث باسم السورة أو رقمها...",
                            color = SageMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = GoldImperial
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldImperial,
                        unfocusedBorderColor = GoldBorderSubtle,
                        focusedContainerColor = EmeraldChamber,
                        unfocusedContainerColor = EmeraldNight,
                        focusedTextColor = IvoryLight,
                        unfocusedTextColor = IvoryLight,
                        cursorColor = GoldLuminous
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_search_input")
                )
            }

            when {
                surahIndexState is LoadState.Loading && surahs.isEmpty() -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = GoldImperial)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "جارٍ تحميل فهرس السور من المصحف الشريف...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ParchmentMuted
                                )
                            }
                        }
                    }
                }
                surahIndexState is LoadState.Error && surahs.isEmpty() -> {
                    item {
                        MihrabCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = surahIndexState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CrimsonSoft,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                GoldPrimaryButton(
                                    text = "إعادة المحاولة",
                                    icon = Icons.Rounded.Refresh,
                                    onClick = onRetryIndex
                                )
                            }
                        }
                    }
                }
                else -> {
                    items(filteredSurahs, key = { it.number }) { surah ->
                        MihrabCard(
                            onClick = { onOpenSurah(surah) },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("surah_item_${surah.number}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OrnateNumberBadge(numberText = surah.number.toString())
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = surah.name,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 21.sp
                                        ),
                                        color = IvoryLight
                                    )
                                    val typeLabel = if (surah.revelationType == "Meccan") "مكية" else "مدنية"
                                    Text(
                                        text = "$typeLabel • ${surah.numberOfAyahs} آية",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SageMuted
                                    )
                                }
                                Text(
                                    text = surah.englishName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldImperial.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        } else {
            if (bookmarks.isEmpty()) {
                item {
                    MihrabCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                tint = GoldImperial,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "لا توجد علامات مرجعية محفوظة بعد",
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryLight
                            )
                            Text(
                                text = "اضغط على أيقونة العلامة بجانب أي آية لحفظ موضعك والعودة إليه.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SageMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(bookmarks, key = { it.id }) { bm ->
                    MihrabCard(
                        onClick = { onOpenSurahByNumber(bm.surahNumber, bm.ayahNumber) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${bm.surahName} • الآية ${bm.ayahNumber}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GoldLuminous
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = bm.ayahSnippet,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AmiriFontFamily),
                                    color = IvoryLight,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onRemoveBookmark(bm.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "حذف العلامة",
                                    tint = CrimsonSoft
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
private fun QuranReaderView(
    surah: QuranSurahSummary,
    ayahsState: LoadState<List<QuranAyah>>,
    bookmarks: List<BookmarkEntity>,
    highlightAyah: Int?,
    fontSizeSp: Float,
    selectedReciter: QuranReciter,
    audioState: AudioPlaybackState,
    audioLoading: Boolean,
    audioFetchError: String?,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onMarkLastRead: (Int) -> Unit,
    onToggleBookmark: (QuranAyah) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onSelectReciter: (QuranReciter) -> Unit,
    onPlayAyah: (Int) -> Unit,
    onOpenSurahByNumber: (Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onStopAudio: () -> Unit,
    onClearAudioError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    var showReciterMenu by remember { mutableStateOf(false) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var jumpInput by remember { mutableStateOf("") }

    if (showJumpDialog) {
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            containerColor = EmeraldChamber,
            titleContentColor = GoldLuminous,
            textContentColor = IvoryLight,
            title = { Text("الانتقال إلى آية") },
            text = {
                OutlinedTextField(
                    value = jumpInput,
                    onValueChange = { if (it.all { ch -> ch.isDigit() }) jumpInput = it },
                    placeholder = { Text("أدخل رقم الآية (1 - ${surah.numberOfAyahs})", color = SageMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldImperial,
                        unfocusedBorderColor = GoldBorderSubtle,
                        focusedTextColor = IvoryLight,
                        unfocusedTextColor = IvoryLight,
                        cursorColor = GoldLuminous
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val target = jumpInput.toIntOrNull()?.coerceIn(1, surah.numberOfAyahs)
                        if (target != null) {
                            onMarkLastRead(target)
                        }
                        showJumpDialog = false
                        jumpInput = ""
                    }
                ) {
                    Text("انتقال", color = GoldLuminous, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) {
                    Text("إلغاء", color = ParchmentMuted)
                }
            }
        )
    }

    LaunchedEffect(ayahsState, highlightAyah) {
        if (ayahsState is LoadState.Success && highlightAyah != null && highlightAyah > 1) {
            listState.scrollToItem(highlightAyah.coerceAtMost(ayahsState.data.size))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("quran_reader_screen")
    ) {
        // Reader Top Toolbar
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
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("reader_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = GoldLuminous
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = surah.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily),
                        color = GoldLuminous,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${surah.numberOfAyahs} آية • ${selectedReciter.arabicName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SageMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { onFontSizeChange(fontSizeSp - 2f) },
                    modifier = Modifier.testTag("font_decrease_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = stringResource(R.string.cd_font_decrease),
                        tint = IvoryLight
                    )
                }
                IconButton(
                    onClick = { onFontSizeChange(fontSizeSp + 2f) },
                    modifier = Modifier.testTag("font_increase_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.cd_font_increase),
                        tint = IvoryLight
                    )
                }
                Box {
                    IconButton(onClick = { showReciterMenu = true }) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = "اختيار القارئ",
                            tint = GoldImperial
                        )
                    }
                    DropdownMenu(
                        expanded = showReciterMenu,
                        onDismissRequest = { showReciterMenu = false },
                        containerColor = EmeraldChamber
                    ) {
                        QuranReciter.entries.forEach { reciter ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = reciter.arabicName,
                                        color = if (reciter == selectedReciter) GoldLuminous else IvoryLight
                                    )
                                },
                                onClick = {
                                    showReciterMenu = false
                                    onSelectReciter(reciter)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Audio error banner if present
        val combinedAudioError = audioFetchError ?: audioState.errorMessage
        if (combinedAudioError != null) {
            Surface(
                color = EmeraldChamber,
                border = BorderStroke(1.dp, CrimsonSoft.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = combinedAudioError,
                        style = MaterialTheme.typography.bodySmall,
                        color = CrimsonSoft,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = onClearAudioError,
                        color = Color.Transparent
                    ) {
                        Text(
                            text = "إغلاق",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldLuminous,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        when (ayahsState) {
            is LoadState.Loading, LoadState.Idle -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = GoldImperial)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "جارٍ تحميل آيات ${surah.name}...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ParchmentMuted
                        )
                    }
                }
            }
            is LoadState.Error -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    MihrabCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = ayahsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CrimsonSoft,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            GoldPrimaryButton(
                                text = "إعادة المحاولة",
                                icon = Icons.Rounded.Refresh,
                                onClick = onRetry
                            )
                        }
                    }
                }
            }
            is LoadState.Success -> {
                val ayahs = ayahsState.data
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Bismillah Header (except Surah At-Tawbah #9)
                    if (surah.number != 9) {
                        item {
                            MihrabCard(
                                highlighted = true,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 26.sp
                                    ),
                                    color = GoldLuminous,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                GoldOrnamentDivider()
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    GoldPrimaryButton(
                                        text = "تشغيل السورة",
                                        icon = Icons.Rounded.PlayArrow,
                                        onClick = { onPlayAyah(1) },
                                        modifier = Modifier.weight(1f).testTag("play_surah_button")
                                    )
                                    EmeraldOutlinedButton(
                                        text = "انتقال لآية",
                                        icon = Icons.Rounded.Search,
                                        onClick = { showJumpDialog = true },
                                        modifier = Modifier.weight(1f).testTag("jump_ayah_button")
                                    )
                                }
                            }
                        }
                    }

                    items(ayahs, key = { it.numberInSurah }) { ayah ->
                        val isBookmarked = bookmarks.any {
                            it.id == "${surah.number}:${ayah.numberInSurah}"
                        }
                        val isActiveAudio = audioState.surahNumber == surah.number &&
                            audioState.ayahNumber == ayah.numberInSurah
                        val isHighlighted = highlightAyah == ayah.numberInSurah || isActiveAudio
                        val displayText = if (surah.number != 1 && surah.number != 9 && ayah.numberInSurah == 1) {
                            cleanLeadingBismillah(ayah.text)
                        } else {
                            ayah.text
                        }

                        MihrabCard(
                            highlighted = isHighlighted,
                            onClick = { onMarkLastRead(ayah.numberInSurah) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = displayText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = fontSizeSp.sp,
                                    lineHeight = (fontSizeSp * 1.95f).sp
                                ),
                                color = IvoryLight,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            GoldOrnamentDivider(color = GoldBorderSubtle.copy(alpha = 0.35f), diamondSize = 5.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OrnateNumberBadge(numberText = ayah.numberInSurah.toString(), size = 34.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "جزء ${ayah.juz} • ص ${ayah.page}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SageMuted
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            if (isActiveAudio && (audioState.isPlaying || audioState.isBuffering)) {
                                                onTogglePlayPause()
                                            } else {
                                                onPlayAyah(ayah.numberInSurah)
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isActiveAudio && audioState.isPlaying) {
                                                Icons.Rounded.Pause
                                            } else {
                                                Icons.Rounded.PlayArrow
                                            },
                                            contentDescription = if (isActiveAudio && audioState.isPlaying) {
                                                stringResource(R.string.cd_pause_audio)
                                            } else {
                                                stringResource(R.string.cd_play_audio)
                                            },
                                            tint = if (isActiveAudio) GoldLuminous else GoldImperial
                                        )
                                    }
                                    IconButton(
                                        onClick = { onToggleBookmark(ayah) }
                                    ) {
                                        Icon(
                                            imageVector = if (isBookmarked) {
                                                Icons.Rounded.Bookmark
                                            } else {
                                                Icons.Rounded.BookmarkBorder
                                            },
                                            contentDescription = stringResource(R.string.cd_bookmark),
                                            tint = if (isBookmarked) GoldLuminous else ParchmentMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Previous / Next Surah Navigation Footer
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (surah.number > 1) {
                                EmeraldOutlinedButton(
                                    text = "السورة السابقة",
                                    onClick = { onOpenSurahByNumber(surah.number - 1) },
                                    modifier = Modifier.weight(1f).testTag("prev_surah_button")
                                )
                            }
                            if (surah.number < 114) {
                                GoldPrimaryButton(
                                    text = "السورة التالية",
                                    onClick = { onOpenSurahByNumber(surah.number + 1) },
                                    modifier = Modifier.weight(1f).testTag("next_surah_button")
                                )
                            }
                        }
                    }
                }
            }
        }

        // Persistent Inline Audio Control Bar when playing or loading
        if (audioLoading || audioState.surahNumber != null) {
            Surface(
                color = EmeraldCanopy,
                border = BorderStroke(1.dp, GoldImperial.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (audioLoading || audioState.isBuffering) {
                            CircularProgressIndicator(
                                color = GoldLuminous,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Column {
                            Text(
                                text = when {
                                    audioLoading || audioState.isBuffering -> "جارٍ تحميل التلاوة..."
                                    audioState.isPlaying -> "جارٍ تلاوة الآية ${audioState.ayahNumber ?: 1}"
                                    else -> "متوقف مؤقتًا • الآية ${audioState.ayahNumber ?: 1}"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = GoldLuminous
                            )
                            Text(
                                text = selectedReciter.arabicName,
                                style = MaterialTheme.typography.labelSmall,
                                color = IvoryLight.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onTogglePlayPause) {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.cd_play_audio),
                                tint = GoldLuminous
                            )
                        }
                        IconButton(onClick = onStopAudio) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = stringResource(R.string.cd_stop_audio),
                                tint = IvoryLight
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SegmentedTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(11.dp),
        color = if (selected) GoldImperial else Color.Transparent,
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) EmeraldAbyss else ParchmentMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun cleanLeadingBismillah(raw: String): String {
    val prefixes = listOf(
        "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ",
        "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَـٰنِ ٱلرَّحِیمِ ",
        "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ "
    )
    for (p in prefixes) {
        if (raw.startsWith(p) && raw.length > p.length + 2) {
            return raw.removePrefix(p).trimStart()
        }
    }
    return raw
}
