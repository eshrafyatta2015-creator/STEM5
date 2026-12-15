package com.example.ui.labs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// ---------------------------------------------------------------------------
// 5/1/ت: تصميم مسار من مواد بسيطة (Marble Track & Bounce Angle Lab)
// ---------------------------------------------------------------------------
@Composable
fun MarbleTrackLab(accent: Color, buttonAccent: Color, onComplete: () -> Unit) {
    var rampHeightCm by remember { mutableFloatStateOf(22f) }
    var deflectorAngle by remember { mutableFloatStateOf(45f) }
    var roughCloth by remember { mutableStateOf(false) }
    var animT by remember { mutableFloatStateOf(0f) }
    var running by remember { mutableStateOf(false) }
    var shotsTotal by remember { mutableIntStateOf(0) }
    var shotsHit by remember { mutableIntStateOf(0) }

    val willHitGoal = remember(rampHeightCm, deflectorAngle, roughCloth) {
        val speedOk = if (roughCloth) rampHeightCm >= 24f else rampHeightCm >= 14f
        val angleOk = abs(deflectorAngle - 45f) <= 14f
        speedOk && angleOk
    }

    LaunchedEffect(running) {
        if (running) {
            animT = 0f
            for (i in 1..28) {
                delay(28)
                animT = i / 28f
            }
            shotsTotal++
            if (willHitGoal) shotsHit++
            running = false
            onComplete()
        }
    }

    LabSectionCard(
        title = "محاكي مسار الكرة والانحدار وزاوية الارتطام",
        subtitle = "اضبط ارتفاع المنحدر الأول وزاوية لوح الصد وخشونة السطح لإدخال الكرة في الهدف:",
        accentColor = accent
    ) {
        LabCanvasStage(accentColor = accent) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(195.dp)
            ) {
                val startX = 28f
                val startY = 95f - (rampHeightCm - 10f) * 2.5f
                val midX = size.width * 0.56f
                val midY = size.height * 0.45f
                val bounceX = size.width * 0.80f
                val bounceY = size.height * 0.52f
                val goalX = size.width * 0.38f + (deflectorAngle - 45f) * 3.8f
                val goalY = size.height * 0.85f

                // Ramp 1
                drawLine(
                    color = if (roughCloth) LabWarning else SlateNavyLight,
                    start = Offset(startX, startY),
                    end = Offset(bounceX, bounceY),
                    strokeWidth = 11f,
                    cap = StrokeCap.Round
                )
                // Deflector wall
                val rad = deflectorAngle * PI.toFloat() / 180f
                val dx = cos(rad) * 26f
                val dy = sin(rad) * 26f
                drawLine(
                    color = accent,
                    start = Offset(bounceX - dx, bounceY - dy),
                    end = Offset(bounceX + dx, bounceY + dy),
                    strokeWidth = 10f,
                    cap = StrokeCap.Round
                )
                // Target Cup at bottom
                val targetCenter = size.width * 0.38f
                drawRoundRect(
                    color = LabSuccess.copy(alpha = 0.22f),
                    topLeft = Offset(targetCenter - 32f, size.height * 0.78f),
                    size = Size(64f, 34f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = LabSuccess,
                    topLeft = Offset(targetCenter - 32f, size.height * 0.78f),
                    size = Size(64f, 34f),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(width = 3.5f)
                )

                // Animated marble
                val ballPos = when {
                    animT == 0f -> Offset(startX, startY - 10f)
                    animT < 0.55f -> {
                        val p = animT / 0.55f
                        Offset(startX + (bounceX - startX) * p, (startY - 10f) + (bounceY - startY) * p)
                    }
                    else -> {
                        val p = (animT - 0.55f) / 0.45f
                        val endX = if (roughCloth && rampHeightCm < 24f) midX else goalX
                        val endY = if (roughCloth && rampHeightCm < 24f) midY + 25f else goalY
                        Offset(bounceX + (endX - bounceX) * p, bounceY + (endY - bounceY) * p)
                    }
                }
                drawCircle(GoldenAmberBright, radius = 12f, center = ballPos)
                drawCircle(SlateNavy, radius = 12f, center = ballPos, style = Stroke(width = 2.2f))
            }
        }

        Spacer(Modifier.height(10.dp))
        Text("ارتفاع المنحدر الأول: ${rampHeightCm.roundToInt()} سم", fontWeight = FontWeight.SemiBold)
        LabSlider(value = rampHeightCm, onValueChange = { rampHeightCm = it }, accentColor = accent, valueRange = 10f..35f)

        Text("زاوية لوح الصد (الارتطام): ${deflectorAngle.roundToInt()}° (الزاوية المثالية ~45°)", fontWeight = FontWeight.SemiBold)
        LabSlider(value = deflectorAngle, onValueChange = { deflectorAngle = it }, accentColor = accent, valueRange = 15f..75f)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("وضع قطعة قماش خشنة على المنحدر", fontWeight = FontWeight.SemiBold)
            Switch(
                checked = roughCloth,
                onCheckedChange = { roughCloth = it },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = LabWarning)
            )
        }

        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { if (!running) running = true },
                modifier = Modifier
                    .weight(1.6f)
                    .testTag("marble_launch_button"),
                colors = ButtonDefaults.buttonColors(containerColor = buttonAccent)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Text(if (running) "تدحرج..." else "أطلق الكرة")
            }
            OutlinedButton(
                onClick = { shotsHit = 0; shotsTotal = 0; animT = 0f },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Text("تصفير")
            }
        }

        Spacer(Modifier.height(10.dp))
        val rate = if (shotsTotal == 0) 0 else (shotsHit * 100 / shotsTotal)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill("الإصابات", "$shotsHit / $shotsTotal", accent, Modifier.weight(1f))
            MetricPill("نسبة النجاح", "$rate%", if (rate >= 50) LabSuccess else accent, Modifier.weight(1f))
        }
        if (shotsTotal > 0) {
            Spacer(Modifier.height(8.dp))
            DiscoveryBanner(
                text = when {
                    roughCloth && rampHeightCm < 24f -> "الاحتكاك العالي من القماش أبطأ الكرة قبل الهدف! ارفع المنحدر أو أزل القماش."
                    abs(deflectorAngle - 45f) > 14f -> "زاوية الصد (${deflectorAngle.roundToInt()}°) حرفت الكرة عن الهدف! قرّبها من 45°."
                    else -> "انسياب ممتاز! الطاقة الحركية وزاوية الارتطام قادت الكرة مباشرة نحو الهدف."
                },
                accentColor = accent,
                tone = if (willHitGoal) BannerTone.SUCCESS else BannerTone.WARNING
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 5/2/ت: الروبوت المهتز (Bristlebot Path & Energy Simulator)
// ---------------------------------------------------------------------------
@Composable
fun VibratingRobotLab(accent: Color, buttonAccent: Color, onComplete: () -> Unit) {
    var circuitClosed by remember { mutableStateOf(true) }
    var equalLegs by remember { mutableStateOf(true) }
    var motorCentered by remember { mutableStateOf(true) }
    var unbalanceMass by remember { mutableFloatStateOf(0.7f) }
    var running by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    val isStraight = equalLegs && motorCentered
    val speedCmPerSec = remember(circuitClosed, equalLegs, motorCentered, unbalanceMass) {
        if (!circuitClosed) 0f
        else (2.2f + unbalanceMass * 2.5f) * (if (isStraight) 1.0f else 0.72f)
    }

    LaunchedEffect(running) {
        if (running) {
            progress = 0f
            for (i in 1..30) {
                delay(45)
                progress = i / 30f
            }
            running = false
            onComplete()
        }
    }

    LabSectionCard(
        title = "مختبر الروبوت المهتز (تحدي 30 سم بخط مستقيم)",
        subtitle = "أغلق الدائرة الكهربائية واضبط توازن الأرجل وموقع المحرك لمراقبة مسار الروبوت:",
        accentColor = accent
    ) {
        LabCanvasStage(accentColor = accent) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                val start = Offset(34f, size.height * 0.5f)
                val path = Path().apply {
                    moveTo(start.x, start.y)
                    val steps = (progress * 40).toInt()
                    for (s in 1..steps) {
                        val t = s / 40f
                        if (isStraight) {
                            val px = start.x + t * (size.width - 72f)
                            val jitter = sin(s * 1.9f) * 6f * unbalanceMass
                            lineTo(px, start.y + jitter)
                        } else {
                            val angle = t * PI.toFloat() * 1.85f
                            val radius = 48f
                            val cx = start.x + 85f
                            val cy = start.y
                            lineTo(cx + cos(angle) * radius, cy + sin(angle) * radius)
                        }
                    }
                }
                drawPath(path, color = LabPurple, style = Stroke(width = 5.5f, cap = StrokeCap.Round))

                val botPos = if (isStraight) {
                    Offset(start.x + progress * (size.width - 72f), start.y)
                } else {
                    val angle = progress * PI.toFloat() * 1.85f
                    Offset(start.x + 85f + cos(angle) * 48f, start.y + sin(angle) * 48f)
                }
                drawCircle(accent, radius = 18f, center = botPos)
                drawCircle(GoldenAmberBright, radius = 7f, center = botPos)
                drawCircle(SlateNavy, radius = 18f, center = botPos, style = Stroke(width = 2.5f))
            }
        }

        Spacer(Modifier.height(10.dp))
        val switchColors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accent)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("إغلاق الدائرة الكهربائية (البطارية + المحرك)", fontWeight = FontWeight.SemiBold)
            Switch(checked = circuitClosed, onCheckedChange = { circuitClosed = it }, colors = switchColors)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("أرجل متساوية الطول", fontWeight = FontWeight.SemiBold)
            Switch(checked = equalLegs, onCheckedChange = { equalLegs = it }, colors = switchColors)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("تثبيت المحرك والبطارية في المنتصف", fontWeight = FontWeight.SemiBold)
            Switch(checked = motorCentered, onCheckedChange = { motorCentered = it }, colors = switchColors)
        }

        Text("كتلة عدم الاتزان (الملتينة على العمود): ${(unbalanceMass * 100).roundToInt()}%", fontWeight = FontWeight.SemiBold)
        LabSlider(value = unbalanceMass, onValueChange = { unbalanceMass = it }, accentColor = accent, valueRange = 0.2f..1.0f)

        Button(
            onClick = {
                if (circuitClosed && !running) running = true else onComplete()
            },
            enabled = circuitClosed,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("robot_run_button"),
            colors = ButtonDefaults.buttonColors(containerColor = buttonAccent)
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(Modifier.size(6.dp))
            Text(if (!circuitClosed) "أغلق الدائرة أولاً" else if (running) "الروبوت يتحرك..." else "تشغيل الروبوت على مسار 30 سم")
        }

        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill("نوع المسار", if (isStraight) "مستقيم (فائز)" else "دائري منحرف", if (isStraight) LabSuccess else LabWarning, Modifier.weight(1f))
            MetricPill("السرعة", "${"%.1f".format(speedCmPerSec)} سم/ث", LabCyan, Modifier.weight(1f))
        }
    }
}

// ---------------------------------------------------------------------------
// 5/3/ت: صنع مغذٍّ للطيور (Palestinian Bird Feeder Designer)
// ---------------------------------------------------------------------------
private data class BirdProfile(
    val name: String,
    val preferredSeed: String,
    val idealHoleMm: IntRange,
    val minPerchCm: Float
)

@Composable
fun BirdFeederLab(accent: Color, @Suppress("UNUSED_PARAMETER") buttonAccent: Color, onComplete: () -> Unit) {
    val birds = remember {
        listOf(
            BirdProfile("الحسون الذهبي", "بذور عباد الشمس الصغيرة", 8..14, 4f),
            BirdProfile("البلبل الفلسطيني", "شوفان وحبوب متوسطة", 12..18, 6f),
            BirdProfile("الحمام الجبلي", "عدس وذرة وفول", 20..28, 9f)
        )
    }
    var selectedBird by remember { mutableStateOf(birds[0]) }
    var holeSizeMm by remember { mutableFloatStateOf(12f) }
    var perchLengthCm by remember { mutableFloatStateOf(6f) }
    var hasRainRoof by remember { mutableStateOf(true) }
    var dailyBirds by remember { mutableFloatStateOf(30f) }

    val seedFlowOk = holeSizeMm.roundToInt() in selectedBird.idealHoleMm
    val perchOk = perchLengthCm >= selectedBird.minPerchCm
    val dailyGrams = dailyBirds.roundToInt() * 20
    val allOk = seedFlowOk && perchOk && hasRainRoof

    LabSectionCard(
        title = "مهندس مغذّي الطيور المحلية في فلسطين",
        subtitle = "اختر الطائر المستهدف واضبط قطر الفتحات والمرسى وسقف المطر:",
        accentColor = accent
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            birds.forEach { bird ->
                LabChip(
                    selected = selectedBird == bird,
                    onClick = { selectedBird = bird; onComplete() },
                    accentColor = accent,
                    label = { Text(bird.name, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text("الغذاء المفضل: ${selectedBird.preferredSeed}", style = MaterialTheme.typography.bodyMedium, color = accent, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(6.dp))
        Text("قطر فتحة خروج البذور: ${holeSizeMm.roundToInt()} مم (المناسب: ${selectedBird.idealHoleMm.first}-${selectedBird.idealHoleMm.last} مم)")
        LabSlider(value = holeSizeMm, onValueChange = { holeSizeMm = it; onComplete() }, accentColor = accent, valueRange = 4f..32f)

        Text("طول المرسى (مكان وقوف الطائر): ${"%.1f".format(perchLengthCm)} سم (الحد الأدنى ${selectedBird.minPerchCm} سم)")
        LabSlider(value = perchLengthCm, onValueChange = { perchLengthCm = it; onComplete() }, accentColor = accent, valueRange = 2f..14f)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("إضافة سقف بارز للحماية من المطر", fontWeight = FontWeight.SemiBold)
            Switch(
                checked = hasRainRoof,
                onCheckedChange = { hasRainRoof = it; onComplete() },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accent)
            )
        }

        Text("عدد الطيور الزائرة يومياً (× 20 غم/طائر): ${dailyBirds.roundToInt()} طائر")
        LabSlider(value = dailyBirds, onValueChange = { dailyBirds = it; onComplete() }, accentColor = accent, valueRange = 5f..60f)

        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill("انسياب البذور", if (seedFlowOk) "مناسب ✓" else "غير ملائم ✗", if (seedFlowOk) LabSuccess else LabError, Modifier.weight(1f))
            MetricPill("حماية المطر", if (hasRainRoof) "جاف ✓" else "يتبلل ✗", if (hasRainRoof) LabSuccess else LabError, Modifier.weight(1f))
            MetricPill("كمية البذور/يوم", "$dailyGrams غم", accent, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        DiscoveryBanner(
            text = when {
                !seedFlowOk -> "انتبه: قطر الفتحة لا يلائم منقار ${selectedBird.name} (${selectedBird.idealHoleMm.first}-${selectedBird.idealHoleMm.last} مم)."
                !perchOk -> "المرسى قصير على وقوف ${selectedBird.name} بأمان!"
                !hasRainRoof -> "عند اختبار رش الماء سيتبلل الطعام! أضف سقفاً مائلاً."
                else -> "تصميم ناجح! يوفّر $dailyGrams غم يومياً بأمان وجفاف لـ ${dailyBirds.roundToInt()} طائر ${selectedBird.name}."
            },
            accentColor = accent,
            tone = if (allOk) BannerTone.SUCCESS else BannerTone.WARNING
        )
    }
}
