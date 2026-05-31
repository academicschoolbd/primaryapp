package com.primaryschool.nbgps.ui.screens.results

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.primaryschool.nbgps.R
import com.primaryschool.nbgps.data.model.ClassLevel
import com.primaryschool.nbgps.data.model.ExamResult
import com.primaryschool.nbgps.data.model.SchoolCatalog
import com.primaryschool.nbgps.ui.components.LabeledDropdown
import com.primaryschool.nbgps.ui.components.LoadingIndicator
import com.primaryschool.nbgps.ui.theme.BanglaFont

@Composable
fun ResultsScreen(viewModel: ResultsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(16.dp))
            ResultsHeader()
        }
        item {
            FilterFormCard(
                state = state,
                onClassChip = viewModel::selectClass,
                onClassClear = viewModel::clearClass,
                onSection = viewModel::selectSection,
                onExam = viewModel::selectExam,
                onYear = viewModel::updateYear,
                onRoll = viewModel::updateRoll,
                onStudentId = viewModel::updateStudentId,
                onSearch = viewModel::search,
                onReset = viewModel::resetFilters
            )
        }

        when {
            state.isLoading -> item {
                Spacer(Modifier.height(20.dp))
                LoadingIndicator(message = "ফলাফল খোঁজা হচ্ছে...")
            }
            state.searched && state.results.isEmpty() -> item {
                EmptyResultsCard()
            }
            state.searched && state.results.isNotEmpty() -> {
                item {
                    Text(
                        text = "${state.results.size}টি ফলাফল পাওয়া গেছে",
                        fontFamily = BanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(state.results, key = { "${it.studentId}-${it.examName}-${it.year}" }) { r ->
                    ResultCard(r)
                }
            }
            else -> item { SearchHintCard() }
        }
        item { Spacer(Modifier.height(32.dp)) }
    }
}

@Composable
private fun ResultsHeader() {
    Column {
        Text(
            text = "ফলাফল",
            fontFamily = BanglaFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 26.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "শ্রেণি, শাখা ও পরীক্ষা বেছে নিয়ে শিক্ষার্থীর ফলাফল খুঁজুন",
            fontFamily = BanglaFont,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            fontSize = 13.sp
        )
    }
}

@Composable
private fun FilterFormCard(
    state: ResultsUiState,
    onClassChip: (String) -> Unit,
    onClassClear: () -> Unit,
    onSection: (String) -> Unit,
    onExam: (String) -> Unit,
    onYear: (String) -> Unit,
    onRoll: (String) -> Unit,
    onStudentId: (String) -> Unit,
    onSearch: () -> Unit,
    onReset: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Quick class filter chips
            Text(
                text = "শ্রেণি বেছে নিন",
                fontFamily = BanglaFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.classes.forEach { cls ->
                    val selected = state.selectedClass?.name == cls.name
                    AssistChip(
                        onClick = {
                            if (selected) onClassClear() else onClassChip(cls.name)
                        },
                        label = {
                            Text(
                                text = cls.bnLabel,
                                fontFamily = BanglaFont,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (selected)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                            labelColor = if (selected) Color.White else MaterialTheme.colorScheme.primary
                        ),
                        border = null
                    )
                }
            }

            // Section / Exam dropdowns (only enabled once a class is picked)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LabeledDropdown(
                    label = "শাখা",
                    value = state.selectedSection,
                    options = state.selectedClass?.sections.orEmpty(),
                    onSelect = onSection,
                    enabled = state.selectedClass != null,
                    modifier = Modifier.weight(1f)
                )
                LabeledDropdown(
                    label = "পরীক্ষা (ঐচ্ছিক)",
                    value = state.selectedExam,
                    options = SchoolCatalog.examTerms,
                    onSelect = onExam,
                    modifier = Modifier.weight(1.4f)
                )
            }

            // Year + Roll
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.year,
                    onValueChange = onYear,
                    label = { Text("সাল", fontFamily = BanglaFont) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.roll,
                    onValueChange = onRoll,
                    label = { Text("রোল (ঐচ্ছিক)", fontFamily = BanglaFont) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            // Student ID (alternative to class+roll)
            OutlinedTextField(
                value = state.studentId,
                onValueChange = onStudentId,
                label = { Text("Student ID (ঐচ্ছিক)", fontFamily = BanglaFont) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    if (state.studentId.isNotBlank()) {
                        IconButton(onClick = { onStudentId("") }) {
                            Icon(Icons.Outlined.Clear, contentDescription = null)
                        }
                    }
                }
            )

            Spacer(Modifier.height(4.dp))

            // Action buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("রিসেট", fontFamily = BanglaFont)
                }
                Button(
                    onClick = onSearch,
                    enabled = state.canSearch,
                    modifier = Modifier.weight(1.6f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Icon(Icons.Outlined.Search, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "ফলাফল খুঁজুন",
                            fontFamily = BanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchHintCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.07f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ফিল্টার বেছে নিয়ে \"ফলাফল খুঁজুন\" এ চাপুন",
                    fontFamily = BanglaFont,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "শ্রেণি, শাখা, সাল ও রোল দিয়ে নির্দিষ্ট ফলাফল পেতে পারেন",
                    fontFamily = BanglaFont,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun EmptyResultsCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "কোনো ফলাফল পাওয়া যায়নি",
                fontFamily = BanglaFont,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "ফিল্টার পরিবর্তন করে আবার চেষ্টা করুন।",
                fontFamily = BanglaFont,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun ResultCard(result: ExamResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Coloured leading header strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = result.studentName,
                        color = Color.White,
                        fontFamily = BanglaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "${result.className} · Sec ${result.studentId.take(0).ifEmpty { "" }}${result.examName} ${result.year}",
                        color = Color.White.copy(alpha = 0.85f),
                        fontFamily = BanglaFont,
                        fontSize = 12.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "GPA ${result.gpa}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Roll: ${result.rollNumber}",
                        fontFamily = BanglaFont,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "${result.totalObtained}/${result.totalFull}  •  ${result.overallGrade}",
                        fontFamily = BanglaFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                result.marks.forEach { mark ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = mark.subject,
                            fontFamily = BanglaFont,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "${mark.obtained} / ${mark.fullMarks}  ·  ${mark.grade}",
                            fontFamily = BanglaFont,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
