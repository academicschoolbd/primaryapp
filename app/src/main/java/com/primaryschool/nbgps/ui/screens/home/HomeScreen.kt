package com.primaryschool.nbgps.ui.screens.home

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Facebook
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Looks3
import androidx.compose.material.icons.rounded.Looks4
import androidx.compose.material.icons.rounded.Looks5
import androidx.compose.material.icons.rounded.LooksOne
import androidx.compose.material.icons.rounded.LooksTwo
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.primaryschool.nbgps.ui.components.NoticeSlider
import com.primaryschool.nbgps.ui.navigation.Screen
import com.primaryschool.nbgps.ui.theme.BanglaFont
import com.primaryschool.nbgps.ui.theme.LocalThemeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ─── Models ───────────────────────────────────────────────────────────────────
private data class HomeMenuItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color
)

// ─── Top-level screen ────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val themeState = LocalThemeState.current
    val isDark = themeState.isDarkMode

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    var showExitDialog by remember { mutableStateOf(false) }

    // ── Dashboard data ────────────────────────────────────────────────────
    val classList = remember {
        listOf(
            HomeMenuItem("results", "Class 1", "প্রথম শ্রেণি", Icons.Rounded.LooksOne, Color(0xFF43A047)),
            HomeMenuItem("results", "Class 2", "দ্বিতীয় শ্রেণি", Icons.Rounded.LooksTwo, Color(0xFF2E7D32)),
            HomeMenuItem("results", "Class 3", "তৃতীয় শ্রেণি", Icons.Rounded.Looks3, Color(0xFF009688)),
            HomeMenuItem("results", "Class 4", "চতুর্থ শ্রেণি", Icons.Rounded.Looks4, Color(0xFF00897B)),
            HomeMenuItem("results", "Class 5", "পঞ্চম শ্রেণি / PEC", Icons.Rounded.Looks5, Color(0xFF00796B)),
            HomeMenuItem("results", "All Results", "সকল ফলাফল", Icons.Rounded.Star, Color(0xFFFB8C00))
        )
    }

    val moduleList = remember {
        listOf(
            HomeMenuItem(Screen.Routine.route, "Routine", "ক্লাস রুটিন", Icons.Rounded.CalendarMonth, Color(0xFF1565C0)),
            HomeMenuItem(Screen.AdmitCard.route, "Admit Card", "প্রবেশপত্র", Icons.Rounded.Badge, Color(0xFFEF6C00)),
            HomeMenuItem(Screen.Textbooks.route, "Textbooks", "পাঠ্যবই", Icons.AutoMirrored.Rounded.MenuBook, Color(0xFF6A1B9A)),
            HomeMenuItem(Screen.Quiz.route, "Quiz", "মজার কুইজ", Icons.Rounded.Quiz, Color(0xFFFFB300)),
            HomeMenuItem(Screen.Teachers.route, "Teachers", "শিক্ষকমণ্ডলী", Icons.Rounded.Groups, Color(0xFF00838F)),
            HomeMenuItem(Screen.Profile.route, "Student ID", "শিক্ষার্থী আইডি", Icons.Rounded.AccountCircle, Color(0xFF8E24AA))
        )
    }

    // ── External actions ──────────────────────────────────────────────────
    val shareApp: () -> Unit = {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(
                Intent.EXTRA_TEXT,
                "NBGPS অ্যাপ ডাউনলোড করুন: https://play.google.com/store/apps/details?id=${context.packageName}"
            )
            type = "text/plain"
        }
        runCatching { context.startActivity(Intent.createChooser(sendIntent, "Share via")) }
    }

    val rateApp: () -> Unit = {
        val storeUri = Uri.parse("market://details?id=${context.packageName}")
        val webUri = Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, storeUri))
        } catch (_: ActivityNotFoundException) {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
        }
    }

    val openLink: (String) -> Unit = { url ->
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    // System back: close drawer first, otherwise prompt to exit.
    BackHandler {
        if (drawerState.isOpen) scope.launch { drawerState.close() }
        else showExitDialog = true
    }

    // ── Theme-driven palette ──────────────────────────────────────────────
    val drawerBg = if (isDark) Color(0xFF1A1A2E) else Color.White
    val contentBg = if (isDark) Color(0xFF0F0F1A) else Color(0xFFF4F6FB)
    val textColor = if (isDark) Color(0xFFE8EAED) else Color(0xFF1A1A2E)
    val cardBg = if (isDark) Color(0xFF1E1E30) else Color.White
    val surfaceBg = if (isDark) Color(0xFF252540) else Color(0xFFF8F9FF)

    // ══════════════════════════════════════════════════════════════════════
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            HomeDrawer(
                drawerBg = drawerBg,
                surfaceBg = surfaceBg,
                textColor = textColor,
                isDark = isDark,
                onToggleTheme = themeState.onToggleDarkMode,
                onClose = { scope.launch { drawerState.close() } },
                onNavigate = { route ->
                    scope.launch { drawerState.close() }
                    onNavigate(route)
                },
                onShare = {
                    scope.launch { drawerState.close() }
                    shareApp()
                },
                onRate = {
                    scope.launch { drawerState.close() }
                    rateApp()
                },
                onExit = {
                    scope.launch { drawerState.close() }
                    showExitDialog = true
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                HomeTopBar(
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onShareClick = shareApp,
                    onNotificationsClick = { onNavigate(Screen.Notices.route) },
                    hasUnreadNotices = state.notices.isNotEmpty()
                )
            },
            containerColor = contentBg
        ) { padding ->
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                // ── Banner ────────────────────────────────────────────────
                item(span = { GridItemSpan(2) }) {
                    HomeBannerCard()
                }

                // ── Notices ───────────────────────────────────────────────
                if (state.notices.isNotEmpty()) {
                    item(span = { GridItemSpan(2) }) {
                        HomeSectionHeader(
                            title = "সাম্প্রতিক নোটিশ",
                            color = Color(0xFFC62828),
                            icon = Icons.Rounded.Notifications,
                            textColor = textColor
                        )
                    }
                    item(span = { GridItemSpan(2) }) {
                        NoticeSlider(notices = state.notices)
                    }
                }

                // ── Class-wise Results ────────────────────────────────────
                item(span = { GridItemSpan(2) }) {
                    HomeSectionHeader(
                        title = "শ্রেণিভিত্তিক ফলাফল",
                        color = Color(0xFF2E7D32),
                        icon = Icons.Rounded.Spa,
                        textColor = textColor
                    )
                }
                items(classList, key = { "class_${it.title}" }) { item ->
                    ModernGuideCard(item = item) { onNavigate(item.id) }
                }

                // ── Academic Services ─────────────────────────────────────
                item(span = { GridItemSpan(2) }) {
                    HomeSectionHeader(
                        title = "একাডেমিক সেবা",
                        color = Color(0xFF1565C0),
                        icon = Icons.Rounded.School,
                        textColor = textColor
                    )
                }
                items(moduleList, key = { "mod_${it.id}" }) { item ->
                    ModernGuideCard(item = item) { onNavigate(item.id) }
                }

                // ── Community ─────────────────────────────────────────────
                item(span = { GridItemSpan(2) }) {
                    Spacer(Modifier.height(4.dp))
                    CommunityCard(textColor = textColor, cardBg = cardBg, openLink = openLink)
                }

                item(span = { GridItemSpan(2) }) { Spacer(Modifier.height(32.dp)) }
            }
        }
    }

    if (showExitDialog) {
        ExitConfirmationDialog(
            onDismiss = { showExitDialog = false },
            onConfirm = {
                showExitDialog = false
                (context as? Activity)?.finish()
            }
        )
    }
}

// ─── Top Bar ─────────────────────────────────────────────────────────────────
@Composable
private fun HomeTopBar(
    onMenuClick: () -> Unit,
    onShareClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    hasUnreadNotices: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF0D2E6E), Color(0xFF1565C0), Color(0xFF2979FF))
                )
            )
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMenuClick) {
                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
            }
            Text(
                text = "NBGPS",
                modifier = Modifier.weight(1f),
                fontFamily = BanglaFont,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 19.sp,
                textAlign = TextAlign.Center
            )
            IconButton(onClick = onShareClick) {
                Icon(Icons.Rounded.Share, contentDescription = "Share", tint = Color.White)
            }
            IconButton(onClick = onNotificationsClick) {
                Box {
                    Icon(Icons.Rounded.Notifications, contentDescription = "Notices", tint = Color.White)
                    if (hasUnreadNotices) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .background(Color(0xFFFF5252), CircleShape)
                                .align(Alignment.TopEnd)
                        )
                    }
                }
            }
        }
    }
}

// ─── Drawer ──────────────────────────────────────────────────────────────────
@Composable
private fun HomeDrawer(
    drawerBg: Color,
    surfaceBg: Color,
    textColor: Color,
    isDark: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    onClose: () -> Unit,
    onNavigate: (String) -> Unit,
    onShare: () -> Unit,
    onRate: () -> Unit,
    onExit: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = drawerBg,
        modifier = Modifier.width(300.dp)
    ) {
        // Gradient header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0D2E6E), Color(0xFF1565C0), Color(0xFF42A5F5))
                    )
                )
                .padding(24.dp)
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier.size(56.dp),
                    shadowElevation = 4.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = Color(0xFF1565C0),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "NBGPS",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = BanglaFont
                )
                Text(
                    "Class 1 to 5 (প্রাথমিক বিদ্যালয়)",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    fontFamily = BanglaFont
                )
            }
        }

        Column(modifier = Modifier.padding(12.dp)) {
            // Theme toggle row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(surfaceBg)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = null,
                        tint = if (isDark) Color(0xFFFFD54F) else Color(0xFF1565C0)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Dark Mode",
                        fontSize = 15.sp,
                        color = textColor,
                        fontWeight = FontWeight.Medium
                    )
                }
                Switch(
                    checked = isDark,
                    onCheckedChange = onToggleTheme,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF1565C0)
                    )
                )
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = textColor.copy(alpha = 0.08f))
            Spacer(Modifier.height(4.dp))

            DrawerItem(Icons.Rounded.Home, "Home (হোম)", textColor) { onClose() }
            DrawerItem(Icons.Rounded.Notifications, "Notices (নোটিশ)", textColor) {
                onNavigate(Screen.Notices.route)
            }
            DrawerItem(Icons.Rounded.AssignmentTurnedIn, "Exam Result (রেজাল্ট)", Color(0xFF1565C0)) {
                onNavigate(Screen.Results.route)
            }
            DrawerItem(Icons.Outlined.AdminPanelSettings, "Teacher Panel", Color(0xFF7B1FA2)) {
                onNavigate(Screen.TeacherLogin.route)
            }
            DrawerItem(Icons.Rounded.Share, "Share App (শেয়ার)", textColor) { onShare() }
            DrawerItem(Icons.Rounded.Star, "Rate Us (রেটিং দিন)", Color(0xFFFB8C00)) { onRate() }
            Spacer(Modifier.weight(1f))
            DrawerItem(Icons.AutoMirrored.Rounded.ExitToApp, "Exit (বের হন)", Color(0xFFE53935)) { onExit() }
        }
    }
}

// ─── Banner ──────────────────────────────────────────────────────────────────
@Composable
private fun HomeBannerCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0D2E6E), Color(0xFF1565C0), Color(0xFF1976D2))
                )
            )
            .padding(22.dp)
    ) {
        // Decorative circle
        Box(
            modifier = Modifier
                .offset(x = 80.dp, y = (-50).dp)
                .size(150.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.07f))
                .align(Alignment.TopEnd)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "আপনার শিক্ষা সহায়িকা",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = BanglaFont
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "প্রথম শ্রেণি থেকে পঞ্চম শ্রেণি পর্যন্ত সকল শিক্ষার্থীর ফলাফল, রুটিন, পাঠ্যবই, প্রবেশপত্র ও মজার কুইজ এখন এক অ্যাপেই।",
                    color = Color(0xFFBBDEFB),
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    fontFamily = BanglaFont
                )
            }
            Spacer(Modifier.width(12.dp))
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.15f),
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

// ─── Section header ──────────────────────────────────────────────────────────
@Composable
private fun HomeSectionHeader(
    title: String,
    color: Color,
    icon: ImageVector,
    textColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(
            title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = BanglaFont,
            color = textColor
        )
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(width = 40.dp, height = 4.dp)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(color, color.copy(alpha = 0f))))
        )
    }
}

// ─── Guide card ──────────────────────────────────────────────────────────────
@Composable
private fun ModernGuideCard(item: HomeMenuItem, onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "card_scale_${item.title}"
    )
    LaunchedEffect(pressed) { if (pressed) { delay(150); pressed = false } }

    Card(
        modifier = Modifier
            .height(130.dp)
            .scale(scale)
            .clickable { pressed = true; onClick() },
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(item.color, item.color.copy(alpha = 0.80f), item.color.copy(alpha = 0.65f))
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .offset(x = 50.dp, y = (-25).dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .align(Alignment.TopEnd)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.22f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            item.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    item.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    fontFamily = BanglaFont,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    item.subtitle,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center,
                    fontFamily = BanglaFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ─── Community card ──────────────────────────────────────────────────────────
@Composable
private fun CommunityCard(
    textColor: Color,
    cardBg: Color,
    openLink: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Groups,
                    contentDescription = null,
                    tint = Color(0xFF1565C0),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "আমাদের কমিউনিটিতে যোগ দিন",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = textColor,
                    fontFamily = BanglaFont
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "প্রতিদিনের আপডেট, পড়ার টিপস ও সাহায্যের জন্য",
                fontSize = 12.sp,
                color = textColor.copy(alpha = 0.6f),
                fontFamily = BanglaFont
            )
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SocialButton(Icons.Rounded.Call, "WhatsApp", Color(0xFF25D366), textColor) {
                    openLink("https://whatsapp.com/channel/0029Vab7DX52f3ERLxaHiy22")
                }
                SocialButton(Icons.AutoMirrored.Rounded.Send, "Telegram", Color(0xFF0088CC), textColor) {
                    openLink("https://t.me/academicschoolbd")
                }
                SocialButton(Icons.Rounded.Facebook, "Facebook", Color(0xFF1877F2), textColor) {
                    openLink("https://www.facebook.com/profile.php?id=61553283257235")
                }
            }
        }
    }
}

// ─── Reusable building blocks ────────────────────────────────────────────────
@Composable
private fun SocialButton(
    icon: ImageVector,
    label: String,
    color: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = color.copy(alpha = 0.12f),
            modifier = Modifier.size(52.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(26.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 11.sp, color = textColor, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun DrawerItem(
    icon: ImageVector,
    title: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 13.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            title,
            fontSize = 15.sp,
            fontFamily = BanglaFont,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ExitConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFE53935).copy(alpha = 0.12f),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ExitToApp,
                            contentDescription = null,
                            tint = Color(0xFFE53935),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "অ্যাপ থেকে বের হবেন?",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = BanglaFont
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "আপনি কি অ্যাপটি বন্ধ করতে চান?",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    fontFamily = BanglaFont,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(22.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("না", fontFamily = BanglaFont)
                    }
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                    ) {
                        Text(
                            "হ্যাঁ, বের হন",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontFamily = BanglaFont
                        )
                    }
                }
            }
        }
    }
}
