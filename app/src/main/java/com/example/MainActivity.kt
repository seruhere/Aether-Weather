package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.notifications.WeatherNotificationHelper
import com.example.ui.WeatherViewModel
import com.example.ui.components.WeatherAtmosphereResolver
import com.example.ui.screens.CitiesScreen
import com.example.ui.screens.WeatherDashboardScreen
import com.example.ui.screens.WidgetStudioScreen
import com.example.ui.theme.AetherWeatherTheme
import com.example.ui.theme.LocalLiquidTokens
import com.example.util.DeviceIntentLauncher
import com.example.widget.CompactSquareWidgetProvider
import com.example.widget.HorizontalWeatherWidgetProvider
import com.example.widget.WeatherClockWidgetProvider
import kotlinx.coroutines.launch

enum class AppDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    WEATHER("weather", R.string.nav_weather, Icons.Rounded.WbSunny, Icons.Outlined.WbSunny),
    CITIES("cities", R.string.nav_cities, Icons.Rounded.LocationCity, Icons.Outlined.LocationCity),
    STUDIO("studio", R.string.nav_studio, Icons.Rounded.Settings, Icons.Outlined.Settings)
}

class MainActivity : ComponentActivity() {

    private var openForecastSignal = mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        handleIncomingIntent(intent)

        setContent {
            AetherWeatherRoot(
                openForecastTrigger = openForecastSignal.value,
                onThemeBrightnessChanged = { isDark ->
                    val style = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                    enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(DeviceIntentLauncher.EXTRA_OPEN_FORECAST, false) == true) {
            openForecastSignal.value++
        }
    }
}

@Composable
fun AetherWeatherRoot(
    openForecastTrigger: Int,
    onThemeBrightnessChanged: (Boolean) -> Unit,
    viewModel: WeatherViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AetherWeatherTheme(
        themeMode = uiState.preferences.themeMode,
        glassTint = uiState.preferences.glassTint
    ) {
        val tokens = LocalLiquidTokens.current
        DisposableEffect(tokens.isDark) {
            onThemeBrightnessChanged(tokens.isDark)
            onDispose { }
        }
        AetherWeatherApp(
            openForecastTrigger = openForecastTrigger,
            uiState = uiState,
            viewModel = viewModel
        )
    }
}

@Composable
fun AetherWeatherApp(
    openForecastTrigger: Int,
    uiState: com.example.ui.WeatherUiState,
    viewModel: WeatherViewModel
) {
    val context = LocalContext.current
    val tokens = LocalLiquidTokens.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.WEATHER) }

    LaunchedEffect(openForecastTrigger) {
        if (openForecastTrigger > 0) {
            currentDestination = AppDestination.WEATHER
            viewModel.refreshCurrentCity()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (currentDestination != AppDestination.WEATHER) {
        BackHandler {
            currentDestination = AppDestination.WEATHER
        }
    }

    val msgLocationDenied = stringResource(R.string.msg_location_denied)
    val msgNotificationsDenied = stringResource(R.string.msg_notifications_denied)
    val msgClockUnavailable = stringResource(R.string.msg_clock_unavailable)
    val msgCalendarUnavailable = stringResource(R.string.msg_calendar_unavailable)
    val msgPinRequested = stringResource(R.string.msg_widget_pin_requested)
    val msgPinManual = stringResource(R.string.msg_widget_pin_manual)

    var hasNotificationPermission by remember {
        mutableStateOf(WeatherNotificationHelper.hasNotificationPermission(context))
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationPermission = WeatherNotificationHelper.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = WeatherNotificationHelper.hasNotificationPermission(context)
        if (!granted) {
            scope.launch { snackbarHostState.showSnackbar(msgNotificationsDenied) }
        }
    }

    val triggerNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            hasNotificationPermission = WeatherNotificationHelper.hasNotificationPermission(context)
        }
    }

    var askedNotificationOnStart by rememberSaveable { mutableStateOf(false) }
    var askedLocationOnStart by rememberSaveable { mutableStateOf(false) }
    var pendingNotificationAsk by rememberSaveable { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            viewModel.useGpsLocation()
        } else {
            viewModel.onLocationPermissionDenied()
            currentDestination = AppDestination.CITIES
            scope.launch { snackbarHostState.showSnackbar(msgLocationDenied) }
        }
        if (pendingNotificationAsk &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !WeatherNotificationHelper.hasNotificationPermission(context)
        ) {
            pendingNotificationAsk = false
            askedNotificationOnStart = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(Unit) {
        val hasLocationPermission =
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (!hasLocationPermission && !askedLocationOnStart) {
            askedLocationOnStart = true
            if (!askedNotificationOnStart &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !WeatherNotificationHelper.hasNotificationPermission(context)
            ) {
                pendingNotificationAsk = true
            }
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else if (!askedNotificationOnStart &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !WeatherNotificationHelper.hasNotificationPermission(context)
        ) {
            askedNotificationOnStart = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val triggerGps: () -> Unit = {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    val onClockClick: () -> Unit = {
        if (!DeviceIntentLauncher.openClockApp(context)) {
            scope.launch { snackbarHostState.showSnackbar(msgClockUnavailable) }
        }
    }

    val onDateClick: () -> Unit = {
        if (!DeviceIntentLauncher.openCalendarApp(context)) {
            scope.launch { snackbarHostState.showSnackbar(msgCalendarUnavailable) }
        }
    }

    val onPinWidgetClick: () -> Unit = {
        val requested = WeatherClockWidgetProvider.requestPinWidget(context)
        scope.launch {
            snackbarHostState.showSnackbar(if (requested) msgPinRequested else msgPinManual)
        }
    }

    val onPinHorizontalWidgetClick: () -> Unit = {
        val requested = HorizontalWeatherWidgetProvider.requestPinWidget(context)
        scope.launch {
            snackbarHostState.showSnackbar(if (requested) msgPinRequested else msgPinManual)
        }
    }

    val onPinCompactWidgetClick: () -> Unit = {
        val requested = CompactSquareWidgetProvider.requestPinWidget(context)
        scope.launch {
            snackbarHostState.showSnackbar(if (requested) msgPinRequested else msgPinManual)
        }
    }

    // Dynamic weather-reactive & Dark/Light atmospheric backdrop scrim
    val targetAtmo = WeatherAtmosphereResolver.resolve(
        condition = uiState.snapshot?.conditionType,
        tint = uiState.preferences.glassTint,
        isDark = tokens.isDark,
        dynamicEnabled = uiState.preferences.dynamicWeatherAppearance,
        isWindy = uiState.snapshot?.isWindy ?: false
    )
    val scrimTop by animateColorAsState(targetAtmo.screenScrimTop, tween(700), label = "scrim_top")
    val scrimMid by animateColorAsState(targetAtmo.screenScrimMid, tween(700), label = "scrim_mid")
    val scrimBottom by animateColorAsState(targetAtmo.screenScrimBottom, tween(700), label = "scrim_bottom")

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_sky_backdrop_1797335694170),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(scrimTop, scrimMid, scrimBottom)))
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            if (useNavigationRail) {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavigationRail(
                            containerColor = tokens.navBarContainer,
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(vertical = 12.dp, horizontal = 8.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .border(0.9.dp, tokens.navBarBorder, RoundedCornerShape(24.dp))
                        ) {
                            AppDestination.entries.forEach { dest ->
                                val selected = currentDestination == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentDestination = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = if (tokens.isDark) Color(0xFF06131D) else Color.White,
                                        selectedTextColor = tokens.accentHighlight,
                                        indicatorColor = tokens.accentHighlight,
                                        unselectedIconColor = tokens.secondaryText,
                                        unselectedTextColor = tokens.secondaryText
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }

                        DestinationContent(
                            destination = currentDestination,
                            uiState = uiState,
                            viewModel = viewModel,
                            hasNotificationPermission = hasNotificationPermission,
                            onRequestNotificationPermission = triggerNotificationPermission,
                            onNavigate = { currentDestination = it },
                            onClockClick = onClockClick,
                            onDateClick = onDateClick,
                            onRequestGpsClick = triggerGps,
                            onPinWidgetClick = onPinWidgetClick,
                            onPinHorizontalWidgetClick = onPinHorizontalWidgetClick,
                            onPinCompactWidgetClick = onPinCompactWidgetClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        NavigationBar(
                            containerColor = tokens.navBarContainer,
                            tonalElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 0.9.dp,
                                    color = tokens.navBarBorder,
                                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                                )
                                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                                .navigationBarsPadding()
                        ) {
                            AppDestination.entries.forEach { dest ->
                                val selected = currentDestination == dest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentDestination = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = if (tokens.isDark) Color(0xFF06131D) else Color.White,
                                        selectedTextColor = tokens.accentHighlight,
                                        indicatorColor = tokens.accentHighlight,
                                        unselectedIconColor = tokens.secondaryText,
                                        unselectedTextColor = tokens.secondaryText
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    DestinationContent(
                        destination = currentDestination,
                        uiState = uiState,
                        viewModel = viewModel,
                        hasNotificationPermission = hasNotificationPermission,
                        onRequestNotificationPermission = triggerNotificationPermission,
                        onNavigate = { currentDestination = it },
                        onClockClick = onClockClick,
                        onDateClick = onDateClick,
                        onRequestGpsClick = triggerGps,
                        onPinWidgetClick = onPinWidgetClick,
                        onPinHorizontalWidgetClick = onPinHorizontalWidgetClick,
                        onPinCompactWidgetClick = onPinCompactWidgetClick,
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
private fun DestinationContent(
    destination: AppDestination,
    uiState: com.example.ui.WeatherUiState,
    viewModel: WeatherViewModel,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onClockClick: () -> Unit,
    onDateClick: () -> Unit,
    onRequestGpsClick: () -> Unit,
    onPinWidgetClick: () -> Unit,
    onPinHorizontalWidgetClick: () -> Unit,
    onPinCompactWidgetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = destination,
        transitionSpec = {
            (fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 18 }) togetherWith
                (fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 24 })
        },
        label = "app_tab_transition",
        modifier = modifier
    ) { target ->
        when (target) {
            AppDestination.WEATHER -> WeatherDashboardScreen(
                uiState = uiState,
                onClockClick = onClockClick,
                onDateClick = onDateClick,
                onLocationClick = { onNavigate(AppDestination.CITIES) },
                onModelBadgeClick = { onNavigate(AppDestination.STUDIO) },
                onCycleThemeClick = { viewModel.cycleThemeMode() },
                onRequestGpsClick = onRequestGpsClick,
                onRefreshClick = { viewModel.refreshCurrentCity() },
                onOpenSettingsClick = { onNavigate(AppDestination.STUDIO) },
                modifier = Modifier.fillMaxSize()
            )

            AppDestination.CITIES -> CitiesScreen(
                uiState = uiState,
                onSearchQueryChange = { viewModel.onSearchQueryChanged(it) },
                onAddCity = {
                    viewModel.addCity(it)
                    onNavigate(AppDestination.WEATHER)
                },
                onSelectCity = {
                    viewModel.selectCity(it)
                    onNavigate(AppDestination.WEATHER)
                },
                onSetWidgetPrimary = { viewModel.setWidgetPrimaryCity(it) },
                onToggleSaveCity = { viewModel.toggleSaveCity(it) },
                onDeleteCity = { viewModel.deleteCity(it) },
                onRequestGpsClick = onRequestGpsClick,
                modifier = Modifier.fillMaxSize()
            )

            AppDestination.STUDIO -> WidgetStudioScreen(
                uiState = uiState,
                hasNotificationPermission = hasNotificationPermission,
                onRequestNotificationPermission = onRequestNotificationPermission,
                onToggleExtremeAlerts = { viewModel.setExtremeAlertsEnabled(it) },
                onToggleDailyNotification = { viewModel.setDailyNotificationEnabled(it) },
                onSelectDailyNotificationTime = { h, m -> viewModel.setDailyNotificationTime(h, m) },
                onClockClick = onClockClick,
                onDateClick = onDateClick,
                onWeatherClick = { onNavigate(AppDestination.WEATHER) },
                onLocationClick = { onNavigate(AppDestination.CITIES) },
                onRefreshClick = { viewModel.refreshCurrentCity() },
                onPinWidgetClick = onPinWidgetClick,
                onPinHorizontalWidgetClick = onPinHorizontalWidgetClick,
                onPinCompactWidgetClick = onPinCompactWidgetClick,
                onSelectModel = { viewModel.setWeatherModel(it) },
                onSelectUnitMode = { viewModel.setUnitMode(it) },
                onToggle24HourClock = { viewModel.setUse24HourClock(it) },
                onGlassOpacityChange = { viewModel.setGlassOpacity(it) },
                onGlassTintSelect = { viewModel.setGlassTint(it) },
                onSelectThemeMode = { viewModel.setThemeMode(it) },
                onToggleDynamicWeather = { viewModel.setDynamicWeatherAppearance(it) },
                onSelectRefreshInterval = { viewModel.setRefreshInterval(it) },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
