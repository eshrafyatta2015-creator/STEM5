package com.example.ui.labs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

// ---------------------------------------------------------------------------
// 5/6/ر: الدوران من أجل الحلوى (Probability Candy Spinner)
// ---------------------------------------------------------------------------
private data class SpinnerSlice(val name: String, val color: Color, val sweepDeg: Float, val fractionLabel: String)

@Composable
fun CandySpinnerLab(accent: Color, onComplete: () -> Unit) {
    var mode by remember { mutableIntStateOf(0) } // 0: equal 4, 1: unequal 4, 2: 5 colors
    val slices = remember(mode) {
        when (mode) {
            0 -> listOf(
                SpinnerSlice("أحمر", Color(0xFFE53935), 90f, "1/4"),
                SpinnerSlice("أصفر", Color(0xFFFDD835), 90f, "1/4"),
                SpinnerSlice("أخضر", Color(0xFF43A047), 90f, "1/4"),
                SpinnerSlice("أرجواني", Color(0xFF8E24AA), 90f, "1/4")
            )
            1 -> listOf(
                SpinnerSlice("أحمر", Color(0xFFE53935), 180f, "1/2"),
                SpinnerSlice("أصفر", Color(0xFFFDD835), 90f, "1/4"),
                SpinnerSlice("أخضر", Color(0xFF43A047), 45f, "1/8"),
                SpinnerSlice("أرجواني", Color(0xFF8E24AA), 45f, "1/8")
            )
            else -> listOf(
                SpinnerSlice("أحمر", Color(0xFFE53935), 72f, "1/5"),
                SpinnerSlice("أصفر", Color(0xFFFDD835), 72f, "1/5"),
                SpinnerSlice("أخضر", Color(0xFF43A047), 72f, "1/5"),
                SpinnerSlice("أرجواني", Color(0xFF8E24AA), 72f, "1/5"),
                SpinnerSlice("أبيض", Color(0xFFECEFF1), 72f, "1/5")
            )
        }
    }

    val counts = remember(mode) { mutableStateMapOf<String, Int>() }
    val pointerAngle = remember { Animatable(0f) }
    var lastHit by remember(mode) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun resolveSlice(deg: Float): SpinnerSlice {
        val norm = ((deg % 360f) + 360f) % 360f
        var acc = 0f
        for (s in slices) {
            acc += s.sweepDeg
            if (norm <= acc) return s
        }
        return slices.last()
    }

    LabSectionCard(
        title = "مختبر الأقراص الدوارة والاحتمالات — ما لون الحلوى؟",
        subtitle = "دوّر القرص المتساوي أو غير المتساوي أو الخماسي وقارن التكرارات:",
        accentColor = accent
    ) {
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = mode == 0, onClick = { mode = 0 }, label = { Text("متساوي (1/4)") })
            FilterChip(selected = mode == 1, onClick = { mode = 1 }, label = { Text("غير متساوي (1/2، 1/4، 1/8)") })
            FilterChip(selected = mode == 2, onClick = { mode = 2 }, label = { Text("5 ألوان (+ أبيض)") })
        }

        Spacer(Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            val radius = (minOf(size.width, size.height) / 2f) - 12f
            val center = Offset(size.width / 2f, size.height / 2f)
            var startDeg = -90f
            slices.forEach { s ->
                drawArc(
                    color = s.color,
                    startAngle = startDeg,
                    sweepAngle = s.sweepDeg,
                    useCenter = true,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f)
                )
                drawArc(
                    color = Color(0xFF263746),
                    startAngle = startDeg,
                    sweepAngle = s.sweepDeg,
                    useCenter = true,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = 2.5f)
                )
                startDeg += s.sweepDeg
            }

            // Rotating pointer needle (0 deg = top = -90 canvas deg)
            val needleRad = (pointerAngle.value - 90f) * PI.toFloat() / 180f
            val tip = Offset(center.x + cos(needleRad) * (radius * 0.78f), center.y + sin(needleRad) * (radius * 0.78f))
            drawLine(Color(0xFF1A222B), center, tip, strokeWidth = 8f)
            drawCircle(Color.White, radius = 12f, center = center)
            drawCircle(Color(0xFF1A222B), radius = 12f, center = center, style = Stroke(width = 4f))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    scope.launch {
                        val delta = 720f + Random.nextFloat() * 360f
                        val target = pointerAngle.value + delta
                        pointerAngle.animateTo(target, tween(750, easing = FastOutSlowInEasing))
                        val hit = resolveSlice(target)
                        counts[hit.name] = (counts[hit.name] ?: 0) + 1
                        lastHit = hit.name
                        onComplete()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("spin_once_button"),
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Text("دوّر مرة")
            }
            OutlinedButton(
                onClick = {
                    repeat(10) {
                        val deg = Random.nextFloat() * 360f
                        val hit = resolveSlice(deg)
                        counts[hit.name] = (counts[hit.name] ?: 0) + 1
                        lastHit = hit.name
                    }
                    onComplete()
                },
                modifier = Modifier.weight(1f)
            ) { Text("دوّر 10 مرات") }
            OutlinedButton(onClick = { counts.clear(); lastHit = null }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "تصفير")
            }
        }

        Spacer(Modifier.height(8.dp))
        val totalSpins = counts.values.sum()
        slices.forEach { s ->
            val c = counts[s.name] ?: 0
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                shape = RoundedCornerShape(10.dp),
                color = s.color.copy(alpha = 0.14f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${s.name} (الاحتمال النظري ${s.fractionLabel})", fontWeight = FontWeight.SemiBold)
                    Text("$c مرة" + if (totalSpins > 0) " (${c * 100 / totalSpins}%)" else "", fontWeight = FontWeight.Bold)
                }
            }
        }
        lastHit?.let {
            Spacer(Modifier.height(6.dp))
            DiscoveryBanner("النتيجة الأخيرة: $it — مجموع التجارب: $totalSpins", accent)
        }
    }
}

// ---------------------------------------------------------------------------
// 5/7/ر: الأعداد الكسرية وحفلة الآيس كريم (Dividing by Fractions)
// ---------------------------------------------------------------------------
@Composable
fun IceCreamFractionsLab(accent: Color, onComplete: () -> Unit) {
    data class ServingOption(val label: String, val num: Int, val den: Int)
    val options = remember {
        listOf(
            ServingOption("1 كوب", 1, 1),
            ServingOption("1/2 كوب", 1, 2),
            ServingOption("1/3 كوب", 1, 3),
            ServingOption("1/6 كوب", 1, 6),
            ServingOption("4/6 كوب", 4, 6),
            ServingOption("3/2 كوب", 3, 2)
        )
    }
    var selected by remember { mutableStateOf(options[1]) }
    var pistachioMode by remember { mutableStateOf(false) }

    val totalDividendLabel = if (pistachioMode) "3/4 كوب فستق" else "6 أكواب آيس كريم"
    val servingsCount = if (pistachioMode) 12.0 else 6.0 * selected.den / selected.num

    LabSectionCard(
        title = "مختبر حفلة الآيس كريم — القسمة على الكسور",
        subtitle = "استكشف عدد الأشخاص الذين تكفيهم 6 أكواب آيس كريم باختلاف حجم الحصة:",
        accentColor = accent
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !pistachioMode, onClick = { pistachioMode = false; onComplete() }, label = { Text("6 أكواب آيس كريم") })
            FilterChip(selected = pistachioMode, onClick = { pistachioMode = true; onComplete() }, label = { Text("تحدي الفستق: 3/4 ÷ 1/16") })
        }

        if (!pistachioMode) {
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                options.forEach { opt ->
                    FilterChip(
                        selected = selected == opt,
                        onClick = { selected = opt; onComplete() },
                        label = { Text(opt.label) }
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
        ) {
            val left = 20f
            val right = size.width - 20f
            val y = size.height * 0.65f
            drawLine(Color(0xFF455A64), Offset(left, y), Offset(right, y), strokeWidth = 4f)
            val hops = servingsCount.roundToInt().coerceIn(1, 36)
            val hopW = (right - left) / hops
            for (i in 0 until hops) {
                val x1 = left + i * hopW
                drawArc(
                    color = accent,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(x1, y - hopW.coerceAtMost(36f)),
                    size = Size(hopW, hopW.coerceAtMost(36f) * 2f),
                    style = Stroke(width = 3f)
                )
            }
        }

        val eq = if (pistachioMode) "3/4 ÷ 1/16 = 3/4 × 16 = 12 شخصاً"
        else "6 ÷ (${selected.label}) = 6 × ${selected.den}/${selected.num} = ${"%.1f".format(servingsCount).trimEnd('0').trimEnd('.')} شخصاً"

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill("الكمية الكلية", totalDividendLabel, accent, Modifier.weight(1f))
            MetricPill("عدد المستفيدين", "${"%.1f".format(servingsCount).trimEnd('0').trimEnd('.')} شخص", accent, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        DiscoveryBanner("$eq — كلما صغرت الحصة زاد عدد الأشخاص!", accent)
    }
}

// ---------------------------------------------------------------------------
// 5/8/ر: الملاعب والضرب بالأعداد العشرية (Decimal Area Model & FIFA Pitch)
// ---------------------------------------------------------------------------
@Composable
fun StadiumDecimalsLab(accent: Color, onComplete: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) } // 0: 10x10 decimals, 1: FIFA pitch & 1:5 scale
    var decPair by remember { mutableIntStateOf(0) } // 0: 0.2x0.3, 1: 0.2x0.8, 2: 2.6x12.7

    val (a, b, prod) = when (decPair) {
        0 -> Triple(0.2, 0.3, 0.06)
        1 -> Triple(0.2, 0.8, 0.16)
        else -> Triple(2.6, 12.7, 33.02)
    }

    LabSectionCard(
        title = "مختبر الملاعب والضرب بالأعداد العشرية",
        subtitle = "استكشف نموذج المساحة العشري وقياسات ملعب الفيفا الدولي بمقياس رسم 1:5:",
        accentColor = accent
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = tab == 0, onClick = { tab = 0; onComplete() }, label = { Text("نموذج المساحة العشري") })
            FilterChip(selected = tab == 1, onClick = { tab = 1; onComplete() }, label = { Text("قياسات ملعب الفيفا (1:5)") })
        }

        Spacer(Modifier.height(8.dp))
        if (tab == 0) {
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = decPair == 0, onClick = { decPair = 0; onComplete() }, label = { Text("0.2 × 0.3") })
                FilterChip(selected = decPair == 1, onClick = { decPair = 1; onComplete() }, label = { Text("0.2 × 0.8") })
                FilterChip(selected = decPair == 2, onClick = { decPair = 2; onComplete() }, label = { Text("2.6 × 12.7") })
            }

            if (decPair < 2) {
                val rows = (a * 10).roundToInt()
                val cols = (b * 10).roundToInt()
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                ) {
                    val side = size.height - 16f
                    val left = (size.width - side) / 2f
                    val step = side / 10f
                    drawRect(Color(0xFF4CAF50).copy(alpha = 0.26f), Offset(left, 8f), Size(side, rows * step))
                    drawRect(Color(0xFF2196F3).copy(alpha = 0.26f), Offset(left, 8f), Size(cols * step, side))
                    drawRect(accent.copy(alpha = 0.62f), Offset(left, 8f), Size(cols * step, rows * step))
                    for (i in 0..10) {
                        drawLine(Color(0xFF455A64), Offset(left + i * step, 8f), Offset(left + i * step, 8f + side), strokeWidth = 1.5f)
                        drawLine(Color(0xFF455A64), Offset(left, 8f + i * step), Offset(left + side, 8f + i * step), strokeWidth = 1.5f)
                    }
                }
                DiscoveryBanner("تظليل $rows صفوف × $cols أعمدة = ${(rows * cols)} مربعاً من أصل 100 ← $a × $b = $prod", accent)
            } else {
                DiscoveryBanner(
                    "تجزئة المساحة: (2 + 0.6) × (12 + 0.7) =\n(2×12 = 24) + (2×0.7 = 1.4) + (0.6×12 = 7.2) + (0.6×0.7 = 0.42) = 33.02",
                    accent
                )
            }
        } else {
            // FIFA Pitch Blueprint
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                val w = size.width - 28f
                val h = size.height - 16f
                drawRoundRect(Color(0xFF2E7D32), Offset(14f, 8f), Size(w, h), CornerRadius(8f, 8f))
                drawRect(Color.White, Offset(24f, 16f), Size(w - 20f, h - 16f), style = Stroke(3f))
                drawLine(Color.White, Offset(size.width / 2f, 16f), Offset(size.width / 2f, h), strokeWidth = 3f)
                drawCircle(Color.White, radius = 26f, center = Offset(size.width / 2f, size.height / 2f), style = Stroke(3f))
                drawRect(Color.White, Offset(24f, size.height * 0.28f), Size(44f, size.height * 0.44f), style = Stroke(3f))
                drawRect(Color.White, Offset(size.width - 68f, size.height * 0.28f), Size(44f, size.height * 0.44f), style = Stroke(3f))
            }
            val fifaRows = listOf(
                Triple("ساحة اللعب", "105 × 68 م = 7,140 م²", "المجسم: 21 × 13.6 سم"),
                Triple("منطقة الجزاء", "40.3 × 16.5 م = 664.95 م²", "المجسم: 8.1 × 3.3 سم"),
                Triple("منطقة المرمى", "18.32 × 5.5 م = 100.76 م²", "المجسم: 3.7 × 1.1 سم"),
                Triple("دائرة المنتصف", "القطر 18.30 م", "المجسم: قطر 3.7 سم")
            )
            fifaRows.forEach { (part, realArea, modelDim) ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(part, fontWeight = FontWeight.Bold)
                            Text(realArea, style = MaterialTheme.typography.labelSmall, color = accent)
                        }
                        Text(modelDim, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 5/9/ر: مهندس الصناديق الفعالة (64-Cube Box Surface Area Optimizer)
// ---------------------------------------------------------------------------
@Composable
fun BoxVolumeLab(accent: Color, onComplete: () -> Unit) {
    val boxOptions = remember {
        listOf(
            Triple(1, 1, 64),
            Triple(1, 2, 32),
            Triple(1, 4, 16),
            Triple(1, 8, 8),
            Triple(2, 2, 16),
            Triple(2, 4, 8),
            Triple(4, 4, 4)
        )
    }
    var selectedIdx by remember { mutableIntStateOf(6) } // default 4x4x4 cube
    val (l, w, h) = boxOptions[selectedIdx]
    val volume = l * w * h
    val surfaceArea = 2 * (l * w + l * h + w * h)

    LabSectionCard(
        title = "مهندس الصناديق الفعّالة (حجم ثابت = 64 مكعباً)",
        subtitle = "جرّب كل الأبعاد الممكنة لـ 64 مكعباً وقارن المساحة السطحية (تكلفة الكرتون):",
        accentColor = accent
    ) {
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            boxOptions.forEachIndexed { idx, (a, b, c) ->
                FilterChip(
                    selected = selectedIdx == idx,
                    onClick = { selectedIdx = idx; onComplete() },
                    label = { Text("${a}×${b}×${c}") },
                    modifier = Modifier.testTag("box_dim_${a}_${b}_$c")
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        // 3D Isometric Cuboid preview
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
        ) {
            val scale = when {
                h >= 32 -> 2.1f
                h >= 16 -> 4.2f
                h >= 8 -> 10f
                else -> 18f
            }
            val bw = (l * scale).coerceAtLeast(18f)
            val bd = (w * scale * 0.65f).coerceAtLeast(14f)
            val bh = (h * scale).coerceAtLeast(18f).coerceAtMost(size.height - 32f)
            val originX = size.width * 0.45f
            val originY = size.height - 16f

            // Front face
            drawRect(
                color = accent.copy(alpha = 0.78f),
                topLeft = Offset(originX - bw / 2f, originY - bh),
                size = Size(bw, bh)
            )
            // Top face
            val topPath = Path().apply {
                moveTo(originX - bw / 2f, originY - bh)
                lineTo(originX - bw / 2f + bd, originY - bh - bd * 0.55f)
                lineTo(originX + bw / 2f + bd, originY - bh - bd * 0.55f)
                lineTo(originX + bw / 2f, originY - bh)
                close()
            }
            drawPath(topPath, accent.copy(alpha = 0.45f))
            // Side face
            val sidePath = Path().apply {
                moveTo(originX + bw / 2f, originY - bh)
                lineTo(originX + bw / 2f + bd, originY - bh - bd * 0.55f)
                lineTo(originX + bw / 2f + bd, originY - bd * 0.55f)
                lineTo(originX + bw / 2f, originY)
                close()
            }
            drawPath(sidePath, accent.copy(alpha = 0.95f))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill("الحجم الكلي", "$volume وحدة³", accent, Modifier.weight(1f))
            MetricPill("المساحة السطحية", "$surfaceArea وحدة²", if (surfaceArea == 96) Color(0xFF2E7D32) else accent, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        DiscoveryBanner(
            if (l == 4 && w == 4 && h == 4) "المكعب 4×4×4 هو التصميم الأعلى كفاءة! يعطي حجماً 64 مكعباً بأقل مساحة سطحية (96 فقط)."
            else "مساحة السطح لهذا الصندوق ($surfaceArea وحدة²) أكبر من المكعب (96)؛ لذا يستهلك كرتوناً وتكلفة أكثر!",
            accent
        )
    }
}

// ---------------------------------------------------------------------------
// 5/10/ر: الرسوم البيانية المحيرة (Progressive Graph & Palestine Energy)
// ---------------------------------------------------------------------------
@Composable
fun PuzzlingGraphsLab(accent: Color, onComplete: () -> Unit) {
    var part by remember { mutableIntStateOf(0) } // 0: Animals progressive reveal, 1: Palestine electricity
    var revealStage by remember { mutableIntStateOf(1) } // 1..5

    val animalsData = remember {
        listOf(
            "طيور" to 370,
            "أسماك" to 295,
            "ثدييات" to 90,
            "زواحف" to 82,
            "برمائيات" to 5
        )
    }
    val energyData = remember {
        listOf(
            "المواصلات" to 42,
            "المنزلي" to 38,
            "الخدمات" to 11,
            "الصناعة" to 6
        )
    }

    LabSectionCard(
        title = "مختبر كشف الرسوم البيانية المحيّرة",
        subtitle = "انتقل بين مراحل كشف الرسم البياني أو مثّل إحصاءات الكهرباء في فلسطين:",
        accentColor = accent
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = part == 0, onClick = { part = 0; onComplete() }, label = { Text("1. الحيوانات في فلسطين") })
            FilterChip(selected = part == 1, onClick = { part = 1; onComplete() }, label = { Text("2. استهلاك الكهرباء %") })
        }

        Spacer(Modifier.height(8.dp))
        if (part == 0) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..5).forEach { stage ->
                    FilterChip(
                        selected = revealStage == stage,
                        onClick = { revealStage = stage; onComplete() },
                        label = { Text("مرحلة $stage") }
                    )
                }
            }
            val includeInvertebrates = revealStage == 5
            val bars = if (includeInvertebrates) listOf("لافقاريات" to 30000) + animalsData else animalsData
            val maxVal = if (includeInvertebrates) 30000f else 400f

            Text(
                text = when (revealStage) {
                    1 -> "رسم غامض بدون عنوان أو أرقام أو تسميات!"
                    2 -> "أُضيف مقياس المحور العمودي (0 إلى 350+) فقط"
                    3 -> "تلميح واحد على المحور الأفقي: (ثدييات)"
                    4 -> "العنوان الكامل: أنواع الفقاريات في فلسطين"
                    else -> "إضافة 30,000 نوع من اللافقاريات (انظر تأثير القيمة المتطرفة!)"
                },
                fontWeight = FontWeight.Bold,
                color = accent
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                val baseY = size.height - 20f
                val maxH = size.height - 36f
                val slotW = (size.width - 32f) / bars.size
                drawLine(Color(0xFF455A64), Offset(16f, 12f), Offset(16f, baseY), strokeWidth = 3f)
                drawLine(Color(0xFF455A64), Offset(16f, baseY), Offset(size.width - 12f, baseY), strokeWidth = 3f)

                bars.forEachIndexed { idx, (_, value) ->
                    val bh = (value / maxVal) * maxH
                    val x = 22f + idx * slotW
                    drawRoundRect(
                        color = if (idx == 0 && includeInvertebrates) Color(0xFFD32F2F) else accent,
                        topLeft = Offset(x, baseY - bh.coerceAtLeast(3f)),
                        size = Size(slotW * 0.65f, bh.coerceAtLeast(3f)),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }

            if (revealStage >= 4) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    bars.forEach { (name, valNum) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(name, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Text("$valNum", style = MaterialTheme.typography.labelSmall, color = accent)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            DiscoveryBanner(
                when (revealStage) {
                    1, 2 -> "بدون تسمية المحورين والعنوان لا يمكن معرفة ماذا يمثل الرسم البياني!"
                    3 -> "إضافة تسمية 'ثدييات' ساعدتنا في تخمين أن الأعمدة تمثل فئات حيوانات."
                    4 -> "الطيور (370) هي الأكثر بين الفقاريات في فلسطين، والبرمائيات (5) هي الأقل."
                    else -> "قيمة 30,000 للافقاريات جعلت باقي الأعمدة تبدو شبه معدومة بسبب تغيّر مقياس الرسم!"
                },
                accent
            )
        } else {
            // Palestine Electricity Consumption Chart
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp)
            ) {
                val baseY = size.height - 16f
                val maxH = size.height - 30f
                val slotW = (size.width - 32f) / energyData.size
                drawLine(Color(0xFF455A64), Offset(16f, baseY), Offset(size.width - 12f, baseY), strokeWidth = 3f)
                energyData.forEachIndexed { idx, (_, pct) ->
                    val bh = (pct / 50f) * maxH
                    val x = 28f + idx * slotW
                    drawRoundRect(
                        color = if (idx == 0) Color(0xFFE65100) else accent,
                        topLeft = Offset(x, baseY - bh),
                        size = Size(slotW * 0.58f, bh),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                energyData.forEach { (sector, pct) ->
                    MetricPill(sector, "$pct%", accent)
                }
            }
            Spacer(Modifier.height(8.dp))
            DiscoveryBanner("يستحوذ قطاع المواصلات (42%) والمنزلي (38%) على 80% من استهلاك الطاقة في فلسطين!", accent)
        }
    }
}
