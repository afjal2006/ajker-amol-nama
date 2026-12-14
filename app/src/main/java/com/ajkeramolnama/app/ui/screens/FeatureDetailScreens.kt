package com.ajkeramolnama.app.ui.screens

import android.app.NotificationManager
import android.content.Context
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ajkeramolnama.app.data.local.ReminderEntity
import com.ajkeramolnama.app.data.local.TasbihHistoryEntity
import com.ajkeramolnama.app.data.local.VerifiedIslamicData
import com.ajkeramolnama.app.data.model.HadithItem
import com.ajkeramolnama.app.data.model.IslamicArticle
import com.ajkeramolnama.app.data.model.QazaCounts
import com.ajkeramolnama.app.data.model.RemoteMahfil
import com.ajkeramolnama.app.ui.theme.AmolJewelTheme
import com.ajkeramolnama.app.ui.theme.GoldBright
import com.ajkeramolnama.app.ui.theme.GoldenYellow
import com.ajkeramolnama.app.ui.theme.JewelIconMedallion
import com.ajkeramolnama.app.ui.theme.PremiumJewelCard
import com.ajkeramolnama.app.ui.theme.RoyalGreen
import com.ajkeramolnama.app.ui.theme.SkyBlueBright
import com.ajkeramolnama.app.ui.theme.SkyBlueDeep
import com.ajkeramolnama.app.ui.theme.SkyBluePrimary
import com.ajkeramolnama.app.ui.theme.TurquoiseDeep
import com.ajkeramolnama.app.ui.theme.TurquoisePrimary
import com.ajkeramolnama.app.util.QiblaMath
import com.ajkeramolnama.app.util.QiblaSensorHelper
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeatureScaffold(
    title: String,
    onBack: () -> Unit,
    theme: AmolJewelTheme = AmolJewelTheme.EMERALD,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(theme.gradientStart, theme.gradientEnd)))
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        content = content
    )
}

@Composable
fun TasbihScreen(
    count: Int,
    target: Int,
    dailyTotal: Int,
    selectedDhikrIndex: Int,
    vibrationEnabled: Boolean,
    history: List<TasbihHistoryEntity>,
    onIncrement: () -> Unit,
    onSaveAndReset: () -> Unit,
    onSelectTarget: (Int) -> Unit,
    onSelectDhikr: (Int) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    FeatureScaffold("তাসবিহ কাউন্টার", onBack, theme = AmolJewelTheme.SKY_BLUE) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(VerifiedIslamicData.DHIKR_OPTIONS) { index, pair ->
                        val selected = index == selectedDhikrIndex
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectDhikr(index) },
                            label = { Text(pair.second, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SkyBluePrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            item {
                val activeDhikr = VerifiedIslamicData.DHIKR_OPTIONS[selectedDhikrIndex]
                PremiumJewelCard(theme = AmolJewelTheme.SKY_BLUE, cornerRadius = 26.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = activeDhikr.first,
                            fontSize = 31.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmolJewelTheme.SKY_BLUE.accentText()
                        )
                        Text(
                            text = activeDhikr.second,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        Box(
                            modifier = Modifier
                                .size(214.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(SkyBlueBright.copy(alpha = 0.28f), Color.Transparent)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(188.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(SkyBlueDeep, SkyBluePrimary, TurquoisePrimary)
                                        )
                                    )
                                    .clickable { onIncrement() },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$count",
                                        fontSize = 54.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "/ $target",
                                        color = GoldBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onSaveAndReset,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AmolJewelTheme.SKY_BLUE.borderColor())
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = AmolJewelTheme.SKY_BLUE.accentText())
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("সংরক্ষণ ও রিসেট", color = AmolJewelTheme.SKY_BLUE.accentText(), fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = onIncrement,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SkyBluePrimary)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("+১ জিকির", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                PremiumJewelCard(theme = AmolJewelTheme.TURQUOISE, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("লক্ষ্য নির্ধারণ (Target)", fontWeight = FontWeight.Bold, color = AmolJewelTheme.TURQUOISE.accentText())
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(33, 100, 500, 1000).forEach { t ->
                                FilterChip(
                                    selected = target == t,
                                    onClick = { onSelectTarget(t) },
                                    label = { Text("$t", fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TurquoisePrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Vibration, contentDescription = null, tint = AmolJewelTheme.SKY_BLUE.accentText())
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("ভাইব্রেশন চালু রাখুন")
                            }
                            Switch(
                                checked = vibrationEnabled,
                                onCheckedChange = onToggleVibration,
                                colors = SwitchDefaults.colors(checkedTrackColor = SkyBluePrimary)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AmolJewelTheme.GOLDEN.tintedSurface(),
                            border = BorderStroke(1.dp, AmolJewelTheme.GOLDEN.borderColor())
                        ) {
                            Text(
                                text = "আজকের মোট জিকির: $dailyTotal",
                                fontWeight = FontWeight.Bold,
                                color = AmolJewelTheme.GOLDEN.accentText(),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            if (history.isNotEmpty()) {
                item {
                    Text(
                        text = "সংরক্ষিত ইতিহাস",
                        fontWeight = FontWeight.Bold,
                        color = AmolJewelTheme.SKY_BLUE.accentText()
                    )
                }
            }

            items(history, key = { it.id }) { entry ->
                PremiumJewelCard(theme = AmolJewelTheme.SKY_BLUE, cornerRadius = 18.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(icon = Icons.Rounded.TouchApp, theme = AmolJewelTheme.SKY_BLUE, size = 36.dp, iconSize = 18.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(entry.dhikrArabic, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text(entry.dateKey, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(
                            text = "${entry.count} / ${entry.target}",
                            fontWeight = FontWeight.ExtraBold,
                            color = AmolJewelTheme.SKY_BLUE.accentText()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QiblaCompassScreen(
    lat: Double?,
    lng: Double?,
    locationName: String,
    onRequestLocation: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var azimuth by remember { mutableFloatStateOf(0f) }
    val sensorHelper = remember {
        QiblaSensorHelper(context) { azimuth = it }
    }

    DisposableEffect(Unit) {
        if (sensorHelper.isSupported) sensorHelper.start()
        onDispose { sensorHelper.stop() }
    }

    val effectiveLat = lat ?: 23.8103
    val effectiveLng = lng ?: 90.4125
    val qiblaBearing = QiblaMath.calculateQiblaBearing(effectiveLat, effectiveLng)
    val rotationAngle = qiblaBearing - azimuth

    FeatureScaffold("কিবলা কম্পাস", onBack, theme = AmolJewelTheme.TURQUOISE) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            PremiumJewelCard(theme = AmolJewelTheme.TURQUOISE, tinted = true, cornerRadius = 24.dp) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (lat != null) locationName.ifBlank { "GPS Active" } else "GPS অনুমতি দিলে আপনার সঠিক অবস্থানের কিবলা নির্ণয় হবে (বর্তমানে ঢাকা রেফারেন্স)",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (lat == null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onRequestLocation,
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("GPS লোকেশন আপডেট করুন")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Box(modifier = Modifier.size(258.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(GoldenYellow.copy(alpha = 0.25f), Color.Transparent)
                        ),
                        radius = size.minDimension / 2f
                    )
                    drawCircle(
                        brush = Brush.linearGradient(listOf(RoyalGreen, TurquoiseDeep)),
                        radius = size.minDimension / 2f - 14f
                    )
                    drawCircle(
                        color = GoldBright.copy(alpha = 0.65f),
                        radius = size.minDimension / 2f - 14f,
                        style = Stroke(width = 5f)
                    )
                    rotate(degrees = rotationAngle) {
                        drawLine(
                            color = GoldenYellow,
                            start = Offset(center.x, center.y + 52f),
                            end = Offset(center.x, center.y - 90f),
                            strokeWidth = 11f,
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = GoldBright,
                            radius = 14f,
                            center = Offset(center.x, center.y - 94f)
                        )
                    }
                }
                JewelIconMedallion(
                    icon = Icons.Rounded.Explore,
                    theme = AmolJewelTheme.GOLDEN,
                    size = 34.dp,
                    iconSize = 18.dp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "কিবলার দিক: ${qiblaBearing.roundToInt()}°",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AmolJewelTheme.TURQUOISE.accentText()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (sensorHelper.isSupported) "ডিভাইস সমতল রাখুন (Compass Sensor সক্রিয়)" else "এই ডিভাইসে ম্যাগনেটোমিটার সেন্সর অনুপলব্ধ।",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun KazaTrackerScreen(
    counts: QazaCounts,
    onSave: (QazaCounts) -> Unit,
    onBack: () -> Unit
) {
    FeatureScaffold("কাজা নামাজ ট্র্যাকার", onBack, theme = AmolJewelTheme.GOLDEN) { padding ->
        val itemsList = listOf(
            Triple("ফজর" to AmolJewelTheme.SKY_BLUE, counts.fajr) { delta: Int -> counts.copy(fajr = (counts.fajr + delta).coerceAtLeast(0)) },
            Triple("যোহর" to AmolJewelTheme.GOLDEN, counts.dhuhr) { delta: Int -> counts.copy(dhuhr = (counts.dhuhr + delta).coerceAtLeast(0)) },
            Triple("আসর" to AmolJewelTheme.TURQUOISE, counts.asr) { delta: Int -> counts.copy(asr = (counts.asr + delta).coerceAtLeast(0)) },
            Triple("মাগরিব" to AmolJewelTheme.SOFT_PINK, counts.maghrib) { delta: Int -> counts.copy(maghrib = (counts.maghrib + delta).coerceAtLeast(0)) },
            Triple("এশা" to AmolJewelTheme.PURPLE, counts.isha) { delta: Int -> counts.copy(isha = (counts.isha + delta).coerceAtLeast(0)) },
            Triple("বিতর" to AmolJewelTheme.EMERALD, counts.witr) { delta: Int -> counts.copy(witr = (counts.witr + delta).coerceAtLeast(0)) }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(itemsList) { (labelTheme, value, updater) ->
                val (label, rowTheme) = labelTheme
                PremiumJewelCard(theme = rowTheme, cornerRadius = 20.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = rowTheme.accentText())
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                onClick = { onSave(updater(-1)) },
                                shape = CircleShape,
                                color = rowTheme.tintedSurface()
                            ) {
                                Icon(
                                    Icons.Rounded.Remove,
                                    contentDescription = "Decrease",
                                    tint = rowTheme.accentText(),
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                            Text(
                                text = "$value",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = rowTheme.accentText(),
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                            Surface(
                                onClick = { onSave(updater(1)) },
                                shape = CircleShape,
                                color = rowTheme.gradientEnd
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = "Increase",
                                    tint = Color.White,
                                    modifier = Modifier.padding(8.dp)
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
fun NearbyMosqueScreen(
    lat: Double?,
    lng: Double?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    FeatureScaffold("নিকটস্থ মসজিদ", onBack, theme = AmolJewelTheme.EMERALD) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PremiumJewelCard(theme = AmolJewelTheme.EMERALD, tinted = true, cornerRadius = 24.dp) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        JewelIconMedallion(icon = Icons.Rounded.Mosque, theme = AmolJewelTheme.EMERALD, size = 44.dp, iconSize = 22.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("আপনার আশেপাশের মসজিদ খুঁজুন", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Text(
                        text = "এই ফিচারটি আপনার ফোনের ম্যাপ অ্যাপ ব্যবহার করে বর্তমান জিপিএস অবস্থানের কাছাকাছি মসজিদসমূহ ও দিকনির্দেশনা দেখাবে। ইন্টারনেট সংযোগ প্রয়োজন।",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = {
                            val geoUri = if (lat != null && lng != null) {
                                Uri.parse("geo:$lat,$lng?q=mosque")
                            } else {
                                Uri.parse("geo:0,0?q=mosque+near+me")
                            }
                            val intent = Intent(Intent.ACTION_VIEW, geoUri)
                            runCatching { context.startActivity(intent) }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGreen),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("ম্যাপে মসজিদ দেখুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ZakatCalculatorScreen(onBack: () -> Unit) {
    var cashText by remember { mutableStateOf("") }
    var goldValueText by remember { mutableStateOf("") }
    var businessText by remember { mutableStateOf("") }
    var debtText by remember { mutableStateOf("") }
    var nisabText by remember { mutableStateOf("85000") }

    val cash = cashText.toDoubleOrNull() ?: 0.0
    val gold = goldValueText.toDoubleOrNull() ?: 0.0
    val business = businessText.toDoubleOrNull() ?: 0.0
    val debt = debtText.toDoubleOrNull() ?: 0.0
    val nisab = nisabText.toDoubleOrNull() ?: 85000.0

    val netWealth = (cash + gold + business - debt).coerceAtLeast(0.0)
    val zakatDue = if (netWealth >= nisab && nisab > 0) netWealth * 0.025 else 0.0

    FeatureScaffold("যাকাত ক্যালকুলেটর", onBack, theme = AmolJewelTheme.GOLDEN) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PremiumJewelCard(theme = AmolJewelTheme.GOLDEN, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(icon = Icons.Rounded.Calculate, theme = AmolJewelTheme.GOLDEN, size = 38.dp, iconSize = 20.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("সম্পদের হিসাব দিন", fontWeight = FontWeight.Bold, color = AmolJewelTheme.GOLDEN.accentText())
                        }
                        OutlinedTextField(
                            value = cashText,
                            onValueChange = { cashText = it },
                            label = { Text("নগদ ও ব্যাংক সঞ্চয় (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = goldValueText,
                            onValueChange = { goldValueText = it },
                            label = { Text("স্বর্ণ ও রৌপ্যের বর্তমান বাজারমূল্য (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = businessText,
                            onValueChange = { businessText = it },
                            label = { Text("ব্যবসায়িক পণ্য ও বিনিয়োগ (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = debtText,
                            onValueChange = { debtText = it },
                            label = { Text("পরিশোধযোগ্য ঋণ (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = nisabText,
                            onValueChange = { nisabText = it },
                            label = { Text("নিসাব পরিমাণ (৫২.৫ তোলা রূপার মূল্য ৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            item {
                PremiumJewelCard(
                    theme = if (zakatDue > 0) AmolJewelTheme.EMERALD else AmolJewelTheme.GOLDEN,
                    tinted = true,
                    cornerRadius = 22.dp
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("যাকাতযোগ্য নিট সম্পদ: ৳${netWealth.roundToInt()}", fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (zakatDue > 0) "প্রদেয় যাকাত (২.৫%): ৳${zakatDue.roundToInt()}"
                            else "আপনার নিট সম্পদ নিসাবের নিচে থাকায় যাকাত ফরজ হয়নি।",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp,
                            color = if (zakatDue > 0) AmolJewelTheme.EMERALD.accentText() else AmolJewelTheme.GOLDEN.accentText()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AsmaulHusnaScreen(onBack: () -> Unit) {
    val palette = listOf(
        AmolJewelTheme.GOLDEN,
        AmolJewelTheme.TURQUOISE,
        AmolJewelTheme.PURPLE,
        AmolJewelTheme.SKY_BLUE,
        AmolJewelTheme.SOFT_PINK,
        AmolJewelTheme.EMERALD
    )
    FeatureScaffold("আসমাউল হুসনা (৯৯ নাম)", onBack, theme = AmolJewelTheme.GOLDEN) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(VerifiedIslamicData.ASMAUL_HUSNA, key = { it.number }) { item ->
                val rowTheme = palette[(item.number - 1) % palette.size]
                PremiumJewelCard(theme = rowTheme, cornerRadius = 20.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(rowTheme.badgeBrush()),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${item.number}", fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.transliterationBn, fontWeight = FontWeight.Bold)
                            Text("${item.meaningBn} · ${item.meaningEn}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(item.arabic, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = rowTheme.accentText())
                    }
                }
            }
        }
    }
}

@Composable
fun HadithScreen(
    hadiths: List<HadithItem> = VerifiedIslamicData.HADITHS,
    onBack: () -> Unit
) {
    val palette = listOf(AmolJewelTheme.EMERALD, AmolJewelTheme.GOLDEN, AmolJewelTheme.TURQUOISE, AmolJewelTheme.PURPLE)
    val safeHadiths = remember(hadiths) { hadiths.ifEmpty { VerifiedIslamicData.HADITHS } }
    FeatureScaffold("নির্বাচিত সহীহ হাদিস", onBack, theme = AmolJewelTheme.EMERALD) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(safeHadiths, key = { _, h -> h.id }) { idx, h ->
                val t = palette[idx % palette.size]
                PremiumJewelCard(theme = t, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(icon = Icons.Rounded.MenuBook, theme = t, size = 32.dp, iconSize = 17.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(h.titleBn, fontWeight = FontWeight.Bold, color = t.accentText())
                        }
                        Text(h.arabic, fontSize = 21.sp, lineHeight = 36.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                        Text(h.bengaliText, style = MaterialTheme.typography.bodyLarge)
                        Text("সূত্র: ${h.source}", style = MaterialTheme.typography.labelMedium, color = t.accentText())
                    }
                }
            }
        }
    }
}

@Composable
fun RuqyahScreen(onBack: () -> Unit) {
    val palette = listOf(AmolJewelTheme.SKY_BLUE, AmolJewelTheme.PURPLE, AmolJewelTheme.TURQUOISE, AmolJewelTheme.SOFT_PINK)
    FeatureScaffold("মাসনুন রুকইয়াহ", onBack, theme = AmolJewelTheme.SKY_BLUE) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(VerifiedIslamicData.RUQYAH_ITEMS, key = { _, r -> r.id }) { idx, r ->
                val t = palette[idx % palette.size]
                PremiumJewelCard(theme = t, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(icon = Icons.Rounded.Healing, theme = t, size = 32.dp, iconSize = 17.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(r.titleBn, fontWeight = FontWeight.Bold, color = t.accentText())
                        }
                        Text(r.arabic, fontSize = 22.sp, lineHeight = 36.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                        Text(r.instructionBn, style = MaterialTheme.typography.bodyMedium)
                        Text("সূত্র: ${r.source}", style = MaterialTheme.typography.labelMedium, color = t.accentText())
                    }
                }
            }
        }
    }
}

@Composable
fun UmrahTrackerScreen(
    completedSteps: Set<String>,
    onToggleStep: (String) -> Unit,
    onBack: () -> Unit
) {
    FeatureScaffold("উমরাহ গাইড ও ট্র্যাকার", onBack, theme = AmolJewelTheme.TURQUOISE) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(VerifiedIslamicData.UMRAH_STEPS, key = { it.id }) { step ->
                val done = step.id in completedSteps
                PremiumJewelCard(
                    theme = if (done) AmolJewelTheme.EMERALD else AmolJewelTheme.TURQUOISE,
                    tinted = done,
                    cornerRadius = 20.dp,
                    onClick = { onToggleStep(step.id) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = done,
                            onCheckedChange = { onToggleStep(step.id) },
                            colors = CheckboxDefaults.colors(checkedColor = TurquoisePrimary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.FlightTakeoff, contentDescription = null, tint = AmolJewelTheme.TURQUOISE.accentText(), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(step.titleBn, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(step.descriptionBn, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MahfilScreen(
    mahfils: List<RemoteMahfil> = emptyList(),
    onBack: () -> Unit
) {
    val context = LocalContext.current
    FeatureScaffold("মাহফিল ও ইসলামিক আলোচনা", onBack, theme = AmolJewelTheme.PURPLE) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (mahfils.isNotEmpty()) {
                items(mahfils, key = { it.id }) { m ->
                    PremiumJewelCard(theme = AmolJewelTheme.EMERALD, cornerRadius = 22.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                JewelIconMedallion(icon = Icons.Rounded.Event, theme = AmolJewelTheme.EMERALD, size = 34.dp, iconSize = 18.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(m.titleBn, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AmolJewelTheme.EMERALD.accentText())
                            }
                            if (m.speakerBn.isNotBlank()) {
                                Text("বক্তা: ${m.speakerBn}", fontWeight = FontWeight.SemiBold)
                            }
                            if (m.locationBn.isNotBlank()) {
                                Text("স্থান: ${m.locationBn}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (m.scheduleText.isNotBlank()) {
                                Text("সময়সূচি: ${m.scheduleText}", style = MaterialTheme.typography.labelLarge, color = AmolJewelTheme.GOLDEN.accentText())
                            }
                            if (m.streamUrl.startsWith("https://")) {
                                OutlinedButton(
                                    onClick = {
                                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(m.streamUrl))) }
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("বিস্তারিত / লাইভ দেখুন", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            item {
                PremiumJewelCard(theme = AmolJewelTheme.PURPLE, tinted = true, cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(icon = Icons.Rounded.Event, theme = AmolJewelTheme.PURPLE, size = 42.dp, iconSize = 21.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("লাইভ ও স্থানীয় মাহফিল তথ্য", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        Text(
                            "যাচাইকৃত তথ্য ছাড়া কোনো ভুয়া মাহফিল তালিকা এখানে প্রদর্শন করা হয় না। আপনার এলাকায় চলমান দ্বীনি মজলিস বা জুমার বয়ান ম্যাপে খুঁজতে নিচের বাটনে ট্যাপ করুন।",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=Islamic+Center+Madrasa"))
                                runCatching { context.startActivity(intent) }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AmolJewelTheme.PURPLE.gradientStart),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("নিকটস্থ ইসলামিক সেন্টার খুঁজুন", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AutoSilentScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val hasPolicyAccess = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        nm.isNotificationPolicyAccessGranted
    } else true

    FeatureScaffold("নামাজে অটো-সাইলেন্ট (DND)", onBack, theme = AmolJewelTheme.SOFT_PINK) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PremiumJewelCard(
                theme = if (hasPolicyAccess) AmolJewelTheme.EMERALD else AmolJewelTheme.SOFT_PINK,
                tinted = true,
                cornerRadius = 24.dp
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        JewelIconMedallion(icon = Icons.Rounded.DoNotDisturbOn, theme = AmolJewelTheme.SOFT_PINK, size = 42.dp, iconSize = 21.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Do Not Disturb (DND) অনুমতি", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Text(
                        text = if (hasPolicyAccess) "অনুমতি সক্রিয় আছে। নামাজের সময় ফোন সাইলেন্ট করতে সিস্টেম রুল ব্যবহার করতে পারবেন।"
                        else "নামাজের সময় ফোন স্বয়ংক্রিয়ভাবে সাইলেন্ট করতে অ্যান্ড্রয়েড সিস্টেমের 'Do Not Disturb' অনুমতি প্রয়োজন।",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (!hasPolicyAccess && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        Button(
                            onClick = {
                                val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                                runCatching { context.startActivity(intent) }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AmolJewelTheme.SOFT_PINK.gradientStart),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("DND অনুমতি সেটিংস খুলুন", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WidgetGuideScreen(onBack: () -> Unit) {
    FeatureScaffold("হোম স্ক্রিন উইজেট", onBack, theme = AmolJewelTheme.SKY_BLUE) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PremiumJewelCard(theme = AmolJewelTheme.SKY_BLUE, tinted = true, cornerRadius = 24.dp) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        JewelIconMedallion(icon = Icons.Rounded.Widgets, theme = AmolJewelTheme.SKY_BLUE, size = 42.dp, iconSize = 21.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("আজকের আমল নামা উইজেট যুক্ত করুন", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Text(
                        "১. আপনার ফোনের হোম স্ক্রিনের খালি জায়গায় চেপে ধরুন।\n২. 'Widgets' অপশনে যান।\n৩. 'আজকের আমল নামা' খুঁজে হোম স্ক্রিনে টেনে আনুন।",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun RemindersScreen(
    reminders: List<ReminderEntity>,
    onToggleReminder: (ReminderEntity) -> Unit,
    onAddCustom: (String, String, Int, Int) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onBack: () -> Unit
) {
    var titleInput by remember { mutableStateOf("") }
    var messageInput by remember { mutableStateOf("") }
    var hourInput by remember { mutableStateOf("20") }
    var minuteInput by remember { mutableStateOf("0") }
    val remPalette = listOf(AmolJewelTheme.SOFT_PINK, AmolJewelTheme.PURPLE, AmolJewelTheme.TURQUOISE, AmolJewelTheme.GOLDEN)

    FeatureScaffold("রিমাইন্ডার ও নোটিফিকেশন", onBack, theme = AmolJewelTheme.SOFT_PINK) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(reminders, key = { _, it -> it.id }) { idx, rem ->
                val t = remPalette[idx % remPalette.size]
                PremiumJewelCard(theme = t, tinted = rem.enabled, cornerRadius = 20.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        JewelIconMedallion(icon = Icons.Rounded.NotificationsActive, theme = t, size = 40.dp, iconSize = 20.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rem.titleBn, fontWeight = FontWeight.Bold)
                            Text(rem.messageBn, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = String.format("সময়: %02d:%02d", rem.hour, rem.minute),
                                style = MaterialTheme.typography.labelMedium,
                                color = t.accentText()
                            )
                        }
                        if (rem.category == "CUSTOM") {
                            IconButton(onClick = { onDeleteReminder(rem.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = AmolJewelTheme.SOFT_PINK.accentText())
                            }
                        }
                        Switch(
                            checked = rem.enabled,
                            onCheckedChange = { onToggleReminder(rem) },
                            colors = SwitchDefaults.colors(checkedTrackColor = t.gradientEnd)
                        )
                    }
                }
            }

            item {
                PremiumJewelCard(theme = AmolJewelTheme.PURPLE, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(icon = Icons.Rounded.AutoAwesome, theme = AmolJewelTheme.PURPLE, size = 34.dp, iconSize = 17.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("নতুন কাস্টম রিমাইন্ডার যোগ করুন", fontWeight = FontWeight.Bold, color = AmolJewelTheme.PURPLE.accentText())
                        }
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            label = { Text("শিরোনাম (যেমন: সূরা মূলক পাঠ)") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = messageInput,
                            onValueChange = { messageInput = it },
                            label = { Text("বার্তা") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = hourInput,
                                onValueChange = { hourInput = it },
                                label = { Text("ঘণ্টা (0-23)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = minuteInput,
                                onValueChange = { minuteInput = it },
                                label = { Text("মিনিট (0-59)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Button(
                            onClick = {
                                if (titleInput.isNotBlank()) {
                                    val h = (hourInput.toIntOrNull() ?: 20).coerceIn(0, 23)
                                    val m = (minuteInput.toIntOrNull() ?: 0).coerceIn(0, 59)
                                    onAddCustom(titleInput.trim(), messageInput.trim().ifBlank { "আমল করার সময় হয়েছে।" }, h, m)
                                    titleInput = ""
                                    messageInput = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AmolJewelTheme.PURPLE.gradientStart),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("রিমাইন্ডার সেভ করুন", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ArticlesScreen(
    selectedArticleId: String?,
    articles: List<IslamicArticle> = VerifiedIslamicData.ARTICLES,
    onBack: () -> Unit
) {
    var activeId by remember(selectedArticleId) { mutableStateOf(selectedArticleId) }
    val safeArticles = remember(articles) { articles.ifEmpty { VerifiedIslamicData.ARTICLES } }
    val palette = listOf(
        AmolJewelTheme.TURQUOISE,
        AmolJewelTheme.GOLDEN,
        AmolJewelTheme.EMERALD,
        AmolJewelTheme.PURPLE,
        AmolJewelTheme.SKY_BLUE,
        AmolJewelTheme.SOFT_PINK
    )

    FeatureScaffold("ইসলামিক প্রবন্ধ ও ব্লগ", onBack, theme = AmolJewelTheme.GOLDEN) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(safeArticles, key = { _, a -> a.id }) { idx, article ->
                val expanded = activeId == article.id
                val artTheme = palette[idx % palette.size]
                PremiumJewelCard(
                    theme = artTheme,
                    tinted = expanded,
                    cornerRadius = 22.dp,
                    onClick = { activeId = if (expanded) null else article.id }
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JewelIconMedallion(icon = Icons.Rounded.Article, theme = artTheme, size = 32.dp, iconSize = 17.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${article.categoryBn} · ${article.readMinutes} মিনিট পাঠ",
                                style = MaterialTheme.typography.labelLarge,
                                color = artTheme.accentText()
                            )
                        }
                        Text(article.titleBn, fontWeight = FontWeight.Bold, fontSize = 16.5.sp)
                        Text(
                            text = if (expanded) article.bodyBn else article.summaryBn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = artTheme.tintedSurface()
                        ) {
                            Text(
                                text = if (expanded) "সংক্ষিপ্ত করুন ▲" else "সম্পূর্ণ পড়ুন ▼",
                                color = artTheme.accentText(),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
