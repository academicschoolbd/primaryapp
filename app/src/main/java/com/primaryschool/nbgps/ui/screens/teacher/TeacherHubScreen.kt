package com.primaryschool.nbgps.ui.screens.teacher

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AssignmentInd
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.primaryschool.nbgps.ui.theme.BanglaFont

/**
 * Landing screen shown after teacher login. Lets the teacher pick which
 * entry mode they want.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherHubScreen(
    onBack: () -> Unit,
    onPerStudent: () -> Unit,
    onPerSubject: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "শিক্ষক প্যানেল",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "ফলাফল কীভাবে এন্ট্রি করবেন?",
                fontFamily = BanglaFont,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Text(
                text = "আপনার সুবিধামতো পদ্ধতি বেছে নিন।",
                fontFamily = BanglaFont,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                fontSize = 13.sp
            )
            Spacer(Modifier.height(8.dp))

            HubChoiceCard(
                icon = Icons.Rounded.Person,
                title = "শিক্ষার্থী অনুযায়ী",
                subtitle = "একজন শিক্ষার্থীর সব বিষয়ের নম্বর একসাথে দিন। শ্রেণি শিক্ষকের জন্য উপযুক্ত।",
                gradient = listOf(Color(0xFF1565C0), Color(0xFF42A5F5)),
                onClick = onPerStudent
            )
            HubChoiceCard(
                icon = Icons.Rounded.AssignmentInd,
                title = "বিষয় অনুযায়ী (দ্রুত)",
                subtitle = "একটি বিষয়ের নম্বর পুরো ক্লাসের সবার জন্য একবারে দিন। বিষয় শিক্ষকের জন্য সবচেয়ে দ্রুত।",
                gradient = listOf(Color(0xFF2E7D32), Color(0xFF66BB6A)),
                onClick = onPerSubject,
                badge = "নতুন"
            )

            Spacer(Modifier.height(8.dp))
            TipCard()
        }
    }
}

@Composable
private fun HubChoiceCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    gradient: List<Color>,
    onClick: () -> Unit,
    badge: String? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(gradient))
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.22f),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(Modifier.size(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = title,
                            color = Color.White,
                            fontFamily = BanglaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        if (!badge.isNullOrBlank()) {
                            Spacer(Modifier.size(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFFFB300)
                            ) {
                                Text(
                                    text = badge,
                                    fontFamily = BanglaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        color = Color.White.copy(alpha = 0.92f),
                        fontFamily = BanglaFont,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TipCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.10f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary
            )
            Spacer(Modifier.size(10.dp))
            Column {
                Text(
                    text = "টিপ",
                    fontFamily = BanglaFont,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "একই শিক্ষার্থীর জন্য একই পরীক্ষা ও সাল আবার সাবমিট করলে আগের নম্বর হালনাগাদ হয়ে যাবে — ডুপ্লিকেট তৈরি হবে না।",
                    fontFamily = BanglaFont,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}
