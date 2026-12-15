package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StemBookCatalog
import com.example.model.GuideQuestion
import com.example.model.StemActivity
import com.example.ui.labs.InteractiveLabHost
import com.example.ui.labs.activityIcon
import com.example.ui.theme.GoldenAmberBright
import com.example.ui.theme.SlateNavy
import com.example.viewmodel.StemBookViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityStudioScreen(
    activityId: String,
    viewModel: StemBookViewModel,
    onBack: () -> Unit,
    onOpenPageInBook: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val activity = remember(activityId) { StemBookCatalog.findById(activityId) }
    val progress by viewModel.progressState.collectAsStateWithLifecycle()

    if (activity == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("تعذّر العثور على النشاط المطلوب")
        }
        return
    }

    val headerBg = activity.subject.accentColor
    val accent = activity.subject.adaptiveAccent()
    val isCompleted = progress.completedActivities.contains(activity.id)
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Activity Studio Header
        Surface(
            color = headerBg,
            contentColor = Color.White,
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("studio_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                        }
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(activityIcon(activity.labType), contentDescription = null, tint = Color.White)
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${activity.code} • ${activity.subject.arabicName} • ص ${activity.startPage}-${activity.endPage}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = activity.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.toggleActivityCompleted(activity.id) },
                        modifier = Modifier.testTag("studio_complete_toggle")
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = "تحديد كمكتمل",
                            tint = if (isCompleted) GoldenAmberBright else Color.White
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { onOpenPageInBook(activity.startPage) },
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.testTag("jump_to_book_page_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(Modifier.width(6.dp))
                            Text("افتح في الكتاب (ص ${activity.startPage})", style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = activity.unitTitle,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }

        @Suppress("DEPRECATION")
        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = accent
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.testTag("tab_interactive_lab"),
                text = { Text("التطبيق التفاعلي", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.testTag("tab_qa"),
                text = { Text("الأسئلة والإجابات (${activity.questions.size})", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                modifier = Modifier.testTag("tab_5es"),
                text = { Text("خطة 5Es والأهداف", fontWeight = FontWeight.Bold) }
            )
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        InteractiveLabHost(
                            activity = activity,
                            onLabInteracted = { viewModel.markActivityCompleted(activity.id) }
                        )
                    }
                    item {
                        OutlinedButton(
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("انتقل إلى إجابات أسئلة الدليل (${activity.questions.size} أسئلة)")
                        }
                    }
                }
            }
            1 -> {
                ActivityQuestionsTab(
                    activity = activity,
                    masteredIds = progress.masteredQuestions,
                    onToggleMastered = { viewModel.toggleQuestionMastered(it) }
                )
            }
            else -> {
                ActivityPlanTab(activity = activity, onOpenPageInBook = onOpenPageInBook)
            }
        }
    }
}

@Composable
private fun ActivityQuestionsTab(
    activity: StemActivity,
    masteredIds: Set<String>,
    onToggleMastered: (String) -> Unit
) {
    val accent = activity.subject.adaptiveAccent()
    val expandedMap = remember(activity.id) { mutableStateMapOf<String, Boolean>() }
    var showAll by remember(activity.id) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "أسئلة الدليل والنشرات وإجاباتها النموذجية",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        showAll = !showAll
                        activity.questions.forEach { expandedMap[it.id] = showAll }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SlateNavy)
                ) {
                    Text(if (showAll) "إخفاء الكل" else "إظهار كل الإجابات", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        items(activity.questions, key = { it.id }) { q ->
            val isExpanded = expandedMap[q.id] == true
            val isMastered = masteredIds.contains(q.id)
            GuideQuestionCard(
                question = q,
                accentColor = accent,
                isExpanded = isExpanded,
                isMastered = isMastered,
                onToggleExpand = { expandedMap[q.id] = !isExpanded },
                onToggleMastered = { onToggleMastered(q.id) }
            )
        }
    }
}

@Composable
fun GuideQuestionCard(
    question: GuideQuestion,
    accentColor: Color,
    isExpanded: Boolean,
    isMastered: Boolean,
    onToggleExpand: () -> Unit,
    onToggleMastered: () -> Unit,
    activityHeader: String? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (isMastered) Color(0xFF2E7D32).copy(alpha = 0.5f) else accentColor.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = activityHeader?.let { "$it • ${question.sourceSection}" } ?: question.sourceSection,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(
                    onClick = onToggleMastered,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (isMastered) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = "تحديد السؤال كمراجَع",
                        tint = if (isMastered) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = question.question,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onToggleExpand,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reveal_answer_${question.id}"),
                border = BorderStroke(1.dp, accentColor)
            ) {
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = accentColor
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isExpanded) "إخفاء الإجابة النموذجية" else "عرض الإجابة النموذجية",
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = accentColor.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "المفهوم الأساسي: ${question.keyConcept}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = question.modelAnswer,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityPlanTab(
    activity: StemActivity,
    onOpenPageInBook: (Int) -> Unit
) {
    val accent = activity.subject.adaptiveAccent()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("نظرة عامة على النشاط", style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(activity.overview, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("أهداف الطلبة", style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
                    activity.objectives.forEach { obj ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                            Text(obj, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("المواد والأدوات المطلوبة", style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
                    activity.materials.forEach { mat ->
                        Text("• $mat", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        item {
            Text("مخطط الاستقصاء الخماسي (5Es)", style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
        }
        items(activity.fiveEPlan) { phase ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = accent.copy(alpha = 0.11f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(phase.phaseName, fontWeight = FontWeight.Bold, color = accent)
                        Text(phase.duration, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(phase.summary, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item {
            Button(
                onClick = { onOpenPageInBook(activity.startPage) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = SlateNavy)
            ) {
                Icon(Icons.Rounded.MenuBook, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("العودة لصفحة النشاط في الكتاب (ص ${activity.startPage})")
            }
        }
    }
}
