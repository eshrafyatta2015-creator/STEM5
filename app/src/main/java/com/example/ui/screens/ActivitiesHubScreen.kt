package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StemBookCatalog
import com.example.model.StemActivity
import com.example.model.SubjectCategory
import com.example.ui.labs.activityIcon
import com.example.ui.theme.GoldenAmberBright
import com.example.ui.theme.SlateNavy
import com.example.viewmodel.StemBookViewModel

@Composable
fun ActivitiesHubScreen(
    viewModel: StemBookViewModel,
    onOpenActivity: (String) -> Unit,
    onOpenPageInBook: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val progress by viewModel.progressState.collectAsStateWithLifecycle()
    val selectedSubject by viewModel.selectedSubject.collectAsStateWithLifecycle()
    val filtered = StemBookCatalog.filterBySubject(selectedSubject)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header Summary Banner
        Surface(
            color = SlateNavy,
            contentColor = Color.White,
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "دليل الأنشطة التفاعلية (18 نشاطاً)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                val doneCount = progress.completedActivities.size
                val totalCount = StemBookCatalog.allActivities.size
                Text(
                    text = "تم تطبيق $doneCount من أصل $totalCount نشاطاً تفاعلياً • اضغط على أيقونة النشاط لفتحه",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GoldenAmberBright
                )
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { (doneCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = GoldenAmberBright,
                    trackColor = Color.White.copy(alpha = 0.2f)
                )
            }
        }

        // Subject Filter Row
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedSubject == null,
                onClick = { viewModel.setSubjectFilter(null) },
                label = { Text("الكل (18)") },
                modifier = Modifier.testTag("filter_all")
            )
            SubjectCategory.entries.forEach { subj ->
                val count = StemBookCatalog.filterBySubject(subj).size
                FilterChip(
                    selected = selectedSubject == subj,
                    onClick = { viewModel.setSubjectFilter(subj) },
                    label = { Text("${subj.arabicName} ($count)") },
                    modifier = Modifier.testTag("filter_${subj.name}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { act ->
                ActivityHubCard(
                    activity = act,
                    isCompleted = progress.completedActivities.contains(act.id),
                    onOpenActivity = { onOpenActivity(act.id) },
                    onOpenBook = { onOpenPageInBook(act.startPage) }
                )
            }
        }
    }
}

@Composable
private fun ActivityHubCard(
    activity: StemActivity,
    isCompleted: Boolean,
    onOpenActivity: () -> Unit,
    onOpenBook: () -> Unit
) {
    val solidAccent = activity.subject.accentColor
    val accent = activity.subject.adaptiveAccent()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenActivity)
            .testTag("hub_card_${activity.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Distinctive Activity Icon
                Surface(
                    modifier = Modifier.size(54.dp),
                    shape = CircleShape,
                    color = solidAccent,
                    border = BorderStroke(2.dp, GoldenAmberBright)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = activityIcon(activity.labType),
                            contentDescription = activity.title,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = accent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${activity.subject.arabicName} • ${activity.code}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "ص ${activity.startPage}-${activity.endPage}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = activity.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = activity.unitTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "مكتمل",
                        tint = Color(0xFF2E7D32)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onOpenActivity,
                    modifier = Modifier.weight(1.4f),
                    shape = RoundedCornerShape(12.dp),
                    color = solidAccent
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${activity.badgeTitle}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                OutlinedButton(
                    onClick = onOpenBook,
                    modifier = Modifier.weight(0.9f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("الكتاب", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
