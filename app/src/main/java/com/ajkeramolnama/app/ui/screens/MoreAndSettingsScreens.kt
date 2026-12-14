package com.ajkeramolnama.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ajkeramolnama.app.data.local.AppUserPrefs
import com.ajkeramolnama.app.data.local.DailyAmalEntity
import com.ajkeramolnama.app.data.local.VerifiedIslamicData
import com.ajkeramolnama.app.data.model.AppLanguage
import com.ajkeramolnama.app.data.model.CityPreset
import com.ajkeramolnama.app.data.model.PrayerKey
import com.ajkeramolnama.app.data.model.RemoteUserProfile
import com.ajkeramolnama.app.ui.navigation.Routes
import com.ajkeramolnama.app.ui.theme.AmolJewelTheme
import com.ajkeramolnama.app.ui.theme.GoldBright
import com.ajkeramolnama.app.ui.theme.JewelIconMedallion
import com.ajkeramolnama.app.ui.theme.PremiumHeaderBox
import com.ajkeramolnama.app.ui.theme.PremiumJewelCard
import com.ajkeramolnama.app.ui.theme.PurpleDeep
import com.ajkeramolnama.app.ui.theme.RoyalGreen
import com.ajkeramolnama.app.ui.theme.SkyBluePrimary
import com.ajkeramolnama.app.ui.theme.TurquoisePrimary
import com.ajkeramolnama.app.update.UpdateUiState
import com.ajkeramolnama.app.util.UiStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun MoreHubScreen(
    strings: UiStrings,
    todayAmal: DailyAmalEntity,
    onNavigate: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PremiumHeaderBox(
            gradientColors = listOf(PurpleDeep, RoyalGreen, TurquoisePrimary)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.tabMore,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "রমজান, আজান, আমল রিপোর্ট, হিজরি ক্যালেন্ডার ও সেটিংস",
                        color = GoldBright,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                JewelIconMedallion(
                    icon = Icons.Rounded.Apps,
                    theme = AmolJewelTheme.PURPLE,
                    size = 44.dp,
                    iconSize = 22.dp
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                MoreMenuCard(
                    title = strings.ramadanTitle,
                    subtitle = "পূর্ণ ৩০ দিনের সেহরি ও ইফতারের সময়সূচি ও রোজা ট্র্যাকার",
                    icon = Icons.Rounded.NightsStay,
                    theme = AmolJewelTheme.PURPLE,
                    onClick = { onNavigate(Routes.RAMADAN) }
                )
            }
            item {
                MoreMenuCard(
                    title = strings.azanAlarmTitle,
                    subtitle = "৫ ওয়াক্ত আজান অ্যালার্ম, টেস্ট প্লে এবং রিমাইন্ডার",
                    icon = Icons.Rounded.Alarm,
                    theme = AmolJewelTheme.SOFT_PINK,
                    onClick = { onNavigate(Routes.AZAN_ALARMS) }
                )
            }
            item {
                MoreMenuCard(
                    title = strings.amalTrackerTitle,
                    subtitle = "আজকের আমল স্কোর ${todayAmal.overallAmalPercentage}% · নামাজ ${todayAmal.completedFardCount}/5",
                    icon = Icons.Rounded.CheckCircle,
                    theme = AmolJewelTheme.EMERALD,
                    onClick = { onNavigate(Routes.AMAL_TRACKER) }
                )
            }
            item {
                MoreMenuCard(
                    title = strings.calendarReportsTitle,
                    subtitle = "হিজরি ক্যালেন্ডার, মাসিক চার্ট, তাহাজ্জুদ ও PDF শেয়ার",
                    icon = Icons.Rounded.CalendarMonth,
                    theme = AmolJewelTheme.SKY_BLUE,
                    onClick = { onNavigate(Routes.CALENDAR_REPORTS) }
                )
            }
            item {
                MoreMenuCard(
                    title = strings.adhkarTitle,
                    subtitle = "সকাল-সন্ধ্যার মাসনুন জিকির ও পাঠ কাউন্টার",
                    icon = Icons.Rounded.TouchApp,
                    theme = AmolJewelTheme.GOLDEN,
                    onClick = { onNavigate(Routes.ADHKAR) }
                )
            }
            item {
                MoreMenuCard(
                    title = strings.settingsTitle,
                    subtitle = "ভাষা (বাংলা/EN/AR), থিম, শহর, আসর, ফন্ট সাইজ, ব্যাকআপ",
                    icon = Icons.Rounded.Settings,
                    theme = AmolJewelTheme.TURQUOISE,
                    onClick = { onNavigate(Routes.SETTINGS) }
                )
            }
            item {
                MoreMenuCard(
                    title = strings.privacyPolicyTitle,
                    subtitle = "অফলাইন ডেটা সুরক্ষা ও অনুমতি সংক্রান্ত স্বচ্ছ নীতিমালা",
                    icon = Icons.Rounded.Shield,
                    theme = AmolJewelTheme.EMERALD,
                    onClick = { onNavigate(Routes.PRIVACY_POLICY) }
                )
            }
        }
    }
}

@Composable
private fun MoreMenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    theme: AmolJewelTheme,
    onClick: () -> Unit
) {
    PremiumJewelCard(
        theme = theme,
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            JewelIconMedallion(icon = icon, theme = theme, size = 48.dp, iconSize = 23.dp)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = theme.accentText())
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(
                shape = CircleShape,
                color = theme.tintedSurface()
            ) {
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = theme.accentText(),
                    modifier = Modifier.padding(6.dp)
                )
            }
        }
    }
}

@Composable
fun AmalTrackerScreen(
    strings: UiStrings,
    todayAmal: DailyAmalEntity,
    recentDays: List<DailyAmalEntity>,
    onTogglePrayer: (PrayerKey) -> Unit,
    onUpdateAmal: ((DailyAmalEntity) -> DailyAmalEntity) -> Unit,
    onBack: () -> Unit
) {
    var reportTab by remember { mutableIntStateOf(0) }

    FeatureScaffold(strings.amalTrackerTitle, onBack, theme = AmolJewelTheme.EMERALD) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            TabRow(
                selectedTabIndex = reportTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = AmolJewelTheme.EMERALD.accentText(),
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[reportTab]),
                        height = 3.dp,
                        color = AmolJewelTheme.EMERALD.gradientEnd
                    )
                }
            ) {
                Tab(selected = reportTab == 0, onClick = { reportTab = 0 }, text = { Text("দৈনিক", fontWeight = FontWeight.Bold) })
                Tab(selected = reportTab == 1, onClick = { reportTab = 1 }, text = { Text("সাপ্তাহিক", fontWeight = FontWeight.Bold) })
                Tab(selected = reportTab == 2, onClick = { reportTab = 2 }, text = { Text("মাসিক", fontWeight = FontWeight.Bold) })
            }

            when (reportTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                "পাঁচ ওয়াক্ত ফরজ নামাজ (${todayAmal.overallAmalPercentage}% সামগ্রিক)",
                                fontWeight = FontWeight.Bold,
                                color = AmolJewelTheme.EMERALD.accentText()
                            )
                        }
                        item {
                            PremiumJewelCard(theme = AmolJewelTheme.EMERALD, cornerRadius = 22.dp) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    AmalToggleRow(strings.fajr, todayAmal.fajr, AmolJewelTheme.SKY_BLUE) { onTogglePrayer(PrayerKey.FAJR) }
                                    AmalToggleRow(strings.dhuhr, todayAmal.dhuhr, AmolJewelTheme.GOLDEN) { onTogglePrayer(PrayerKey.DHUHR) }
                                    AmalToggleRow(strings.asr, todayAmal.asr, AmolJewelTheme.TURQUOISE) { onTogglePrayer(PrayerKey.ASR) }
                                    AmalToggleRow(strings.maghrib, todayAmal.maghrib, AmolJewelTheme.SOFT_PINK) { onTogglePrayer(PrayerKey.MAGHRIB) }
                                    AmalToggleRow(strings.isha, todayAmal.isha, AmolJewelTheme.PURPLE) { onTogglePrayer(PrayerKey.ISHA) }
                                }
                            }
                        }
                        item {
                            Text(
                                "নফল, রোজা ও দৈনিক আমল",
                                fontWeight = FontWeight.Bold,
                                color = AmolJewelTheme.PURPLE.accentText()
                            )
                        }
                        item {
                            PremiumJewelCard(theme = AmolJewelTheme.PURPLE, cornerRadius = 22.dp) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    AmalToggleRow(strings.tahajjud, todayAmal.tahajjud, AmolJewelTheme.PURPLE) { v -> onUpdateAmal { it.copy(tahajjud = v) } }
                                    AmalToggleRow("নফল রোজা / ফরজ সিয়াম", todayAmal.fasting, AmolJewelTheme.GOLDEN) { v -> onUpdateAmal { it.copy(fasting = v) } }
                                    AmalToggleRow("সকাল-সন্ধ্যার জিকির", todayAmal.morningEveningDhikr, AmolJewelTheme.TURQUOISE) { v -> onUpdateAmal { it.copy(morningEveningDhikr = v) } }
                                    AmalToggleRow("সদকা বা নেক কাজ", todayAmal.charityOrKindness, AmolJewelTheme.SOFT_PINK) { v -> onUpdateAmal { it.copy(charityOrKindness = v) } }
                                    AmalToggleRow("পিতা-মাতার খেদমত", todayAmal.parentsRespect, AmolJewelTheme.SKY_BLUE) { v -> onUpdateAmal { it.copy(parentsRespect = v) } }

                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("কুরআন পাঠ (পৃষ্ঠা)", fontWeight = FontWeight.SemiBold)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = { onUpdateAmal { it.copy(quranPages = (it.quranPages - 1).coerceAtLeast(0)) } }) {
                                                Icon(Icons.Rounded.Remove, contentDescription = null, tint = AmolJewelTheme.TURQUOISE.accentText())
                                            }
                                            Text("${todayAmal.quranPages}", fontWeight = FontWeight.ExtraBold, color = AmolJewelTheme.TURQUOISE.accentText())
                                            IconButton(onClick = { onUpdateAmal { it.copy(quranPages = it.quranPages + 1) } }) {
                                                Icon(Icons.Rounded.Add, contentDescription = null, tint = AmolJewelTheme.TURQUOISE.accentText())
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("নফল রাকাত", fontWeight = FontWeight.SemiBold)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = { onUpdateAmal { it.copy(naflPrayers = (it.naflPrayers - 2).coerceAtLeast(0)) } }) {
                                                Icon(Icons.Rounded.Remove, contentDescription = null, tint = AmolJewelTheme.PURPLE.accentText())
                                            }
                                            Text("${todayAmal.naflPrayers}", fontWeight = FontWeight.ExtraBold, color = AmolJewelTheme.PURPLE.accentText())
                                            IconButton(onClick = { onUpdateAmal { it.copy(naflPrayers = it.naflPrayers + 2) } }) {
                                                Icon(Icons.Rounded.Add, contentDescription = null, tint = AmolJewelTheme.PURPLE.accentText())
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1, 2 -> {
                    val slice = if (reportTab == 1) recentDays.take(7) else recentDays.take(30)
                    val totalPrayers = slice.sumOf { it.completedFardCount }
                    val maxPrayers = (slice.size * 5).coerceAtLeast(1)
                    val avgPct = (totalPrayers * 100) / maxPrayers
                    val totalQuran = slice.sumOf { it.quranPages }
                    val totalTasbih = slice.sumOf { it.tasbihCount }
                    val totalFasts = slice.count { it.fasting }
                    val totalTahajjud = slice.count { it.tahajjud }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            PremiumJewelCard(
                                theme = if (reportTab == 1) AmolJewelTheme.SKY_BLUE else AmolJewelTheme.PURPLE,
                                tinted = true,
                                cornerRadius = 22.dp
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (reportTab == 1) "৭ দিনের রিপোর্ট" else "৩০ দিনের রিপোর্ট",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp
                                    )
                                    Text("নামাজ সম্পন্ন: $totalPrayers / $maxPrayers ($avgPct%)", fontWeight = FontWeight.SemiBold)
                                    Text("কুরআন: $totalQuran পৃষ্ঠা · তাসবিহ: $totalTasbih")
                                    Text("রোজা: $totalFasts দিন · তাহাজ্জুদ: $totalTahajjud রাত")
                                }
                            }
                        }
                        items(slice, key = { it.dateKey }) { day ->
                            PremiumJewelCard(theme = AmolJewelTheme.EMERALD, cornerRadius = 18.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(day.dateKey, fontWeight = FontWeight.Bold)
                                        Text("কুরআন: ${day.quranPages} পৃষ্ঠা · তাসবিহ: ${day.tasbihCount}${if (day.fasting) " · রোজা ✓" else ""}", style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = AmolJewelTheme.EMERALD.tintedSurface()
                                    ) {
                                        Text(
                                            text = "${day.completedFardCount}/5 (${day.prayerPercentage}%)",
                                            fontWeight = FontWeight.ExtraBold,
                                            color = AmolJewelTheme.EMERALD.accentText(),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AmalToggleRow(
    label: String,
    checked: Boolean,
    theme: AmolJewelTheme,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (checked) theme.tintedSurface() else Color.Transparent)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 3.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = theme.gradientEnd)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal,
            color = if (checked) theme.accentText() else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun CalendarAndReportsScreen(
    strings: UiStrings,
    hijriDate: String,
    prefs: AppUserPrefs,
    recentDays: List<DailyAmalEntity>,
    onExportDailyPdf: () -> Unit,
    onExportMonthlyPdf: () -> Unit,
    onBack: () -> Unit
) {
    val gregorianToday = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date())
    val last7 = recentDays.take(7).reversed()
    val chartColors = listOf(
        AmolJewelTheme.SKY_BLUE.gradientEnd,
        AmolJewelTheme.TURQUOISE.gradientEnd,
        AmolJewelTheme.EMERALD.gradientEnd,
        AmolJewelTheme.PURPLE.gradientEnd,
        AmolJewelTheme.GOLDEN.gradientEnd,
        AmolJewelTheme.SOFT_PINK.gradientEnd,
        AmolJewelTheme.SKY_BLUE.gradientStart
    )

    FeatureScaffold(strings.calendarReportsTitle, onBack, theme = AmolJewelTheme.SKY_BLUE) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                PremiumJewelCard(theme = AmolJewelTheme.PURPLE, tinted = true, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(icon = Icons.Rounded.CalendarMonth, theme = AmolJewelTheme.PURPLE, size = 36.dp, iconSize = 18.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("আজকের তারিখ", fontWeight = FontWeight.Bold, color = AmolJewelTheme.PURPLE.accentText())
                        }
                        Text("গ্রেগরিয়ান: $gregorianToday", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "হিজরি: ${hijriDate.ifBlank { "GPS বা শহর থেকে আপডেট হবে" }}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                PremiumJewelCard(theme = AmolJewelTheme.SKY_BLUE, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(icon = Icons.Rounded.Assessment, theme = AmolJewelTheme.SKY_BLUE, size = 36.dp, iconSize = 18.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("নামাজ ও মাসিক অগ্রগতির চার্ট", fontWeight = FontWeight.Bold, color = AmolJewelTheme.SKY_BLUE.accentText())
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        if (last7.isEmpty()) {
                            Text("চার্ট দেখার জন্য আজকের নামাজ বা আমল চেকলিস্ট পূরণ করুন।")
                        } else {
                            Canvas(
                                modifier = Modifier.fillMaxWidth().height(150.dp)
                            ) {
                                val count = last7.size
                                val barWidth = (size.width / (count * 1.9f)).coerceAtMost(44f)
                                val spacing = size.width / count
                                last7.forEachIndexed { idx, day ->
                                    val ratio = day.prayerPercentage / 100f
                                    val barHeight = ((size.height - 20f) * ratio).coerceAtLeast(10f)
                                    val left = idx * spacing + (spacing - barWidth) / 2f
                                    val barColor = chartColors[idx % chartColors.size]
                                    drawRoundRect(
                                        color = barColor.copy(alpha = 0.16f),
                                        topLeft = Offset(left, 10f),
                                        size = Size(barWidth, size.height - 20f),
                                        cornerRadius = CornerRadius(14f, 14f)
                                    )
                                    drawRoundRect(
                                        color = barColor,
                                        topLeft = Offset(left, size.height - 10f - barHeight),
                                        size = Size(barWidth, barHeight),
                                        cornerRadius = CornerRadius(14f, 14f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                val totalPages = recentDays.sumOf { it.quranPages }
                val totalTasbih = recentDays.sumOf { it.tasbihCount }
                val totalFasts = recentDays.count { it.fasting }
                val totalTahajjud = recentDays.count { it.tahajjud }
                PremiumJewelCard(theme = AmolJewelTheme.GOLDEN, tinted = true, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("সামগ্রিক ইবাদত পরিসংখ্যান", fontWeight = FontWeight.Bold, color = AmolJewelTheme.GOLDEN.accentText())
                        Text("মোট কুরআন পাঠ: $totalPages পৃষ্ঠা (শেষ: সূরা ${prefs.lastReadSurah}:${prefs.lastReadAyah})")
                        Text("মোট তাসবিহ: $totalTasbih বার")
                        Text("সম্পন্ন রোজা: $totalFasts দিন · তাহাজ্জুদ: $totalTahajjud রাত")
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onExportDailyPdf,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGreen),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.exportDailyPdf, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onExportMonthlyPdf,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = SkyBluePrimary),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.exportMonthlyPdf, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    strings: UiStrings,
    prefs: AppUserPrefs,
    deviceAlarmVolumeInfo: Pair<Boolean, Int>,
    batteryOptimizationIgnored: Boolean,
    onLanguageChange: (AppLanguage) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onCalculationMethodChange: (Int) -> Unit,
    onAsrSchoolChange: (Int) -> Unit,
    onPrayerOffsetChange: (Int) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onAzanSoundEnabledChange: (Boolean) -> Unit,
    onAzanVolumeChange: (Int) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onOpenDeviceAlarmVolume: () -> Unit,
    onArabicFontSizeChange: (Int) -> Unit,
    onTranslationFontSizeChange: (Int) -> Unit,
    onSelectManualCity: (CityPreset) -> Unit,
    onRefreshLocation: () -> Unit,
    onOpenAzanAlarms: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onExportBackup: ((String) -> Unit) -> Unit,
    onRestoreBackup: (String) -> Unit,
    currentUserEmail: String? = null,
    userProfile: RemoteUserProfile? = null,
    authBusy: Boolean = false,
    onSignIn: (String, String) -> Unit = { _, _ -> },
    onRegister: (String, String, String) -> Unit = { _, _, _ -> },
    onSendPasswordReset: (String) -> Unit = {},
    onUpdateDisplayName: (String) -> Unit = {},
    onSyncProfile: () -> Unit = {},
    onSignOut: () -> Unit = {},
    updateUiState: UpdateUiState = UpdateUiState.Idle,
    installedVersionLabel: String = "v1.0.0 (1)",
    lastUpdateCheckMillis: Long = 0L,
    onCheckForUpdates: () -> Unit = {},
    onOpenUpdateDialog: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var restoreText by remember { mutableStateOf("") }
    var authEmail by remember { mutableStateOf("") }
    var authPassword by remember { mutableStateOf("") }
    var authName by remember { mutableStateOf("") }
    var isRegisterMode by remember { mutableStateOf(false) }
    var editDisplayName by remember(userProfile?.displayName) {
        mutableStateOf(userProfile?.displayName ?: "")
    }
    LaunchedEffect(userProfile?.displayName) {
        val remoteName = userProfile?.displayName.orEmpty()
        if (remoteName.isNotBlank() && editDisplayName.isBlank()) {
            editDisplayName = remoteName
        }
    }

    FeatureScaffold(strings.settingsTitle, onBack, theme = AmolJewelTheme.TURQUOISE) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Language Selector (Turquoise)
            item {
                PremiumJewelCard(theme = AmolJewelTheme.TURQUOISE, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(strings.languageLabel, fontWeight = FontWeight.Bold, color = AmolJewelTheme.TURQUOISE.accentText())
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = prefs.language == lang,
                                    onClick = { onLanguageChange(lang) },
                                    label = { Text(lang.nativeName, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TurquoisePrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Theme, Notifications, Azan Volume, Vibration, Separate Font Sizes (Purple)
            item {
                val (isAlarmLow, deviceAlarmPct) = deviceAlarmVolumeInfo
                PremiumJewelCard(theme = AmolJewelTheme.PURPLE, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("থিম, আজান অ্যালার্ম ও ফন্ট সাইজ", fontWeight = FontWeight.Bold, color = AmolJewelTheme.PURPLE.accentText())
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(strings.darkThemeLabel, fontWeight = FontWeight.SemiBold)
                            Switch(
                                checked = prefs.darkTheme,
                                onCheckedChange = onDarkThemeChange,
                                colors = SwitchDefaults.colors(checkedTrackColor = AmolJewelTheme.PURPLE.gradientEnd)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("নামাজ অ্যালার্ম নোটিফিকেশন", fontWeight = FontWeight.SemiBold)
                            Switch(
                                checked = prefs.notificationsEnabled,
                                onCheckedChange = onNotificationsChange,
                                colors = SwitchDefaults.colors(checkedTrackColor = AmolJewelTheme.EMERALD.gradientEnd)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("আজান সাউন্ড", fontWeight = FontWeight.SemiBold)
                            Switch(
                                checked = prefs.azanSoundEnabled,
                                onCheckedChange = onAzanSoundEnabledChange,
                                colors = SwitchDefaults.colors(checkedTrackColor = AmolJewelTheme.GOLDEN.gradientEnd)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("ভাইব্রেশন", fontWeight = FontWeight.SemiBold)
                            Switch(
                                checked = prefs.vibrationEnabled,
                                onCheckedChange = onVibrationChange,
                                colors = SwitchDefaults.colors(checkedTrackColor = AmolJewelTheme.SKY_BLUE.gradientEnd)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = AmolJewelTheme.GOLDEN.accentText(), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "আজান ভলিউম: ${prefs.azanVolumePercent}% (ALARM স্ট্রিম)",
                                fontWeight = FontWeight.Bold,
                                color = AmolJewelTheme.GOLDEN.accentText()
                            )
                        }
                        Slider(
                            value = prefs.azanVolumePercent.toFloat(),
                            onValueChange = { onAzanVolumeChange(it.roundToInt()) },
                            valueRange = 20f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = AmolJewelTheme.GOLDEN.gradientStart,
                                activeTrackColor = AmolJewelTheme.GOLDEN.gradientEnd
                            )
                        )

                        if (isAlarmLow) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = AmolJewelTheme.SOFT_PINK.tintedSurface(),
                                border = BorderStroke(1.dp, AmolJewelTheme.SOFT_PINK.borderColor())
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AmolJewelTheme.SOFT_PINK.accentText(), modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "ফোনের অ্যালার্ম ভলিউম কম ($deviceAlarmPct%)",
                                            fontWeight = FontWeight.Bold,
                                            color = AmolJewelTheme.SOFT_PINK.accentText()
                                        )
                                    }
                                    Button(
                                        onClick = onOpenDeviceAlarmVolume,
                                        colors = ButtonDefaults.buttonColors(containerColor = AmolJewelTheme.SOFT_PINK.gradientStart),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("সিস্টেম অ্যালার্ম ভলিউম বাড়ান", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        if (!batteryOptimizationIgnored && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                    runCatching { context.startActivity(intent) }
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AmolJewelTheme.EMERALD.borderColor()),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, modifier = Modifier.size(18.dp), tint = AmolJewelTheme.EMERALD.accentText())
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ব্যাকগ্রাউন্ড আজানের জন্য ব্যাটারি ছাড় দিন", color = AmolJewelTheme.EMERALD.accentText(), fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenAzanAlarms,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AmolJewelTheme.SOFT_PINK.borderColor()),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Alarm, contentDescription = null, modifier = Modifier.size(18.dp), tint = AmolJewelTheme.SOFT_PINK.accentText())
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("আজান অ্যালার্ম বিস্তারিত সেটিংস", color = AmolJewelTheme.SOFT_PINK.accentText(), fontWeight = FontWeight.Bold)
                        }

                        Text("আরবি ফন্ট সাইজ: ${(prefs.fontSizeScale * 100).toInt()}%", fontWeight = FontWeight.SemiBold)
                        Slider(
                            value = prefs.fontSizeScale * 100f,
                            onValueChange = { onArabicFontSizeChange(it.toInt()) },
                            valueRange = 85f..155f,
                            colors = SliderDefaults.colors(
                                thumbColor = AmolJewelTheme.PURPLE.gradientEnd,
                                activeTrackColor = AmolJewelTheme.PURPLE.gradientStart
                            )
                        )
                        Text("বাংলা/ইংরেজি অনুবাদ ফন্ট: ${(prefs.translationFontScale * 100).toInt()}%", fontWeight = FontWeight.SemiBold)
                        Slider(
                            value = prefs.translationFontScale * 100f,
                            onValueChange = { onTranslationFontSizeChange(it.toInt()) },
                            valueRange = 85f..145f,
                            colors = SliderDefaults.colors(
                                thumbColor = AmolJewelTheme.TURQUOISE.gradientEnd,
                                activeTrackColor = AmolJewelTheme.TURQUOISE.gradientStart
                            )
                        )
                    }
                }
            }

            // GPS + Manual City Selection + Asr School + Prayer Offset (Sky Blue)
            item {
                val methods = listOf(
                    1 to "Karachi (Bangladesh Default)",
                    2 to "ISNA (North America)",
                    3 to "Muslim World League",
                    4 to "Umm Al-Qura (Makkah)"
                )
                PremiumJewelCard(theme = AmolJewelTheme.SKY_BLUE, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(icon = Icons.Rounded.LocationOn, theme = AmolJewelTheme.SKY_BLUE, size = 34.dp, iconSize = 18.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("লোকেশন, শহর ও নামাজের হিসাব পদ্ধতি", fontWeight = FontWeight.Bold, color = AmolJewelTheme.SKY_BLUE.accentText())
                        }
                        Text("বর্তমান অবস্থান: ${prefs.locationName.ifBlank { "সেট করা হয়নি" }}")
                        Button(
                            onClick = onRefreshLocation,
                            colors = ButtonDefaults.buttonColors(containerColor = SkyBluePrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("GPS দিয়ে বর্তমান অবস্থান নিন", fontWeight = FontWeight.Bold)
                        }
                        Text("অথবা ম্যানুয়াল শহর বেছে নিন:", fontWeight = FontWeight.SemiBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            VerifiedIslamicData.MANUAL_CITIES.forEach { city ->
                                val selected = prefs.locationName.contains(city.nameBn)
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectManualCity(city) },
                                    label = { Text(city.nameBn) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SkyBluePrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text("আসর নামাজের মাজহাব:", fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = prefs.asrSchool == 1,
                                onClick = { onAsrSchoolChange(1) },
                                label = { Text("হানাফী (Hanafi)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalGreen,
                                    selectedLabelColor = Color.White
                                )
                            )
                            FilterChip(
                                selected = prefs.asrSchool == 0,
                                onClick = { onAsrSchoolChange(0) },
                                label = { Text("শাফেয়ী / স্ট্যান্ডার্ড") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalGreen,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }

                        Text(
                            text = "নামাজের সময় সমন্বয়: ${if (prefs.prayerOffsetMinutes >= 0) "+${prefs.prayerOffsetMinutes}" else prefs.prayerOffsetMinutes} মিনিট",
                            fontWeight = FontWeight.SemiBold
                        )
                        Slider(
                            value = prefs.prayerOffsetMinutes.toFloat(),
                            onValueChange = { onPrayerOffsetChange(it.roundToInt()) },
                            valueRange = -15f..15f,
                            steps = 29,
                            colors = SliderDefaults.colors(
                                thumbColor = SkyBluePrimary,
                                activeTrackColor = SkyBluePrimary
                            )
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        methods.forEach { (id, name) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onCalculationMethodChange(id) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = prefs.calculationMethod == id,
                                    onCheckedChange = { onCalculationMethodChange(id) },
                                    colors = CheckboxDefaults.colors(checkedColor = SkyBluePrimary)
                                )
                                Text(name, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            // Backup & Restore (Golden)
            item {
                PremiumJewelCard(theme = AmolJewelTheme.GOLDEN, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("ব্যাকআপ ও রিস্টোর", fontWeight = FontWeight.Bold, color = AmolJewelTheme.GOLDEN.accentText())
                        Button(
                            onClick = {
                                onExportBackup { json ->
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, json)
                                        putExtra(Intent.EXTRA_SUBJECT, "Ajker Amol Nama Backup")
                                    }
                                    runCatching { context.startActivity(Intent.createChooser(intent, "Share Backup")) }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AmolJewelTheme.GOLDEN.gradientStart),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Backup, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ব্যাকআপ শেয়ার করুন", fontWeight = FontWeight.Bold)
                        }
                        OutlinedTextField(
                            value = restoreText,
                            onValueChange = { restoreText = it },
                            label = { Text("ব্যাকআপ JSON পেস্ট করুন") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = {
                                if (restoreText.isNotBlank()) {
                                    onRestoreBackup(restoreText)
                                    restoreText = ""
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AmolJewelTheme.GOLDEN.borderColor())
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, tint = AmolJewelTheme.GOLDEN.accentText())
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ডেটা রিস্টোর করুন", color = AmolJewelTheme.GOLDEN.accentText(), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Optional Firebase Email/Password Account & Safe Profile Update
            item {
                PremiumJewelCard(theme = AmolJewelTheme.TURQUOISE, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(
                                icon = Icons.Rounded.Person,
                                theme = AmolJewelTheme.TURQUOISE,
                                size = 34.dp,
                                iconSize = 18.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "অ্যাকাউন্ট ও প্রোফাইল সিঙ্ক (ঐচ্ছিক)",
                                fontWeight = FontWeight.Bold,
                                color = AmolJewelTheme.TURQUOISE.accentText()
                            )
                        }

                        if (currentUserEmail.isNullOrBlank()) {
                            Text(
                                text = "সব অফলাইন ফিচার অ্যাকাউন্ট ছাড়াই চলবে। প্রোফাইল ও ডিভাইস সিঙ্ক করতে ইমেইল ও পাসওয়ার্ড দিয়ে লগইন বা রেজিস্ট্রেশন করতে পারেন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isRegisterMode) {
                                OutlinedTextField(
                                    value = authName,
                                    onValueChange = { authName = it },
                                    label = { Text("আপনার নাম") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            OutlinedTextField(
                                value = authEmail,
                                onValueChange = { authEmail = it },
                                label = { Text("ইমেইল") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = authPassword,
                                onValueChange = { authPassword = it },
                                label = { Text("পাসওয়ার্ড (কমপক্ষে ৬ অক্ষর)") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        if (isRegisterMode) {
                                            onRegister(authEmail, authPassword, authName)
                                        } else {
                                            onSignIn(authEmail, authPassword)
                                        }
                                    },
                                    enabled = !authBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (isRegisterMode) "অ্যাকাউন্ট খুলুন" else "লগইন করুন",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                OutlinedButton(
                                    onClick = { isRegisterMode = !isRegisterMode },
                                    enabled = !authBusy,
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(if (isRegisterMode) "লগইন" else "নতুন অ্যাকাউন্ট")
                                }
                            }
                            if (!isRegisterMode) {
                                TextButton(
                                    onClick = { onSendPasswordReset(authEmail) },
                                    enabled = !authBusy
                                ) {
                                    Text("পাসওয়ার্ড ভুলে গেছেন? রিসেট লিংক পাঠান")
                                }
                            }
                        } else {
                            Text("ইমেইল: $currentUserEmail", fontWeight = FontWeight.SemiBold)
                            val roleLabel = userProfile?.role?.ifBlank { "USER" } ?: "USER"
                            val blocked = userProfile?.isBlocked == true || userProfile?.isActive == false
                            Text(
                                text = "ভূমিকা: $roleLabel · অবস্থা: ${if (blocked) "সীমিত / ব্লকড (Admin)" else "সক্রিয়"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (blocked) MaterialTheme.colorScheme.error else AmolJewelTheme.EMERALD.accentText()
                            )
                            if (!blocked) {
                                OutlinedTextField(
                                    value = editDisplayName,
                                    onValueChange = { editDisplayName = it },
                                    label = { Text("প্রদর্শনের নাম (Display Name)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onUpdateDisplayName(editDisplayName) },
                                        enabled = !authBusy,
                                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("প্রোফাইল আপডেট", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = onSyncProfile,
                                        enabled = !authBusy,
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text("সিঙ্ক")
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = onSignOut,
                                enabled = !authBusy,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AmolJewelTheme.SOFT_PINK.borderColor())
                            ) {
                                Text("লগআউট", color = AmolJewelTheme.SOFT_PINK.accentText(), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Website-Hosted In-App Auto Update (Emerald)
            item {
                val isChecking = updateUiState is UpdateUiState.Checking
                val hasPendingUpdate = updateUiState is UpdateUiState.Available ||
                    updateUiState is UpdateUiState.Downloading ||
                    updateUiState is UpdateUiState.Verifying ||
                    updateUiState is UpdateUiState.PermissionRequired ||
                    updateUiState is UpdateUiState.InstallCancelled
                val lastCheckedLabel = remember(lastUpdateCheckMillis) {
                    if (lastUpdateCheckMillis > 0L) {
                        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(lastUpdateCheckMillis))
                    } else {
                        "এখনো চেক করা হয়নি"
                    }
                }
                val statusLabel = when (updateUiState) {
                    is UpdateUiState.Checking -> "আপডেট সার্ভার পরীক্ষা হচ্ছে..."
                    is UpdateUiState.UpToDate -> "সর্বশেষ সংস্করণ ইনস্টল আছে"
                    is UpdateUiState.Available -> "নতুন আপডেট পাওয়া গেছে: v${updateUiState.info.versionName} (${updateUiState.info.versionCode})"
                    is UpdateUiState.Downloading -> "ডাউনলোড হচ্ছে: ${updateUiState.progressPercent.coerceAtLeast(0)}%"
                    is UpdateUiState.Verifying -> "SHA-256 ও প্যাকেজ যাচাই চলছে..."
                    is UpdateUiState.PermissionRequired -> "অজানা অ্যাপ ইনস্টল অনুমতি প্রয়োজন"
                    is UpdateUiState.ReadyToInstall, is UpdateUiState.Installing -> "ইনস্টলেশন চলছে..."
                    is UpdateUiState.InstallCancelled -> "ইনস্টলেশন বাতিল — পুনরায় ইনস্টল করতে পারেন"
                    is UpdateUiState.Completed -> "আপডেট সম্পন্ন: ${updateUiState.installed.displayLabel()}"
                    is UpdateUiState.NotConfigured -> "সার্ভার URL সেট করা হয়নি (UPDATE_JSON_URL)"
                    is UpdateUiState.Failed -> "ত্রুটি: ${updateUiState.message}"
                    UpdateUiState.Idle -> "স্বয়ংক্রিয় আপডেট সিস্টেম সক্রিয়"
                }

                PremiumJewelCard(theme = AmolJewelTheme.EMERALD, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(
                                icon = Icons.Rounded.SystemUpdate,
                                theme = AmolJewelTheme.EMERALD,
                                size = 34.dp,
                                iconSize = 18.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "অ্যাপ আপডেট (Auto Update)",
                                fontWeight = FontWeight.Bold,
                                color = AmolJewelTheme.EMERALD.accentText()
                            )
                        }
                        Text("বর্তমান সংস্করণ: $installedVersionLabel", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "অবস্থা: $statusLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (updateUiState is UpdateUiState.Failed) {
                                MaterialTheme.colorScheme.error
                            } else {
                                AmolJewelTheme.EMERALD.accentText()
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "সর্বশেষ যাচাই: $lastCheckedLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onCheckForUpdates,
                                enabled = !isChecking,
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalGreen),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (isChecking) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                } else {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = if (isChecking) "চেক হচ্ছে..." else "আপডেট চেক করুন",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (hasPendingUpdate) {
                                OutlinedButton(
                                    onClick = onOpenUpdateDialog,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, AmolJewelTheme.EMERALD.borderColor())
                                ) {
                                    Text("দেখুন", color = AmolJewelTheme.EMERALD.accentText(), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // About & Privacy Policy (Emerald)
            item {
                PremiumJewelCard(theme = AmolJewelTheme.EMERALD, tinted = true, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(strings.aboutApp, fontWeight = FontWeight.Bold, color = AmolJewelTheme.EMERALD.accentText())
                        Text("আজকের আমল নামা (Ajker Amol Nama) $installedVersionLabel", fontWeight = FontWeight.SemiBold)
                        Text(
                            "নামাজ ও রমজান: AlAdhan API · কুরআন: AlQuran Cloud (Uthmani, bn.bengali, en.sahih, Transliteration) · অডিও: Mishary Alafasy CDN · অফলাইন: Room & DataStore",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onOpenPrivacyPolicy,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AmolJewelTheme.EMERALD.borderColor())
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp), tint = AmolJewelTheme.EMERALD.accentText())
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.privacyPolicyTitle, color = AmolJewelTheme.EMERALD.accentText(), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
