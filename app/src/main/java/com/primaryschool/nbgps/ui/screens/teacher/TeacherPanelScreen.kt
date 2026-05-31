package com.primaryschool.nbgps.ui.screens.teacher

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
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
import com.primaryschool.nbgps.ui.components.LabeledDropdown

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherPanelScreen(
    onBack: () -> Unit,
    viewModel: TeacherPanelViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.submitMessage) {
        val msg = state.submitMessage
        if (!msg.isNullOrBlank()) {
            snackbar.showSnackbar(msg)
            if (state.submitSuccess) {
                viewModel.resetFormForNextStudent()
            } else {
                viewModel.clearMessage()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ফলাফল এন্ট্রি") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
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
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            if (!viewModel.isBackendConfigured) {
                BackendNotConfiguredBanner()
            }

            // Class / Section / Exam / Year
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LabeledDropdown(
                    label = "পরীক্ষা",
                    value = state.selectedExam,
                    options = com.primaryschool.nbgps.data.model.SchoolCatalog.examTerms,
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

            // Student fields
            OutlinedTextField(
                value = state.studentId,
                onValueChange = viewModel::updateStudentId,
                label = { Text("Student ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.studentName,
                onValueChange = viewModel::updateStudentName,
                label = { Text("শিক্ষার্থীর নাম") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.roll,
                onValueChange = viewModel::updateRoll,
                label = { Text("রোল") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Subjects header
            Spacer(Modifier.height(4.dp))
            Text(
                text = "বিষয় ও নম্বর",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            state.subjects.forEachIndexed { index, row ->
                SubjectMarkRow(
                    row = row,
                    onFullMarks = { viewModel.updateSubjectFullMarks(index, it) },
                    onObtained = { viewModel.updateSubjectObtained(index, it) },
                    onGrade = { viewModel.updateSubjectGrade(index, it) }
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.resetFormForNextStudent() },
                    modifier = Modifier.weight(1f)
                ) { Text("রিসেট") }

                Button(
                    onClick = { viewModel.submit() },
                    enabled = state.canSubmit,
                    modifier = Modifier.weight(1.4f)
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Outlined.Save, contentDescription = null)
                        Spacer(Modifier.height(0.dp))
                        Text(
                            text = "  সংরক্ষণ করুন",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SubjectMarkRow(
    row: SubjectInputRow,
    onFullMarks: (String) -> Unit,
    onObtained: (String) -> Unit,
    onGrade: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = row.subject,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = row.fullMarks,
                    onValueChange = onFullMarks,
                    label = { Text("পূর্ণমান") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = row.obtained,
                    onValueChange = onObtained,
                    label = { Text("প্রাপ্ত") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = row.grade,
                    onValueChange = onGrade,
                    label = { Text("Grade") },
                    singleLine = true,
                    placeholder = { Text("Auto") },
                    modifier = Modifier.weight(1f)
                )
            }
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
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                "Google Sheet এখনো কনফিগার করা হয়নি",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                "gradle.properties ফাইলে NBGPS_APPS_SCRIPT_URL সেট করে অ্যাপ আবার বিল্ড করুন। তা না হলে সংরক্ষণ ব্যর্থ হবে।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}
