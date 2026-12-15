package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StemBookCatalog
import com.example.model.StemActivity
import com.example.ui.labs.activityIcon
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.GoldenAmberBright
import com.example.ui.theme.SlateNavy
import com.example.viewmodel.StemBookViewModel
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookReaderScreen(
    viewModel: StemBookViewModel,
    onOpenActivity: (String) -> Unit,
    onOpenHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress by viewModel.progressState.collectAsStateWithLifecycle()
    val totalPages by viewModel.totalPages.collectAsStateWithLifecycle()
    val requestedPage by viewModel.requestedPageNavigation.collectAsStateWithLifecycle()

    val pagerState = rememberPagerState(
        initialPage = (progress.currentPage - 1).coerceIn(0, (totalPages - 1).coerceAtLeast(0)),
        pageCount = { totalPages }
    )
    val scope = rememberCoroutineScope()

    var showTocSheet by remember { mutableStateOf(false) }
    var isZoomed by remember { mutableStateOf(false) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    // Sync initial/external jump requests
    LaunchedEffect(requestedPage) {
        requestedPage?.let { target ->
            val targetIdx = (target - 1).coerceIn(0, totalPages - 1)
            if (pagerState.currentPage != targetIdx) {
                pagerState.animateScrollToPage(targetIdx)
            }
            isZoomed = false
            panOffset = Offset.Zero
            viewModel.clearPageNavigationRequest()
        }
    }

    // Persist current page on flip
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { idx ->
            viewModel.onPageChanged(idx + 1)
            isZoomed = false
            panOffset = Offset.Zero
        }
    }

    val currentPageOneBased = pagerState.currentPage + 1
    val activeActivity = remember(currentPageOneBased) { viewModel.activityForPage(currentPageOneBased) }
    val isBookmarked = progress.bookmarkedPages.contains(currentPageOneBased)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Editorial Top Bar
        Surface(
            color = SlateNavy,
            contentColor = Color.White,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = { showTocSheet = true },
                        modifier = Modifier.testTag("toc_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.List, contentDescription = "فهرس الكتاب")
                    }
                    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                        Text(
                            text = StemBookCatalog.BOOK_TITLE,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeActivity?.let { "${it.code} • ${it.title}" }
                                ?: if (currentPageOneBased == StemBookCatalog.TOC_PAGE) "فهرس الأنشطة التفاعلية"
                                else "مقدمة الدليل التربوي • ص $currentPageOneBased",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldenAmberBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            isZoomed = !isZoomed
                            if (!isZoomed) panOffset = Offset.Zero
                        },
                        modifier = Modifier.testTag("zoom_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isZoomed) Icons.Rounded.ZoomOut else Icons.Rounded.ZoomIn,
                            contentDescription = if (isZoomed) "تصغير الصفحة" else "تكبير الصفحة"
                        )
                    }
                    IconButton(
                        onClick = { viewModel.toggleBookmark(currentPageOneBased) },
                        modifier = Modifier.testTag("bookmark_button")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "حفظ إشارة مرجعية",
                            tint = if (isBookmarked) GoldenAmberBright else Color.White
                        )
                    }
                }
            }
        }

        // Book Page Flipping Area + Distinctive Floating Activity Icon
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = !isZoomed,
                beyondViewportPageCount = 1,
                modifier = Modifier.fillMaxSize()
            ) { pageIndex ->
                val pageOffset = (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)

                BookPageSheet(
                    pageOneBased = pageIndex + 1,
                    viewModel = viewModel,
                    isZoomed = isZoomed && pageIndex == pagerState.currentPage,
                    panOffset = if (pageIndex == pagerState.currentPage) panOffset else Offset.Zero,
                    onPanDelta = { delta ->
                        panOffset = Offset(
                            x = (panOffset.x + delta.x).coerceIn(-420f, 420f),
                            y = (panOffset.y + delta.y).coerceIn(-620f, 620f)
                        )
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            // Realistic 3D Book Page-Flip Perspective
                            cameraDistance = 14f * density
                            rotationY = pageOffset * -24f
                            val scaleFactor = 1f - (absOffset * 0.06f)
                            scaleX = scaleFactor
                            scaleY = scaleFactor
                            alpha = 1f - (absOffset * 0.25f)
                        }
                )
            }

            // Distinctive Interactive Activity Icon Dock ("أيقونة مميزة")
            androidx.compose.animation.AnimatedVisibility(
                visible = activeActivity != null || currentPageOneBased == StemBookCatalog.TOC_PAGE,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
            ) {
                if (activeActivity != null) {
                    DistinctiveActivityIconButton(
                        activity = activeActivity,
                        isCompleted = progress.completedActivities.contains(activeActivity.id),
                        onClick = { onOpenActivity(activeActivity.id) }
                    )
                } else {
                    DistinctiveTocIconButton(onClick = onOpenHub)
                }
            }
        }

        // Bottom Page Flipping Controls & Scrubber
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (pagerState.currentPage > 0) {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                            }
                        },
                        enabled = pagerState.currentPage > 0,
                        modifier = Modifier.testTag("prev_page_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "الصفحة السابقة")
                    }

                    var sliderVal by remember(currentPageOneBased) { mutableFloatStateOf(currentPageOneBased.toFloat()) }
                    Slider(
                        value = sliderVal,
                        onValueChange = { sliderVal = it },
                        onValueChangeFinished = {
                            val target = sliderVal.roundToInt().coerceIn(1, totalPages)
                            scope.launch { pagerState.scrollToPage(target - 1) }
                        },
                        valueRange = 1f..totalPages.toFloat().coerceAtLeast(2f),
                        colors = SliderDefaults.colors(
                            thumbColor = GoldenAmber,
                            activeTrackColor = SlateNavy
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = {
                            if (pagerState.currentPage < totalPages - 1) {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            }
                        },
                        enabled = pagerState.currentPage < totalPages - 1,
                        modifier = Modifier.testTag("next_page_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "الصفحة التالية")
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "اسحب لتقليب الصفحات",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "صفحة $currentPageOneBased من $totalPages",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    if (showTocSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showTocSheet = false },
            sheetState = sheetState
        ) {
            BookTocBottomSheetContent(
                bookmarkedPages = progress.bookmarkedPages.sorted(),
                completedActivities = progress.completedActivities,
                onJumpToPage = { page ->
                    showTocSheet = false
                    scope.launch { pagerState.scrollToPage((page - 1).coerceIn(0, totalPages - 1)) }
                },
                onLaunchActivity = { activityId ->
                    showTocSheet = false
                    onOpenActivity(activityId)
                }
            )
        }
    }
}

@Composable
private fun BookPageSheet(
    pageOneBased: Int,
    viewModel: StemBookViewModel,
    isZoomed: Boolean,
    panOffset: Offset,
    onPanDelta: (Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    var bitmap by remember(pageOneBased) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(pageOneBased) {
        bitmap = viewModel.renderPageBitmap(pageOneBased, widthPx = 1280)
    }

    Card(
        modifier = modifier
            .shadow(10.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFDAD3C5))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isZoomed) {
                        Modifier.pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                onPanDelta(dragAmount)
                            }
                        }
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            val bmp = bitmap
            if (bmp != null && !bmp.isRecycled) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "صفحة الكتاب رقم $pageOneBased",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val scale = if (isZoomed) 1.85f else 1f
                            scaleX = scale
                            scaleY = scale
                            translationX = panOffset.x
                            translationY = panOffset.y
                        }
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = GoldenAmber)
                    Spacer(Modifier.height(10.dp))
                    Text("جاري فتح صفحة $pageOneBased...", style = MaterialTheme.typography.bodyMedium, color = SlateNavy)
                }
            }

            // Realistic Book Binding Spine Shadow on the right edge (RTL book spine!)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(18.dp)
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0x28000000), Color.Transparent)
                        )
                    )
            )
        }
    }
}

@Composable
private fun DistinctiveActivityIconButton(
    activity: StemActivity,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    val inf = rememberInfiniteTransition(label = "pulse")
    val pulse by inf.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(animation = tween(1100), repeatMode = RepeatMode.Reverse),
        label = "scale"
    )

    Surface(
        modifier = Modifier
            .graphicsLayer {
                scaleX = pulse
                scaleY = pulse
            }
            .shadow(12.dp, RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
            .testTag("distinctive_activity_icon_${activity.id}"),
        shape = RoundedCornerShape(28.dp),
        color = SlateNavy,
        border = BorderStroke(2.dp, GoldenAmberBright)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                color = activity.subject.accentColor,
                border = BorderStroke(2.dp, GoldenAmberBright)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = activityIcon(activity.labType),
                        contentDescription = "أيقونة النشاط التفاعلي",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Column(modifier = Modifier.width(175.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldenAmberBright, modifier = Modifier.size(14.dp))
                    Text(
                        text = if (isCompleted) "${activity.code} • مكتمل ✓" else "${activity.code} • تطبيق تفاعلي",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldenAmberBright,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = activity.badgeTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = GoldenAmberBright
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = SlateNavy, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("افتح", style = MaterialTheme.typography.labelLarge, color = SlateNavy, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DistinctiveTocIconButton(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .shadow(10.dp, RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
            .testTag("toc_open_hub_icon"),
        shape = RoundedCornerShape(28.dp),
        color = SlateNavy,
        border = BorderStroke(2.dp, GoldenAmberBright)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = GoldenAmberBright)
            Text(
                text = "افتح فهرس الـ 18 تطبيقاً تفاعلياً",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun BookTocBottomSheetContent(
    bookmarkedPages: List<Int>,
    completedActivities: Set<String>,
    onJumpToPage: (Int) -> Unit,
    onLaunchActivity: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "فهرس الكتاب والأنشطة التفاعلية",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
        }

        if (bookmarkedPages.isNotEmpty()) {
            item {
                Text("الإشارات المرجعية المحفوظة:", style = MaterialTheme.typography.titleMedium, color = GoldenAmber)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    bookmarkedPages.forEach { p ->
                        Surface(
                            modifier = Modifier.clickable { onJumpToPage(p) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text("ص $p", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontWeight = FontWeight.Bold)
                        }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }
        }

        item {
            Text("مقدمة الدليل التربوي", style = MaterialTheme.typography.titleMedium, color = SlateNavy)
        }
        items(StemBookCatalog.frontMatterSections) { sec ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onJumpToPage(sec.page) },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sec.title, fontWeight = FontWeight.Bold)
                        Text(sec.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("ص ${sec.page}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text("أنشطة الكتاب التفاعلية (18 نشاطاً)", style = MaterialTheme.typography.titleMedium, color = SlateNavy)
        }

        items(StemBookCatalog.allActivities) { act ->
            val done = completedActivities.contains(act.id)
            val actAccent = act.subject.adaptiveAccent()
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onJumpToPage(act.startPage) },
                shape = RoundedCornerShape(14.dp),
                color = actAccent.copy(alpha = 0.11f),
                border = BorderStroke(1.dp, actAccent.copy(alpha = 0.28f))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clickable { onLaunchActivity(act.id) },
                        shape = CircleShape,
                        color = act.subject.accentColor
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(activityIcon(act.labType), contentDescription = act.title, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${act.code} • ${act.title}", fontWeight = FontWeight.Bold)
                        Text(
                            "${act.subject.arabicName} • ص ${act.startPage}-${act.endPage}" + if (done) " • مكتمل ✓" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = actAccent
                        )
                    }
                    Surface(
                        modifier = Modifier.clickable { onLaunchActivity(act.id) },
                        shape = RoundedCornerShape(10.dp),
                        color = SlateNavy
                    ) {
                        Text(
                            "تطبيق",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldenAmberBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}
