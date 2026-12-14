package com.ajkeramolnama.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ajkeramolnama.app.data.local.AppUserPrefs
import com.ajkeramolnama.app.data.local.DailyAmalEntity
import com.ajkeramolnama.app.data.local.VerifiedIslamicData
import com.ajkeramolnama.app.data.model.HadithItem
import com.ajkeramolnama.app.data.model.PrayerKey
import com.ajkeramolnama.app.data.model.PrayerTimesData
import com.ajkeramolnama.app.data.model.RemoteAnnouncement
import com.ajkeramolnama.app.data.model.RemoteAppConfig
import com.ajkeramolnama.app.ui.navigation.Routes
import com.ajkeramolnama.app.ui.theme.AmolJewelTheme
import com.ajkeramolnama.app.ui.theme.DeepIslamicGreen
import com.ajkeramolnama.app.ui.theme.GoldBright
import com.ajkeramolnama.app.ui.theme.GoldenYellow
import com.ajkeramolnama.app.ui.theme.JewelIconMedallion
import com.ajkeramolnama.app.ui.theme.PremiumHeaderBox
import com.ajkeramolnama.app.ui.theme.PremiumJewelCard
import com.ajkeramolnama.app.ui.theme.RichEmerald
import com.ajkeramolnama.app.ui.theme.RoyalGreen
import com.ajkeramolnama.app.ui.theme.TurquoisePrimary
import com.ajkeramolnama.app.ui.viewmodel.NextPrayerCountdown
import com.ajkeramolnama.app.ui.viewmodel.PrayerUiState
import com.ajkeramolnama.app.util.UiStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class QuickDockItem(
    val label: String,
    val icon: ImageVector,
    val route: String,
    val theme: AmolJewelTheme
)

@Composable
fun HomeScreen(
    strings: UiStrings,
    prefs: AppUserPrefs,
    todayAmal: DailyAmalEntity,
    prayerState: PrayerUiState,
    countdown: NextPrayerCountdown?,
    tasbihDailyTotal: Int,
    appConfig: RemoteAppConfig? = null,
    announcements: List<RemoteAnnouncement> = emptyList(),
    hadiths: List<HadithItem> = VerifiedIslamicData.HADITHS,
    onRequestLocationPermission: () -> Unit,
    onRefreshPrayerTimes: () -> Unit,
    onTogglePrayer: (PrayerKey) -> Unit,
    onUpdateAmal: ((DailyAmalEntity) -> DailyAmalEntity) -> Unit,
    onOpenRoute: (String) -> Unit
) {
    val bnDate = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("bn", "BD")).format(Date())
    val enDate = SimpleDateFormat("d MMM yyyy", Locale.ENGLISH).format(Date())
    val arGregorianDate = SimpleDateFormat("d MMMM yyyy", Locale("ar")).format(Date())

    val activePrayerData = when (prayerState) {
        is PrayerUiState.Ready -> prayerState.data
        is PrayerUiState.Error -> prayerState.cached
        else -> prefs.cachedPrayerTimes
    }

    val safeHadiths = remember(hadiths) { hadiths.ifEmpty { VerifiedIslamicData.HADITHS } }
    val dailyHadith = remember(safeHadiths) {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        safeHadiths[dayOfYear % safeHadiths.size]
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Royal Green -> Emerald -> Turquoise Gradient Hero Header
        item {
            PremiumHeaderBox(
                gradientColors = listOf(RoyalGreen, DeepIslamicGreen, RichEmerald, TurquoisePrimary)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.greeting,
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "$bnDate · $enDate",
                                color = Color(0xFFD1FAE5),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            val hijriLabel = activePrayerData?.let {
                                val arMonth = it.hijriMonthAr.ifBlank { "" }
                                "${it.hijriDate}${if (arMonth.isNotBlank()) " · $arMonth" else ""}"
                            } ?: arGregorianDate
                            Text(
                                text = hijriLabel,
                                color = GoldBright,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(GoldenYellow.copy(alpha = 0.28f), Color.White.copy(alpha = 0.08f))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            IslamicBookCrescentLogo(modifier = Modifier.size(54.dp))
                        }
                    }

                    // Location Glassmorphic Bar
                    val locText = when (prayerState) {
                        is PrayerUiState.Ready -> prayerState.data.locationLabel
                        is PrayerUiState.Error -> prayerState.cached?.locationLabel ?: prefs.locationName.ifBlank { "GPS unavailable" }
                        is PrayerUiState.PermissionDenied -> "Location permission required"
                        is PrayerUiState.Loading -> "Fetching prayer times..."
                        is PrayerUiState.Idle -> prefs.locationName.ifBlank { "Waiting for GPS..." }
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onOpenRoute(Routes.SETTINGS) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$locText${if (prefs.isManualLocation) " (ম্যানুয়াল)" else ""}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = onRefreshPrayerTimes,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = strings.refreshLocation,
                                    tint = GoldBright,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Daily Amal & Prayer Completion Glass Summary
                    Surface(
                        color = Color.Black.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${strings.dailyAmalScore}: ${todayAmal.overallAmalPercentage}%",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${strings.prayerCompletion}: ${todayAmal.completedFardCount}/5",
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { todayAmal.overallAmalPercentage / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = GoldenYellow,
                                trackColor = Color.White.copy(alpha = 0.22f)
                            )
                        }
                    }
                }
            }
        }

        // Balanced 5-Column Colorful Quick Access Dock (No edge truncation!)
        item {
            val quickTools = listOf(
                QuickDockItem("রমজান", Icons.Rounded.CalendarMonth, Routes.RAMADAN, AmolJewelTheme.PURPLE),
                QuickDockItem("আজান", Icons.Rounded.Alarm, Routes.AZAN_ALARMS, AmolJewelTheme.SOFT_PINK),
                QuickDockItem("তাসবিহ", Icons.Rounded.TouchApp, Routes.TASBIH, AmolJewelTheme.SKY_BLUE),
                QuickDockItem("কিবলা", Icons.Rounded.Explore, Routes.QIBLA, AmolJewelTheme.TURQUOISE),
                QuickDockItem("যাকাত", Icons.Rounded.Calculate, Routes.ZAKAT, AmolJewelTheme.GOLDEN)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickTools.forEach { tool ->
                    PremiumJewelCard(
                        theme = tool.theme,
                        modifier = Modifier.weight(1f),
                        cornerRadius = 18.dp,
                        onClick = { onOpenRoute(tool.route) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            JewelIconMedallion(
                                icon = tool.icon,
                                theme = tool.theme,
                                size = 38.dp,
                                iconSize = 19.dp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = tool.label,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = tool.theme.accentText(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (appConfig?.maintenanceMode == true && appConfig.maintenanceMessage.isNotBlank()) {
            item {
                PremiumJewelCard(
                    theme = AmolJewelTheme.SOFT_PINK,
                    tinted = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    cornerRadius = 18.dp
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        JewelIconMedallion(
                            icon = Icons.Rounded.WarningAmber,
                            theme = AmolJewelTheme.SOFT_PINK,
                            size = 34.dp,
                            iconSize = 18.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = appConfig.maintenanceMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmolJewelTheme.SOFT_PINK.accentText(),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        val topAnnouncement = announcements.firstOrNull()
        val bannerTitle = when {
            appConfig?.showBanner == true && appConfig.bannerMessage.isNotBlank() ->
                appConfig.bannerTitle.ifBlank { "অ্যাডমিন বিজ্ঞপ্তি" }
            topAnnouncement != null -> topAnnouncement.title
            else -> ""
        }
        val bannerBody = when {
            appConfig?.showBanner == true && appConfig.bannerMessage.isNotBlank() ->
                appConfig.bannerMessage
            topAnnouncement != null -> topAnnouncement.body
            else -> ""
        }
        if (bannerBody.isNotBlank()) {
            item {
                PremiumJewelCard(
                    theme = AmolJewelTheme.GOLDEN,
                    tinted = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    cornerRadius = 18.dp
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        JewelIconMedallion(
                            icon = Icons.Rounded.NotificationsActive,
                            theme = AmolJewelTheme.GOLDEN,
                            size = 34.dp,
                            iconSize = 18.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bannerTitle,
                                fontWeight = FontWeight.Bold,
                                color = AmolJewelTheme.GOLDEN.accentText()
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = bannerBody,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }

        // Next Prayer Countdown & Prayer Times Card
        item {
            PremiumJewelCard(
                theme = AmolJewelTheme.EMERALD,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                cornerRadius = 24.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (prayerState) {
                        is PrayerUiState.Loading -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = AmolJewelTheme.EMERALD.accentText()
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Aladhan API থেকে নামাজের সময় লোড হচ্ছে...")
                            }
                        }

                        is PrayerUiState.PermissionDenied -> {
                            Text(
                                text = "সঠিক নামাজের সময়ের জন্য GPS অনুমতি দিন অথবা সেটিংস থেকে শহর নির্বাচন করুন।",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onRequestLocationPermission,
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGreen),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(strings.grantLocationPermission)
                                }
                                OutlinedButton(onClick = { onOpenRoute(Routes.SETTINGS) }) {
                                    Text("শহর বেছে নিন")
                                }
                            }
                        }

                        is PrayerUiState.Error -> {
                            Text(
                                text = "নেটওয়ার্ক বা লোকেশন ত্রুটি: ${prayerState.message}",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            OutlinedButton(onClick = onRefreshPrayerTimes) {
                                Text(strings.refreshLocation)
                            }
                            prayerState.cached?.let {
                                PrayerTimesChecklist(strings, it, countdown, todayAmal, onTogglePrayer)
                            }
                        }

                        is PrayerUiState.Ready -> {
                            PrayerTimesChecklist(strings, prayerState.data, countdown, todayAmal, onTogglePrayer)
                        }

                        is PrayerUiState.Idle -> {
                            Text("লোকেশন তথ্য সংগ্রহ করা হচ্ছে...")
                        }
                    }
                }
            }
        }

        // Tahajjud (Purple) + Tasbih (Sky Blue) Quick Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PremiumJewelCard(
                    theme = AmolJewelTheme.PURPLE,
                    tinted = todayAmal.tahajjud,
                    modifier = Modifier.weight(1f),
                    cornerRadius = 22.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        JewelIconMedallion(
                            icon = Icons.Rounded.NightsStay,
                            theme = AmolJewelTheme.PURPLE,
                            size = 42.dp,
                            iconSize = 21.dp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = strings.tahajjud,
                            fontWeight = FontWeight.Bold,
                            color = AmolJewelTheme.PURPLE.accentText()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (todayAmal.tahajjud) "সম্পন্ন" else "বাকি",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Switch(
                                checked = todayAmal.tahajjud,
                                onCheckedChange = { checked ->
                                    onUpdateAmal { it.copy(tahajjud = checked) }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = AmolJewelTheme.PURPLE.gradientEnd
                                )
                            )
                        }
                    }
                }

                PremiumJewelCard(
                    theme = AmolJewelTheme.SKY_BLUE,
                    modifier = Modifier.weight(1f),
                    cornerRadius = 22.dp,
                    onClick = { onOpenRoute(Routes.TASBIH) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        JewelIconMedallion(
                            icon = Icons.Rounded.TouchApp,
                            theme = AmolJewelTheme.SKY_BLUE,
                            size = 42.dp,
                            iconSize = 21.dp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = strings.tasbih,
                            fontWeight = FontWeight.Bold,
                            color = AmolJewelTheme.SKY_BLUE.accentText()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$tasbihDailyTotal",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmolJewelTheme.SKY_BLUE.accentText()
                        )
                        Text(
                            text = "আজকের জিকির",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quran Progress Card (Turquoise Theme)
        item {
            PremiumJewelCard(
                theme = AmolJewelTheme.TURQUOISE,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                cornerRadius = 22.dp,
                onClick = { onOpenRoute(Routes.QURAN) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    JewelIconMedallion(
                        icon = Icons.Rounded.AutoStories,
                        theme = AmolJewelTheme.TURQUOISE,
                        size = 48.dp,
                        iconSize = 23.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.quranProgress,
                            fontWeight = FontWeight.Bold,
                            color = AmolJewelTheme.TURQUOISE.accentText()
                        )
                        Text(
                            text = "সর্বশেষ: সূরা ${prefs.lastReadSurah}, আয়াত ${prefs.lastReadAyah} · আজ ${todayAmal.quranPages} পৃষ্ঠা",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = { onUpdateAmal { it.copy(quranPages = it.quranPages + 1) } },
                        shape = CircleShape,
                        color = AmolJewelTheme.TURQUOISE.tintedSurface(),
                        border = BorderStroke(1.dp, AmolJewelTheme.TURQUOISE.borderColor())
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add Quran Page",
                            tint = AmolJewelTheme.TURQUOISE.accentText(),
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }

        // Daily Hadith / Quote Card (Golden Yellow Warm Cream Accent)
        item {
            PremiumJewelCard(
                theme = AmolJewelTheme.GOLDEN,
                tinted = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                cornerRadius = 22.dp,
                onClick = { onOpenRoute(Routes.HADITH) }
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        JewelIconMedallion(
                            icon = Icons.Rounded.FormatQuote,
                            theme = AmolJewelTheme.GOLDEN,
                            size = 32.dp,
                            iconSize = 17.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.dailyHadithTitle,
                            fontWeight = FontWeight.Bold,
                            color = AmolJewelTheme.GOLDEN.accentText()
                        )
                    }
                    Text(
                        text = dailyHadith.arabic,
                        fontSize = 19.sp,
                        lineHeight = 32.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(dailyHadith.bengaliText, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = dailyHadith.source,
                        style = MaterialTheme.typography.labelMedium,
                        color = AmolJewelTheme.GOLDEN.accentText()
                    )
                }
            }
        }

        // Daily Good Deeds Checklist (Soft Pink + Emerald Accent)
        item {
            PremiumJewelCard(
                theme = AmolJewelTheme.SOFT_PINK,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                cornerRadius = 22.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(
                                icon = Icons.Rounded.VolunteerActivism,
                                theme = AmolJewelTheme.SOFT_PINK,
                                size = 34.dp,
                                iconSize = 18.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.dailyGoodDeeds,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )
                        }
                        Surface(
                            onClick = { onOpenRoute(Routes.AMAL_TRACKER) },
                            shape = RoundedCornerShape(10.dp),
                            color = AmolJewelTheme.SOFT_PINK.tintedSurface()
                        ) {
                            Text(
                                text = "সব দেখুন",
                                color = AmolJewelTheme.SOFT_PINK.accentText(),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    GoodDeedCheckRow(
                        title = "সকাল-সন্ধ্যার জিকির",
                        checked = todayAmal.morningEveningDhikr,
                        theme = AmolJewelTheme.GOLDEN
                    ) { v ->
                        onUpdateAmal { it.copy(morningEveningDhikr = v) }
                    }
                    GoodDeedCheckRow(
                        title = "সদকা বা মানুষের উপকার",
                        checked = todayAmal.charityOrKindness,
                        theme = AmolJewelTheme.SOFT_PINK
                    ) { v ->
                        onUpdateAmal { it.copy(charityOrKindness = v) }
                    }
                    GoodDeedCheckRow(
                        title = "পিতা-মাতার খেদমত ও দোয়া",
                        checked = todayAmal.parentsRespect,
                        theme = AmolJewelTheme.PURPLE
                    ) { v ->
                        onUpdateAmal { it.copy(parentsRespect = v) }
                    }
                    GoodDeedCheckRow(
                        title = "১০০ বার ইস্তিগফার ও দরুদ",
                        checked = todayAmal.istighfar100 && todayAmal.durood100,
                        theme = AmolJewelTheme.TURQUOISE
                    ) { v ->
                        onUpdateAmal { it.copy(istighfar100 = v, durood100 = v) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerTimesChecklist(
    strings: UiStrings,
    data: PrayerTimesData,
    countdown: NextPrayerCountdown?,
    todayAmal: DailyAmalEntity,
    onTogglePrayer: (PrayerKey) -> Unit
) {
    countdown?.let { cd ->
        val nextName = when (cd.prayerKey) {
            PrayerKey.FAJR -> strings.fajr
            PrayerKey.DHUHR -> strings.dhuhr
            PrayerKey.ASR -> strings.asr
            PrayerKey.MAGHRIB -> strings.maghrib
            PrayerKey.ISHA -> strings.isha
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        listOf(RoyalGreen, Color(0xFF8A6D1F), GoldenYellow)
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${strings.nextPrayer}: $nextName (${cd.targetTime})",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = data.hijriDate,
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldBright
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF7A5C00).copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.8f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.AccessTime,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = cd.remainingText,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = GoldBright
                        )
                    }
                }
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (data.imsak.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = AmolJewelTheme.PURPLE.tintedSurface(),
                border = BorderStroke(1.dp, AmolJewelTheme.PURPLE.borderColor())
            ) {
                Text(
                    text = "সেহরি শেষ: ${data.imsak}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = AmolJewelTheme.PURPLE.accentText(),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        } else {
            Spacer(modifier = Modifier.width(1.dp))
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = AmolJewelTheme.GOLDEN.tintedSurface(),
            border = BorderStroke(1.dp, AmolJewelTheme.GOLDEN.borderColor())
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Icon(
                    Icons.Rounded.WbSunny,
                    contentDescription = null,
                    tint = AmolJewelTheme.GOLDEN.accentText(),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "${strings.sunrise}: ${data.sunrise}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = AmolJewelTheme.GOLDEN.accentText()
                )
            }
        }
    }

    val rows = listOf(
        Triple(PrayerKey.FAJR to AmolJewelTheme.GOLDEN, strings.fajr, data.fajr to todayAmal.fajr),
        Triple(PrayerKey.DHUHR to AmolJewelTheme.GOLDEN, strings.dhuhr, data.dhuhr to todayAmal.dhuhr),
        Triple(PrayerKey.ASR to AmolJewelTheme.TURQUOISE, strings.asr, data.asr to todayAmal.asr),
        Triple(PrayerKey.MAGHRIB to AmolJewelTheme.SOFT_PINK, strings.maghrib, data.maghrib to todayAmal.maghrib),
        Triple(PrayerKey.ISHA to AmolJewelTheme.PURPLE, strings.isha, data.isha to todayAmal.isha)
    )
    val prayerIcons = mapOf(
        PrayerKey.FAJR to Icons.Rounded.NightsStay,
        PrayerKey.DHUHR to Icons.Rounded.WbSunny,
        PrayerKey.ASR to Icons.Rounded.WbCloudy,
        PrayerKey.MAGHRIB to Icons.Rounded.WbTwilight,
        PrayerKey.ISHA to Icons.Rounded.Bedtime
    )

    rows.forEach { (keyTheme, label, pair) ->
        val (key, rowTheme) = keyTheme
        val (timeStr, checked) = pair
        val isNext = countdown?.prayerKey == key
        Surface(
            onClick = { onTogglePrayer(key) },
            shape = RoundedCornerShape(20.dp),
            color = if (isNext) Color(0xFFFFF1CC) else rowTheme.tintedSurface(),
            border = BorderStroke(
                width = if (isNext) 1.5.dp else 1.dp,
                color = if (isNext) GoldenYellow else rowTheme.borderColor()
            ),
            shadowElevation = if (isNext) 6.dp else 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(rowTheme.badgeBrush()),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = prayerIcons[key] ?: Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = label,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = if (isNext) RoyalGreen else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = timeStr,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = rowTheme.accentText()
                    )
                    if (isNext) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GoldenYellow
                        ) {
                            Text(
                                text = "আসছে",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5C4300),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Icon(
                    imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (checked) rowTheme.accentText() else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
private fun GoodDeedCheckRow(
    title: String,
    checked: Boolean,
    theme: AmolJewelTheme,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (checked) theme.tintedSurface() else Color.Transparent)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 3.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = theme.gradientEnd,
                checkmarkColor = Color.White
            )
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
            color = if (checked) theme.accentText() else MaterialTheme.colorScheme.onSurface
        )
    }
}
