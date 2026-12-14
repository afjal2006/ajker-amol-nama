package com.ajkeramolnama.app.ui

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ajkeramolnama.app.R
import com.ajkeramolnama.app.ui.theme.AjkerAmolNamaTheme
import com.ajkeramolnama.app.ui.theme.EmeraldAccent
import com.ajkeramolnama.app.ui.theme.GoldBright
import com.ajkeramolnama.app.ui.theme.GoldenYellow
import com.ajkeramolnama.app.ui.theme.IslamicPatternOverlay
import com.ajkeramolnama.app.ui.theme.RoyalGreen
import com.ajkeramolnama.app.ui.theme.SoftPinkPrimary
import com.ajkeramolnama.app.util.AzanPlaybackService
import com.ajkeramolnama.app.util.AzanPlaybackStateHolder

class AzanRingingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureLockScreenBehavior()

        val initialTitle = intent.getStringExtra(AzanPlaybackService.EXTRA_TITLE) ?: "নামাজের সময় হয়েছে"
        val initialMessage = intent.getStringExtra(AzanPlaybackService.EXTRA_MESSAGE) ?: "আজকের আমল নামা"
        val initialSnoozeMin = intent.getIntExtra(AzanPlaybackService.EXTRA_SNOOZE_MIN, 5).coerceIn(1, 30)

        setContent {
            val liveState by AzanPlaybackStateHolder.state.collectAsState()
            val title = if (liveState.title.isNotBlank()) liveState.title else initialTitle
            val message = if (liveState.message.isNotBlank()) liveState.message else initialMessage
            val snoozeMin = if (liveState.isPlaying) liveState.snoozeMinutes else initialSnoozeMin

            LaunchedEffect(liveState.isPlaying) {
                if (!liveState.isPlaying) {
                    finish()
                }
            }

            AjkerAmolNamaTheme(darkTheme = true) {
                val pulseTransition = rememberInfiniteTransition(label = "azanPulse")
                val pulseScale by pulseTransition.animateFloat(
                    initialValue = 0.96f,
                    targetValue = 1.07f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(900),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pulseScale"
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF032319), RoyalGreen, Color(0xFF052E22))
                            )
                        )
                ) {
                    IslamicPatternOverlay(
                        modifier = Modifier.fillMaxSize(),
                        lineColor = GoldBright.copy(alpha = 0.12f)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "আজান ও নামাজের অ্যালার্ম",
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = title,
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = message,
                                color = Color(0xFFD1FAE5),
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(210.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(EmeraldAccent.copy(alpha = 0.45f), Color.Transparent)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo_official),
                                contentDescription = "আজকের আমল নামা",
                                modifier = Modifier
                                    .size(165.dp)
                                    .clip(RoundedCornerShape(36.dp))
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Button(
                                onClick = {
                                    startService(
                                        Intent(this@AzanRingingActivity, AzanPlaybackService::class.java).apply {
                                            action = AzanPlaybackService.ACTION_STOP_AZAN
                                        }
                                    )
                                    finish()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SoftPinkPrimary),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("আজান বন্ধ করুন (Stop)", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    startService(
                                        Intent(this@AzanRingingActivity, AzanPlaybackService::class.java).apply {
                                            action = AzanPlaybackService.ACTION_SNOOZE_AZAN
                                        }
                                    )
                                    finish()
                                },
                                border = BorderStroke(1.5.dp, GoldenYellow),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Snooze, contentDescription = null, tint = GoldBright, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "স্নুজ (+$snoozeMin মিনিট পর আবার বাজবে)",
                                        color = GoldBright,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun configureLockScreenBehavior() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            km?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
    }
}
