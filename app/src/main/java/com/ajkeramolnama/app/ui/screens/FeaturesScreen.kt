package com.ajkeramolnama.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.HistoryToggleOff
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ajkeramolnama.app.ui.navigation.Routes
import com.ajkeramolnama.app.ui.theme.AmolJewelTheme
import com.ajkeramolnama.app.ui.theme.DeepIslamicGreen
import com.ajkeramolnama.app.ui.theme.GoldBright
import com.ajkeramolnama.app.ui.theme.JewelIconMedallion
import com.ajkeramolnama.app.ui.theme.PremiumHeaderBox
import com.ajkeramolnama.app.ui.theme.PremiumJewelCard
import com.ajkeramolnama.app.ui.theme.RoyalGreen
import com.ajkeramolnama.app.ui.theme.SkyBluePrimary
import com.ajkeramolnama.app.ui.theme.TurquoisePrimary
import com.ajkeramolnama.app.util.UiStrings

private data class FeatureTile(
    val title: String,
    val icon: ImageVector,
    val route: String,
    val theme: AmolJewelTheme
)

@Composable
fun FeaturesScreen(
    strings: UiStrings,
    onNavigate: (String) -> Unit
) {
    val ilmItems = listOf(
        FeatureTile("কুরআন", Icons.Rounded.AutoStories, Routes.QURAN, AmolJewelTheme.TURQUOISE),
        FeatureTile("আসমাউল হুসনা", Icons.Rounded.AutoAwesome, Routes.ASMAUL_HUSNA, AmolJewelTheme.GOLDEN),
        FeatureTile("হাদিস", Icons.Rounded.MenuBook, Routes.HADITH, AmolJewelTheme.EMERALD),
        FeatureTile("দোয়া", Icons.Rounded.VolunteerActivism, Routes.DUA, AmolJewelTheme.SOFT_PINK),
        FeatureTile("সকাল-সন্ধ্যা আজকার", Icons.Rounded.NightsStay, Routes.ADHKAR, AmolJewelTheme.PURPLE),
        FeatureTile("রুকইয়াহ ও প্রবন্ধ", Icons.Rounded.Healing, Routes.RUQYAH, AmolJewelTheme.SKY_BLUE)
    )

    val toolItems = listOf(
        FeatureTile("রমজান ক্যালেন্ডার", Icons.Rounded.CalendarMonth, Routes.RAMADAN, AmolJewelTheme.PURPLE),
        FeatureTile("আজান অ্যালার্ম", Icons.Rounded.Alarm, Routes.AZAN_ALARMS, AmolJewelTheme.SOFT_PINK),
        FeatureTile("আমল ট্র্যাকার", Icons.Rounded.CheckCircle, Routes.AMAL_TRACKER, AmolJewelTheme.EMERALD),
        FeatureTile("কিবলা কম্পাস", Icons.Rounded.Explore, Routes.QIBLA, AmolJewelTheme.TURQUOISE),
        FeatureTile("তাসবিহ", Icons.Rounded.TouchApp, Routes.TASBIH, AmolJewelTheme.SKY_BLUE),
        FeatureTile("কাজা ট্র্যাকার", Icons.Rounded.HistoryToggleOff, Routes.KAZA, AmolJewelTheme.GOLDEN),
        FeatureTile("নিকটস্থ মসজিদ", Icons.Rounded.Mosque, Routes.NEARBY_MOSQUE, AmolJewelTheme.EMERALD),
        FeatureTile("রিপোর্ট ও হিজরি", Icons.Rounded.CalendarMonth, Routes.CALENDAR_REPORTS, AmolJewelTheme.SKY_BLUE),
        FeatureTile("যাকাত ক্যালকুলেটর", Icons.Rounded.Calculate, Routes.ZAKAT, AmolJewelTheme.GOLDEN),
        FeatureTile("মাহফিল", Icons.Rounded.Event, Routes.MAHFIL, AmolJewelTheme.PURPLE),
        FeatureTile("উমরাহ ট্র্যাকার", Icons.Rounded.FlightTakeoff, Routes.UMRAH, AmolJewelTheme.TURQUOISE),
        FeatureTile("অটো-সাইলেন্ট", Icons.Rounded.DoNotDisturbOn, Routes.AUTO_SILENT, AmolJewelTheme.SOFT_PINK),
        FeatureTile("হোম স্ক্রিন উইজেট", Icons.Rounded.Widgets, Routes.WIDGET_GUIDE, AmolJewelTheme.SKY_BLUE)
    )

    val reminderItems = listOf(
        FeatureTile("আজান অ্যালার্ম", Icons.Rounded.Alarm, Routes.AZAN_ALARMS, AmolJewelTheme.SOFT_PINK),
        FeatureTile("দরুদ রিমাইন্ডার", Icons.Rounded.Favorite, Routes.REMINDERS, AmolJewelTheme.PURPLE),
        FeatureTile("ইস্তিগফার রিমাইন্ডার", Icons.Rounded.NotificationsActive, Routes.REMINDERS, AmolJewelTheme.TURQUOISE),
        FeatureTile("কাস্টম রিমাইন্ডার", Icons.Rounded.Alarm, Routes.REMINDERS, AmolJewelTheme.GOLDEN)
    )

    val blogItems = listOf(
        FeatureTile("কুরআন শিক্ষা", Icons.Rounded.School, "${Routes.ARTICLES}?id=quran_learning", AmolJewelTheme.TURQUOISE),
        FeatureTile("রমজানের খাদ্যাভ্যাস", Icons.Rounded.Restaurant, "${Routes.ARTICLES}?id=ramadan_diet", AmolJewelTheme.GOLDEN),
        FeatureTile("ইসলামিক আর্টিকেল", Icons.Rounded.Article, "${Routes.ARTICLES}?id=islamic_article", AmolJewelTheme.EMERALD),
        FeatureTile("মাসনুন আমল", Icons.Rounded.AutoAwesome, "${Routes.ARTICLES}?id=masnun_amol", AmolJewelTheme.PURPLE),
        FeatureTile("মাসআলা", Icons.Rounded.Rule, "${Routes.ARTICLES}?id=masala", AmolJewelTheme.SKY_BLUE),
        FeatureTile("প্রচলিত ভুল", Icons.Rounded.WarningAmber, "${Routes.ARTICLES}?id=common_mistakes", AmolJewelTheme.SOFT_PINK)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PremiumHeaderBox(
                gradientColors = listOf(RoyalGreen, DeepIslamicGreen, TurquoisePrimary, SkyBluePrimary)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = strings.tabFeatures,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "প্রয়োজনীয় ইসলামিক ইলম, ইবাদত টুলস, রিমাইন্ডার ও প্রবন্ধসমূহ",
                        color = GoldBright,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item { FeatureCategoryCard(strings.essentialKnowledge, Icons.Rounded.AutoStories, AmolJewelTheme.TURQUOISE, ilmItems, onNavigate) }
        item { FeatureCategoryCard(strings.toolsSection, Icons.Rounded.Widgets, AmolJewelTheme.EMERALD, toolItems, onNavigate) }
        item { FeatureCategoryCard(strings.remindersSection, Icons.Rounded.NotificationsActive, AmolJewelTheme.SOFT_PINK, reminderItems, onNavigate) }
        item { FeatureCategoryCard(strings.blogSection, Icons.Rounded.Article, AmolJewelTheme.GOLDEN, blogItems, onNavigate) }
    }
}

@Composable
private fun FeatureCategoryCard(
    title: String,
    sectionIcon: ImageVector,
    sectionTheme: AmolJewelTheme,
    items: List<FeatureTile>,
    onNavigate: (String) -> Unit
) {
    PremiumJewelCard(
        theme = sectionTheme,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        cornerRadius = 24.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                JewelIconMedallion(
                    icon = sectionIcon,
                    theme = sectionTheme,
                    size = 32.dp,
                    iconSize = 17.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = sectionTheme.accentText()
                )
            }
            Spacer(modifier = Modifier.height(14.dp))

            val rows = items.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { tile ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = tile.theme.tintedSurface(),
                                border = BorderStroke(1.dp, tile.theme.borderColor().copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onNavigate(tile.route) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    JewelIconMedallion(
                                        icon = tile.icon,
                                        theme = tile.theme,
                                        size = 46.dp,
                                        iconSize = 22.dp,
                                        contentDescription = tile.title
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = tile.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = tile.theme.accentText(),
                                        textAlign = TextAlign.Center,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
