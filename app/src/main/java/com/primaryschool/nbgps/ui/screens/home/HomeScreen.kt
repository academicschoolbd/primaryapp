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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Facebook
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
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
import com.primaryschool.nbgps.ui.theme.AccentAmber
import com.primaryschool.nbgps.ui.theme.AccentEmerald
import com.primaryschool.nbgps.ui.theme.AccentIndigo
import com.primaryschool.nbgps.ui.theme.AccentRose
import com.primaryschool.nbgps.ui.theme.AccentSky
import com.primaryschool.nbgps.ui.theme.AccentTeal
import com.primaryschool.nbgps.ui.theme.AccentViolet
import com.primaryschool.nbgps.ui.theme.BanglaFont
import com.primaryschool.nbgps.ui.theme.BrandPrimary
import com.primaryschool.nbgps.ui.theme.BrandPrimaryDark
import com.primaryschool.nbgps.ui.theme.LocalThemeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class ModuleEntry(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val route: String
)

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val themeState = LocalThemeState.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    var showExitDialog by remember { mutableStateOf(false) }

    val modules = remember {
        listOf(
            ModuleEntry("ফলাফল খুঁজুন", "Class-wise marksheet, GPA, grade",
                Icons.AutoMirrored.Rounded.FactCheck, AccentEmerald, Screen.Results.route),
            ModuleEntry("ক্লাস রুটিন", "Daily class routine & syllabus",
                Icons.Rounded.CalendarMonth, AccentSky, Screen.Routine.route),
            ModuleEntry("প্রবেশপত্র", "Exam admit card",
                Icons.Rounded.Badge, AccentAmber, Screen.AdmitCard.route),
            ModuleEntry("পাঠ্যবই", "NCTB textbooks",
                Icons.AutoMirrored.Rounded.MenuBook, AccentViolet, Screen.Textbooks.route),
            ModuleEntry("মজার কুইজ", "Fun bilingual MCQ",
                Icons.Rounded.Quiz, AccentRose, Screen.Quiz.route),
            ModuleEntry("শিক্ষকমণ্ডলী", "Teachers directory",
                Icons.Rounded.Groups, AccentTeal, Screen.Teachers.route),
            ModuleEntry("শিক্ষার্থী আইডি", "Digital student ID card",
                Icons.Rounded.AccountCircle, AccentIndigo, Screen.Profile.route)
        )
    }

    val shareApp: () -> Unit = {
        val send = Intent(Intent.ACTION_SEND).apply {
            putExtra(
                Intent.EXTRA_TEXT,
                "NBGPS অ্যাপ ডাউনলোড করুন: https://play.google.com/store/apps/details?id=${context.packageName}"
            )
            type = "text/plain"
        }
        runCatching { context.startActivity(Intent.createChooser(send, "Share via")) }
    }
    val rateApp: () -> Unit = {
        val storeUri = Uri.parse("market://details?id=${context.packageName}")
        val webUri = Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")
        try { context.startActivity(Intent(Intent.ACTION_VIEW, storeUri)) }
        catch (_: ActivityNotFoundException) {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
        }
    }
    val openLink: (String) -> Unit = { url ->
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    BackHandler {
        if (drawerState.isOpen) scope.launch { drawerState.close() }
        else showExitDialog = true
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            HomeDrawer(
                isDark = themeState.isDarkMode,
                onToggleTheme = themeState.onToggleDarkMode,
                onClose = { scope.launch { drawerState.close() } },
                onNavigate = { route ->
                    scope.launch { drawerState.close() }
                    onNavigate(route)
                },
                onShare = { scope.launch { drawerState.close() }; shareApp() },
                onRate = { scope.launch { drawerState.close() }; rateApp() },
                onExit = { scope.launch { drawerState.close() }; showExitDialog = true }
            )
        }
    ) {
        Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            // Custom solid emerald top bar (no gradient — different from reference)
            HomeTopBar(
                onMenu = { scope.launch { drawerState.open() } },
                onShare = shareApp,
                onNotifications = { onNavigate(Screen.Notices.route) },
                hasUnread = state.notices.isNotEmpty()
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { GreetingHero() }
                item { FindResultCta(onClick = { onNavigate(Screen.Results.route) }) }

                if (state.notices.isNotEmpty()) {
                    item { ChipSectionHeader(text = "📢 সাম্প্রতিক নোটিশ", accent = AccentRose) }
                    item { NoticeSlider(notices = state.notices) }
                }

                item { ChipSectionHeader(text = "📚 একাডেমিক সেবা", accent = BrandPrimary) }
                items(modules, key = { it.route + it.title }) { m ->
                    ModuleListTile(entry = m, onClick = { onNavigate(m.route) })
                }

                item { Spacer(Modifier.height(4.dp)) }
                item { ClassWhatsAppCard(state.classWhatsAppUrls, openLink) }
                item { Spacer(Modifier.height(40.dp)) }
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

// ─── Top bar ────────────────────────────────────────────────────────────
@Composable
private fun HomeTopBar(
    onMenu: () -> Unit,
    onShare: () -> Unit,
    onNotifications: () -> Unit,
    hasUnread: Boolean
) {
    Surface(
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMenu) {
                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
            }
            // School crest + name
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        "NBGPS",
                        color = Color.White,
                        fontFamily = BanglaFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Text(
                        "প্রাথমিক বিদ্যালয়",
                        color = Color.White.copy(alpha = 0.85f),
                        fontFamily = BanglaFont,
                        fontSize = 11.sp
                    )
                }
            }
            IconButton(onClick = onShare) {
                Icon(Icons.Rounded.Share, contentDescription = "Share", tint = Color.White)
            }
            IconButton(onClick = onNotifications) {
                Box {
                    Icon(Icons.Rounded.Notifications, contentDescription = "Notices", tint = Color.White)
                    if (hasUnread) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .background(Color(0xFFFFE082), CircleShape)
                                .align(Alignment.TopEnd)
                        )
                    }
                }
            }
        }
    }
}

// ─── Greeting hero (asymmetric corners + cutout decoration) ────────────
@Composable
private fun GreetingHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    topStart = 28.dp,
                    topEnd = 28.dp,
                    bottomStart = 60.dp,
                    bottomEnd = 24.dp
                )
            )
            .background(
                Brush.linearGradient(listOf(BrandPrimary, BrandPrimaryDark))
            )
            .padding(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 26.dp)
    ) {
        // Decorative offset circle (cutout effect)
        Box(
            modifier = Modifier
                .size(140.dp)
                .offset(x = 90.dp, y = (-50).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.07f))
                .align(Alignment.TopEnd)
        )
        Column {
            Text(
                text = "নমস্কার!",
                color = Color.White,
                fontFamily = BanglaFont,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "আপনার সন্তানের সকল তথ্য, ফলাফল ও পাঠ্যবই — এক জায়গায়",
                color = Color.White.copy(alpha = 0.9f),
                fontFamily = BanglaFont,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
            Spacer(Modifier.height(12.dp))
            // Mini "stat tag" rendering school identity
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.18f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFD54F),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Class 1 — Class 5",
                            color = Color.White,
                            fontFamily = BanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

// ─── Find Result CTA card ──────────────────────────────────────────────
@Composable
private fun FindResultCta(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ফলাফল খুঁজুন",
                    fontFamily = BanglaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "শ্রেণি, শাখা, রোল ও পরীক্ষা দিয়ে সরাসরি খুঁজুন",
                    fontFamily = BanglaFont,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

// ─── Chip section header (totally different style from reference) ─────
@Composable
private fun ChipSectionHeader(text: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = accent.copy(alpha = 0.12f)
    ) {
        Text(
            text = text,
            fontFamily = BanglaFont,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = accent,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

// ─── Module list tile (horizontal card with leading accent bar) ────────
@Composable
private fun ModuleListTile(entry: ModuleEntry, onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tile-${entry.title}"
    )
    LaunchedEffect(pressed) { if (pressed) { delay(140); pressed = false } }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable { pressed = true; onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.height(82.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Leading colored stripe — distinctive visual signature
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(5.dp)
                    .background(entry.accent)
            )
            Spacer(Modifier.width(14.dp))
            // Icon-in-tinted-circle (no gradient)
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(entry.accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = entry.icon,
                    contentDescription = null,
                    tint = entry.accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    fontFamily = BanglaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = entry.subtitle,
                    fontFamily = BanglaFont,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(16.dp))
        }
    }
}

// ─── Per-class WhatsApp group join card ───────────────────────────────
@Composable
private fun ClassWhatsAppCard(
    classUrls: Map<String, String>,
    openLink: (String) -> Unit
) {
    val waGreen = Color(0xFF25D366)
    val waGreenDark = Color(0xFF128C7E)
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(waGreen.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Call,
                        contentDescription = null,
                        tint = waGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "ক্লাসভিত্তিক WhatsApp গ্রুপ",
                        fontFamily = BanglaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        "আপনার সন্তানের ক্লাসের গ্রুপে যোগ দিন",
                        fontFamily = BanglaFont,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))

            // 5 class buttons (Class 1..Class 5)
            val classes = listOf(
                "Class 1" to "প্রথম শ্রেণি",
                "Class 2" to "দ্বিতীয় শ্রেণি",
                "Class 3" to "তৃতীয় শ্রেণি",
                "Class 4" to "চতুর্থ শ্রেণি",
                "Class 5" to "পঞ্চম শ্রেণি"
            )
            classes.forEachIndexed { index, (key, bnLabel) ->
                val url = classUrls[key].orEmpty()
                ClassWaJoinButton(
                    title = "$key — $bnLabel",
                    enabled = url.isNotBlank(),
                    onClick = {
                        if (url.isNotBlank()) {
                            openLink(url)
                        } else {
                            android.widget.Toast.makeText(
                                context,
                                "এই ক্লাসের গ্রুপ লিঙ্ক এখনো কনফিগার করা হয়নি।",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    waGreen = waGreen,
                    waGreenDark = waGreenDark
                )
                if (index < classes.size - 1) Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ClassWaJoinButton(
    title: String,
    enabled: Boolean,
    onClick: () -> Unit,
    waGreen: Color,
    waGreenDark: Color
) {
    val rowAlpha = if (enabled) 1f else 0.5f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (enabled) waGreen.copy(alpha = 0.08f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Circular WhatsApp logo with class number
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (enabled) waGreen else Color.Gray.copy(alpha = 0.4f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Call,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                fontFamily = BanglaFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = rowAlpha)
            )
            Text(
                if (enabled) "WhatsApp গ্রুপে যোগ দিন" else "শীঘ্রই আসছে",
                fontFamily = BanglaFont,
                fontSize = 10.sp,
                color = if (enabled) waGreenDark
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
            )
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (enabled) waGreen else Color.Gray.copy(alpha = 0.3f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (enabled) "যোগ দিন" else "বন্ধ",
                    fontFamily = BanglaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color.White
                )
                if (enabled) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }
    }
}

// ─── Drawer ────────────────────────────────────────────────────────────
@Composable
private fun HomeDrawer(
    isDark: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    onClose: () -> Unit,
    onNavigate: (String) -> Unit,
    onShare: () -> Unit,
    onRate: () -> Unit,
    onExit: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.width(300.dp)
    ) {
        // Curved-bottom emerald header — different from rectangular gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(
                    RoundedCornerShape(
                        bottomStart = 40.dp,
                        bottomEnd = 0.dp
                    )
                )
                .background(
                    Brush.verticalGradient(listOf(BrandPrimary, BrandPrimaryDark))
                )
                .padding(20.dp)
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
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "NBGPS",
                    color = Color.White,
                    fontFamily = BanglaFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
                Text(
                    "প্রাথমিক বিদ্যালয় · Class 1-5",
                    color = Color.White.copy(alpha = 0.85f),
                    fontFamily = BanglaFont,
                    fontSize = 12.sp
                )
            }
        }

        Column(modifier = Modifier.padding(12.dp)) {
            // Theme toggle (different layout)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = null,
                        tint = if (isDark) Color(0xFFFFD54F) else MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Dark Mode",
                        fontFamily = BanglaFont,
                        fontWeight = FontWeight.Medium
                    )
                }
                Switch(
                    checked = isDark,
                    onCheckedChange = onToggleTheme,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            Spacer(Modifier.height(4.dp))

            DrawerNavItem(Icons.Rounded.Home, "Home", null) { onClose() }
            DrawerNavItem(Icons.Rounded.Notifications, "Notices · নোটিশ", null) {
                onNavigate(Screen.Notices.route)
            }
            DrawerNavItem(Icons.Rounded.AssignmentTurnedIn, "Find Result · ফলাফল",
                MaterialTheme.colorScheme.primary) {
                onNavigate(Screen.Results.route)
            }
            DrawerNavItem(Icons.Outlined.AdminPanelSettings, "Teacher Panel",
                MaterialTheme.colorScheme.tertiary) {
                onNavigate(Screen.TeacherLogin.route)
            }
            DrawerNavItem(Icons.Rounded.Share, "Share App") { onShare() }
            DrawerNavItem(Icons.Rounded.Star, "Rate Us",
                MaterialTheme.colorScheme.secondary) { onRate() }
            Spacer(Modifier.weight(1f))
            DrawerNavItem(
                Icons.AutoMirrored.Rounded.ExitToApp,
                "Exit · বের হন",
                MaterialTheme.colorScheme.error
            ) { onExit() }
        }
    }
}

@Composable
private fun DrawerNavItem(
    icon: ImageVector,
    title: String,
    tint: Color? = null,
    onClick: () -> Unit
) {
    val resolved = tint ?: MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = resolved, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            title,
            fontFamily = BanglaFont,
            fontSize = 14.sp,
            color = resolved,
            fontWeight = FontWeight.Medium
        )
    }
}

// ─── Exit dialog ───────────────────────────────────────────────────────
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
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                    modifier = Modifier.size(60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ExitToApp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "অ্যাপ থেকে বের হবেন?",
                    fontFamily = BanglaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "আপনি কি অ্যাপটি বন্ধ করতে চান?",
                    fontFamily = BanglaFont,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("না", fontFamily = BanglaFont) }
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(
                            "হ্যাঁ, বের হন",
                            fontFamily = BanglaFont,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
