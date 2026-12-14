package com.ajkeramolnama.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ajkeramolnama.app.R
import com.ajkeramolnama.app.ui.theme.AmolJewelTheme
import com.ajkeramolnama.app.ui.theme.GoldBright
import com.ajkeramolnama.app.ui.theme.GoldenYellow
import com.ajkeramolnama.app.ui.theme.JewelIconMedallion
import com.ajkeramolnama.app.ui.theme.RoyalGreen
import com.ajkeramolnama.app.ui.theme.SoftPinkPrimary
import com.ajkeramolnama.app.update.AppUpdateInfo
import com.ajkeramolnama.app.update.AppUpdateManager
import com.ajkeramolnama.app.update.UpdateUiState

@Composable
fun InAppUpdateDialogHost(
    state: UpdateUiState,
    onStartDownload: () -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onRetryInstaller: () -> Unit,
    onDismissLater: () -> Unit
) {
    val activeInfo: AppUpdateInfo? = when (state) {
        is UpdateUiState.Available -> if (state.dismissedForSession && !state.info.mandatory) null else state.info
        is UpdateUiState.Downloading -> state.info
        is UpdateUiState.Verifying -> state.info
        is UpdateUiState.PermissionRequired -> state.info
        is UpdateUiState.ReadyToInstall -> state.info
        is UpdateUiState.Installing -> state.info
        is UpdateUiState.InstallCancelled -> state.info
        is UpdateUiState.Failed -> state.info
        else -> null
    }

    val shouldShowCompleted = state is UpdateUiState.Completed
    if (activeInfo == null && !shouldShowCompleted) return

    val isMandatory = activeInfo?.mandatory == true
    val allowDismiss = !isMandatory && state !is UpdateUiState.Downloading && state !is UpdateUiState.Verifying

    Dialog(
        onDismissRequest = {
            if (allowDismiss) onDismissLater()
        },
        properties = DialogProperties(
            dismissOnBackPress = allowDismiss,
            dismissOnClickOutside = allowDismiss,
            usePlatformDefaultWidth = !isMandatory
        )
    ) {
        val cardContent: @Composable () -> Unit = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isMandatory) 20.dp else 4.dp),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.5.dp,
                    if (isMandatory) AmolJewelTheme.GOLDEN.borderColor() else AmolJewelTheme.EMERALD.borderColor()
                ),
                shadowElevation = 14.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Header matching AmolJewelTheme emerald & gold identity
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(RoyalGreen, AmolJewelTheme.EMERALD.gradientEnd)
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            JewelIconMedallion(
                                icon = when (state) {
                                    is UpdateUiState.Completed -> Icons.Rounded.CheckCircle
                                    is UpdateUiState.Verifying -> Icons.Rounded.VerifiedUser
                                    is UpdateUiState.PermissionRequired -> Icons.Rounded.Security
                                    is UpdateUiState.Failed, is UpdateUiState.InstallCancelled -> Icons.Rounded.WarningAmber
                                    else -> Icons.Rounded.SystemUpdate
                                },
                                theme = if (isMandatory) AmolJewelTheme.GOLDEN else AmolJewelTheme.EMERALD,
                                size = 46.dp,
                                iconSize = 24.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(id = R.string.app_name),
                                    color = GoldBright,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = when (state) {
                                        is UpdateUiState.Completed -> "অ্যাপ আপডেট সম্পন্ন"
                                        is UpdateUiState.Downloading -> "আপডেট ডাউনলোড হচ্ছে"
                                        is UpdateUiState.Verifying -> "নিরাপত্তা যাচাই চলছে"
                                        is UpdateUiState.PermissionRequired -> "ইনস্টল অনুমতি প্রয়োজন"
                                        is UpdateUiState.ReadyToInstall, is UpdateUiState.Installing -> "ইনস্টলার প্রস্তুত"
                                        is UpdateUiState.InstallCancelled -> "ইনস্টল বাতিল হয়েছে"
                                        is UpdateUiState.Failed -> "আপডেট ত্রুটি"
                                        else -> activeInfo?.updateTitle ?: "নতুন আপডেট"
                                    },
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (state is UpdateUiState.Completed) {
                            Text(
                                text = "আলহামদুলিল্লাহ! অ্যাপটি সফলভাবে সর্বশেষ সংস্করণে আপডেট হয়েছে।",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            UpdateMetaRow(
                                label = "বর্তমান সংস্করণ",
                                value = state.installed.displayLabel()
                            )
                            Button(
                                onClick = onDismissLater,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalGreen),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("ঠিক আছে", fontWeight = FontWeight.Bold)
                            }
                        } else if (activeInfo != null) {
                            val installedVersion = when (state) {
                                is UpdateUiState.Available -> state.installed
                                is UpdateUiState.Downloading -> state.installed
                                is UpdateUiState.Verifying -> state.installed
                                is UpdateUiState.PermissionRequired -> state.installed
                                is UpdateUiState.ReadyToInstall -> state.installed
                                is UpdateUiState.Installing -> state.installed
                                is UpdateUiState.InstallCancelled -> state.installed
                                is UpdateUiState.Failed -> state.installed
                                else -> null
                            }

                            if (isMandatory) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = AmolJewelTheme.GOLDEN.tintedSurface(),
                                    border = BorderStroke(1.dp, AmolJewelTheme.GOLDEN.borderColor())
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.NewReleases,
                                            contentDescription = null,
                                            tint = AmolJewelTheme.GOLDEN.accentText(),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "এটি একটি আবশ্যিক (Mandatory) আপডেট। অ্যাপটি ব্যবহার চালিয়ে যেতে অনুগ্রহ করে আপডেট সম্পন্ন করুন।",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = AmolJewelTheme.GOLDEN.accentText()
                                        )
                                    }
                                }
                            }

                            // Version & Release metadata
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = AmolJewelTheme.EMERALD.tintedSurface(),
                                border = BorderStroke(1.dp, AmolJewelTheme.EMERALD.borderColor().copy(alpha = 0.7f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (installedVersion != null) {
                                        UpdateMetaRow("বর্তমান সংস্করণ", installedVersion.displayLabel())
                                    }
                                    UpdateMetaRow(
                                        "নতুন সংস্করণ",
                                        "v${activeInfo.versionName} (${activeInfo.versionCode})"
                                    )
                                    UpdateMetaRow("ফাইল সাইজ", activeInfo.fileSize)
                                    UpdateMetaRow("প্রকাশের তারিখ", activeInfo.releaseDate)
                                }
                            }

                            // Release notes
                            if (activeInfo.whatsNew.isNotEmpty() && state !is UpdateUiState.Downloading && state !is UpdateUiState.Verifying) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "নতুন সংস্করণে যা থাকছে (What's New):",
                                        fontWeight = FontWeight.Bold,
                                        color = AmolJewelTheme.EMERALD.accentText(),
                                        fontSize = 14.sp
                                    )
                                    activeInfo.whatsNew.forEach { bullet ->
                                        Row(
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(top = 6.dp)
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(GoldenYellow)
                                            )
                                            Text(
                                                text = bullet,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            )

                            // Interactive state section
                            when (state) {
                                is UpdateUiState.Available -> {
                                    Button(
                                        onClick = onStartDownload,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGreen),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("এখনই আপডেট করুন (Update Now)", fontWeight = FontWeight.Bold)
                                    }
                                    if (!activeInfo.mandatory) {
                                        TextButton(
                                            onClick = onDismissLater,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("পরে করব (Later)", fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }

                                is UpdateUiState.Downloading -> {
                                    val progressFraction = if (state.totalBytes > 0L) {
                                        (state.progressPercent / 100f).coerceIn(0f, 1f)
                                    } else {
                                        null
                                    }
                                    if (progressFraction != null) {
                                        LinearProgressIndicator(
                                            progress = { progressFraction },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(6.dp)),
                                            color = RoyalGreen,
                                            trackColor = AmolJewelTheme.EMERALD.tintedSurface()
                                        )
                                    } else {
                                        LinearProgressIndicator(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(6.dp)),
                                            color = RoyalGreen,
                                            trackColor = AmolJewelTheme.EMERALD.tintedSurface()
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        val downloadedLabel = AppUpdateManager.formatByteSize(state.downloadedBytes)
                                        val totalLabel = if (state.totalBytes > 0L) {
                                            AppUpdateManager.formatByteSize(state.totalBytes)
                                        } else {
                                            activeInfo.fileSize
                                        }
                                        Text(
                                            text = "$downloadedLabel / $totalLabel",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = if (state.progressPercent >= 0) "${state.progressPercent}%" else "...",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = AmolJewelTheme.EMERALD.accentText()
                                        )
                                    }
                                }

                                is UpdateUiState.Verifying -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            strokeWidth = 3.dp,
                                            color = RoyalGreen
                                        )
                                        Text(
                                            text = "SHA-256 চেকসাম ও APK প্যাকেজ নিরাপত্তা যাচাই হচ্ছে...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                is UpdateUiState.PermissionRequired -> {
                                    Text(
                                        text = "Android নিরাপত্তা নীতি অনুযায়ী অ্যাপ ইনস্টল সম্পন্ন করতে 'অজানা অ্যাপ ইনস্টল' (Install Unknown Apps) অনুমতি দিন। অনুমতি দিয়ে ফিরে এলে ইনস্টলেশন স্বয়ংক্রিয়ভাবে শুরু হবে।",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Button(
                                        onClick = onOpenPermissionSettings,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGreen),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("সেটিংস থেকে অনুমতি দিন", fontWeight = FontWeight.Bold)
                                    }
                                    if (!activeInfo.mandatory) {
                                        TextButton(
                                            onClick = onDismissLater,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("পরে করব", fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }

                                is UpdateUiState.ReadyToInstall, is UpdateUiState.Installing -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            strokeWidth = 2.5.dp,
                                            color = RoyalGreen
                                        )
                                        Text(
                                            text = "সিস্টেম প্যাকেজ ইনস্টলার চালু হচ্ছে — প্রম্পটে 'Update / Install' চাপুন।",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = onRetryInstaller,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, AmolJewelTheme.EMERALD.borderColor())
                                    ) {
                                        Icon(Icons.Rounded.InstallMobile, contentDescription = null, tint = AmolJewelTheme.EMERALD.accentText(), modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("ইনস্টলার পুনরায় খুলুন", color = AmolJewelTheme.EMERALD.accentText(), fontWeight = FontWeight.Bold)
                                    }
                                }

                                is UpdateUiState.InstallCancelled -> {
                                    Text(
                                        text = "ইনস্টলেশন সম্পন্ন না করেই ফিরে আসা হয়েছে। ডাউনলোড করা যাচাইকৃত APK প্রস্তুত আছে।",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Button(
                                        onClick = onRetryInstaller,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGreen),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Rounded.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("পুনরায় ইনস্টল করুন", fontWeight = FontWeight.Bold)
                                    }
                                    if (!activeInfo.mandatory) {
                                        TextButton(
                                            onClick = onDismissLater,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("পরে করব", fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }

                                is UpdateUiState.Failed -> {
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SoftPinkPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (state.canRetryInstall) {
                                            Button(
                                                onClick = onRetryInstaller,
                                                modifier = Modifier.weight(1f),
                                                colors = ButtonDefaults.buttonColors(containerColor = RoyalGreen),
                                                shape = RoundedCornerShape(14.dp)
                                            ) {
                                                Text("আবার ইনস্টল", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Button(
                                            onClick = onStartDownload,
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = AmolJewelTheme.GOLDEN.gradientStart),
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Text("আবার ডাউনলোড", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    if (!activeInfo.mandatory) {
                                        TextButton(
                                            onClick = onDismissLater,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("বন্ধ করুন", fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }

                                else -> Unit
                            }
                        }
                    }
                }
            }
        }

        if (isMandatory) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                cardContent()
            }
        } else {
            cardContent()
        }
    }
}

@Composable
private fun UpdateMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = AmolJewelTheme.EMERALD.accentText()
        )
    }
}
