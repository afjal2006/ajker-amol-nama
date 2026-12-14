package com.ajkeramolnama.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ajkeramolnama.app.data.model.AppLanguage
import com.ajkeramolnama.app.ui.components.InAppUpdateDialogHost
import com.ajkeramolnama.app.ui.navigation.Routes
import com.ajkeramolnama.app.ui.screens.AdhkarScreen
import com.ajkeramolnama.app.ui.screens.AmalTrackerScreen
import com.ajkeramolnama.app.ui.screens.ArticlesScreen
import com.ajkeramolnama.app.ui.screens.AsmaulHusnaScreen
import com.ajkeramolnama.app.ui.screens.AutoSilentScreen
import com.ajkeramolnama.app.ui.screens.AzanAlarmSettingsScreen
import com.ajkeramolnama.app.ui.screens.CalendarAndReportsScreen
import com.ajkeramolnama.app.ui.screens.DuaScreen
import com.ajkeramolnama.app.ui.screens.FeaturesScreen
import com.ajkeramolnama.app.ui.screens.HadithScreen
import com.ajkeramolnama.app.ui.screens.HomeScreen
import com.ajkeramolnama.app.ui.screens.KazaTrackerScreen
import com.ajkeramolnama.app.ui.screens.MahfilScreen
import com.ajkeramolnama.app.ui.screens.MoreHubScreen
import com.ajkeramolnama.app.ui.screens.NearbyMosqueScreen
import com.ajkeramolnama.app.ui.screens.PrivacyPolicyScreen
import com.ajkeramolnama.app.ui.screens.QiblaCompassScreen
import com.ajkeramolnama.app.ui.screens.QuranReaderScreen
import com.ajkeramolnama.app.ui.screens.QuranScreen
import com.ajkeramolnama.app.ui.screens.RamadanCalendarScreen
import com.ajkeramolnama.app.ui.screens.RemindersScreen
import com.ajkeramolnama.app.ui.screens.RuqyahScreen
import com.ajkeramolnama.app.ui.screens.SettingsScreen
import com.ajkeramolnama.app.ui.screens.SplashScreen
import com.ajkeramolnama.app.ui.screens.TasbihScreen
import com.ajkeramolnama.app.ui.screens.UmrahTrackerScreen
import com.ajkeramolnama.app.ui.screens.WidgetGuideScreen
import com.ajkeramolnama.app.ui.screens.ZakatCalculatorScreen
import com.ajkeramolnama.app.ui.theme.AjkerAmolNamaTheme
import com.ajkeramolnama.app.ui.viewmodel.MainViewModel
import com.ajkeramolnama.app.ui.viewmodel.PrayerUiState
import com.ajkeramolnama.app.update.AppUpdateManager
import com.ajkeramolnama.app.update.UpdateUiState
import com.ajkeramolnama.app.util.AppStrings
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AjkerAmolNamaRoot()
        }
    }
}

@Composable
fun AjkerAmolNamaRoot(viewModel: MainViewModel = viewModel()) {
    val prefs by viewModel.prefs.collectAsState()
    val todayAmal by viewModel.todayAmal.collectAsState()
    val recentDays by viewModel.recentAmalDays.collectAsState()
    val prayerState by viewModel.prayerState.collectAsState()
    val countdown by viewModel.nextCountdown.collectAsState()
    val ramadanYear by viewModel.ramadanYear.collectAsState()
    val ramadanState by viewModel.ramadanState.collectAsState()
    val ramadanFasts by viewModel.ramadanFasts.collectAsState()
    val surahs by viewModel.surahs.collectAsState()
    val cachedSurahNumbers by viewModel.cachedSurahNumbers.collectAsState()
    val surahListLoading by viewModel.surahListLoading.collectAsState()
    val surahListError by viewModel.surahListError.collectAsState()
    val readerAyahs by viewModel.readerAyahs.collectAsState()
    val readerTitle by viewModel.readerTitle.collectAsState()
    val readerLoading by viewModel.readerLoading.collectAsState()
    val readerError by viewModel.readerError.collectAsState()
    val quranAudioState by viewModel.quranAudioState.collectAsState()
    val exactAlarmGranted by viewModel.exactAlarmGranted.collectAsState()
    val batteryOptimizationIgnored by viewModel.batteryOptimizationIgnored.collectAsState()
    val deviceAlarmVolumeInfo by viewModel.deviceAlarmVolumeInfo.collectAsState()
    val azanLiveState by viewModel.azanLiveState.collectAsState()
    val scheduledAlarmCount by viewModel.scheduledAlarmCount.collectAsState()
    val downloadedAzanAvailable by viewModel.downloadedAzanAvailable.collectAsState()
    val downloadingAzan by viewModel.downloadingAzan.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()
    val tasbihCount by viewModel.tasbihCount.collectAsState()
    val tasbihTarget by viewModel.tasbihTarget.collectAsState()
    val selectedDhikrIndex by viewModel.selectedDhikrIndex.collectAsState()
    val tasbihHistory by viewModel.tasbihHistory.collectAsState()
    val tasbihDailyTotal by viewModel.tasbihDailyTotal.collectAsState()
    val reminders by viewModel.reminders.collectAsState()
    val statusBanner by viewModel.statusBanner.collectAsState()
    val appConfig by viewModel.appConfig.collectAsState()
    val announcements by viewModel.announcements.collectAsState()
    val duaCategories by viewModel.duaCategories.collectAsState()
    val duas by viewModel.duas.collectAsState()
    val hadiths by viewModel.hadiths.collectAsState()
    val articles by viewModel.articles.collectAsState()
    val mahfils by viewModel.mahfils.collectAsState()
    val currentUserEmail by viewModel.currentUserEmail.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val authBusy by viewModel.authBusy.collectAsState()
    val updateUiState by viewModel.updateUiState.collectAsState()

    var showSplash by remember { mutableStateOf(true) }
    var targetReaderAyah by remember { mutableIntStateOf(1) }
    val strings = remember(prefs.language) { AppStrings.get(prefs.language) }
    val layoutDir = if (prefs.language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDeviceAlarmAndBatteryState()
                viewModel.onAppResumedForUpdates()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val unknownSourcesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.onUnknownSourcesPermissionReturned()
    }

    val apkInstallerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.onInstallerActivityResult(result.resultCode)
    }

    LaunchedEffect(updateUiState, showSplash) {
        val ready = updateUiState as? UpdateUiState.ReadyToInstall
        if (!showSplash && ready != null) {
            if (!ready.apkFile.exists()) {
                viewModel.onInstallerLaunchFailed("ডাউনলোড করা APK ফাইল পাওয়া যায়নি। অনুগ্রহ করে আবার ডাউনলোড করুন।")
            } else {
                viewModel.markInstallerLaunched()
                runCatching {
                    val installIntent = AppUpdateManager.buildPackageInstallerIntent(context, ready.apkFile)
                    apkInstallerLauncher.launch(installIntent)
                }.onFailure { err ->
                    viewModel.onInstallerLaunchFailed(
                        err.localizedMessage ?: "সিস্টেম প্যাকেজ ইনস্টলার চালু করা যায়নি।"
                    )
                }
            }
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.refreshPrayerTimesWithGps()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("লোকেশন অনুমতি না থাকলে সেটিংস থেকে শহর নির্বাচন করুন।")
            }
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(statusBanner) {
        statusBanner?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusBanner()
        }
    }

    AjkerAmolNamaTheme(darkTheme = prefs.darkTheme) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Box(modifier = Modifier.fillMaxSize()) {
                val navBackStack by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStack?.destination?.route
                val topLevelRoutes = setOf(
                    Routes.HOME,
                    Routes.FEATURES,
                    Routes.QURAN,
                    Routes.DUA,
                    Routes.MORE
                )

                val navigateRoute: (String) -> Unit = { route ->
                    if (route in topLevelRoutes) {
                        navController.navigate(route) {
                            popUpTo(Routes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    } else {
                        navController.navigate(route)
                    }
                }

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (currentRoute in topLevelRoutes) {
                            androidx.compose.foundation.layout.Column {
                                androidx.compose.material3.HorizontalDivider(
                                    color = androidx.compose.material3.MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                                )
                                NavigationBar(
                                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                                    tonalElevation = androidx.compose.ui.unit.Dp(0f)
                                ) {
                                    val items = listOf(
                                        com.ajkeramolnama.app.ui.theme.AmolJewelTheme.EMERALD to Triple(Routes.HOME, strings.tabHome, Icons.Rounded.Home),
                                        com.ajkeramolnama.app.ui.theme.AmolJewelTheme.SKY_BLUE to Triple(Routes.FEATURES, strings.tabFeatures, Icons.Rounded.GridView),
                                        com.ajkeramolnama.app.ui.theme.AmolJewelTheme.TURQUOISE to Triple(Routes.QURAN, strings.tabQuran, Icons.Rounded.AutoStories),
                                        com.ajkeramolnama.app.ui.theme.AmolJewelTheme.SOFT_PINK to Triple(Routes.DUA, strings.tabDua, Icons.Rounded.VolunteerActivism),
                                        com.ajkeramolnama.app.ui.theme.AmolJewelTheme.PURPLE to Triple(Routes.MORE, strings.tabMore, Icons.Rounded.Apps)
                                    )
                                    items.forEach { (tabTheme, itemData) ->
                                        val (route, label, icon) = itemData
                                        val selected = currentRoute == route
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateRoute(route) },
                                            icon = { Icon(icon, contentDescription = label) },
                                            label = {
                                                Text(
                                                    text = label,
                                                    maxLines = 1,
                                                    fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium
                                                )
                                            },
                                            colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                                selectedIconColor = tabTheme.accentText(),
                                                selectedTextColor = tabTheme.accentText(),
                                                indicatorColor = tabTheme.tintedSurface(),
                                                unselectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                strings = strings,
                                prefs = prefs,
                                todayAmal = todayAmal,
                                prayerState = prayerState,
                                countdown = countdown,
                                tasbihDailyTotal = tasbihDailyTotal,
                                appConfig = appConfig,
                                announcements = announcements,
                                hadiths = hadiths,
                                onRequestLocationPermission = {
                                    locationLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                onRefreshPrayerTimes = {
                                    if (prefs.isManualLocation && prefs.latitude != null && prefs.longitude != null) {
                                        viewModel.refreshPrayerTimesForCoordinates(
                                            prefs.latitude!!,
                                            prefs.longitude!!,
                                            prefs.locationName,
                                            isManual = true
                                        )
                                    } else {
                                        viewModel.refreshPrayerTimesWithGps()
                                    }
                                },
                                onTogglePrayer = { viewModel.togglePrayer(it) },
                                onUpdateAmal = { viewModel.updateTodayAmal(it) },
                                onOpenRoute = navigateRoute
                            )
                        }

                        composable(Routes.FEATURES) {
                            FeaturesScreen(
                                strings = strings,
                                onNavigate = navigateRoute
                            )
                        }

                        composable(Routes.QURAN) {
                            QuranScreen(
                                strings = strings,
                                prefs = prefs,
                                surahs = surahs,
                                cachedSurahNumbers = cachedSurahNumbers,
                                isLoading = surahListLoading,
                                errorMsg = surahListError,
                                bookmarks = bookmarks,
                                onRetry = { viewModel.loadSurahs(forceRefresh = true) },
                                onOpenSurah = { num, title, ayah ->
                                    targetReaderAyah = ayah
                                    viewModel.openSurah(num, title)
                                    navController.navigate(Routes.QURAN_READER)
                                },
                                onDownloadSurah = { num, label ->
                                    viewModel.downloadSurahOffline(num, label)
                                },
                                onOpenJuz = { juz ->
                                    targetReaderAyah = 1
                                    viewModel.openJuz(juz)
                                    navController.navigate(Routes.QURAN_READER)
                                }
                            )
                        }

                        composable(Routes.DUA) {
                            DuaScreen(
                                strings = strings,
                                bookmarks = bookmarks,
                                arabicFontScale = prefs.fontSizeScale,
                                translationFontScale = prefs.translationFontScale,
                                categories = duaCategories,
                                duas = duas,
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                                onCopied = {
                                    scope.launch { snackbarHostState.showSnackbar("দোয়া কপি করা হয়েছে") }
                                }
                            )
                        }

                        composable(Routes.MORE) {
                            MoreHubScreen(
                                strings = strings,
                                todayAmal = todayAmal,
                                onNavigate = navigateRoute
                            )
                        }

                        composable(Routes.RAMADAN) {
                            val activeTimes = when (val st = prayerState) {
                                is PrayerUiState.Ready -> st.data
                                is PrayerUiState.Error -> st.cached
                                else -> prefs.cachedPrayerTimes
                            }
                            RamadanCalendarScreen(
                                strings = strings,
                                prefs = prefs,
                                hijriYear = ramadanYear,
                                ramadanState = ramadanState,
                                fastLogs = ramadanFasts,
                                todayPrayerTimes = activeTimes,
                                duas = duas,
                                onLoadYear = { viewModel.loadRamadanCalendar(it) },
                                onHijriOffsetChange = { viewModel.setRamadanHijriOffsetDays(it) },
                                onSetFastStatus = { day, iso, status ->
                                    viewModel.setRamadanFastStatus(day, iso, status)
                                },
                                onUpdateReminders = { s, i, m ->
                                    viewModel.setRamadanReminders(s, i, m)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.AZAN_ALARMS) {
                            AzanAlarmSettingsScreen(
                                strings = strings,
                                prefs = prefs,
                                exactAlarmGranted = exactAlarmGranted,
                                batteryOptimizationIgnored = batteryOptimizationIgnored,
                                deviceAlarmVolumeInfo = deviceAlarmVolumeInfo,
                                azanLiveState = azanLiveState,
                                scheduledCount = scheduledAlarmCount,
                                downloadedAzanAvailable = downloadedAzanAvailable,
                                downloadingAzan = downloadingAzan,
                                onRefreshPermission = { viewModel.refreshDeviceAlarmAndBatteryState() },
                                onOpenDeviceAlarmVolume = { viewModel.openDeviceAlarmVolumeSlider() },
                                onUpdatePrayerAlarm = { viewModel.updatePrayerAlarm(it) },
                                onSelectSoundOption = { viewModel.setAzanSoundOption(it) },
                                onAzanSoundEnabledChange = { viewModel.setAzanSoundEnabled(it) },
                                onVibrationEnabledChange = { viewModel.setVibrationEnabled(it) },
                                onAzanVolumeChange = { viewModel.setAzanVolumePercent(it) },
                                onAzanDurationChange = { viewModel.setAzanDurationSeconds(it) },
                                onAzanRepeatChange = { viewModel.setAzanRepeatEnabled(it) },
                                onAzanSnoozeChange = { viewModel.setAzanSnoozeMinutes(it) },
                                onDownloadMakkahAzan = { viewModel.downloadMakkahAzanAudio() },
                                onTestAlarm = { mode -> viewModel.testAzanAlarm(mode) },
                                onStopAlarm = { viewModel.stopActiveAzanAlarm() },
                                onSnoozeAlarm = { viewModel.snoozeActiveAzanAlarm() },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.ADHKAR) {
                            AdhkarScreen(
                                title = strings.adhkarTitle,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.PRIVACY_POLICY) {
                            PrivacyPolicyScreen(
                                title = strings.privacyPolicyTitle,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.QURAN_READER) {
                            QuranReaderScreen(
                                title = readerTitle,
                                ayahs = readerAyahs,
                                initialAyahNumber = targetReaderAyah,
                                isLoading = readerLoading,
                                errorMsg = readerError,
                                arabicFontScale = prefs.fontSizeScale,
                                translationFontScale = prefs.translationFontScale,
                                bookmarks = bookmarks,
                                audioState = quranAudioState,
                                onPlayPauseAudio = { viewModel.toggleAyahAudio(it) },
                                onStopAudio = { viewModel.stopQuranAudio() },
                                onToggleRepeatAudio = { viewModel.toggleQuranRepeat() },
                                onBack = {
                                    viewModel.stopQuranAudio()
                                    navController.popBackStack()
                                },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                                onMarkLastRead = { s, a -> viewModel.markLastReadAyah(s, a) }
                            )
                        }

                        composable(Routes.TASBIH) {
                            TasbihScreen(
                                count = tasbihCount,
                                target = tasbihTarget,
                                dailyTotal = tasbihDailyTotal,
                                selectedDhikrIndex = selectedDhikrIndex,
                                vibrationEnabled = prefs.vibrationEnabled,
                                history = tasbihHistory,
                                onIncrement = { viewModel.incrementTasbih() },
                                onSaveAndReset = { viewModel.saveAndResetTasbih() },
                                onSelectTarget = { viewModel.setTasbihTarget(it) },
                                onSelectDhikr = { viewModel.selectDhikr(it) },
                                onToggleVibration = { viewModel.setVibrationEnabled(it) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.QIBLA) {
                            QiblaCompassScreen(
                                lat = prefs.latitude,
                                lng = prefs.longitude,
                                locationName = prefs.locationName,
                                onRequestLocation = {
                                    locationLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.KAZA) {
                            KazaTrackerScreen(
                                counts = prefs.qazaCounts,
                                onSave = { viewModel.saveQazaCounts(it) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.NEARBY_MOSQUE) {
                            NearbyMosqueScreen(
                                lat = prefs.latitude,
                                lng = prefs.longitude,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.ZAKAT) {
                            ZakatCalculatorScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Routes.ASMAUL_HUSNA) {
                            AsmaulHusnaScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Routes.HADITH) {
                            HadithScreen(
                                hadiths = hadiths,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.RUQYAH) {
                            RuqyahScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Routes.MAHFIL) {
                            MahfilScreen(
                                mahfils = mahfils,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.UMRAH) {
                            UmrahTrackerScreen(
                                completedSteps = prefs.completedUmrahSteps,
                                onToggleStep = { viewModel.toggleUmrahStep(it) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.AUTO_SILENT) {
                            AutoSilentScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Routes.WIDGET_GUIDE) {
                            WidgetGuideScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Routes.REMINDERS) {
                            RemindersScreen(
                                reminders = reminders,
                                onToggleReminder = { viewModel.toggleReminder(it) },
                                onAddCustom = { t, m, h, min -> viewModel.addCustomReminder(t, m, h, min) },
                                onDeleteReminder = { viewModel.deleteReminder(it) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = "${Routes.ARTICLES}?id={id}",
                            arguments = listOf(
                                navArgument("id") {
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                }
                            )
                        ) { entry ->
                            ArticlesScreen(
                                selectedArticleId = entry.arguments?.getString("id"),
                                articles = articles,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.AMAL_TRACKER) {
                            AmalTrackerScreen(
                                strings = strings,
                                todayAmal = todayAmal,
                                recentDays = recentDays,
                                onTogglePrayer = { viewModel.togglePrayer(it) },
                                onUpdateAmal = { viewModel.updateTodayAmal(it) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.CALENDAR_REPORTS) {
                            val hijri = when (val st = prayerState) {
                                is PrayerUiState.Ready -> st.data.hijriDate
                                is PrayerUiState.Error -> st.cached?.hijriDate ?: ""
                                else -> prefs.cachedPrayerTimes?.hijriDate ?: ""
                            }
                            CalendarAndReportsScreen(
                                strings = strings,
                                hijriDate = hijri,
                                prefs = prefs,
                                recentDays = recentDays,
                                onExportDailyPdf = { viewModel.exportDailyPdf() },
                                onExportMonthlyPdf = { viewModel.exportMonthlyPdf() },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                strings = strings,
                                prefs = prefs,
                                deviceAlarmVolumeInfo = deviceAlarmVolumeInfo,
                                batteryOptimizationIgnored = batteryOptimizationIgnored,
                                onLanguageChange = { viewModel.setLanguage(it) },
                                onDarkThemeChange = { viewModel.setDarkTheme(it) },
                                onCalculationMethodChange = { viewModel.setCalculationMethod(it) },
                                onAsrSchoolChange = { viewModel.setAsrSchool(it) },
                                onPrayerOffsetChange = { viewModel.setPrayerOffsetMinutes(it) },
                                onNotificationsChange = { viewModel.setNotificationsEnabled(it) },
                                onAzanSoundEnabledChange = { viewModel.setAzanSoundEnabled(it) },
                                onAzanVolumeChange = { viewModel.setAzanVolumePercent(it) },
                                onVibrationChange = { viewModel.setVibrationEnabled(it) },
                                onOpenDeviceAlarmVolume = { viewModel.openDeviceAlarmVolumeSlider() },
                                onArabicFontSizeChange = { viewModel.setFontSizePercent(it) },
                                onTranslationFontSizeChange = { viewModel.setTranslationFontSizePercent(it) },
                                onSelectManualCity = { viewModel.selectManualCity(it) },
                                onRefreshLocation = {
                                    locationLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                onOpenAzanAlarms = { navController.navigate(Routes.AZAN_ALARMS) },
                                onOpenPrivacyPolicy = { navController.navigate(Routes.PRIVACY_POLICY) },
                                onExportBackup = { cb -> viewModel.exportBackup(cb) },
                                onRestoreBackup = { viewModel.restoreBackup(it) },
                                currentUserEmail = currentUserEmail,
                                userProfile = userProfile,
                                authBusy = authBusy,
                                onSignIn = { e, p -> viewModel.signInUser(e, p) },
                                onRegister = { e, p, n -> viewModel.registerUser(e, p, n) },
                                onSendPasswordReset = { e -> viewModel.sendPasswordReset(e) },
                                onUpdateDisplayName = { n -> viewModel.updateUserDisplayName(n) },
                                onSyncProfile = { viewModel.syncOwnProfile() },
                                onSignOut = { viewModel.signOutUser() },
                                updateUiState = updateUiState,
                                installedVersionLabel = viewModel.installedAppVersion.displayLabel(),
                                lastUpdateCheckMillis = prefs.lastUpdateCheckMillis,
                                onCheckForUpdates = { viewModel.checkForUpdates(isManual = true) },
                                onOpenUpdateDialog = { viewModel.openUpdateDialogFromSettings() },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = azanLiveState.isPlaying && !showSplash,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = com.ajkeramolnama.app.ui.theme.RoyalGreen,
                        border = BorderStroke(1.5.dp, com.ajkeramolnama.app.ui.theme.GoldenYellow),
                        shadowElevation = 10.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = com.ajkeramolnama.app.ui.theme.GoldBright,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = azanLiveState.title.ifBlank { "আজান অ্যালার্ম চলছে" },
                                        color = androidx.compose.ui.graphics.Color.White,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = azanLiveState.message.ifBlank { "ALARM অডিও স্ট্রিম সক্রিয়" },
                                        color = androidx.compose.ui.graphics.Color(0xFFD1FAE5),
                                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                        maxLines = 1
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.stopActiveAzanAlarm() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = com.ajkeramolnama.app.ui.theme.SoftPinkPrimary
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("বন্ধ করুন", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.snoozeActiveAzanAlarm() },
                                    border = BorderStroke(1.dp, com.ajkeramolnama.app.ui.theme.GoldBright),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Rounded.Snooze,
                                        contentDescription = null,
                                        tint = com.ajkeramolnama.app.ui.theme.GoldBright,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "স্নুজ (+${azanLiveState.snoozeMinutes}মি.)",
                                        color = com.ajkeramolnama.app.ui.theme.GoldBright,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                if (!showSplash) {
                    InAppUpdateDialogHost(
                        state = updateUiState,
                        onStartDownload = { viewModel.startUpdateDownload() },
                        onOpenPermissionSettings = {
                            runCatching {
                                unknownSourcesLauncher.launch(
                                    AppUpdateManager.buildUnknownSourcesSettingsIntent(context)
                                )
                            }.onFailure { err ->
                                viewModel.onInstallerLaunchFailed(
                                    err.localizedMessage ?: "অ্যাপ অনুমতি সেটিংস খোলা যায়নি।"
                                )
                            }
                        },
                        onRetryInstaller = { viewModel.retryPackageInstaller() },
                        onDismissLater = { viewModel.dismissOptionalUpdate() }
                    )
                }

                AnimatedVisibility(
                    visible = showSplash,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    SplashScreen(onFinished = { showSplash = false })
                }
            }
        }
    }
}
