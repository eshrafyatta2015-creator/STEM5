package com.example.ui.labs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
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
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------
// 5/1/ر: العثور على أكبر مساحة للبلاط (GCF / ع.م.أ)
// ---------------------------------------------------------------------------
@Composable
fun TileGcfLab(accent: Color, @Suppress("UNUSED_PARAMETER") buttonAccent: Color, onComplete: () -> Unit) {
    val tileOptions = listOf(10, 20, 40, 50, 70, 80)
    var selectedTileCm by remember { mutableIntStateOf(40) }
    val livingCm = 320
    val bedroomCm = 280

    val fitsLiving = livingCm % selectedTileCm == 0
    val fitsBedroom = bedroomCm % selectedTileCm == 0
    val fitsBoth = fitsLiving && fitsBedroom
    val livingCount = (livingCm / selectedTileCm) * (livingCm / selectedTileCm)
    val bedroomCount = (bedroomCm / selectedTileCm) * (bedroomCm / selectedTileCm)

    LabSectionCard(
        title = "مختبر تبليط الغرف — العامل المشترك الأكبر (ع.م.أ)",
        subtitle = "اختبر أحجام البلاط المربع لتغطية غرفة المعيشة (320×320 سم) وغرفة النوم (280×280 سم) دون قص:",
        accentColor = accent
    ) {
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            tileOptions.forEach { size ->
                LabChip(
                    selected = selectedTileCm == size,
                    onClick = { selectedTileCm = size; onComplete() },
                    accentColor = accent,
                    label = { Text("${size}×${size} سم") },
                    modifier = Modifier.testTag("tile_size_$size")
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        LabCanvasStage(accentColor = accent) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp)
            ) {
                val maxDim = size.height - 20f
                val livingBox = maxDim
                val bedroomBox = maxDim * (280f / 320f)
                val gap = 24f
                val startX = (size.width - (livingBox + bedroomBox + gap)) / 2f

                fun drawRoom(x: Float, boxSize: Float, roomCm: Int, fits: Boolean) {
                    val tilesPerSide = roomCm / selectedTileCm
                    val step = boxSize * (selectedTileCm.toFloat() / roomCm)
                    val fillColor = if (fits) LabSuccess.copy(alpha = 0.16f) else LabError.copy(alpha = 0.16f)
                    val gridLineColor = if (fits) LabSuccess else LabError
                    drawRect(
                        color = fillColor,
                        topLeft = Offset(x, 10f),
                        size = Size(boxSize, boxSize)
                    )
                    for (r in 0 until tilesPerSide) {
                        for (c in 0 until tilesPerSide) {
                            drawRect(
                                color = gridLineColor,
                                topLeft = Offset(x + c * step, 10f + r * step),
                                size = Size(step, step),
                                style = Stroke(width = 1.6f)
                            )
                        }
                    }
                    drawRect(color = SlateNavy, topLeft = Offset(x, 10f), size = Size(boxSize, boxSize), style = Stroke(width = 3f))
                }

                drawRoom(startX, livingBox, livingCm, fitsLiving)
                drawRoom(startX + livingBox + gap, bedroomBox, bedroomCm, fitsBedroom)
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill(
                "المعيشة (320سم)",
                if (fitsLiving) "سليم ($livingCount بلاطة)" else "يحتاج قص!",
                if (fitsLiving) LabSuccess else LabError,
                Modifier.weight(1f)
            )
            MetricPill(
                "النوم (280سم)",
                if (fitsBedroom) "سليم ($bedroomCount بلاطة)" else "يحتاج قص!",
                if (fitsBedroom) LabSuccess else LabError,
                Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        DiscoveryBanner(
            text = when {
                selectedTileCm == 40 -> "رائع! 40 سم هو ع.م.أ للعددين 280 و320؛ أكبر بلاطة مربعة بلا أي قص (64 للمعيشة + 49 للنوم)."
                fitsBoth -> "بلاط $selectedTileCm سم يصلح للغرفتين دون قص، لكن يمكنك استخدام بلاطة أكبر (40 سم = ع.م.أ) لتقليل الفواصل!"
                else -> "بلاط $selectedTileCm سم لا يقسم كلا البعدين 280 و320 دون باقٍ؛ لذا يسبب قصاً وهدراً."
            },
            accentColor = accent,
            tone = when {
                selectedTileCm == 40 -> BannerTone.SUCCESS
                fitsBoth -> BannerTone.ACCENT
                else -> BannerTone.ERROR
            }
        )
    }
}

// ---------------------------------------------------------------------------
// 5/2/ر: استكشاف مواقف الشاحنات (LCM / م.م.أ)
// ---------------------------------------------------------------------------
@Composable
fun TruckLcmLab(accent: Color, buttonAccent: Color, onComplete: () -> Unit) {
    var largeSize by remember { mutableIntStateOf(9) }
    var smallCount by remember { mutableIntStateOf(1) }
    var largeCount by remember { mutableIntStateOf(1) }

    val smallTotal = smallCount * 6
    val largeTotal = largeCount * largeSize
    val aligned = smallTotal == largeTotal && smallTotal > 0

    LabSectionCard(
        title = "محاكي مواقف الشاحنات — المضاعف المشترك الأصغر (م.م.أ)",
        subtitle = "أضف شاحنات صغيرة (6م) وكبيرة (${largeSize}م) حتى يتساوى الصفّان تماماً دون أي فراغ:",
        accentColor = accent
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabChip(selected = largeSize == 9, onClick = { largeSize = 9; smallCount = 1; largeCount = 1 }, accentColor = accent, label = { Text("الشاحنات: 6 م و 9 م") })
            LabChip(selected = largeSize == 10, onClick = { largeSize = 10; smallCount = 1; largeCount = 1 }, accentColor = accent, label = { Text("تحدي: 6 م و 10 م") })
        }

        Spacer(Modifier.height(8.dp))
        LabCanvasStage(accentColor = accent) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(125.dp)
            ) {
                val maxMeters = maxOf(smallTotal, largeTotal, 24).toFloat()
                val pxPerMeter = (size.width - 24f) / maxMeters

                for (i in 0 until smallCount) {
                    val left = 12f + i * 6 * pxPerMeter + 2f
                    val w = (6 * pxPerMeter - 4f).coerceAtLeast(6f)
                    drawRoundRect(
                        color = LabCyan,
                        topLeft = Offset(left, 16f),
                        size = Size(w, 36f),
                        cornerRadius = CornerRadius(7f, 7f)
                    )
                    drawRoundRect(
                        color = SlateNavy.copy(alpha = 0.45f),
                        topLeft = Offset(left, 16f),
                        size = Size(w, 36f),
                        cornerRadius = CornerRadius(7f, 7f),
                        style = Stroke(width = 1.5f)
                    )
                }
                for (j in 0 until largeCount) {
                    val left = 12f + j * largeSize * pxPerMeter + 2f
                    val w = (largeSize * pxPerMeter - 4f).coerceAtLeast(6f)
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(left, 68f),
                        size = Size(w, 36f),
                        cornerRadius = CornerRadius(7f, 7f)
                    )
                    drawRoundRect(
                        color = SlateNavy.copy(alpha = 0.45f),
                        topLeft = Offset(left, 68f),
                        size = Size(w, 36f),
                        cornerRadius = CornerRadius(7f, 7f),
                        style = Stroke(width = 1.5f)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { if (smallCount < 10) smallCount++; onComplete() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = LabCyan)
            ) { Text("+ شاحنة صغيرة (6م)") }
            Button(
                onClick = { if (largeCount < 10) largeCount++; onComplete() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = buttonAccent)
            ) { Text("+ شاحنة كبيرة (${largeSize}م)") }
        }
        Spacer(Modifier.height(6.dp))
        OutlinedButton(onClick = { smallCount = 1; largeCount = 1 }, modifier = Modifier.fillMaxWidth()) {
            Text("إعادة الضبط (1 و 1)")
        }

        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill("صف الصغار", "$smallCount × 6 = $smallTotal م", LabCyan, Modifier.weight(1f))
            MetricPill("صف الكبار", "$largeCount × $largeSize = $largeTotal م", accent, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        val lcm = if (largeSize == 9) 18 else 30
        DiscoveryBanner(
            text = if (aligned) {
                if (smallTotal == lcm) "أحسنت! تساوى الصفّان عند $smallTotal م — وهو المضاعف المشترك الأصغر (م.م.أ) للعددين 6 و$largeSize!"
                else "تطابق ممتاز عند $smallTotal م (أحد المضاعفات المشتركة لـ $lcm م)!"
            } else {
                "استمر بإضافة الشاحنات للصف الأقصر حتى يتساوى الطولان عند مضاعف مشترك (أقصرها $lcm م)."
            },
            accentColor = accent,
            tone = if (aligned) BannerTone.SUCCESS else BannerTone.ACCENT
        )
    }
}

// ---------------------------------------------------------------------------
// 5/3/ر: الكسر العادي في الحقل (Fraction Multiplication Area Grid)
// ---------------------------------------------------------------------------
@Composable
fun FieldFractionsLab(accent: Color, @Suppress("UNUSED_PARAMETER") buttonAccent: Color, onComplete: () -> Unit) {
    var numA by remember { mutableIntStateOf(1) }
    var denA by remember { mutableIntStateOf(2) }
    var numB by remember { mutableIntStateOf(1) }
    var denB by remember { mutableIntStateOf(4) }

    val prodNum = numA * numB
    val prodDen = denA * denB
    val fieldAreaM2 = 10000
    val cropAreaM2 = (fieldAreaM2.toDouble() * prodNum / prodDen).roundToInt()

    LabSectionCard(
        title = "شبكة تقسيم الحقل — ضرب الكسور العادية (جزء من جزء)",
        subtitle = "اختر مسألة من النشرة أو غيّر الكسرين لملاحظة المنطقة المتقاطعة:",
        accentColor = accent
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabChip(
                selected = numA == 1 && denA == 2 && numB == 1 && denB == 4,
                onClick = { numA = 1; denA = 2; numB = 1; denB = 4; onComplete() },
                accentColor = accent,
                label = { Text("مسألة الزيتون: 1/2 × 1/4") }
            )
            LabChip(
                selected = numA == 1 && denA == 6 && numB == 1 && denB == 4,
                onClick = { numA = 1; denA = 6; numB = 1; denB = 4; onComplete() },
                accentColor = accent,
                label = { Text("الخضروات: 1/6 × 1/4") }
            )
        }

        Spacer(Modifier.height(8.dp))
        LabCanvasStage(accentColor = accent) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                val gridSide = size.height - 16f
                val left = (size.width - gridSide) / 2f
                val cellW = gridSide / denA
                val cellH = gridSide / denB

                drawRect(
                    color = LabSuccess.copy(alpha = 0.25f),
                    topLeft = Offset(left, 8f),
                    size = Size(cellW * numA, gridSide)
                )
                drawRect(
                    color = LabCyan.copy(alpha = 0.25f),
                    topLeft = Offset(left, 8f),
                    size = Size(gridSide, cellH * numB)
                )
                drawRect(
                    color = accent.copy(alpha = 0.72f),
                    topLeft = Offset(left, 8f),
                    size = Size(cellW * numA, cellH * numB)
                )

                for (c in 0..denA) {
                    drawLine(SlateNavy, Offset(left + c * cellW, 8f), Offset(left + c * cellW, 8f + gridSide), strokeWidth = 2.5f)
                }
                for (r in 0..denB) {
                    drawLine(SlateNavy, Offset(left, 8f + r * cellH), Offset(left + gridSide, 8f + r * cellH), strokeWidth = 2.5f)
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text("الجزء الصالح للزراعة: $numA / $denA", fontWeight = FontWeight.SemiBold)
        LabSlider(
            value = denA.toFloat(),
            onValueChange = { denA = it.roundToInt().coerceAtLeast(2); numA = 1; onComplete() },
            accentColor = LabSuccess,
            valueRange = 2f..6f,
            steps = 3
        )

        Text("الجزء المزروع بالمحصول: $numB / $denB", fontWeight = FontWeight.SemiBold)
        LabSlider(
            value = denB.toFloat(),
            onValueChange = { denB = it.roundToInt().coerceAtLeast(2); numB = 1; onComplete() },
            accentColor = LabCyan,
            valueRange = 2f..6f,
            steps = 3
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill("حاصل الضرب", "$numA/$denA × $numB/$denB = $prodNum/$prodDen", accent, Modifier.weight(1.2f))
            MetricPill("المساحة (من 10,000م²)", "$cropAreaM2 م²", LabSuccess, Modifier.weight(1f))
        }
    }
}

// ---------------------------------------------------------------------------
// 5/4/ر: صناعة الحمص (Dividing Decimals Recipe Scaler)
// ---------------------------------------------------------------------------
@Composable
fun HummusDecimalsLab(accent: Color, @Suppress("UNUSED_PARAMETER") buttonAccent: Color, onComplete: () -> Unit) {
    var divisor by remember { mutableIntStateOf(2) }
    val ingredients = remember {
        listOf(
            Triple("حمص مسلوق", 1.0, "كوب"),
            Triple("عصير ليمون", 0.5, "ملعقة كبيرة"),
            Triple("ملح", 0.75, "ملعقة صغيرة"),
            Triple("طحينة", 1.0, "ملعقة كبيرة"),
            Triple("زيت زيتون", 0.8, "ملعقة كبيرة"),
            Triple("كمون", 0.25, "ملعقة صغيرة"),
            Triple("ثوم", 1.0, "فص")
        )
    }

    LabSectionCard(
        title = "مختبر وصفة الحمص — قسمة الكسور العشرية",
        subtitle = "قسّم وصفة عمر الأصلية على 2 أو 3 أو 4 أو 5 أطباق متساوية دون هدر:",
        accentColor = accent
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(2, 3, 4, 5).forEach { d ->
                LabChip(
                    selected = divisor == d,
                    onClick = { divisor = d; onComplete() },
                    accentColor = accent,
                    label = { Text("÷ $d أطباق") }
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        ingredients.forEach { (name, orig, unit) ->
            val scaled = orig / divisor
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.16f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(name, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "$orig ÷ $divisor = ${"%.3f".format(scaled).trimEnd('0').trimEnd('.')} $unit",
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text("تمثيل (0.75 م.ص ملح ÷ $divisor) على خط الأعداد من 0 إلى 1:", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        LabCanvasStage(accentColor = accent, showGrid = false) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                val left = 20f
                val right = size.width - 20f
                val lineY = size.height * 0.55f
                drawLine(SlateNavyLight.copy(alpha = 0.45f), Offset(left, lineY), Offset(right, lineY), strokeWidth = 5f)
                val end075 = left + 0.75f * (right - left)
                drawLine(accent.copy(alpha = 0.45f), Offset(left, lineY), Offset(end075, lineY), strokeWidth = 5f)
                val stepPx = (0.75f / divisor) * (right - left)
                for (s in 0..divisor) {
                    val x = left + s * stepPx
                    drawCircle(if (s == 1) accent else SlateNavyLight, radius = if (s == 1) 8.5f else 5.5f, center = Offset(x, lineY))
                }
                drawCircle(GoldenAmberBright, radius = 7f, center = Offset(end075, lineY))
            }
        }
        Spacer(Modifier.height(8.dp))
        DiscoveryBanner("كل حصة ملح = ${"%.3f".format(0.75 / divisor).trimEnd('0').trimEnd('.')} م.ص، والحمص = ${"%.2f".format(1.0 / divisor).trimEnd('0').trimEnd('.')} كوب.", accent, BannerTone.SUCCESS)
    }
}

// ---------------------------------------------------------------------------
// 5/5/ر: استكشاف المساحة وفرش السجاد (25cm Tile Carpet Designer)
// ---------------------------------------------------------------------------
@Composable
fun CarpetAreaLab(accent: Color, @Suppress("UNUSED_PARAMETER") buttonAccent: Color, onComplete: () -> Unit) {
    var tilesW by remember { mutableIntStateOf(3) }
    var tilesH by remember { mutableIntStateOf(3) }

    val widthCm = tilesW * 25
    val heightCm = tilesH * 25
    val totalTiles = tilesW * tilesH
    val areaCm2 = widthCm * heightCm
    val areaM2 = areaCm2 / 10000.0

    LabSectionCard(
        title = "مصمم السجاد بالبلاطات (ضلع البلاطة = 25 سم)",
        subtitle = "جرّب السجاد المربع (2×2، 3×3، 4×4، 5×5) أو المستطيل (مثل 18 بلاطة):",
        accentColor = accent
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(2 to 2, 3 to 3, 4 to 4, 3 to 6).forEach { (w, h) ->
                LabChip(
                    selected = tilesW == w && tilesH == h,
                    onClick = { tilesW = w; tilesH = h; onComplete() },
                    accentColor = accent,
                    label = { Text("${w}×${h}") }
                )
            }
        }

        Text("عرض السجادة: $tilesW بلاطة ($widthCm سم)", fontWeight = FontWeight.SemiBold)
        LabSlider(value = tilesW.toFloat(), onValueChange = { tilesW = it.roundToInt().coerceAtLeast(1); onComplete() }, accentColor = accent, valueRange = 1f..8f, steps = 6)

        Text("طول السجادة: $tilesH بلاطة ($heightCm سم)", fontWeight = FontWeight.SemiBold)
        LabSlider(value = tilesH.toFloat(), onValueChange = { tilesH = it.roundToInt().coerceAtLeast(1); onComplete() }, accentColor = accent, valueRange = 1f..8f, steps = 6)

        LabCanvasStage(accentColor = accent) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                val cell = minOf((size.width - 32f) / tilesW, (size.height - 16f) / tilesH, 36f)
                val startX = (size.width - cell * tilesW) / 2f
                val startY = (size.height - cell * tilesH) / 2f
                for (r in 0 until tilesH) {
                    for (c in 0 until tilesW) {
                        val checker = (r + c) % 2 == 0
                        val tileColor = if (checker) accent else LabPurple.copy(alpha = 0.85f)
                        drawRoundRect(
                            color = tileColor,
                            topLeft = Offset(startX + c * cell + 1f, startY + r * cell + 1f),
                            size = Size(cell - 2.5f, cell - 2.5f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill("عدد البلاط", "$totalTiles بلاطة", accent, Modifier.weight(1f))
            MetricPill("الأبعاد", "$widthCm×$heightCm سم", LabCyan, Modifier.weight(1f))
            MetricPill("المساحة", "$areaCm2 سم²\n(${"%.2f".format(areaM2)} م²)", LabSuccess, Modifier.weight(1.1f))
        }
    }
}
