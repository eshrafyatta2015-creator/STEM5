package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StemBookCatalog
import com.example.model.GuideQuestion
import com.example.model.StemActivity
import com.example.model.SubjectCategory
import com.example.ui.theme.GoldenAmberBright
import com.example.ui.theme.SlateNavy
import com.example.viewmodel.StemBookViewModel

private data class QuestionEntry(
    val activity: StemActivity,
    val question: GuideQuestion
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QaBankScreen(
    viewModel: StemBookViewModel,
    onOpenActivity: (String) -> Unit,
    onOpenPageInBook: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val progress by viewModel.progressState.collectAsStateWithLifecycle()
    val selectedSubject by viewModel.selectedSubject.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val allEntries = remember {
        StemBookCatalog.allActivities.flatMap { act ->
            act.questions.map { q -> QuestionEntry(act, q) }
        }
    }

    val filteredEntries by remember(selectedSubject, searchQuery) {
        derivedStateOf {
            val qTrim = searchQuery.trim()
            allEntries.filter { entry ->
                val matchesSubject = selectedSubject == null || entry.activity.subject == selectedSubject
                val matchesQuery = qTrim.isEmpty() ||
                    entry.question.question.contains(qTrim, ignoreCase = true) ||
                    entry.question.modelAnswer.contains(qTrim, ignoreCase = true) ||
                    entry.question.keyConcept.contains(qTrim, ignoreCase = true) ||
                    entry.activity.title.contains(qTrim, ignoreCase = true) ||
                    entry.activity.code.contains(qTrim, ignoreCase = true)
                matchesSubject && matchesQuery
            }
        }
    }

    val expandedMap = remember { mutableStateMapOf<String, Boolean>() }
    var expandAll by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header Banner
        Surface(
            color = SlateNavy,
            contentColor = Color.White,
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                val masteredCount = progress.masteredQuestions.size
                val totalCount = allEntries.size
                Text(
                    text = "بنك الأسئلة والإجابات النموذجية",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "تمت مراجعة $masteredCount من أصل $totalCount سؤالاً من دليل المعلم ونشرات الطلبة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GoldenAmberBright
                )
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = {
                        if (totalCount == 0) 0f else (masteredCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = GoldenAmberBright,
                    trackColor = Color.White.copy(alpha = 0.2f)
                )
            }
        }

        // Search + Filters
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("qa_search_input"),
                placeholder = { Text("ابحث في الأسئلة أو المفاهيم أو اسم النشاط...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "مسح البحث")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedSubject == null,
                        onClick = { viewModel.setSubjectFilter(null) },
                        label = { Text("الكل") },
                        modifier = Modifier.testTag("qa_filter_all")
                    )
                    SubjectCategory.entries.forEach { subj ->
                        FilterChip(
                            selected = selectedSubject == subj,
                            onClick = { viewModel.setSubjectFilter(subj) },
                            label = { Text(subj.arabicName) },
                            modifier = Modifier.testTag("qa_filter_${subj.name}")
                        )
                    }
                }
                Button(
                    onClick = {
                        expandAll = !expandAll
                        filteredEntries.forEach { expandedMap[it.question.id] = expandAll }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SlateNavy),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("qa_toggle_all_answers")
                ) {
                    Text(
                        text = if (expandAll) "إخفاء الكل" else "إظهار الكل",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        if (filteredEntries.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "لا توجد أسئلة مطابقة لعبارة البحث الحالية",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredEntries, key = { it.question.id }) { entry ->
                    val isExpanded = expandedMap[entry.question.id] == true
                    val isMastered = progress.masteredQuestions.contains(entry.question.id)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        GuideQuestionCard(
                            question = entry.question,
                            accentColor = entry.activity.subject.adaptiveAccent(),
                            isExpanded = isExpanded,
                            isMastered = isMastered,
                            onToggleExpand = { expandedMap[entry.question.id] = !isExpanded },
                            onToggleMastered = { viewModel.toggleQuestionMastered(entry.question.id) },
                            activityHeader = "${entry.activity.code} • ${entry.activity.title}"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { onOpenPageInBook(entry.activity.startPage) },
                                modifier = Modifier.testTag("qa_open_book_${entry.question.id}")
                            ) {
                                Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("ص ${entry.activity.startPage}", style = MaterialTheme.typography.labelLarge)
                            }
                            TextButton(
                                onClick = { onOpenActivity(entry.activity.id) },
                                modifier = Modifier.testTag("qa_open_activity_${entry.question.id}")
                            ) {
                                Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("افتح التطبيق التفاعلي", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}
