package com.ajkeramolnama.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ajkeramolnama.app.data.local.AppUserPrefs
import com.ajkeramolnama.app.data.local.BookmarkEntity
import com.ajkeramolnama.app.data.model.AyahItem
import com.ajkeramolnama.app.data.model.SurahSummary
import com.ajkeramolnama.app.ui.theme.AmolJewelTheme
import com.ajkeramolnama.app.ui.theme.DeepIslamicGreen
import com.ajkeramolnama.app.ui.theme.GoldBright
import com.ajkeramolnama.app.ui.theme.GoldenYellow
import com.ajkeramolnama.app.ui.theme.JewelIconMedallion
import com.ajkeramolnama.app.ui.theme.PremiumHeaderBox
import com.ajkeramolnama.app.ui.theme.PremiumJewelCard
import com.ajkeramolnama.app.ui.theme.RoyalGreen
import com.ajkeramolnama.app.ui.theme.TurquoiseDeep
import com.ajkeramolnama.app.ui.theme.TurquoisePrimary
import com.ajkeramolnama.app.util.QuranAudioState
import com.ajkeramolnama.app.util.UiStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuranScreen(
    strings: UiStrings,
    prefs: AppUserPrefs,
    surahs: List<SurahSummary>,
    cachedSurahNumbers: Set<Int>,
    isLoading: Boolean,
    errorMsg: String?,
    bookmarks: List<BookmarkEntity>,
    onRetry: () -> Unit,
    onOpenSurah: (Int, String, Int) -> Unit,
    onDownloadSurah: (Int, String) -> Unit,
    onOpenJuz: (Int) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }

    val parsedJump = remember(search) {
        val m = Regex("^(\\d{1,3}):(\\d{1,3})$").matchEntire(search.trim())
        if (m != null) {
            val s = m.groupValues[1].toIntOrNull()
            val a = m.groupValues[2].toIntOrNull()
            if (s != null && s in 1..114 && a != null && a >= 1) s to a else null
        } else null
    }

    val filteredSurahs = remember(surahs, search) {
        if (search.isBlank()) surahs
        else surahs.filter {
            it.bengaliName.contains(search, ignoreCase = true) ||
                it.englishName.contains(search, ignoreCase = true) ||
                it.arabicName.contains(search) ||
                it.number.toString() == search.trim()
        }
    }

    val quickLinks = listOf(
        Triple("আয়াতুল কুরসী (২:২৫৫)" to AmolJewelTheme.GOLDEN, 2 to 255, "সূরা আল-বাকারা (২:২৫৫)"),
        Triple("সূরা ইয়াসিন" to AmolJewelTheme.TURQUOISE, 36 to 1, "সূরা ইয়াসিন"),
        Triple("সূরা আল-মুলক" to AmolJewelTheme.PURPLE, 67 to 1, "সূরা আল-মুলক"),
        Triple("সূরা আল-কাহফ" to AmolJewelTheme.SKY_BLUE, 18 to 1, "সূরা আল-কাহফ"),
        Triple("সূরা আর-রহমান" to AmolJewelTheme.SOFT_PINK, 55 to 1, "সূরা আর-রহমান"),
        Triple("শেষ ১০ সূরা (১০৫–১১৪)" to AmolJewelTheme.EMERALD, 105 to 1, "সূরা আল-ফীল")
    )

    val surahPalette = listOf(
        AmolJewelTheme.TURQUOISE,
        AmolJewelTheme.EMERALD,
        AmolJewelTheme.SKY_BLUE,
        AmolJewelTheme.PURPLE,
        AmolJewelTheme.GOLDEN,
        AmolJewelTheme.SOFT_PINK
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Royal Green -> Turquoise Gradient Hero Header + Progress
        PremiumHeaderBox(
            gradientColors = listOf(RoyalGreen, DeepIslamicGreen, TurquoiseDeep, TurquoisePrimary)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.tabQuran,
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        val pct = ((prefs.totalQuranAyahsRead / 6236f) * 100f).coerceIn(0f, 100f)
                        Text(
                            text = "সর্বশেষ পাঠ: সূরা ${prefs.lastReadSurah}:${prefs.lastReadAyah} · অফলাইন সূরা: ${cachedSurahNumbers.size}/১১৪ · ${pct.toInt()}%",
                            color = Color(0xFFCCFBF1),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    JewelIconMedallion(
                        icon = Icons.Rounded.AutoStories,
                        theme = AmolJewelTheme.GOLDEN,
                        size = 44.dp,
                        iconSize = 22.dp
                    )
                }
                val pct = ((prefs.totalQuranAyahsRead / 6236f) * 100f).coerceIn(0f, 100f)
                LinearProgressIndicator(
                    progress = { pct / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = GoldenYellow,
                    trackColor = Color.White.copy(alpha = 0.25f)
                )
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = AmolJewelTheme.TURQUOISE.accentText(),
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    height = 3.dp,
                    color = TurquoisePrimary
                )
            }
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(strings.surahsTab, fontWeight = FontWeight.Bold) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(strings.juzTab, fontWeight = FontWeight.Bold) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(strings.bookmarksTab, fontWeight = FontWeight.Bold) })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            placeholder = { Text(strings.searchSurah) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TurquoisePrimary) },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TurquoisePrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (parsedJump != null) {
                        val (sNum, aNum) = parsedJump
                        item {
                            Button(
                                onClick = { onOpenSurah(sNum, "সূরা $sNum (আয়াত $aNum)", aNum) },
                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("সরাসরি যান: সূরা $sNum : আয়াত $aNum →", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Colorful Quick Links
                    item {
                        Text(
                            text = strings.quickLinks,
                            fontWeight = FontWeight.Bold,
                            color = AmolJewelTheme.TURQUOISE.accentText()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            quickLinks.forEach { (labelTheme, target, title) ->
                                val (label, chipTheme) = labelTheme
                                Surface(
                                    onClick = { onOpenSurah(target.first, title, target.second) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = chipTheme.tintedSurface(),
                                    border = BorderStroke(1.dp, chipTheme.borderColor())
                                ) {
                                    Text(
                                        text = label,
                                        color = chipTheme.accentText(),
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (isLoading) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = TurquoisePrimary)
                            }
                        }
                    } else if (errorMsg != null && surahs.isEmpty()) {
                        item {
                            PremiumJewelCard(theme = AmolJewelTheme.SOFT_PINK) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("ত্রুটি: $errorMsg", color = MaterialTheme.colorScheme.error)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(onClick = onRetry) { Text("পুনরায় চেষ্টা করুন") }
                                }
                            }
                        }
                    } else {
                        items(filteredSurahs, key = { it.number }) { surah ->
                            val isOfflineReady = surah.number in cachedSurahNumbers
                            val rowTheme = surahPalette[(surah.number - 1) % surahPalette.size]
                            PremiumJewelCard(
                                theme = rowTheme,
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 20.dp,
                                onClick = { onOpenSurah(surah.number, "${surah.number}. ${surah.bengaliName}", 1) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(rowTheme.badgeBrush()),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${surah.number}",
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(surah.bengaliName, fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                                        Text(
                                            text = "${surah.englishName} · ${surah.numberOfAyahs} আয়াত",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = surah.arabicName,
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = rowTheme.accentText()
                                        )
                                        IconButton(
                                            onClick = { onDownloadSurah(surah.number, surah.bengaliName) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isOfflineReady) Icons.Rounded.CheckCircle else Icons.Rounded.Download,
                                                contentDescription = "Offline cache",
                                                tint = if (isOfflineReady) AmolJewelTheme.EMERALD.accentText() else rowTheme.accentText(),
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items((1..30).toList()) { juz ->
                        val juzTheme = surahPalette[(juz - 1) % surahPalette.size]
                        PremiumJewelCard(
                            theme = juzTheme,
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 18.dp,
                            onClick = { onOpenJuz(juz) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(juzTheme.badgeBrush()),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$juz", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("পারা $juz (Juz $juz)", fontWeight = FontWeight.Bold)
                                }
                                Text("পড়ুন →", color = juzTheme.accentText(), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            2 -> {
                val ayahBookmarks = bookmarks.filter { it.type == "AYAH" }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (ayahBookmarks.isEmpty()) {
                        item {
                            PremiumJewelCard(theme = AmolJewelTheme.GOLDEN, tinted = true) {
                                Text(
                                    text = "কোনো আয়াত বুকমার্ক করা নেই।",
                                    color = AmolJewelTheme.GOLDEN.accentText(),
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        items(ayahBookmarks, key = { it.id }) { bm ->
                            PremiumJewelCard(
                                theme = AmolJewelTheme.GOLDEN,
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 20.dp,
                                onClick = {
                                    if (bm.surahNumber > 0) {
                                        onOpenSurah(bm.surahNumber, bm.title, bm.ayahNumber.coerceAtLeast(1))
                                    }
                                }
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(bm.title, fontWeight = FontWeight.Bold, color = AmolJewelTheme.GOLDEN.accentText())
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = bm.arabicText,
                                        fontSize = 22.sp,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(bm.bengaliText, style = MaterialTheme.typography.bodyMedium)
                                }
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
fun QuranReaderScreen(
    title: String,
    ayahs: List<AyahItem>,
    initialAyahNumber: Int,
    isLoading: Boolean,
    errorMsg: String?,
    arabicFontScale: Float,
    translationFontScale: Float,
    bookmarks: List<BookmarkEntity>,
    audioState: QuranAudioState,
    onPlayPauseAudio: (AyahItem) -> Unit,
    onStopAudio: () -> Unit,
    onToggleRepeatAudio: () -> Unit,
    onBack: () -> Unit,
    onToggleBookmark: (BookmarkEntity) -> Unit,
    onMarkLastRead: (Int, Int) -> Unit
) {
    var showBengali by remember { mutableStateOf(true) }
    var showEnglish by remember { mutableStateOf(true) }
    var showTranslit by remember { mutableStateOf(true) }
    val listState = rememberLazyListState()

    LaunchedEffect(ayahs, initialAyahNumber) {
        if (ayahs.isNotEmpty() && initialAyahNumber > 1) {
            val idx = ayahs.indexOfFirst { it.numberInSurah == initialAyahNumber }
            if (idx >= 0) {
                listState.scrollToItem(idx)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, color = Color.White, maxLines = 1, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TurquoiseDeep)
            )
        },
        bottomBar = {
            if (audioState.activeGlobalNumber != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(RoyalGreen, TurquoiseDeep, TurquoisePrimary)))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "তিলাওয়াত: সূরা ${audioState.activeSurahNumber} · আয়াত ${audioState.activeNumberInSurah}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = audioState.error ?: if (audioState.isBuffering) "লোড হচ্ছে..." else "মিশারি রশিদ আল-আফাসি",
                                color = GoldBright,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Row {
                            IconButton(onClick = onToggleRepeatAudio) {
                                Icon(
                                    imageVector = if (audioState.repeatAyah) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                    contentDescription = "Repeat Ayah",
                                    tint = if (audioState.repeatAyah) GoldBright else Color.White
                                )
                            }
                            IconButton(
                                onClick = {
                                    ayahs.firstOrNull { it.globalNumber == audioState.activeGlobalNumber }?.let(onPlayPauseAudio)
                                }
                            ) {
                                Icon(
                                    imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = Color.White
                                )
                            }
                            IconButton(onClick = onStopAudio) {
                                Icon(Icons.Rounded.Stop, contentDescription = "Stop", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = showBengali,
                    onClick = { showBengali = !showBengali },
                    label = { Text("বাংলা") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AmolJewelTheme.EMERALD.tintedSurface(),
                        selectedLabelColor = AmolJewelTheme.EMERALD.accentText()
                    )
                )
                FilterChip(
                    selected = showEnglish,
                    onClick = { showEnglish = !showEnglish },
                    label = { Text("English") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AmolJewelTheme.SKY_BLUE.tintedSurface(),
                        selectedLabelColor = AmolJewelTheme.SKY_BLUE.accentText()
                    )
                )
                FilterChip(
                    selected = showTranslit,
                    onClick = { showTranslit = !showTranslit },
                    label = { Text("উচ্চারণ") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AmolJewelTheme.PURPLE.tintedSurface(),
                        selectedLabelColor = AmolJewelTheme.PURPLE.accentText()
                    )
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = TurquoisePrimary)
                    }
                    errorMsg != null -> {
                        Text(
                            text = errorMsg,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.align(Alignment.Center).padding(24.dp)
                        )
                    }
                    else -> {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(ayahs, key = { it.globalNumber }) { ayah ->
                                val bmId = "ayah_${ayah.surahNumber}_${ayah.numberInSurah}"
                                val isBookmarked = bookmarks.any { it.id == bmId }
                                val isActiveAudio = audioState.activeGlobalNumber == ayah.globalNumber
                                PremiumJewelCard(
                                    theme = if (isActiveAudio) AmolJewelTheme.GOLDEN else AmolJewelTheme.TURQUOISE,
                                    tinted = isActiveAudio,
                                    cornerRadius = 22.dp
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = AmolJewelTheme.TURQUOISE.tintedSurface(),
                                                border = BorderStroke(1.dp, AmolJewelTheme.TURQUOISE.borderColor())
                                            ) {
                                                Text(
                                                    text = "আয়াত ${ayah.numberInSurah} · পারা ${ayah.juz}",
                                                    fontWeight = FontWeight.Bold,
                                                    color = AmolJewelTheme.TURQUOISE.accentText(),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                )
                                            }
                                            Row {
                                                IconButton(onClick = { onPlayPauseAudio(ayah) }) {
                                                    Icon(
                                                        imageVector = if (isActiveAudio && audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                        contentDescription = "Play Ayah",
                                                        tint = AmolJewelTheme.TURQUOISE.accentText()
                                                    )
                                                }
                                                IconButton(onClick = { onMarkLastRead(ayah.surahNumber, ayah.numberInSurah) }) {
                                                    Icon(
                                                        Icons.Rounded.CheckCircleOutline,
                                                        contentDescription = "Mark Last Read",
                                                        tint = AmolJewelTheme.EMERALD.accentText()
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        onToggleBookmark(
                                                            BookmarkEntity(
                                                                id = bmId,
                                                                type = "AYAH",
                                                                title = "সূরা ${ayah.surahNumber} : আয়াত ${ayah.numberInSurah}",
                                                                subtitle = "পারা ${ayah.juz}",
                                                                arabicText = ayah.arabicText,
                                                                bengaliText = ayah.bengaliText,
                                                                surahNumber = ayah.surahNumber,
                                                                ayahNumber = ayah.numberInSurah
                                                            )
                                                        )
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                        contentDescription = "Bookmark Ayah",
                                                        tint = AmolJewelTheme.GOLDEN.accentText()
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = ayah.arabicText,
                                                fontSize = (26f * arabicFontScale).sp,
                                                lineHeight = (44f * arabicFontScale).sp,
                                                textAlign = TextAlign.Right,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        if (showTranslit && ayah.transliteration.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = ayah.transliteration,
                                                fontSize = (13f * translationFontScale).sp,
                                                color = AmolJewelTheme.PURPLE.accentText()
                                            )
                                        }
                                        if (showBengali && ayah.bengaliText.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = ayah.bengaliText,
                                                fontSize = (15f * translationFontScale).sp,
                                                lineHeight = (23f * translationFontScale).sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        if (showEnglish && ayah.englishText.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = ayah.englishText,
                                                fontSize = (14f * translationFontScale).sp,
                                                lineHeight = (21f * translationFontScale).sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
}
