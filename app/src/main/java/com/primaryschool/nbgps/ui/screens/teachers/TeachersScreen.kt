package com.primaryschool.nbgps.ui.screens.teachers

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.primaryschool.nbgps.R
import com.primaryschool.nbgps.data.model.Teacher
import com.primaryschool.nbgps.ui.components.LoadingIndicator
import com.primaryschool.nbgps.ui.theme.BanglaFont
import com.primaryschool.nbgps.utils.dialPhone

private fun Teacher.isHeadTeacher(): Boolean {
    val d = designation.lowercase()
    return d.contains("head") ||
        designation.contains("প্রধান শিক্ষক") ||
        designation.contains("প্রধান")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeachersScreen(
    onBack: () -> Unit,
    viewModel: TeachersViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ctx = LocalContext.current

    val (head, others) = remember(state.teachers) {
        val list = state.teachers
        val idx = list.indexOfFirst { it.isHeadTeacher() }
        if (idx >= 0) {
            list[idx] to (list.toMutableList().apply { removeAt(idx) }.toList())
        } else {
            null to list
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.title_teachers),
                        fontFamily = BanglaFont,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> {
                LoadingIndicator(
                    message = "শিক্ষকমণ্ডলী লোড হচ্ছে...",
                    modifier = Modifier.padding(padding)
                )
            }
            state.teachers.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_data),
                        fontFamily = BanglaFont,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 12.dp)
            ) {
                if (head != null) {
                    item {
                        HeadTeacherCard(teacher = head) {
                            head.phone?.let(ctx::dialPhone)
                        }
                    }
                    item {
                        SectionLabel(text = "সহকারী শিক্ষকবৃন্দ")
                    }
                }
                items(others, key = { it.id }) { teacher ->
                    AssistantTeacherCard(teacher = teacher) {
                        teacher.phone?.let(ctx::dialPhone)
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun HeadTeacherCard(teacher: Teacher, onCall: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF0D2E6E),
                            Color(0xFF1565C0),
                            Color(0xFF1976D2)
                        )
                    )
                )
        ) {
            // Decorative circle in the corner
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .align(Alignment.TopEnd)
                    .padding(top = 0.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.07f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Badge: প্রধান শিক্ষক
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        Icons.Rounded.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFD54F),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = "প্রধান শিক্ষক",
                        color = Color.White,
                        fontFamily = BanglaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
                Spacer(Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarBubble(size = 84.dp, ringTint = Color(0xFFFFD54F))
                    Spacer(Modifier.size(16.dp))
                    Column(modifier = Modifier.padding(end = 4.dp)) {
                        Text(
                            text = teacher.name,
                            color = Color.White,
                            fontFamily = BanglaFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = teacher.designation,
                            color = Color.White.copy(alpha = 0.92f),
                            fontFamily = BanglaFont,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "বিষয়: ${teacher.subject}",
                            color = Color.White.copy(alpha = 0.78f),
                            fontFamily = BanglaFont,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!teacher.phone.isNullOrBlank()) {
                        ContactPill(
                            icon = Icons.Rounded.Phone,
                            label = teacher.phone,
                            onClick = onCall
                        )
                    }
                    if (!teacher.email.isNullOrBlank()) {
                        ContactPill(
                            icon = Icons.Rounded.Email,
                            label = teacher.email,
                            onClick = { /* future: mailto */ }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AssistantTeacherCard(teacher: Teacher, onCall: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AvatarBubble(size = 56.dp, ringTint = Color(0xFF1565C0))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = teacher.name,
                    fontFamily = BanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${teacher.designation} • ${teacher.subject}",
                    fontFamily = BanglaFont,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                if (!teacher.phone.isNullOrBlank()) {
                    Text(
                        text = teacher.phone,
                        fontFamily = BanglaFont,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            if (!teacher.phone.isNullOrBlank()) {
                IconButton(onClick = onCall) {
                    Icon(
                        Icons.Rounded.Phone,
                        contentDescription = "Call",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun AvatarBubble(size: androidx.compose.ui.unit.Dp, ringTint: Color) {
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.18f),
        border = androidx.compose.foundation.BorderStroke(2.dp, ringTint),
        modifier = Modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.55f)
            )
        }
    }
}

@Composable
private fun ContactPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.18f),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            Spacer(Modifier.size(6.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 12.sp,
                fontFamily = BanglaFont,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontFamily = BanglaFont,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
    )
}
