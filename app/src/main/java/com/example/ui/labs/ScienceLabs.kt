package com.example.ui.labs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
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
    LARGE_GRAVEL("حصى كبير", Color(0xFF8D857B), 30, 5, 2),
    SMALL_GRAVEL("حصى صغير", Color(0xFFA89F91), 22, 14, 4),
    SAND("رمل البناء", Color(0xFFD9B675), 10, 32, 8),
    ACTIVATED_CARBON("فحم نشط", Color(0xFF333942), 6, 26, 7),
    COTTON("قطن طبي", Color(0xFFF3F4F6), 5, 24, 9),
    TULLE("قماش التل", Color(0xFFB3D4FC), 16, 10, 3)
}

@Composable
fun WaterPurificationLab(accent: Color, onComplete: () -> Unit) {
    val cups = remember {
        listOf(
            WaterCup(1, "ماء حنفية", 185, Color(0xFFAEDBF5), "نسبة أملاح طبيعية متوسطة"),
            WaterCup(2, "ماء + ملح", 3450, Color(0xFFD2ECF9), "يبدو صافياً لكنه مشبع بالأملاح الذائبة!"),
            WaterCup(3, "ماء عكر بالتراب", 240, Color(0xFF9C7B52), "شوائب عالقة مرئية + معادن قليلة من التربة"),
            WaterCup(4, "ماء معدني", 92, Color(0xFFDFF4FF), "أنقى العيّنات وأقلها أملاحاً ذائبة")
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
                        color = if (active) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(if (active) 2.dp else 1.dp, if (active) accent else MaterialTheme.colorScheme.outline)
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
                                    color = Color(0xFF455A64),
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricPill("قراءة جهاز SDT", "${cup.tdsPpm} ppm", accent, Modifier.weight(1f))
                    MetricPill(
                        "التصنيف",
                        if (cup.tdsPpm > 1000) "أملاح عالية" else if (cup.id == 3) "عكر مرئياً" else "منخفضة",
                        if (cup.tdsPpm > 1000) Color(0xFFC62828) else accent,
                        Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                DiscoveryBanner("${cup.label}: ${cup.note}", accent)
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
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                modifier = Modifier.size(24.dp),
                                shape = RoundedCornerShape(6.dp),
                                color = layer.color,
                                border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.4f))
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
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = "رفع الطبقة")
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
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = "خفض الطبقة")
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
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("بدّل بـ ${candidate.label}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                val bottleW = size.width * 0.34f
                val leftX = (size.width - bottleW) / 2f
                val layerH = size.height * 0.16f
                selectedLayers.forEachIndexed { idx, layer ->
                    drawRoundRect(
                        color = layer.color,
                        topLeft = Offset(leftX, 12f + idx * (layerH + 4f)),
                        size = Size(bottleW, layerH),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
                if (filterProgress > 0f) {
                    val dropY = 12f + filterProgress * (size.height - 28f)
                    drawCircle(
                        color = if (clarityScore >= 85) Color(0xFF4FC3F7) else Color(0xFFA1887F),
                        radius = 10f,
                        center = Offset(size.width / 2f, dropY)
                    )
                }
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(leftX - 4f, 8f),
                    size = Size(bottleW + 8f, layerH * 4 + 24f),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(width = 4f)
                )
            }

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
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(if (isFiltering) "جارٍ الترشيح..." else "صبّ الماء العكر واختبر المرشّح")
            }

            if (filterProgress >= 1f) {
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricPill("نقاء الماء المرشّح", "$clarityScore%", accent, Modifier.weight(1f))
                    MetricPill("زمن الترشيح", "$flowTimeSec ث", accent, Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                DiscoveryBanner(
                    if (isOptimalOrder) "ترتيب ممتاز! الحصى يحجز الشوائب الكبيرة في الأعلى ثم الرمل والفحم والقطن تنقّي الجزيئات الدقيقة."
                    else "ملاحظة هندسية: ضع الحصى الكبير في الأعلى والقطن/التل في الأسفل لمنع الانسداد السريع ورفع الصفاء!",
                    accent
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 5/2/ع: رافعة تعمل بطاقة الرياح (Wind Crane Simulator)
// ---------------------------------------------------------------------------
@Composable
fun WindCraneLab(accent: Color, onComplete: () -> Unit) {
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
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            val hub = Offset(size.width * 0.34f, size.height * 0.42f)
            // Tower base
            drawLine(Color(0xFF5D4037), Offset(hub.x, hub.y), Offset(hub.x, size.height - 14f), strokeWidth = 10f)
            drawRoundRect(
                color = Color(0xFF795548),
                topLeft = Offset(hub.x - 45f, size.height - 20f),
                size = Size(90f, 14f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Axle to spool
            val spoolX = size.width * 0.72f
            drawLine(Color(0xFF455A64), hub, Offset(spoolX, hub.y), strokeWidth = 6f)
            // String & Cup lifting 10 cm
            val maxDrop = size.height - hub.y - 44f
            val cupTop = hub.y + 18f + (1f - liftedCm / 10f) * maxDrop
            drawLine(Color(0xFFD99B16), Offset(spoolX, hub.y), Offset(spoolX, cupTop), strokeWidth = 3f)
            drawRoundRect(
                color = accent,
                topLeft = Offset(spoolX - 20f, cupTop),
                size = Size(40f, 34f),
                cornerRadius = CornerRadius(6f, 6f)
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
                    drawPath(path, color = Color(0xFF42A5F5).copy(alpha = 0.85f))
                }
            }
            drawCircle(Color(0xFF263746), radius = 10f, center = hub)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill("الارتفاع المحقق", "${"%.1f".format(liftedCm)} / 10 سم", accent, Modifier.weight(1f))
            MetricPill("الزمن المسجل", "${"%.1f".format(elapsedSec)} ث", accent, Modifier.weight(1f))
            MetricPill("كفاءة الشفرات", "${(efficiency * 100).roundToInt()}%", accent, Modifier.weight(1f))
        }

        Spacer(Modifier.height(10.dp))
        Text("عدد الشفرات: $bladeCount", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(2, 3, 4, 5, 6).forEach { count ->
                FilterChip(
                    selected = bladeCount == count,
                    onClick = { bladeCount = count },
                    label = { Text("$count") }
                )
            }
        }

        Text("زاوية ميل الشفرة: ${bladeAngle.roundToInt()}° (المثالية ~38°)", fontWeight = FontWeight.SemiBold)
        Slider(value = bladeAngle, onValueChange = { bladeAngle = it }, valueRange = 0f..75f)

        Text("سرعة هبوب الرياح: ${windPower.roundToInt()}%", fontWeight = FontWeight.SemiBold)
        Slider(value = windPower, onValueChange = { windPower = it }, valueRange = 20f..100f)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = isTriangleBlade, onClick = { isTriangleBlade = true }, label = { Text("شفرة مثلثة") })
            FilterChip(selected = !isTriangleBlade, onClick = { isTriangleBlade = false }, label = { Text("شفرة مستطيلة") })
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { isRunning = !isRunning },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("wind_crane_start_button"),
            colors = ButtonDefaults.buttonColors(containerColor = accent)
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
fun ReactionTimeLab(accent: Color, onComplete: () -> Unit) {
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
                // d = 0.5 * g * t^2 in cm (g = 980 cm/s^2, slowed slightly for touch UX so 0-30cm takes ~0.35s)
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
            Switch(checked = distractionMode, onCheckedChange = { distractionMode = it })
        }

        if (distractionMode && phase == "waiting") {
            Text(
                text = "انتبه! صوت تشتيت... هل تتوقع السقوط أم ستتأخر؟",
                color = Color(0xFFD32F2F),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
        ) {
            val rulerW = 64f
            val rulerX = (size.width - rulerW) / 2f
            val offsetY = (rulerPosCm / 30f) * (size.height * 0.45f)
            drawRoundRect(
                color = Color(0xFFFFD54F),
                topLeft = Offset(rulerX, 8f + offsetY),
                size = Size(rulerW, size.height * 0.52f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            for (tick in 0..6) {
                val y = 14f + offsetY + tick * (size.height * 0.5f / 6f)
                drawLine(Color(0xFF4E342E), Offset(rulerX, y), Offset(rulerX + 22f, y), strokeWidth = 3f)
            }
            // Catch zone hand line
            val handY = size.height * 0.72f
            drawLine(accent, Offset(rulerX - 50f, handY), Offset(rulerX + rulerW + 50f, handY), strokeWidth = 5f)
        }

        Button(
            onClick = {
                when (phase) {
                    "idle", "result" -> {
                        rulerPosCm = 0f
                        phase = "waiting"
                    }
                    "waiting" -> {
                        // Tapped too early!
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
                    "falling" -> Color(0xFF2E7D32)
                    "waiting" -> Color(0xFFE65100)
                    else -> accent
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
            DiscoveryBanner("تصنيف الجدول الصفي: $category", accent)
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
fun HandTendonsLab(accent: Color, onComplete: () -> Unit) {
    val fingerNames = remember { listOf("الإبهام (2 سلامية)", "السبابة (3)", "الوسطى (3)", "البنصر (3)", "الخنصر (3)") }
    val fingerPull = remember { mutableStateListOf(0.2f, 0.2f, 0.2f, 0.2f, 0.2f) }
    val cutTendon = remember { mutableStateListOf(false, false, false, false, false) }

    LabSectionCard(
        title = "محاكي أوتار وسلاميات اليد (19 عظمة)",
        subtitle = "اسحب خيوط الأوتار لتحريك كل إصبع، أو جرّب قطع أحد الأوتار كما في تحدي التأمل:",
        accentColor = accent
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            val palmCenter = Offset(size.width * 0.5f, size.height * 0.78f)
            // Palm base
            drawRoundRect(
                color = Color(0xFFFFDFC4),
                topLeft = Offset(palmCenter.x - 95f, palmCenter.y - 55f),
                size = Size(190f, 95f),
                cornerRadius = CornerRadius(24f, 24f)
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
                val bendSign = if (idx == 0) 1f else 1f
                val segLen = fingerLengths[idx] / segments

                for (s in 0 until segments) {
                    angleDeg += bendSign * pull * 34f
                    val rad = angleDeg * PI.toFloat() / 180f
                    val next = Offset(cur.x + cos(rad) * segLen, cur.y + sin(rad) * segLen)
                    drawLine(
                        color = Color(0xFF3E2723),
                        start = cur,
                        end = next,
                        strokeWidth = 14f,
                        cap = StrokeCap.Round
                    )
                    // Phalanx straw highlight
                    drawLine(
                        color = Color(0xFFECEFF1),
                        start = cur,
                        end = next,
                        strokeWidth = 7f,
                        cap = StrokeCap.Round
                    )
                    // Joint dot
                    drawCircle(color = accent, radius = 5f, center = cur)
                    cur = next
                }
                // Tendon string down to wrist
                drawLine(
                    color = if (cutTendon[idx]) Color.Red else Color(0xFFD99B16),
                    start = base,
                    end = Offset(palmCenter.x + xOff * 0.45f, size.height - 6f),
                    strokeWidth = if (cutTendon[idx]) 2f else 4f
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    for (i in 0..4) fingerPull[i] = 1.0f
                    onComplete()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = accent)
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
                Slider(
                    value = fingerPull[idx],
                    onValueChange = {
                        fingerPull[idx] = it
                        onComplete()
                    },
                    enabled = !cutTendon[idx],
                    modifier = Modifier.weight(1.8f)
                )
                FilterChip(
                    selected = cutTendon[idx],
                    onClick = { cutTendon[idx] = !cutTendon[idx] },
                    label = { Text(if (cutTendon[idx]) "مقطوع" else "قطع الوتر", style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
        DiscoveryBanner("المجموع التشريحي للنموذج: 14 سلامية في الأصابع + 5 عظام في راحة الكف = 19 عظمة.", accent)
    }
}

// ---------------------------------------------------------------------------
// 5/5/ع: البالون الذي يولد الكهرباء (Static Electricity 4-Station Lab)
// ---------------------------------------------------------------------------
@Composable
fun StaticBalloonLab(accent: Color, onComplete: () -> Unit) {
    var material by remember { mutableStateOf("صوف") } // صوف، شعر، قطن
    var rubCount by remember { mutableIntStateOf(5) }
    var station by remember { mutableIntStateOf(1) } // 1: كرة ورق، 2: علبة، 3: فراشة، 4: قصاصات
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
                FilterChip(
                    selected = material == mat,
                    onClick = { material = mat; touchedOnce = false; onComplete() },
                    label = { Text(mat) }
                )
            }
        }
        Text("عدد مرات الدلك: $rubCount مرات", fontWeight = FontWeight.SemiBold)
        Slider(
            value = rubCount.toFloat(),
            onValueChange = { rubCount = it.roundToInt(); touchedOnce = false; onComplete() },
            valueRange = 1f..12f,
            steps = 10
        )

        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(1 to "1. الكرة الورقية", 2 to "2. دحرجة العلبة", 3 to "3. الفراشة", 4 to "4. قصاصات الورق").forEach { (id, label) ->
                FilterChip(
                    selected = station == id,
                    onClick = { station = id; onComplete() },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
        ) {
            val balloonCenter = Offset(size.width * 0.3f, size.height * 0.5f)
            drawOval(
                color = Color(0xFFE53935),
                topLeft = Offset(balloonCenter.x - 46f, balloonCenter.y - 54f),
                size = Size(92f, 108f)
            )
            // Negative charge dots on balloon
            val electronCount = (chargeLevel * 8).roundToInt().coerceAtLeast(2)
            for (i in 0 until electronCount) {
                val angle = i * (2 * PI / electronCount)
                val cx = balloonCenter.x + cos(angle).toFloat() * 24f
                val cy = balloonCenter.y + sin(angle).toFloat() * 28f
                drawCircle(Color.Yellow, radius = 5f, center = Offset(cx, cy))
            }

            // Target object
            val targetX = when {
                station == 1 && touchedOnce -> size.width * 0.85f // repulsion after contact!
                else -> size.width * (0.76f - chargeLevel * 0.16f)
            }
            when (station) {
                1 -> {
                    drawLine(Color.Gray, Offset(targetX, 0f), Offset(targetX, size.height * 0.48f), strokeWidth = 3f)
                    drawCircle(Color(0xFFECEFF1), radius = 18f, center = Offset(targetX, size.height * 0.52f))
                }
                2 -> {
                    drawRoundRect(
                        color = Color(0xFF90A4AE),
                        topLeft = Offset(targetX - 28f, size.height * 0.58f),
                        size = Size(56f, 44f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
                3 -> {
                    drawOval(Color(0xFFF48FB1), topLeft = Offset(targetX - 24f, size.height * 0.45f), size = Size(48f, 26f))
                }
                else -> {
                    for (p in 0 until paperPieces.coerceAtMost(14)) {
                        val px = targetX - 30f + (p % 5) * 14f
                        val py = size.height * 0.72f - (p / 5) * 18f * chargeLevel
                        drawRect(Color(0xFF42A5F5), topLeft = Offset(px, py), size = Size(10f, 10f))
                    }
                }
            }
        }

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
            when {
                station == 1 && touchedOnce -> "بعد التلامس تنتقل شحنات سالبة للكرة الورقية فيصبح الجسمان سالبين ويتنافران!"
                material == "قطن" -> "القطن يولّد شحنة أضعف بكثير من الصوف والشعر، لذا يقل التجاذب."
                else -> "دلك البالون بال$material ينقل الإلكترونات السالبة إليه فيجذب الأجسام المتعادلة بالاستقطاب."
            },
            accent
        )
    }
}
