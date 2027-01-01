package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CityInfo
import com.example.data.model.PresetCities
import com.example.data.model.QuranReciter
import com.example.data.model.UserPreferences
import com.example.ui.components.GoldOrnamentDivider
import com.example.ui.components.MihrabCard
import com.example.ui.theme.EmeraldAbyss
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
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerSheet(
    currentCityId: String,
    onSelectCity: (CityInfo) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) PresetCities.all
        else PresetCities.all.filter {
            it.arabicName.contains(query.trim(), ignoreCase = true) ||
                it.countryArabic.contains(query.trim(), ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = EmeraldNight,
        contentColor = IvoryLight
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "اختر مدينتك",
                style = MaterialTheme.typography.headlineMedium,
                color = GoldLuminous
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث باسم المدينة أو الدولة...", color = SageMuted) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = GoldImperial
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldImperial,
                    unfocusedBorderColor = GoldBorderSubtle,
                    focusedContainerColor = EmeraldChamber,
                    unfocusedContainerColor = EmeraldAbyss,
                    focusedTextColor = IvoryLight,
                    unfocusedTextColor = IvoryLight,
                    cursorColor = GoldLuminous
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { city ->
                    val selected = city.id == currentCityId
                    Surface(
                        onClick = {
                            onSelectCity(city)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) GoldMist else EmeraldChamber,
                        border = BorderStroke(1.dp, if (selected) GoldImperial else GoldBorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = if (selected) GoldLuminous else GoldImperial,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = city.arabicName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (selected) GoldLuminous else IvoryLight
                                    )
                                    Text(
                                        text = city.countryArabic,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SageMuted
                                    )
                                }
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = GoldLuminous,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    prefs: UserPreferences,
    onFontSizeChange: (Float) -> Unit,
    onSelectReciter: (QuranReciter) -> Unit,
    onOpenCityPicker: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = EmeraldNight,
        contentColor = IvoryLight
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "إعدادات مِحراب النور",
                style = MaterialTheme.typography.headlineMedium,
                color = GoldLuminous
            )

            // City Row
            MihrabCard(
                onClick = {
                    onDismiss()
                    onOpenCityPicker()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("المدينة الحالية", style = MaterialTheme.typography.labelMedium, color = GoldImperial)
                        Text(prefs.cityName, style = MaterialTheme.typography.titleMedium, color = IvoryLight)
                    }
                    Text("تغيير", style = MaterialTheme.typography.labelLarge, color = GoldLuminous)
                }
            }

            // Quran Font Size
            MihrabCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("حجم خط القرآن الكريم", style = MaterialTheme.typography.titleSmall, color = GoldLuminous)
                    Text("${prefs.quranFontSizeSp.roundToInt()} sp", style = MaterialTheme.typography.labelMedium, color = IvoryLight)
                }
                Slider(
                    value = prefs.quranFontSizeSp,
                    onValueChange = onFontSizeChange,
                    valueRange = 18f..38f,
                    colors = SliderDefaults.colors(
                        thumbColor = GoldLuminous,
                        activeTrackColor = GoldImperial,
                        inactiveTrackColor = EmeraldGlow
                    )
                )
            }

            // Reciter selection
            MihrabCard(modifier = Modifier.fillMaxWidth()) {
                Text("القارئ المفضل", style = MaterialTheme.typography.titleSmall, color = GoldLuminous)
                Spacer(modifier = Modifier.height(8.dp))
                QuranReciter.entries.forEachIndexed { idx, reciter ->
                    val selected = reciter == prefs.selectedReciter
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) GoldMist else Color.Transparent)
                            .clickable { onSelectReciter(reciter) }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = reciter.arabicName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selected) GoldLuminous else IvoryLight
                        )
                        Icon(
                            imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (selected) GoldLuminous else SageMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    if (idx < QuranReciter.entries.lastIndex) {
                        GoldOrnamentDivider(color = GoldBorderSubtle.copy(alpha = 0.25f), diamondSize = 4.dp)
                    }
                }
            }

            // Transparent Storage Info Card
            MihrabCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = GoldImperial,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "حالة قاعدة البيانات المحلية",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldLuminous
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "يتم حفظ العلامات المرجعية وآخر موضع قراءة وسجل الصلوات والتسبيح محليًا على الجهاز بأمان عبر Room Database. لم يتم ربط خادم PostgreSQL خارجي لأن رابط الخادم وبيانات الاستضافة غير متوفرة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentMuted
                        )
                    }
                }
            }
        }
    }
}
