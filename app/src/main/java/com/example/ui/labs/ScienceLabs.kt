package com.example.ui.labs

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GoldenAmberBright
import com.example.ui.theme.LabCyan
import com.example.ui.theme.LabError
import com.example.ui.theme.LabPurple
import com.example.ui.theme.LabSuccess
import com.example.ui.theme.LabWarning
import com.example.ui.theme.SlateNavy
import com.example.ui.theme.SlateNavyLight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

// ---------------------------------------------------------------------------
// 5/1/ع: تنقية المياه (Water Purification & TDS Meter Lab)
// ---------------------------------------------------------------------------
private data class WaterCup(
    val id: Int,
    val label: String,
    val tdsPpm: Int,
    val visualColor: Color,
    val note: String
)

private enum class FilterLayer(val label: String, val color: Color, val largeBlock: Int, val fineBlock: Int, val speedPenalty: Int) {
    LARGE_GRAVEL("حصى كبير", Color(0xFF7B746C), 30, 5, 2),
    SMALL_GRAVEL("حصى صغير", Color(0xFF9F9689), 22, 14, 4),
    SAND("رمل البناء", Color(0xFFD8AE64), 10, 32, 8),
    ACTIVATED_CARBON("فحم نشط", Color(0xFF28313B), 6, 26, 7),
    COTTON("قطن طبي", Color(0xFFE7EDF4), 5, 24, 9),
    TULLE("قماش التل", Color(0xFF8CC4F8), 16, 10, 3)
}

@Composable
fun WaterPurificationLab(accent: Color, buttonAccent: Color, onComplete: () -> Unit) {
    val cups = remember {
        listOf(
            WaterCup(1, "ماء حنفية", 185, Color(0xFF56CCF2), "نسبة أملاح طبيعية متوسطة"),
            WaterCup(2, "ماء + ملح", 3450, Color(0xFF8BE0FA), "يبدو صافياً لكنه مشبع بالأملاح الذائبة!"),
            WaterCup(3, "ماء عكر بالتراب", 240, Color(0xFFA67C52), "شوائب عالقة مرئية + معادن قليلة من التربة"),
            WaterCup(4, "ماء معدني", 92, Color(0xFFB8ECFF), "أنقى العيّنات وأقلها أملاحاً ذائبة")
        )
    }
    var selectedCup by remember { mutableStateOf<WaterCup?>(null) }
    val selectedLayers = remember {
        mutableStateListOf(
            FilterLayer.LARGE_GRAVEL,
            FilterLayer.SAND,
            FilterLayer.ACTIVATED_CARBON,
            FilterLayer.COTTON
        )
    }
    var filterProgress by remember { mutableFloatStateOf(0f) }
    var isFiltering by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val isOptimalOrder = remember(selectedLayers.toList()) {
        val idxLarge = selectedLayers.indexOf(FilterLayer.LARGE_GRAVEL)
        val idxCotton = selectedLayers.indexOf(FilterLayer.COTTON)
        val idxSand = selectedLayers.indexOf(FilterLayer.SAND)
        (idxLarge == 0 || selectedLayers.firstOrNull() == FilterLayer.SMALL_GRAVEL) &&
            (idxCotton >= 2 || selectedLayers.lastOrNull() == FilterLayer.TULLE) &&
            (idxSand in 1..2)
    }
    val clarityScore = remember(selectedLayers.toList(), isOptimalOrder) {
        val base = selectedLayers.sumOf { it.largeBlock + it.fineBlock }.coerceAtMost(140)
        val raw = (base * 100 / 140)
        if (isOptimalOrder) (raw + 12).coerceAtMost(98) else (raw - 15).coerceIn(25, 78)
    }
    val flowTimeSec = remember(selectedLayers.toList(), isOptimalOrder) {
        val base = selectedLayers.sumOf { it.speedPenalty }
        if (isOptimalOrder) base else base + 14
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LabSectionCard(
            title = "النشرة 1: فحص المواد الذائبة بجهاز (SDT / TDS)",
            subtitle = "اضغط على أي كوب لغمس مقياس الأملاح الذائبة وقراءة القيمة بوحدة (ppm):",
            accentColor = accent
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cups.forEach { cup ->
                    val active = selectedCup?.id == cup.id
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                selectedCup = cup
                                onComplete()
                            }
                            .testTag("tds_cup_${cup.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(if (active) 2.dp else 1.dp, if (active) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Canvas(modifier = Modifier.size(38.dp, 46.dp)) {
                                drawRoundRect(
                                    color = cup.visualColor,
                                    topLeft = Offset(4f, size.height * 0.25f),
                                    size = Size(size.width - 8f, size.height * 0.72f),
                                    cornerRadius = CornerRadius(8f, 8f)
                                )
                                drawRoundRect(
                                    color = SlateNavyLight,
                                    size = Size(size.width, size.height),
                                    cornerRadius = CornerRadius(8f, 8f),
                                    style = Stroke(width = 3f)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = cup.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            selectedCup?.let { cup ->
                val isHighSalt = cup.tdsPpm > 1000
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricPill("قراءة جهاز SDT", "${cup.tdsPpm} ppm", accent, Modifier.weight(1f))
                    MetricPill(
                        "التصنيف",
                        if (isHighSalt) "أملاح عالية" else if (cup.id == 3) "عكر مرئياً" else "منخفضة",
                        if (isHighSalt) LabError else LabSuccess,
                        Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                DiscoveryBanner(
                    text = "${cup.label}: ${cup.note}",
                    accentColor = accent,
                    tone = if (isHighSalt) BannerTone.WARNING else BannerTone.SUCCESS
                )
            }
        }

        LabSectionCard(
            title = "النشرة 2: بناء مرشّح المياه الهندسي",
            subtitle = "رتّب الطبقات الأربع من الأعلى للأسفل ثم صبّ الماء العكر لاختبار الصفاء وزمن الترشيح:",
            accentColor = accent
        ) {
            selectedLayers.forEachIndexed { index, layer ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                modifier = Modifier.size(26.dp),
                                shape = RoundedCornerShape(7.dp),
                                color = layer.color,
                                border = BorderStroke(1.2.dp, SlateNavyLight.copy(alpha = 0.5f))
                            ) {}
                            Text("طبقة ${index + 1}: ${layer.label}", fontWeight = FontWeight.SemiBold)
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    if (index > 0) {
                                        val tmp = selectedLayers[index - 1]
                                        selectedLayers[index - 1] = layer
                                        selectedLayers[index] = tmp
                                    }
                                },
                                enabled = index > 0
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = "رفع الطبقة", tint = if (index > 0) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                            }
                            IconButton(
                                onClick = {
                                    if (index < selectedLayers.lastIndex) {
                                        val tmp = selectedLayers[index + 1]
                                        selectedLayers[index + 1] = layer
                                        selectedLayers[index] = tmp
                                    }
                                },
                                enabled = index < selectedLayers.lastIndex
                            ) {
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = "خفض الطبقة", tint = if (index < selectedLayers.lastIndex) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterLayer.entries.forEach { candidate ->
                    val inUse = selectedLayers.contains(candidate)
                    if (!inUse) {
                        OutlinedButton(
                            onClick = {
                                selectedLayers[selectedLayers.lastIndex] = candidate
                                filterProgress = 0f
                            },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
                        ) {
                            Text("بدّل بـ ${candidate.label}", style = MaterialTheme.typography.labelSmall, color = accent)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            LabCanvasStage(accentColor = accent) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp)
                ) {
                    val bottleW = size.width * 0.38f
                    val leftX = (size.width - bottleW) / 2f
                    val layerH = size.height * 0.16f
                    selectedLayers.forEachIndexed { idx, layer ->
                        val topY = 12f + idx * (layerH + 5f)
                        drawRoundRect(
                            color = layer.color,
                            topLeft = Offset(leftX, topY),
                            size = Size(bottleW, layerH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        drawRoundRect(
                            color = SlateNavy.copy(alpha = 0.35f),
                            topLeft = Offset(leftX, topY),
                            size = Size(bottleW, layerH),
                            cornerRadius = CornerRadius(10f, 10f),
                            style = Stroke(width = 1.6f)
                        )
                    }
                    if (filterProgress > 0f) {
                        val dropY = 12f + filterProgress * (size.height - 26f)
                        val dropColor = if (clarityScore >= 85) LabCyan else LabWarning
                        drawCircle(
                            color = dropColor,
                            radius = 11f,
                            center = Offset(size.width / 2f, dropY)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.7f),
                            radius = 3.5f,
                            center = Offset(size.width / 2f - 3f, dropY - 3f)
                        )
                    }
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(leftX - 5f, 8f),
                        size = Size(bottleW + 10f, layerH * 4 + 26f),
                        cornerRadius = CornerRadius(14f, 14f),
                        style = Stroke(width = 3.5f)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    if (!isFiltering) {
                        isFiltering = true
                        onComplete()
                        scope.launch {
                            filterProgress = 0.05f
                            for (step in 1..20) {
                                delay(45)
                                filterProgress = step / 20f
                            }
                            isFiltering = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("run_water_filter_button"),
                colors = ButtonDefaults.buttonColors(containerColor = buttonAccent)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(if (isFiltering) "جارٍ الترشيح..." else "صبّ الماء العكر واختبر المرشّح")
            }

            if (filterProgress >= 1f) {
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricPill("نقاء الماء المرشّح", "$clarityScore%", if (isOptimalOrder) LabSuccess else LabWarning, Modifier.weight(1f))
                    MetricPill("زمن الترشيح", "$flowTimeSec ث", accent, Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                DiscoveryBanner(
                    text = if (isOptimalOrder) "ترتيب ممتاز! الحصى يحجز الشوائب الكبيرة في الأعلى ثم الرمل والفحم والقطن تنقّي الجزيئات الدقيقة."
                    else "ملاحظة هندسية: ضع الحصى الكبير في الأعلى والقطن/التل في الأسفل لمنع الانسداد السريع ورفع الصفاء!",
                    accentColor = accent,
                    tone = if (isOptimalOrder) BannerTone.SUCCESS else BannerTone.WARNING
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 5/2/ع: رافعة تعمل بطاقة الرياح (Wind Crane Simulator)
// ---------------------------------------------------------------------------
@Composable
fun WindCraneLab(accent: Color, buttonAccent: Color, onComplete: () -> Unit) {
    var bladeCount by remember { mutableIntStateOf(4) }
    var bladeAngle by remember { mutableFloatStateOf(35f) }
    var windPower by remember { mutableFloatStateOf(70f) }
    var isTriangleBlade by remember { mutableStateOf(true) }
    var isRunning by remember { mutableStateOf(false) }
    var liftedCm by remember { mutableFloatStateOf(0f) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }

    val efficiency = remember(bladeCount, bladeAngle, windPower, isTriangleBlade) {
        val angleFactor = 1f - kotlin.math.abs(bladeAngle - 38f) / 60f
        val countFactor = when (bladeCount) {
            3, 4 -> 1.0f
            5 -> 0.92f
            2 -> 0.72f
            else -> 0.82f
        }
        val shapeFactor = if (isTriangleBlade) 1.0f else 0.9f
        (windPower / 100f * angleFactor.coerceAtLeast(0.25f) * countFactor * shapeFactor).coerceIn(0.15f, 1.0f)
    }

    val targetLiftTime = remember(efficiency) { (12f / efficiency).coerceIn(3.2f, 22f) }

    LaunchedEffect(isRunning) {
        if (isRunning) {
            liftedCm = 0f
            elapsedSec = 0f
            val stepMs = 50L
            while (liftedCm < 10f && isRunning) {
                delay(stepMs)
                elapsedSec += stepMs / 1000f
                liftedCm = ((elapsedSec / targetLiftTime) * 10f).coerceAtMost(10f)
            }
            isRunning = false
            onComplete()
        }
    }

    val inf = rememberInfiniteTransition(label = "turbine")
    val spinAngle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (1800 / efficiency).toInt().coerceIn(350, 3000), easing = LinearEasing)
        ),
        label = "spin"
    )

    LabSectionCard(
        title = "مختبر التوربين ورافعة طاقة الرياح (رفع 10 سم)",
        subtitle = "اضبط مواصفات الشفرات وسرعة الرياح ثم شغّل المروحة لحساب زمن رفع الكوب:",
        accentColor = accent
    ) {
        LabCanvasStage(accentColor = accent) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                val hub = Offset(size.width * 0.34f, size.height * 0.42f)
                // Tower base
                drawLine(SlateNavy, Offset(hub.x, hub.y), Offset(hub.x, size.height - 14f), strokeWidth = 10f, cap = StrokeCap.Round)
                drawRoundRect(
                    color = SlateNavyLight,
                    topLeft = Offset(hub.x - 45f, size.height - 20f),
                    size = Size(90f, 14f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Axle to spool
                val spoolX = size.width * 0.72f
                drawLine(SlateNavyLight, hub, Offset(spoolX, hub.y), strokeWidth = 6f, cap = StrokeCap.Round)
                drawCircle(GoldenAmberBright, radius = 8f, center = Offset(spoolX, hub.y))
                // String & Cup lifting 10 cm
                val maxDrop = size.height - hub.y - 44f
                val cupTop = hub.y + 18f + (1f - liftedCm / 10f) * maxDrop
                drawLine(LabWarning, Offset(spoolX, hub.y), Offset(spoolX, cupTop), strokeWidth = 3.5f)
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(spoolX - 20f, cupTop),
                    size = Size(40f, 34f),
                    cornerRadius = CornerRadius(7f, 7f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.65f),
                    topLeft = Offset(spoolX - 20f, cupTop),
                    size = Size(40f, 34f),
                    cornerRadius = CornerRadius(7f, 7f),
                    style = Stroke(width = 2f)
                )
                // Rotating blades
                val currentDeg = if (isRunning) spinAngle else 18f
                for (i in 0 until bladeCount) {
                    rotate(degrees = currentDeg + i * (360f / bladeCount), pivot = hub) {
                        val path = Path().apply {
                            moveTo(hub.x, hub.y)
                            if (isTriangleBlade) {
                                lineTo(hub.x - 14f, hub.y - 62f)
                                lineTo(hub.x + 14f, hub.y - 62f)
                            } else {
                                lineTo(hub.x - 11f, hub.y - 60f)
                                lineTo(hub.x + 11f, hub.y - 60f)
                                lineTo(hub.x + 11f, hub.y - 14f)
                            }
                            close()
                        }
                        drawPath(path, brush = Brush.verticalGradient(listOf(LabCyan, accent)))
                        drawPath(path, color = Color.White.copy(alpha = 0.65f), style = Stroke(width = 1.6f))
                    }
                }
                drawCircle(SlateNavy, radius = 11f, center = hub)
                drawCircle(GoldenAmberBright, radius = 4.5f, center = hub)
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill("الارتفاع المحقق", "${"%.1f".format(liftedCm)} / 10 سم", accent, Modifier.weight(1f))
            MetricPill("الزمن المسجل", "${"%.1f".format(elapsedSec)} ث", accent, Modifier.weight(1f))
            MetricPill("كفاءة الشفرات", "${(efficiency * 100).roundToInt()}%", if (efficiency >= 0.7f) LabSuccess else LabWarning, Modifier.weight(1f))
        }

        Spacer(Modifier.height(10.dp))
        Text("عدد الشفرات: $bladeCount", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(2, 3, 4, 5, 6).forEach { count ->
                LabChip(
                    selected = bladeCount == count,
                    onClick = { bladeCount = count },
                    accentColor = accent,
                    label = { Text("$count", fontWeight = FontWeight.Bold) }
                )
            }
        }

        Text("زاوية ميل الشفرة: ${bladeAngle.roundToInt()}° (المثالية ~38°)", fontWeight = FontWeight.SemiBold)
        LabSlider(value = bladeAngle, onValueChange = { bladeAngle = it }, accentColor = accent, valueRange = 0f..75f)

        Text("سرعة هبوب الرياح: ${windPower.roundToInt()}%", fontWeight = FontWeight.SemiBold)
        LabSlider(value = windPower, onValueChange = { windPower = it }, accentColor = accent, valueRange = 20f..100f)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabChip(selected = isTriangleBlade, onClick = { isTriangleBlade = true }, accentColor = accent, label = { Text("شفرة مثلثة") })
            LabChip(selected = !isTriangleBlade, onClick = { isTriangleBlade = false }, accentColor = accent, label = { Text("شفرة مستطيلة") })
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { isRunning = !isRunning },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("wind_crane_start_button"),
            colors = ButtonDefaults.buttonColors(containerColor = if (isRunning) LabError else buttonAccent)
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text(if (isRunning) "إيقاف المروحة" else "شغّل المروحة وارفع الكوب 10 سم")
        }
    }
}

// ---------------------------------------------------------------------------
// 5/3/ع: رد الفعل: سرعة استجابة جهازي العصبي (Ruler Drop Reaction Game)
// ---------------------------------------------------------------------------
@Composable
fun ReactionTimeLab(accent: Color, buttonAccent: Color, onComplete: () -> Unit) {
    var phase by remember { mutableStateOf("idle") } // idle, waiting, falling, result
    var dropStartMs by remember { mutableLongStateOf(0L) }
    var rulerPosCm by remember { mutableFloatStateOf(0f) }
    var distractionMode by remember { mutableStateOf(false) }
    val trials = remember { mutableStateListOf<Float>() }

    LaunchedEffect(phase) {
        if (phase == "waiting") {
            val waitDelay = Random.nextLong(1200L, 3200L)
            delay(waitDelay)
            dropStartMs = System.currentTimeMillis()
            phase = "falling"
        } else if (phase == "falling") {
            while (phase == "falling") {
                val dt = (System.currentTimeMillis() - dropStartMs) / 1000f
                val distCm = 0.5f * 520f * dt * dt
                rulerPosCm = distCm.coerceAtMost(30f)
                if (distCm >= 30f) {
                    trials.add(30f)
                    if (trials.size > 3) trials.removeAt(0)
                    phase = "result"
                    onComplete()
                    break
                }
                delay(16)
            }
        }
    }

    val averageCm = if (trials.isNotEmpty()) trials.average().toFloat() else 0f
    val category = when {
        trials.isEmpty() -> "-"
        averageCm <= 14f -> "10-14 سم (سريع جداً)"
        averageCm <= 19f -> "15-19 سم (سريع)"
        averageCm <= 24f -> "20-24 سم (متوسط)"
        else -> "25-30 سم (يحتاج تركيزاً)"
    }

    LabSectionCard(
        title = "اختبار إسقاط المسطرة (30 سم) — سرعة رد الفعل",
        subtitle = "سجّل 3 محاولات دون عد تنازلي واحسب متوسط استجابة جهازك العصبي:",
        accentColor = accent
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("وضع التشتيت (تحدي الضوضاء)", fontWeight = FontWeight.SemiBold)
            Switch(
                checked = distractionMode,
                onCheckedChange = { distractionMode = it },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accent)
            )
        }

        if (distractionMode && phase == "waiting") {
            DiscoveryBanner(
                text = "انتبه! صوت تشتيت... هل تتوقع السقوط أم ستتأخر؟",
                accentColor = accent,
                tone = BannerTone.ERROR
            )
        }

        Spacer(Modifier.height(8.dp))
        LabCanvasStage(accentColor = accent) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                val rulerW = 68f
                val rulerX = (size.width - rulerW) / 2f
                val offsetY = (rulerPosCm / 30f) * (size.height * 0.45f)
                drawRoundRect(
                    color = GoldenAmberBright,
                    topLeft = Offset(rulerX, 8f + offsetY),
                    size = Size(rulerW, size.height * 0.52f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = SlateNavy,
                    topLeft = Offset(rulerX, 8f + offsetY),
                    size = Size(rulerW, size.height * 0.52f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = 2.5f)
                )
                for (tick in 0..6) {
                    val y = 14f + offsetY + tick * (size.height * 0.5f / 6f)
                    drawLine(SlateNavy, Offset(rulerX, y), Offset(rulerX + 24f, y), strokeWidth = 3f)
                }
                // Catch zone hand line
                val handY = size.height * 0.75f
                val zoneColor = if (phase == "falling") LabSuccess else accent
                drawLine(zoneColor, Offset(rulerX - 58f, handY), Offset(rulerX + rulerW + 58f, handY), strokeWidth = 5.5f, cap = StrokeCap.Round)
                drawCircle(zoneColor, radius = 7f, center = Offset(rulerX - 58f, handY))
                drawCircle(zoneColor, radius = 7f, center = Offset(rulerX + rulerW + 58f, handY))
            }
        }

        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                when (phase) {
                    "idle", "result" -> {
                        rulerPosCm = 0f
                        phase = "waiting"
                    }
                    "waiting" -> {
                        phase = "idle"
                    }
                    "falling" -> {
                        val caughtCm = rulerPosCm.coerceIn(4f, 30f)
                        trials.add(caughtCm)
                        if (trials.size > 3) trials.removeAt(0)
                        phase = "result"
                        onComplete()
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("reaction_catch_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = when (phase) {
                    "falling" -> LabSuccess
                    "waiting" -> LabWarning
                    else -> buttonAccent
                }
            )
        ) {
            Text(
                text = when (phase) {
                    "idle" -> "استعد لبدء المحاولة"
                    "waiting" -> "راقب المسطرة جيداً... لا تضغط قبل سقوطها!"
                    "falling" -> "امسك المسطرة الآن!"
                    else -> "محاولة جديدة"
                },
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill("المحاولات (${trials.size}/3)", trials.joinToString(" | ") { "${it.roundToInt()}" }.ifEmpty { "-" }, accent, Modifier.weight(1.2f))
            MetricPill("المتوسط", if (trials.isEmpty()) "-" else "${"%.1f".format(averageCm)} سم", accent, Modifier.weight(1f))
        }
        if (trials.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            DiscoveryBanner(
                text = "تصنيف الجدول الصفي: $category",
                accentColor = accent,
                tone = if (averageCm <= 19f) BannerTone.SUCCESS else BannerTone.ACCENT
            )
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = { trials.clear(); phase = "idle"; rulerPosCm = 0f }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.size(6.dp))
                Text("تصفير الجدول")
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 5/4/ع: حركة أصابع اليد (Robotic Hand & Tendons Simulator)
// ---------------------------------------------------------------------------
@Composable
fun HandTendonsLab(accent: Color, buttonAccent: Color, onComplete: () -> Unit) {
    val fingerNames = remember { listOf("الإبهام (2 سلامية)", "السبابة (3)", "الوسطى (3)", "البنصر (3)", "الخنصر (3)") }
    val fingerPull = remember { mutableStateListOf(0.2f, 0.2f, 0.2f, 0.2f, 0.2f) }
    val cutTendon = remember { mutableStateListOf(false, false, false, false, false) }

    LabSectionCard(
        title = "محاكي أوتار وسلاميات اليد (19 عظمة)",
        subtitle = "اسحب خيوط الأوتار لتحريك كل إصبع، أو جرّب قطع أحد الأوتار كما في تحدي التأمل:",
        accentColor = accent
    ) {
        LabCanvasStage(accentColor = accent) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                val palmCenter = Offset(size.width * 0.5f, size.height * 0.78f)
                // Palm base (distinct cardboard model tone with crisp stroke)
                drawRoundRect(
                    color = Color(0xFFF3D5B5),
                    topLeft = Offset(palmCenter.x - 95f, palmCenter.y - 55f),
                    size = Size(190f, 95f),
                    cornerRadius = CornerRadius(24f, 24f)
                )
                drawRoundRect(
                    color = SlateNavy,
                    topLeft = Offset(palmCenter.x - 95f, palmCenter.y - 55f),
                    size = Size(190f, 95f),
                    cornerRadius = CornerRadius(24f, 24f),
                    style = Stroke(width = 2.5f)
                )
                // 5 metacarpals + tendons
                val fingerOffsets = listOf(-85f, -45f, -5f, 35f, 72f)
                val fingerLengths = listOf(58f, 82f, 94f, 86f, 68f)

                fingerOffsets.forEachIndexed { idx, xOff ->
                    val pull = if (cutTendon[idx]) 0f else fingerPull[idx]
                    val base = Offset(palmCenter.x + xOff, palmCenter.y - 45f)
                    val segments = if (idx == 0) 2 else 3
                    var cur = base
                    var angleDeg = if (idx == 0) -35f else -90f
                    val segLen = fingerLengths[idx] / segments

                    for (s in 0 until segments) {
                        angleDeg += pull * 34f
                        val rad = angleDeg * PI.toFloat() / 180f
                        val next = Offset(cur.x + cos(rad) * segLen, cur.y + sin(rad) * segLen)
                        drawLine(
                            color = SlateNavy,
                            start = cur,
                            end = next,
                            strokeWidth = 15f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color(0xFFE3ECF5),
                            start = cur,
                            end = next,
                            strokeWidth = 8f,
                            cap = StrokeCap.Round
                        )
                        drawCircle(color = accent, radius = 5.5f, center = cur)
                        cur = next
                    }
                    // Tendon string down to wrist
                    drawLine(
                        color = if (cutTendon[idx]) LabError else LabWarning,
                        start = base,
                        end = Offset(palmCenter.x + xOff * 0.45f, size.height - 6f),
                        strokeWidth = if (cutTendon[idx]) 2.5f else 4.5f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    for (i in 0..4) fingerPull[i] = 1.0f
                    onComplete()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = buttonAccent)
            ) { Text("سحب جميع الخيوط") }
            OutlinedButton(
                onClick = {
                    for (i in 0..4) {
                        fingerPull[i] = 0.0f
                        cutTendon[i] = false
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("بسط اليد") }
        }

        Spacer(Modifier.height(10.dp))
        fingerNames.forEachIndexed { idx, name ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(name, modifier = Modifier.weight(1.3f), style = MaterialTheme.typography.bodyMedium)
                LabSlider(
                    value = fingerPull[idx],
                    onValueChange = {
                        fingerPull[idx] = it
                        onComplete()
                    },
                    accentColor = accent,
                    enabled = !cutTendon[idx],
                    modifier = Modifier.weight(1.8f)
                )
                LabChip(
                    selected = cutTendon[idx],
                    onClick = { cutTendon[idx] = !cutTendon[idx] },
                    accentColor = LabError,
                    label = { Text(if (cutTendon[idx]) "مقطوع" else "قطع الوتر", style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
        DiscoveryBanner("المجموع التشريحي للنموذج: 14 سلامية في الأصابع + 5 عظام في راحة الكف = 19 عظمة.", accent, BannerTone.SUCCESS)
    }
}

// ---------------------------------------------------------------------------
// 5/5/ع: البالون الذي يولد الكهرباء (Static Electricity 4-Station Lab)
// ---------------------------------------------------------------------------
@Composable
fun StaticBalloonLab(accent: Color, @Suppress("UNUSED_PARAMETER") buttonAccent: Color, onComplete: () -> Unit) {
    var material by remember { mutableStateOf("صوف") }
    var rubCount by remember { mutableIntStateOf(5) }
    var station by remember { mutableIntStateOf(1) }
    var touchedOnce by remember { mutableStateOf(false) }

    val materialStrength = when (material) {
        "صوف" -> 1.0f
        "شعر" -> 0.9f
        else -> 0.45f
    }
    val chargeLevel = (rubCount / 10f * materialStrength).coerceIn(0.1f, 1.0f)
    val rollDistanceCm = (chargeLevel * 38f).roundToInt()
    val paperPieces = (chargeLevel * 18f).roundToInt()

    LabSectionCard(
        title = "مختبر محطات الكهرباء الساكنة",
        subtitle = "اختر مادة الدلك وعدد مرات الدلك ثم جرّب المحطات الأربع:",
        accentColor = accent
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("صوف", "شعر", "قطن").forEach { mat ->
                LabChip(
                    selected = material == mat,
                    onClick = { material = mat; touchedOnce = false; onComplete() },
                    accentColor = accent,
                    label = { Text(mat) }
                )
            }
        }
        Text("عدد مرات الدلك: $rubCount مرات", fontWeight = FontWeight.SemiBold)
        LabSlider(
            value = rubCount.toFloat(),
            onValueChange = { rubCount = it.roundToInt(); touchedOnce = false; onComplete() },
            accentColor = accent,
            valueRange = 1f..12f,
            steps = 10
        )

        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(1 to "1. الكرة الورقية", 2 to "2. دحرجة العلبة", 3 to "3. الفراشة", 4 to "4. قصاصات الورق").forEach { (id, label) ->
                LabChip(
                    selected = station == id,
                    onClick = { station = id; onComplete() },
                    accentColor = accent,
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        LabCanvasStage(accentColor = accent) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
            ) {
                val balloonCenter = Offset(size.width * 0.3f, size.height * 0.5f)
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF6B5B), LabError),
                        center = Offset(balloonCenter.x - 14f, balloonCenter.y - 18f),
                        radius = 85f
                    ),
                    topLeft = Offset(balloonCenter.x - 46f, balloonCenter.y - 54f),
                    size = Size(92f, 108f)
                )
                drawOval(
                    color = SlateNavy.copy(alpha = 0.4f),
                    topLeft = Offset(balloonCenter.x - 46f, balloonCenter.y - 54f),
                    size = Size(92f, 108f),
                    style = Stroke(width = 2.5f)
                )
                // Negative charge dots on balloon
                val electronCount = (chargeLevel * 8).roundToInt().coerceAtLeast(2)
                for (i in 0 until electronCount) {
                    val angle = i * (2 * PI / electronCount)
                    val cx = balloonCenter.x + cos(angle).toFloat() * 24f
                    val cy = balloonCenter.y + sin(angle).toFloat() * 28f
                    drawCircle(GoldenAmberBright, radius = 6f, center = Offset(cx, cy))
                    drawCircle(SlateNavy, radius = 6f, center = Offset(cx, cy), style = Stroke(width = 1.5f))
                }

                // Target object
                val targetX = when {
                    station == 1 && touchedOnce -> size.width * 0.85f
                    else -> size.width * (0.76f - chargeLevel * 0.16f)
                }
                when (station) {
                    1 -> {
                        drawLine(SlateNavyLight, Offset(targetX, 0f), Offset(targetX, size.height * 0.48f), strokeWidth = 3f)
                        drawCircle(Color(0xFFF1F5F9), radius = 19f, center = Offset(targetX, size.height * 0.52f))
                        drawCircle(SlateNavy, radius = 19f, center = Offset(targetX, size.height * 0.52f), style = Stroke(width = 2.5f))
                    }
                    2 -> {
                        drawRoundRect(
                            color = SlateNavyLight,
                            topLeft = Offset(targetX - 28f, size.height * 0.58f),
                            size = Size(56f, 44f),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }
                    3 -> {
                        drawOval(LabPurple.copy(alpha = 0.85f), topLeft = Offset(targetX - 24f, size.height * 0.45f), size = Size(48f, 26f))
                    }
                    else -> {
                        for (p in 0 until paperPieces.coerceAtMost(14)) {
                            val px = targetX - 30f + (p % 5) * 14f
                            val py = size.height * 0.72f - (p / 5) * 18f * chargeLevel
                            drawRoundRect(
                                color = if (p % 2 == 0) LabCyan else accent,
                                topLeft = Offset(px, py),
                                size = Size(11f, 11f),
                                cornerRadius = CornerRadius(2f, 2f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        if (station == 1 || station == 3) {
            OutlinedButton(
                onClick = { touchedOnce = !touchedOnce; onComplete() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (touchedOnce) "إعادة شحن الكرة المتعادلة" else "دع البالون يلامس الورق ثم أبعده")
            }
            Spacer(Modifier.height(6.dp))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill("شحنة البالون", "-${(chargeLevel * 100).roundToInt()}% سالبة", accent, Modifier.weight(1f))
            MetricPill(
                if (station == 2) "مسافة الدحرجة" else "القصاصات المرفوعة",
                if (station == 2) "$rollDistanceCm سم" else "$paperPieces قصاصة",
                accent,
                Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        DiscoveryBanner(
            text = when {
                station == 1 && touchedOnce -> "بعد التلامس تنتقل شحنات سالبة للكرة الورقية فيصبح الجسمان سالبين ويتنافران!"
                material == "قطن" -> "القطن يولّد شحنة أضعف بكثير من الصوف والشعر، لذا يقل التجاذب."
                else -> "دلك البالون بال$material ينقل الإلكترونات السالبة إليه فيجذب الأجسام المتعادلة بالاستقطاب."
            },
            accentColor = accent,
            tone = when {
                material == "قطن" -> BannerTone.WARNING
                station == 1 && touchedOnce -> BannerTone.ACCENT
                else -> BannerTone.SUCCESS
            }
        )
    }
}
