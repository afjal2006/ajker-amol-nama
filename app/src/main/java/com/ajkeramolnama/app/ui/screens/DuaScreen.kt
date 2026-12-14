package com.ajkeramolnama.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ajkeramolnama.app.data.local.BookmarkEntity
import com.ajkeramolnama.app.data.local.VerifiedIslamicData
import com.ajkeramolnama.app.data.model.DuaCategory
import com.ajkeramolnama.app.data.model.DuaItem
import com.ajkeramolnama.app.ui.theme.AmolJewelTheme
import com.ajkeramolnama.app.ui.theme.GoldBright
import com.ajkeramolnama.app.ui.theme.JewelIconMedallion
import com.ajkeramolnama.app.ui.theme.PremiumHeaderBox
import com.ajkeramolnama.app.ui.theme.PremiumJewelCard
import com.ajkeramolnama.app.ui.theme.PurpleDeep
import com.ajkeramolnama.app.ui.theme.RoyalGreen
import com.ajkeramolnama.app.ui.theme.SoftPinkDeep
import com.ajkeramolnama.app.util.UiStrings

@Composable
fun DuaScreen(
    strings: UiStrings,
    bookmarks: List<BookmarkEntity>,
    arabicFontScale: Float,
    translationFontScale: Float,
    categories: List<DuaCategory> = VerifiedIslamicData.DUA_CATEGORIES,
    duas: List<DuaItem> = VerifiedIslamicData.DUAS,
    onToggleBookmark: (BookmarkEntity) -> Unit,
    onCopied: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("all") }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    val catThemes = listOf(
        AmolJewelTheme.SOFT_PINK,
        AmolJewelTheme.PURPLE,
        AmolJewelTheme.TURQUOISE,
        AmolJewelTheme.SKY_BLUE,
        AmolJewelTheme.GOLDEN,
        AmolJewelTheme.EMERALD
    )

    val safeCategories = remember(categories) { categories.ifEmpty { VerifiedIslamicData.DUA_CATEGORIES } }
    val safeDuas = remember(duas) { duas.ifEmpty { VerifiedIslamicData.DUAS } }

    val filteredDuas = remember(selectedCategory, bookmarks, safeDuas) {
        when (selectedCategory) {
            "all" -> safeDuas
            "bookmarked" -> {
                val ids = bookmarks.filter { it.type == "DUA" }.map { it.id }.toSet()
                safeDuas.filter { "dua_${it.id}" in ids }
            }
            else -> safeDuas.filter { it.categoryId == selectedCategory }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PremiumHeaderBox(
            gradientColors = listOf(SoftPinkDeep, PurpleDeep, RoyalGreen)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.tabDua,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "সহীহ হাদিস ও কুরআন থেকে ১০টি বিভাগে সংকলিত দোয়া",
                        color = GoldBright,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                JewelIconMedallion(
                    icon = Icons.Rounded.VolunteerActivism,
                    theme = AmolJewelTheme.SOFT_PINK,
                    size = 44.dp,
                    iconSize = 22.dp
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                DuaCatChip(
                    label = "সব দোয়া",
                    selected = selectedCategory == "all",
                    theme = AmolJewelTheme.EMERALD
                ) { selectedCategory = "all" }
            }
            item {
                DuaCatChip(
                    label = "সংরক্ষিত",
                    selected = selectedCategory == "bookmarked",
                    theme = AmolJewelTheme.GOLDEN
                ) { selectedCategory = "bookmarked" }
            }
            items(safeCategories.size) { index ->
                val cat = safeCategories[index]
                DuaCatChip(
                    label = cat.titleBn,
                    selected = selectedCategory == cat.id,
                    theme = catThemes[index % catThemes.size]
                ) { selectedCategory = cat.id }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filteredDuas.isEmpty()) {
                item {
                    PremiumJewelCard(theme = AmolJewelTheme.SOFT_PINK, tinted = true) {
                        Text(
                            text = "এই বিভাগে এখনো কোনো দোয়া সংরক্ষিত নেই।",
                            color = AmolJewelTheme.SOFT_PINK.accentText(),
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            }
            items(filteredDuas, key = { it.id }) { dua ->
                val catIdx = safeCategories.indexOfFirst { it.id == dua.categoryId }.coerceAtLeast(0)
                val duaTheme = catThemes[catIdx % catThemes.size]
                val bmId = "dua_${dua.id}"
                val isBookmarked = bookmarks.any { it.id == bmId }
                val shareText = "${dua.titleBn}\n${dua.arabic}\n${dua.bengaliPronunciation}\nবাংলা অর্থ: ${dua.bengaliMeaning}\nEnglish: ${dua.englishMeaning}\nসূত্র: ${dua.reference}"

                PremiumJewelCard(
                    theme = duaTheme,
                    cornerRadius = 22.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = duaTheme.tintedSurface(),
                                border = BorderStroke(1.dp, duaTheme.borderColor()),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = dua.titleBn,
                                    fontWeight = FontWeight.Bold,
                                    color = duaTheme.accentText(),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(shareText))
                                        onCopied()
                                    }
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Dua", tint = AmolJewelTheme.SKY_BLUE.accentText())
                                }
                                IconButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, dua.titleBn)
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        runCatching { context.startActivity(Intent.createChooser(intent, dua.titleBn)) }
                                    }
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Share Dua", tint = AmolJewelTheme.TURQUOISE.accentText())
                                }
                                IconButton(
                                    onClick = {
                                        onToggleBookmark(
                                            BookmarkEntity(
                                                id = bmId,
                                                type = "DUA",
                                                title = dua.titleBn,
                                                subtitle = dua.reference,
                                                arabicText = dua.arabic,
                                                bengaliText = dua.bengaliMeaning
                                            )
                                        )
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "Bookmark Dua",
                                        tint = AmolJewelTheme.GOLDEN.accentText()
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = dua.arabic,
                            fontSize = (23f * arabicFontScale).sp,
                            lineHeight = (38f * arabicFontScale).sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "উচ্চারণ: ${dua.bengaliPronunciation}",
                            fontWeight = FontWeight.Medium,
                            fontSize = (14f * translationFontScale).sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "বাংলা অর্থ: ${dua.bengaliMeaning}",
                            fontSize = (14f * translationFontScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "English: ${dua.englishMeaning}",
                            fontSize = (13f * translationFontScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "সূত্র: ${dua.reference}",
                            style = MaterialTheme.typography.labelMedium,
                            color = duaTheme.accentText()
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun DuaCatChip(
    label: String,
    selected: Boolean,
    theme: AmolJewelTheme,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) theme.gradientStart else theme.tintedSurface(),
        border = BorderStroke(1.dp, if (selected) theme.gradientEnd else theme.borderColor())
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else theme.accentText(),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}
