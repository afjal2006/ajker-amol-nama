package com.ajkeramolnama.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ajkeramolnama.app.data.local.AppUserPrefs
import com.ajkeramolnama.app.data.local.RamadanFastEntity
import com.ajkeramolnama.app.data.local.VerifiedIslamicData
import com.ajkeramolnama.app.data.model.AzanMode
import com.ajkeramolnama.app.data.model.AzanSoundOption
import com.ajkeramolnama.app.data.model.DuaItem
import com.ajkeramolnama.app.data.model.PrayerAlarmConfig
import com.ajkeramolnama.app.data.model.PrayerKey
import com.ajkeramolnama.app.data.model.PrayerTimesData
import com.ajkeramolnama.app.ui.theme.AmolJewelTheme
import com.ajkeramolnama.app.ui.theme.GoldBright
import com.ajkeramolnama.app.util.AzanPlaybackLiveState
import kotlin.math.roundToInt
import com.ajkeramolnama.app.ui.theme.GoldDeep
import com.ajkeramolnama.app.ui.theme.GoldenYellow
import com.ajkeramolnama.app.ui.theme.JewelIconMedallion
import com.ajkeramolnama.app.ui.theme.PremiumJewelCard
import com.ajkeramolnama.app.ui.theme.PurpleBright
import com.ajkeramolnama.app.ui.theme.PurpleDeep
import com.ajkeramolnama.app.ui.theme.PurplePrimary
import com.ajkeramolnama.app.ui.theme.RoyalGreen
import com.ajkeramolnama.app.ui.theme.SoftPinkDeep
import com.ajkeramolnama.app.ui.theme.SoftPinkPrimary
import com.ajkeramolnama.app.ui.viewmodel.RamadanUiState
import com.ajkeramolnama.app.util.UiStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RamadanCalendarScreen(
    strings: UiStrings,
    prefs: AppUserPrefs,
    hijriYear: Int,
    ramadanState: RamadanUiState,
    fastLogs: List<RamadanFastEntity>,
    todayPrayerTimes: PrayerTimesData?,
    duas: List<DuaItem> = VerifiedIslamicData.DUAS,
    onLoadYear: (Int) -> Unit,
    onHijriOffsetChange: (Int) -> Unit,
    onSetFastStatus: (Int, String, String) -> Unit,
    onUpdateReminders: (Boolean, Boolean, Int) -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(Unit) {
        if (ramadanState is RamadanUiState.Idle) {
            onLoadYear(hijriYear)
        }
    }

    val fastMap = remember(fastLogs) { fastLogs.associateBy { it.ramadanDay } }
    val completedCount = remember(fastLogs) { fastLogs.count { it.status == "COMPLETED" } }
    val ramadanDuas = remember(duas) {
        duas.ifEmpty { VerifiedIslamicData.DUAS }.filter { it.categoryId == "ramadan" }
    }

    FeatureScaffold(strings.ramadanTitle, onBack, theme = AmolJewelTheme.PURPLE) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Year & Moon-sighting offset controls in Royal Purple & Gold Gradient Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(PurpleDeep, Color(0xFF3B1578), RoyalGreen)))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(icon = Icons.Rounded.NightsStay, theme = AmolJewelTheme.GOLDEN, size = 38.dp, iconSize = 20.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("হিজরি বর্ষ ও চাঁদ দেখার সমন্বয়", fontWeight = FontWeight.Bold, color = GoldBright, fontSize = 16.sp)
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1446, 1447, 1448).forEach { y ->
                                val selected = hijriYear == y
                                Surface(
                                    onClick = { onLoadYear(y) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) GoldenYellow else Color.White.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "$y হিজরি",
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color(0xFF1F1202) else Color.White,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "স্থানীয় চাঁদ দেখা অনুযায়ী তারিখ সমন্বয় (${if (prefs.ramadanHijriOffsetDays >= 0) "+${prefs.ramadanHijriOffsetDays}" else prefs.ramadanHijriOffsetDays} দিন)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (-2..2).forEach { offset ->
                                val selected = prefs.ramadanHijriOffsetDays == offset
                                Surface(
                                    onClick = { onHijriOffsetChange(offset) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) GoldBright else Color.White.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = if (offset >= 0) "+$offset" else "$offset",
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color(0xFF1F1202) else Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Today's Sehri (Purple) & Iftar (Golden) Quick Split Cards
            todayPrayerTimes?.let { pt ->
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PremiumJewelCard(
                            theme = AmolJewelTheme.PURPLE,
                            tinted = true,
                            modifier = Modifier.weight(1f),
                            cornerRadius = 22.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = AmolJewelTheme.PURPLE.accentText(), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("আজকের সেহরি শেষ", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    pt.imsak.ifBlank { pt.fajr },
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AmolJewelTheme.PURPLE.accentText()
                                )
                            }
                        }
                        PremiumJewelCard(
                            theme = AmolJewelTheme.GOLDEN,
                            tinted = true,
                            modifier = Modifier.weight(1f),
                            cornerRadius = 22.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.WbTwilight, contentDescription = null, tint = AmolJewelTheme.GOLDEN.accentText(), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("আজকের ইফতার", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    pt.maghrib,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AmolJewelTheme.GOLDEN.accentText()
                                )
                            }
                        }
                    }
                }
            }

            // Sehri & Iftar Reminders
            item {
                PremiumJewelCard(theme = AmolJewelTheme.TURQUOISE, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("সেহরি ও ইফতার অ্যালার্ম রিমাইন্ডার", fontWeight = FontWeight.Bold, color = AmolJewelTheme.TURQUOISE.accentText())
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("সেহরি সতর্কতা অ্যালার্ম")
                            Switch(
                                checked = prefs.sehriReminderEnabled,
                                onCheckedChange = { onUpdateReminders(it, prefs.iftarReminderEnabled, prefs.ramadanMinutesBefore) },
                                colors = SwitchDefaults.colors(checkedTrackColor = PurplePrimary)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ইফতার সতর্কতা অ্যালার্ম")
                            Switch(
                                checked = prefs.iftarReminderEnabled,
                                onCheckedChange = { onUpdateReminders(prefs.sehriReminderEnabled, it, prefs.ramadanMinutesBefore) },
                                colors = SwitchDefaults.colors(checkedTrackColor = GoldenYellow)
                            )
                        }
                        Text("কত মিনিট আগে সতর্ক করবে:", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(5, 10, 15, 30).forEach { min ->
                                FilterChip(
                                    selected = prefs.ramadanMinutesBefore == min,
                                    onClick = { onUpdateReminders(prefs.sehriReminderEnabled, prefs.iftarReminderEnabled, min) },
                                    label = { Text("$min মি.", fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AmolJewelTheme.TURQUOISE.gradientEnd,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }

            when (ramadanState) {
                is RamadanUiState.Loading -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = PurplePrimary)
                        }
                    }
                }
                is RamadanUiState.Error -> {
                    item {
                        PremiumJewelCard(theme = AmolJewelTheme.SOFT_PINK, cornerRadius = 20.dp) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("ক্যালেন্ডার লোড করা যায়নি: ${ramadanState.message}", color = MaterialTheme.colorScheme.error)
                                Button(onClick = { onLoadYear(hijriYear) }) { Text("পুনরায় চেষ্টা করুন") }
                            }
                        }
                    }
                }
                is RamadanUiState.Ready -> {
                    val cal = ramadanState.result
                    val totalDays = cal.days.size.coerceAtLeast(30)
                    val pct = (completedCount.toFloat() / totalDays.toFloat()).coerceIn(0f, 1f)

                    item {
                        PremiumJewelCard(theme = AmolJewelTheme.EMERALD, tinted = true, cornerRadius = 22.dp) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("রোজা ট্র্যাকার অগ্রগতি", fontWeight = FontWeight.Bold)
                                    Text("$completedCount / $totalDays দিন", fontWeight = FontWeight.ExtraBold, color = AmolJewelTheme.EMERALD.accentText())
                                }
                                LinearProgressIndicator(
                                    progress = { pct },
                                    modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(6.dp)),
                                    color = GoldenYellow,
                                    trackColor = AmolJewelTheme.EMERALD.borderColor()
                                )
                                Text(
                                    text = "সম্ভাব্য ঈদুল ফিতর (১ শাওয়াল): ${cal.expectedEidDate.ifBlank { "চাঁদ দেখার ওপর নির্ভরশীল" }}",
                                    fontWeight = FontWeight.Bold,
                                    color = AmolJewelTheme.GOLDEN.accentText()
                                )
                                Text(
                                    text = "অবস্থান: ${cal.locationLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    items(cal.days, key = { it.dayNumber }) { day ->
                        val status = fastMap[day.dayNumber]?.status ?: "NONE"
                        val dayTheme = when (status) {
                            "COMPLETED" -> AmolJewelTheme.EMERALD
                            "MISSED" -> AmolJewelTheme.SOFT_PINK
                            else -> AmolJewelTheme.PURPLE
                        }
                        PremiumJewelCard(
                            theme = dayTheme,
                            tinted = status != "NONE",
                            cornerRadius = 18.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${day.dayNumber} রমজান · ${day.gregorianDate}", fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "সেহরি: ${day.imsak} · ফজর: ${day.fajr} · ইফতার: ${day.maghrib}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = {
                                            val next = if (status == "COMPLETED") "NONE" else "COMPLETED"
                                            onSetFastStatus(day.dayNumber, day.gregorianIso, next)
                                        }
                                    ) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = "রোজা সম্পন্ন",
                                            tint = if (status == "COMPLETED") AmolJewelTheme.EMERALD.accentText() else MaterialTheme.colorScheme.outlineVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val next = if (status == "MISSED") "NONE" else "MISSED"
                                            onSetFastStatus(day.dayNumber, day.gregorianIso, next)
                                        }
                                    ) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "রোজা কাজা/বাদ",
                                            tint = if (status == "MISSED") AmolJewelTheme.SOFT_PINK.accentText() else MaterialTheme.colorScheme.outlineVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {}
            }

            // Special Ramadan Duas
            item {
                Text("রমজানের বিশেষ দোয়া", fontWeight = FontWeight.Bold, color = AmolJewelTheme.GOLDEN.accentText(), fontSize = 17.sp)
            }
            items(ramadanDuas, key = { it.id }) { dua ->
                PremiumJewelCard(theme = AmolJewelTheme.GOLDEN, cornerRadius = 20.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(dua.titleBn, fontWeight = FontWeight.Bold, color = AmolJewelTheme.GOLDEN.accentText())
                        Text(dua.arabic, fontSize = 21.sp, lineHeight = 35.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                        Text("উচ্চারণ: ${dua.bengaliPronunciation}", style = MaterialTheme.typography.bodyMedium)
                        Text("অর্থ: ${dua.bengaliMeaning}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("English: ${dua.englishMeaning}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AzanAlarmSettingsScreen(
    strings: UiStrings,
    prefs: AppUserPrefs,
    exactAlarmGranted: Boolean,
    batteryOptimizationIgnored: Boolean,
    deviceAlarmVolumeInfo: Pair<Boolean, Int>,
    azanLiveState: AzanPlaybackLiveState,
    scheduledCount: Int,
    downloadedAzanAvailable: Boolean,
    downloadingAzan: Boolean,
    onRefreshPermission: () -> Unit,
    onOpenDeviceAlarmVolume: () -> Unit,
    onUpdatePrayerAlarm: (PrayerAlarmConfig) -> Unit,
    onSelectSoundOption: (AzanSoundOption) -> Unit,
    onAzanSoundEnabledChange: (Boolean) -> Unit,
    onVibrationEnabledChange: (Boolean) -> Unit,
    onAzanVolumeChange: (Int) -> Unit,
    onAzanDurationChange: (Int) -> Unit,
    onAzanRepeatChange: (Boolean) -> Unit,
    onAzanSnoozeChange: (Int) -> Unit,
    onDownloadMakkahAzan: () -> Unit,
    onTestAlarm: (AzanMode) -> Unit,
    onStopAlarm: () -> Unit,
    onSnoozeAlarm: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        onRefreshPermission()
    }

    val prayerThemes = mapOf(
        PrayerKey.FAJR to AmolJewelTheme.SKY_BLUE,
        PrayerKey.DHUHR to AmolJewelTheme.GOLDEN,
        PrayerKey.ASR to AmolJewelTheme.TURQUOISE,
        PrayerKey.MAGHRIB to AmolJewelTheme.SOFT_PINK,
        PrayerKey.ISHA to AmolJewelTheme.PURPLE
    )

    FeatureScaffold(strings.azanAlarmTitle, onBack, theme = AmolJewelTheme.SOFT_PINK) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Permission & Battery Reliability Banner
            item {
                val allGood = exactAlarmGranted && batteryOptimizationIgnored
                val statusTheme = if (allGood) AmolJewelTheme.EMERALD else AmolJewelTheme.SOFT_PINK
                PremiumJewelCard(theme = statusTheme, tinted = true, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(
                                icon = if (allGood) Icons.Rounded.Alarm else Icons.Rounded.WarningAmber,
                                theme = statusTheme,
                                size = 38.dp,
                                iconSize = 20.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (exactAlarmGranted) "নির্ভুল আজান অ্যালার্ম সক্রিয় ($scheduledCount টি শিডিউল)"
                                else "নির্ভুল সময়ের অ্যালার্ম (Exact Alarm) অনুমতি প্রয়োজন",
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "অ্যালার্মগুলো Android ALARM অডিও স্ট্রিম ও setAlarmClock() ব্যবহার করে Doze মোডেও বাজবে এবং ফোন রিস্টার্ট হলে স্বয়ংক্রিয়ভাবে পুনরায় সেট হবে।",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (!exactAlarmGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Button(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                    runCatching { context.startActivity(intent) }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SoftPinkPrimary),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Exact Alarm অনুমতি দিন", fontWeight = FontWeight.Bold)
                            }
                        }
                        if (!batteryOptimizationIgnored && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.BatteryChargingFull,
                                    contentDescription = null,
                                    tint = SoftPinkPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ব্যাটারি সেভার ব্যাকগ্রাউন্ড আজান বন্ধ করতে পারে — অনুগ্রহ করে Exemption দিন।",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                        runCatching { context.startActivity(intent) }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGreen),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("ব্যাটারি ছাড় দিন", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                        runCatching { context.startActivity(intent) }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("অ্যাপ সেটিংস", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Device STREAM_ALARM Low Volume Warning + Voluntary Adjust Option
            item {
                val (isAlarmLow, devicePct) = deviceAlarmVolumeInfo
                val volTheme = if (isAlarmLow) AmolJewelTheme.SOFT_PINK else AmolJewelTheme.SKY_BLUE
                PremiumJewelCard(theme = volTheme, tinted = isAlarmLow, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(
                                icon = if (isAlarmLow) Icons.Rounded.WarningAmber else Icons.Rounded.VolumeUp,
                                theme = volTheme,
                                size = 36.dp,
                                iconSize = 19.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isAlarmLow) "সতর্কতা: ফোনের অ্যালার্ম ভলিউম কম ($devicePct%)"
                                    else "ফোনের ALARM স্ট্রিম ভলিউম: $devicePct%",
                                    fontWeight = FontWeight.Bold,
                                    color = volTheme.accentText()
                                )
                                Text(
                                    text = if (isAlarmLow) {
                                        "সর্বোচ্চ স্পষ্ট আজান শুনতে নিচের বাটনে ট্যাপ করে আপনার ফোনের অ্যালার্ম ভলিউম বাড়িয়ে নিন।"
                                    } else {
                                        "অ্যাপ আপনার অনুমতি ছাড়া কখনো ফোনের সিস্টেম ভলিউম পরিবর্তন করে না।"
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onOpenDeviceAlarmVolume,
                                colors = ButtonDefaults.buttonColors(containerColor = volTheme.gradientStart),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("অ্যালার্ম ভলিউম বাড়ান", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    runCatching { context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS)) }
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, volTheme.borderColor()),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Sound Settings", color = volTheme.accentText(), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Master Sound, App Azan Volume, Duration, Repeat, Snooze, Sound Mode & Test
            item {
                PremiumJewelCard(theme = AmolJewelTheme.GOLDEN, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(icon = Icons.Rounded.VolumeUp, theme = AmolJewelTheme.GOLDEN, size = 36.dp, iconSize = 19.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("আজান সাউন্ড, ভলিউম ও প্লেব্যাক কন্ট্রোল", fontWeight = FontWeight.Bold, color = AmolJewelTheme.GOLDEN.accentText())
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("আজান সাউন্ড চালু", fontWeight = FontWeight.SemiBold)
                            Switch(
                                checked = prefs.azanSoundEnabled,
                                onCheckedChange = onAzanSoundEnabledChange,
                                colors = SwitchDefaults.colors(checkedTrackColor = RoyalGreen)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ভাইব্রেশন চালু", fontWeight = FontWeight.SemiBold)
                            Switch(
                                checked = prefs.vibrationEnabled,
                                onCheckedChange = onVibrationEnabledChange,
                                colors = SwitchDefaults.colors(checkedTrackColor = AmolJewelTheme.SKY_BLUE.gradientEnd)
                            )
                        }

                        Text(
                            text = "অ্যাপ আজান ভলিউম: ${prefs.azanVolumePercent}% (Loudness Boost সক্রিয়)",
                            fontWeight = FontWeight.Bold,
                            color = AmolJewelTheme.GOLDEN.accentText()
                        )
                        Slider(
                            value = prefs.azanVolumePercent.toFloat(),
                            onValueChange = { onAzanVolumeChange(it.roundToInt()) },
                            valueRange = 20f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = GoldDeep,
                                activeTrackColor = AmolJewelTheme.GOLDEN.gradientEnd
                            )
                        )

                        Text("আজান বাজানোর সময়কাল:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 30, 60, 120).forEach { sec ->
                                FilterChip(
                                    selected = prefs.azanDurationSeconds == sec,
                                    onClick = { onAzanDurationChange(sec) },
                                    label = { Text(if (sec >= 60) "${sec / 60} মি." else "$sec সে.", fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldDeep,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("নির্ধারিত সময় পর্যন্ত পুনরায় বাজবে (Repeat)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Switch(
                                checked = prefs.azanRepeatEnabled,
                                onCheckedChange = onAzanRepeatChange,
                                colors = SwitchDefaults.colors(checkedTrackColor = GoldDeep)
                            )
                        }

                        Text("স্নুজ সময়কাল:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(5, 10, 15).forEach { min ->
                                FilterChip(
                                    selected = prefs.azanSnoozeMinutes == min,
                                    onClick = { onAzanSnoozeChange(min) },
                                    label = { Text("$min মিনিট", fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AmolJewelTheme.PURPLE.gradientStart,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Text("অফলাইন আজানের সুর:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            AzanSoundOption.entries.forEach { opt ->
                                FilterChip(
                                    selected = prefs.azanSoundOption == opt,
                                    onClick = { onSelectSoundOption(opt) },
                                    label = { Text(opt.labelBn, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldDeep,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Text("দ্রুত টেস্ট অ্যালার্ম:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                AzanMode.FULL_AZAN to "পূর্ণ আজান",
                                AzanMode.SHORT_NOTIFICATION to "সংক্ষিপ্ত আজান",
                                AzanMode.ALARM_TONE to "অ্যালার্ম টোন"
                            ).forEach { (m, label) ->
                                Button(
                                    onClick = { onTestAlarm(m) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGreen),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onStopAlarm,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AmolJewelTheme.SOFT_PINK.borderColor()),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp), tint = AmolJewelTheme.SOFT_PINK.accentText())
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (azanLiveState.isPlaying) "চলমান আজান বন্ধ" else "আজান বন্ধ",
                                    color = AmolJewelTheme.SOFT_PINK.accentText(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            OutlinedButton(
                                onClick = onSnoozeAlarm,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AmolJewelTheme.GOLDEN.borderColor()),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Snooze, contentDescription = null, modifier = Modifier.size(18.dp), tint = AmolJewelTheme.GOLDEN.accentText())
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "স্নুজ (+${prefs.azanSnoozeMinutes}মি.)",
                                    color = AmolJewelTheme.GOLDEN.accentText(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onDownloadMakkahAzan,
                            enabled = !downloadingAzan,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AmolJewelTheme.GOLDEN.borderColor()),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp), tint = AmolJewelTheme.GOLDEN.accentText())
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    downloadingAzan -> "অডিও ডাউনলোড হচ্ছে..."
                                    downloadedAzanAvailable -> "মক্কা আজান অডিও ডাউনলোডকৃত আছে (আপডেট করুন)"
                                    else -> "মক্কা আজান MP3 ডাউনলোড করুন (ঐচ্ছিক)"
                                },
                                color = AmolJewelTheme.GOLDEN.accentText(),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Individual 5 Prayers Alarm Cards (each with unique jewel hue)
            items(prefs.prayerAlarms, key = { it.prayerKey.name }) { cfg ->
                val pTheme = prayerThemes[cfg.prayerKey] ?: AmolJewelTheme.EMERALD
                PremiumJewelCard(theme = pTheme, tinted = cfg.enabled, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                JewelIconMedallion(icon = Icons.Rounded.NotificationsActive, theme = pTheme, size = 36.dp, iconSize = 18.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("${cfg.prayerKey.titleBn} (${cfg.prayerKey.titleEn})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = pTheme.accentText())
                            }
                            Switch(
                                checked = cfg.enabled,
                                onCheckedChange = { onUpdatePrayerAlarm(cfg.copy(enabled = it)) },
                                colors = SwitchDefaults.colors(checkedTrackColor = pTheme.gradientEnd)
                            )
                        }

                        if (cfg.enabled) {
                            Text("অ্যালার্মের ধরন:", style = MaterialTheme.typography.labelMedium)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AzanMode.entries.forEach { m ->
                                    FilterChip(
                                        selected = cfg.mode == m,
                                        onClick = { onUpdatePrayerAlarm(cfg.copy(mode = m)) },
                                        label = { Text(m.labelBn, fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = pTheme.gradientStart,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                            Text("ওয়াক্তের আগে সতর্কতা:", style = MaterialTheme.typography.labelMedium)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(0, 5, 10, 15).forEach { mins ->
                                    FilterChip(
                                        selected = cfg.minutesBefore == mins,
                                        onClick = { onUpdatePrayerAlarm(cfg.copy(minutesBefore = mins)) },
                                        label = { Text(if (mins == 0) "ওয়াক্তে" else "$mins মি. আগে", fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = pTheme.gradientEnd,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("ভাইব্রেশন", style = MaterialTheme.typography.bodyMedium)
                                Switch(
                                    checked = cfg.vibration,
                                    onCheckedChange = { onUpdatePrayerAlarm(cfg.copy(vibration = it)) },
                                    colors = SwitchDefaults.colors(checkedTrackColor = pTheme.gradientEnd)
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
fun AdhkarScreen(
    title: String,
    onBack: () -> Unit
) {
    var period by remember { mutableStateOf("MORNING") }
    val counts = remember { mutableStateMapOf<String, Int>() }

    val items = remember(period) {
        VerifiedIslamicData.MORNING_EVENING_ADHKAR.filter {
            period == "ALL" || it.period == "BOTH" || it.period == period
        }
    }

    val screenTheme = when (period) {
        "MORNING" -> AmolJewelTheme.GOLDEN
        "EVENING" -> AmolJewelTheme.PURPLE
        else -> AmolJewelTheme.TURQUOISE
    }

    FeatureScaffold(title, onBack, theme = screenTheme) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = period == "MORNING",
                    onClick = { period = "MORNING" },
                    label = { Text("সকাল", fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldDeep,
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = period == "EVENING",
                    onClick = { period = "EVENING" },
                    label = { Text("সন্ধ্যা", fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PurplePrimary,
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = period == "ALL",
                    onClick = { period = "ALL" },
                    label = { Text("সকল আজকার", fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AmolJewelTheme.TURQUOISE.gradientStart,
                        selectedLabelColor = Color.White
                    )
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    val current = counts[item.id] ?: 0
                    val done = current >= item.repeatTarget
                    val cardTheme = if (done) AmolJewelTheme.EMERALD else screenTheme
                    PremiumJewelCard(
                        theme = cardTheme,
                        tinted = done,
                        cornerRadius = 22.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.titleBn, fontWeight = FontWeight.Bold, color = cardTheme.accentText(), modifier = Modifier.weight(1f))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = cardTheme.tintedSurface(),
                                    border = BorderStroke(1.dp, cardTheme.borderColor())
                                ) {
                                    Text(
                                        text = "$current / ${item.repeatTarget}",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = cardTheme.accentText()
                                    )
                                }
                            }
                            Text(
                                text = item.arabic,
                                fontSize = 22.sp,
                                lineHeight = 36.sp,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("উচ্চারণ: ${item.pronunciationBn}", style = MaterialTheme.typography.bodyMedium)
                            Text("অর্থ: ${item.meaningBn}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("সূত্র: ${item.reference}", style = MaterialTheme.typography.labelMedium, color = cardTheme.accentText())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { counts[item.id] = (current + 1).coerceAtMost(item.repeatTarget) },
                                    colors = ButtonDefaults.buttonColors(containerColor = cardTheme.gradientStart),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (done) "সম্পন্ন হয়েছে ✓" else "পাঠ গণনা করুন (+১)", fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = { counts[item.id] = 0 }) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset", tint = cardTheme.accentText())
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
fun PrivacyPolicyScreen(
    title: String,
    onBack: () -> Unit
) {
    FeatureScaffold(title, onBack, theme = AmolJewelTheme.EMERALD) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PremiumJewelCard(theme = AmolJewelTheme.EMERALD, tinted = true, cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(icon = Icons.Rounded.Shield, theme = AmolJewelTheme.EMERALD, size = 40.dp, iconSize = 20.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("আজকের আমল নামা — গোপনীয়তা নীতি", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        }
                        Text(
                            "১. কোনো লগইন বা অ্যাকাউন্টের প্রয়োজন নেই: আপনার নামাজ, তাসবিহ, রোজা ও কুরআনের অগ্রগতি কেবল আপনার ডিভাইসের ভেতরেই (Room Database ও DataStore) সংরক্ষিত থাকে।",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "২. লোকেশন ব্যবহারের উদ্দেশ্য: আপনার এলাকার সঠিক নামাজ, সেহরি, ইফতার ও কিবলার দিক নির্ণয়ের জন্য কেবল GPS অথবা আপনার নির্বাচিত শহরের অক্ষাংশ-দ্রাঘিমাংশ ব্যবহার করা হয়। কোনো লোকেশন তথ্য সংরক্ষণ বা বিক্রি করা হয় না।",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "৩. নোটিফিকেশন ও অ্যালার্ম অনুমতি: কেবল আপনার চালু করা ৫ ওয়াক্ত আজান ও সেহরি-ইফতার রিমাইন্ডারের জন্য AlarmManager ও Foreground Service ব্যবহৃত হয়।",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "৪. অফলাইন নিরাপত্তা ও ব্যাকআপ: কুরআনের সূরা ও রমজানের সময়সূচি একবার লোড হলে অফলাইনে ব্যবহারের জন্য ডিভাইসে ক্যাশ হয়। ব্যাকআপ JSON কেবল আপনি শেয়ার করলে তবেই এক্সপোর্ট হয়।",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "English Summary: Ajker Amol Nama stores all worship logs strictly offline on your device. No account, no analytics tracking, and no personal data collection. GPS coordinates are used solely to query AlAdhan prayer timetables and compute Qibla direction.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
