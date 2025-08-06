package com.example.expansionapp.ui.components.dynamic

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class NavigationScreen(
    val id: String,
    val title: String,
    val icon: String? = null,
    val content: Map<String, Any> = emptyMap(),
    val showInBottomBar: Boolean = true
)

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DynamicNavigation(
    screens: List<NavigationScreen>,
    properties: Map<String, Any> = emptyMap(),
    onScreenChange: (String) -> Unit = { _ -> },
    modifier: Modifier = Modifier,
    content: @Composable (NavigationScreen) -> Unit
) {
    val navigationType = properties["type"] as? String ?: "bottom" // bottom, drawer, tabs
    val showAppBar = properties["showAppBar"] as? Boolean ?: true
    val appBarTitle = properties["appBarTitle"] as? String
    val backgroundColor = properties["backgroundColor"] as? String
    val cornerRadius = properties["cornerRadius"] as? Int ?: 0
    val animationEnabled = properties["animationEnabled"] as? Boolean ?: true
    
    var currentScreenId by remember { mutableStateOf(screens.firstOrNull()?.id ?: "") }
    var showDrawer by remember { mutableStateOf(false) }
    
    val currentScreen = screens.find { it.id == currentScreenId } ?: screens.first()
    
    val safeBackgroundColor = backgroundColor?.let {
        try {
            Color(android.graphics.Color.parseColor(it))
        } catch (e: Exception) {
            MaterialTheme.colorScheme.background
        }
    } ?: MaterialTheme.colorScheme.background
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(cornerRadius.dp))
            .background(safeBackgroundColor)
    ) {
        when (navigationType) {
            "drawer" -> {
                DrawerNavigation(
                    screens = screens,
                    currentScreen = currentScreen,
                    showAppBar = showAppBar,
                    appBarTitle = appBarTitle,
                    showDrawer = showDrawer,
                    onShowDrawerChange = { showDrawer = it },
                    onScreenChange = { screenId ->
                        currentScreenId = screenId
                        onScreenChange(screenId)
                        showDrawer = false
                    },
                    animationEnabled = animationEnabled,
                    content = content
                )
            }
            "tabs" -> {
                TabNavigation(
                    screens = screens,
                    currentScreen = currentScreen,
                    showAppBar = showAppBar,
                    appBarTitle = appBarTitle,
                    onScreenChange = { screenId ->
                        currentScreenId = screenId
                        onScreenChange(screenId)
                    },
                    animationEnabled = animationEnabled,
                    content = content
                )
            }
            else -> {
                BottomNavigation(
                    screens = screens,
                    currentScreen = currentScreen,
                    showAppBar = showAppBar,
                    appBarTitle = appBarTitle,
                    onScreenChange = { screenId ->
                        currentScreenId = screenId
                        onScreenChange(screenId)
                    },
                    animationEnabled = animationEnabled,
                    content = content
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
private fun BottomNavigation(
    screens: List<NavigationScreen>,
    currentScreen: NavigationScreen,
    showAppBar: Boolean,
    appBarTitle: String?,
    onScreenChange: (String) -> Unit,
    animationEnabled: Boolean,
    content: @Composable (NavigationScreen) -> Unit
) {
    Scaffold(
        topBar = {
            if (showAppBar) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = appBarTitle ?: currentScreen.title,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ) {
                screens.filter { it.showInBottomBar }.forEach { screen ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = getIconFromString(screen.icon),
                                contentDescription = screen.title
                            )
                        },
                        label = {
                            Text(
                                text = screen.title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        selected = currentScreen.id == screen.id,
                        onClick = { onScreenChange(screen.id) }
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (animationEnabled) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        slideInHorizontally(
                            animationSpec = tween(300),
                            initialOffsetX = { width -> width }
                        ) with slideOutHorizontally(
                            animationSpec = tween(300),
                            targetOffsetX = { width -> -width }
                        )
                    },
                    label = "screen_transition"
                ) { screen ->
                    content(screen)
                }
            } else {
                content(currentScreen)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
private fun DrawerNavigation(
    screens: List<NavigationScreen>,
    currentScreen: NavigationScreen,
    showAppBar: Boolean,
    appBarTitle: String?,
    showDrawer: Boolean,
    onShowDrawerChange: (Boolean) -> Unit,
    onScreenChange: (String) -> Unit,
    animationEnabled: Boolean,
    content: @Composable (NavigationScreen) -> Unit
) {
    val drawerState = rememberDrawerState(
        initialValue = if (showDrawer) DrawerValue.Open else DrawerValue.Closed
    )
    
    LaunchedEffect(showDrawer) {
        if (showDrawer) {
            drawerState.open()
        } else {
            drawerState.close()
        }
    }
    
    LaunchedEffect(drawerState.currentValue) {
        onShowDrawerChange(drawerState.currentValue == DrawerValue.Open)
    }
    
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Navigation",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    screens.forEach { screen ->
                        NavigationDrawerItem(
                            icon = {
                                Icon(
                                    imageVector = getIconFromString(screen.icon),
                                    contentDescription = null
                                )
                            },
                            label = { Text(screen.title) },
                            selected = currentScreen.id == screen.id,
                            onClick = { onScreenChange(screen.id) },
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                if (showAppBar) {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = appBarTitle ?: currentScreen.title,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { onShowDrawerChange(true) }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                if (animationEnabled) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            slideInHorizontally(
                                animationSpec = tween(300),
                                initialOffsetX = { width -> width }
                            ) with slideOutHorizontally(
                                animationSpec = tween(300),
                                targetOffsetX = { width -> -width }
                            )
                        },
                        label = "screen_transition"
                    ) { screen ->
                        content(screen)
                    }
                } else {
                    content(currentScreen)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
private fun TabNavigation(
    screens: List<NavigationScreen>,
    currentScreen: NavigationScreen,
    showAppBar: Boolean,
    appBarTitle: String?,
    onScreenChange: (String) -> Unit,
    animationEnabled: Boolean,
    content: @Composable (NavigationScreen) -> Unit
) {
    Scaffold(
        topBar = {
            if (showAppBar) {
                Column {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = appBarTitle ?: "App",
                                fontWeight = FontWeight.Medium
                            )
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                    
                    ScrollableTabRow(
                        selectedTabIndex = screens.indexOfFirst { it.id == currentScreen.id }.coerceAtLeast(0),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ) {
                        screens.forEach { screen ->
                            Tab(
                                selected = currentScreen.id == screen.id,
                                onClick = { onScreenChange(screen.id) },
                                text = {
                                    Text(
                                        text = screen.title,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                icon = {
                                    Icon(
                                        imageVector = getIconFromString(screen.icon),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (animationEnabled) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        slideInHorizontally(
                            animationSpec = tween(300),
                            initialOffsetX = { width -> width }
                        ) with slideOutHorizontally(
                            animationSpec = tween(300),
                            targetOffsetX = { width -> -width }
                        )
                    },
                    label = "screen_transition"
                ) { screen ->
                    content(screen)
                }
            } else {
                content(currentScreen)
            }
        }
    }
}

private fun getIconFromString(iconName: String?): ImageVector {
    return when (iconName?.lowercase()) {
        "home" -> Icons.Default.Home
        "search" -> Icons.Default.Search
        "favorite", "heart" -> Icons.Default.Favorite
        "profile", "person" -> Icons.Default.Person
        "settings" -> Icons.Default.Settings
        "info" -> Icons.Default.Info
        "list" -> Icons.Default.List
        "add" -> Icons.Default.Add
        "edit" -> Icons.Default.Edit
        "delete" -> Icons.Default.Delete
        "share" -> Icons.Default.Share
        "menu" -> Icons.Default.Menu
        "notification" -> Icons.Default.Notifications
        "mail", "email" -> Icons.Default.Email
        "phone" -> Icons.Default.Phone
        "location" -> Icons.Default.LocationOn
        "calendar" -> Icons.Default.DateRange
        "camera" -> Icons.Default.CameraAlt
        "photo" -> Icons.Default.Photo
        "video" -> Icons.Default.Videocam
        "music" -> Icons.Default.MusicNote
        "download" -> Icons.Default.Download
        "upload" -> Icons.Default.Upload
        "refresh" -> Icons.Default.Refresh
        "check" -> Icons.Default.Check
        "close" -> Icons.Default.Close
        "back", "arrow_back" -> Icons.Default.ArrowBack
        "forward", "arrow_forward" -> Icons.Default.ArrowForward
        "up", "arrow_up" -> Icons.Default.KeyboardArrowUp
        "down", "arrow_down" -> Icons.Default.KeyboardArrowDown
        "star" -> Icons.Default.Star
        "bookmark" -> Icons.Default.Bookmark
        "tag" -> Icons.Default.Tag
        "folder" -> Icons.Default.Folder
        "file" -> Icons.Default.Description
        "image" -> Icons.Default.Image
        "dashboard" -> Icons.Default.Dashboard
        "analytics" -> Icons.Default.Analytics
        "chart" -> Icons.Default.BarChart
        "shopping", "cart" -> Icons.Default.ShoppingCart
        "money", "payment" -> Icons.Default.Payment
        "work" -> Icons.Default.Work
        "school" -> Icons.Default.School
        "fitness" -> Icons.Default.FitnessCenter
        "health" -> Icons.Default.LocalHospital
        "travel" -> Icons.Default.Flight
        "restaurant" -> Icons.Default.Restaurant
        "weather" -> Icons.Default.WbSunny
        "clock", "time" -> Icons.Default.AccessTime
        "alarm" -> Icons.Default.Alarm
        "timer" -> Icons.Default.Timer
        "game" -> Icons.Default.Games
        "sports" -> Icons.Default.SportsEsports
        "movie" -> Icons.Default.Movie
        "book" -> Icons.Default.Book
        "news" -> Icons.Default.Newspaper
        "radio" -> Icons.Default.Radio
        "tv" -> Icons.Default.Tv
        "wifi" -> Icons.Default.Wifi
        "bluetooth" -> Icons.Default.Bluetooth
        "battery" -> Icons.Default.Battery3Bar
        "signal" -> Icons.Default.SignalCellular4Bar
        "volume" -> Icons.Default.VolumeUp
        "mic" -> Icons.Default.Mic
        "security" -> Icons.Default.Security
        "lock" -> Icons.Default.Lock
        "unlock" -> Icons.Default.LockOpen
        "visibility" -> Icons.Default.Visibility
        "hide" -> Icons.Default.VisibilityOff
        "help" -> Icons.Default.Help
        "bug" -> Icons.Default.BugReport
        "warning" -> Icons.Default.Warning
        "error" -> Icons.Default.Error
        "success" -> Icons.Default.CheckCircle
        else -> Icons.Default.Circle
    }
}