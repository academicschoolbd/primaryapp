package com.primaryschool.nbgps.ui.screens.teacher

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.PlaylistAddCheck
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.primaryschool.nbgps.data.model.SchoolCatalog
import com.primaryschool.nbgps.ui.components.LabeledDropdown
import com.primaryschool.nbgps.ui.components.LoadingIndicator
import com.primaryschool.nbgps.ui.theme.BanglaFont

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectEntryScreen(
    onBack: () -> Unit,
    viewModel: SubjectEntryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        val msg = state.message
        if (!msg.isNullOrBlank()) {
            snackbar.showSnackbar(msg)
            if (state.submitSuccess) viewModel.resetMarks() else viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "বিষয় অনুযায়ী এন্ট্রি",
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
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            if (!viewModel.isBackendConfigured) {
                BackendNotConfiguredBanner()
            }

            // Filter row 1 — class + section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LabeledDropdown(
                    label = "শ্রেণি",
                    value = state.selectedClass.name,
                    options = state.classes.map { it.name },
                    onSelect = viewModel::selectClass,
                    modifier = Modifier.weight(1f)
                )
                LabeledDropdown(
                    label = "শাখা",
                    value = state.selectedSection,
                    options = state.selectedClass.sections,
                    onSelect = viewModel::selectSection,
                    modifier = Modifier.weight(1f)
                )
            }

            // Filter row 2 — exam + year
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LabeledDropdown(
                    label = "পরীক্ষা",
                    value = state.selectedExam,
                    options = SchoolCatalog.examTerms,
                    onSelect = viewModel::selectExam,
                    modifier = Modifier.weight(1.4f)
                )
                OutlinedTextField(
                    value = state.year.toString(),
                    onValueChange = viewModel::updateYear,
                    label = { Text("সাল") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            // Filter row 3 — subject + full marks
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LabeledDropdown(
                    label = "বিষয়",
                    value = state.selectedSubject,
                    options = SchoolCatalog.defaultSubjects,
                    onSelect = viewModel::selectSubject,
                    modifier = Modifier.weight(1.6f)
                )
                OutlinedTextField(
                    value = state.fullMarks,
                    onValueChange = viewModel::updateFullMarks,
                    label = { Text("পূর্ণমান") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { viewModel.loadStudents() },
                enabled = state.canLoad,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Outlined.PlaylistAddCheck, contentDescription = null)
                Spacer(Modifier.size(6.dp))
                Text(
                    "শিক্ষার্থী লোড করুন",
                    fontFamily = BanglaFont,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Body — list / loader / empty state
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    state.isLoadingStudents -> {
                        LoadingIndicator(message = "শিক্ষার্থী তালিকা লোড হচ্ছে...")
                    }
                    state.studentRows.isNotEmpty() -> {
                        StudentMarksList(
                            rows = state.studentRows,
                            filled = state.filledCount,
                            onObtainedChange = viewModel::updateObtained
                        )
                    }
                    state.noStudentsHint -> {
                        EmptyStudentsHint()
                    }
                    else -> {
                        IdleHint()
                    }
                }
            }

            // Submit row
            if (state.studentRows.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.resetMarks() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors()
                    ) {
                        Text("সব পরিষ্কার", fontFamily = BanglaFont)
                    }
                    Button(
                        onClick = { viewModel.submit() },
                        enabled = state.canSubmit,
                        modifier = Modifier.weight(1.6f)
                    ) {
                        if (state.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.size(8.dp))
                            Text("সংরক্ষণ চলছে...", fontFamily = BanglaFont)
                        } else {
                            Icon(Icons.Outlined.Save, contentDescription = null)
                            Spacer(Modifier.size(6.dp))
                            Text(
                                "${state.filledCount} জনের নম্বর সংরক্ষণ",
                                fontFamily = BanglaFont,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentMarksList(
    rows: List<StudentMarkRow>,
    filled: Int,
    onObtainedChange: (String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            ProgressBanner(filled = filled, total = rows.size)
        }
        items(rows, key = { it.student.id }) { row ->
            StudentMarkRowCard(row = row, onObtainedChange = onObtainedChange)
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun ProgressBanner(filled: Int, total: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.AutoMirrored.Outlined.PlaylistAddCheck,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.size(10.dp))
            Text(
                text = "$filled / $total জন শিক্ষার্থীর নম্বর লেখা হয়েছে",
                fontFamily = BanglaFont,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun StudentMarkRowCard(
    row: StudentMarkRow,
    onObtainedChange: (String, String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Roll bubble
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = row.student.rollNumber.ifBlank { "—" },
                    fontFamily = BanglaFont,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = row.student.name,
                    fontFamily = BanglaFont,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "ID: ${row.student.id}",
                    fontFamily = BanglaFont,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
            }
            OutlinedTextField(
                value = row.obtained,
                onValueChange = { onObtainedChange(row.student.id, it) },
                label = { Text("প্রাপ্ত", fontFamily = BanglaFont) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.width(110.dp)
            )
        }
    }
}

@Composable
private fun EmptyStudentsHint() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.AutoMirrored.Outlined.PlaylistAddCheck,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Text(
                "এই শ্রেণি/শাখায় কোনো শিক্ষার্থী পাওয়া যায়নি।",
                fontFamily = BanglaFont,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Google Sheet → Students ট্যাবে শিক্ষার্থীদের তথ্য যোগ করুন, তারপর আবার চেষ্টা করুন।",
                fontFamily = BanglaFont,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun IdleHint() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                "শ্রেণি, শাখা, পরীক্ষা ও বিষয় বেছে নিয়ে",
                fontFamily = BanglaFont,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Text(
                "\"শিক্ষার্থী লোড করুন\" বোতামে চাপ দিন।",
                fontFamily = BanglaFont,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun BackendNotConfiguredBanner() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                "Google Sheet এখনো কনফিগার করা হয়নি",
                fontFamily = BanglaFont,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                "gradle.properties ফাইলে NBGPS_APPS_SCRIPT_URL সেট করে অ্যাপ আবার বিল্ড করুন।",
                fontFamily = BanglaFont,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}
