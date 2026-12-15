package com.example.ui.labs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.BackHand
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Icecream
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LabType
import com.example.model.StemActivity
import com.example.ui.theme.LabError
import com.example.ui.theme.LabErrorLuminous
import com.example.ui.theme.LabGridLineDark
import com.example.ui.theme.LabGridLineLight
import com.example.ui.theme.LabStageDarkBottom
import com.example.ui.theme.LabStageDarkTop
import com.example.ui.theme.LabStageLightBottom
import com.example.ui.theme.LabStageLightTop
import com.example.ui.theme.LabSuccess
import com.example.ui.theme.LabSuccessLuminous
import com.example.ui.theme.LabWarning
import com.example.ui.theme.LabWarningLuminous

fun activityIcon(labType: LabType): ImageVector = when (labType) {
    LabType.WATER_PURIFICATION -> Icons.Rounded.WaterDrop
    LabType.WIND_CRANE -> Icons.Rounded.Air
    LabType.REACTION_TIME -> Icons.Rounded.Timer
    LabType.HAND_TENDONS -> Icons.Rounded.BackHand
    LabType.STATIC_BALLOON -> Icons.Rounded.ElectricBolt
    LabType.MARBLE_TRACK -> Icons.Rounded.Route
    LabType.VIBRATING_ROBOT -> Icons.Rounded.SmartToy
    LabType.BIRD_FEEDER -> Icons.Rounded.Pets
    LabType.TILE_GCF -> Icons.Rounded.GridOn
    LabType.TRUCK_LCM -> Icons.Rounded.LocalShipping
    LabType.FIELD_FRACTIONS -> Icons.Rounded.Park
    LabType.HUMMUS_DECIMALS -> Icons.Rounded.Restaurant
    LabType.CARPET_AREA -> Icons.Rounded.ViewQuilt
    LabType.CANDY_SPINNER -> Icons.Rounded.Casino
    LabType.ICE_CREAM_FRACTIONS -> Icons.Rounded.Icecream
    LabType.STADIUM_DECIMALS -> Icons.Rounded.SportsSoccer
    LabType.BOX_VOLUME -> Icons.Rounded.Inventory2
    LabType.PUZZLING_GRAPHS -> Icons.Rounded.AutoGraph
}

enum class BannerTone {
    ACCENT,
    SUCCESS,
    WARNING,
    ERROR
}

@Composable
fun LabSectionCard(
    title: String,
    accentColor: Color,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val headerTint = if (isDark) accentColor.copy(alpha = 0.16f) else accentColor.copy(alpha = 0.08f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = if (isDark) 0.42f else 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(headerTint, headerTint.copy(alpha = 0.02f))
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 4.dp, height = 20.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(accentColor)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (subtitle != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
fun LabCanvasStage(
    accentColor: Color,
    modifier: Modifier = Modifier,
    showGrid: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val topBg = if (isDark) LabStageDarkTop else LabStageLightTop
    val bottomBg = if (isDark) LabStageDarkBottom else LabStageLightBottom
    val gridColor = if (isDark) LabGridLineDark else LabGridLineLight

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, accentColor.copy(alpha = if (isDark) 0.38f else 0.25f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(colors = listOf(topBg, bottomBg)))
                .drawBehind {
                    if (showGrid) {
                        val step = 24.dp.toPx()
                        var x = step
                        while (x < size.width) {
                            drawLine(
                                color = gridColor.copy(alpha = 0.55f),
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 1f
                            )
                            x += step
                        }
                        var y = step
                        while (y < size.height) {
                            drawLine(
                                color = gridColor.copy(alpha = 0.55f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1f
                            )
                            y += step
                        }
                    }
                }
                .padding(8.dp),
            content = content
        )
    }
}

@Composable
fun MetricPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = if (isDark) 0.18f else 0.09f),
        border = BorderStroke(1.dp, color.copy(alpha = if (isDark) 0.45f else 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun DiscoveryBanner(
    text: String,
    accentColor: Color,
    tone: BannerTone = BannerTone.ACCENT
) {
    val isDark = isSystemInDarkTheme()
    val bannerColor = when (tone) {
        BannerTone.ACCENT -> accentColor
        BannerTone.SUCCESS -> if (isDark) LabSuccessLuminous else LabSuccess
        BannerTone.WARNING -> if (isDark) LabWarningLuminous else LabWarning
        BannerTone.ERROR -> if (isDark) LabErrorLuminous else LabError
    }
    val icon = when (tone) {
        BannerTone.ACCENT -> Icons.Rounded.Info
        BannerTone.SUCCESS -> Icons.Rounded.CheckCircle
        BannerTone.WARNING, BannerTone.ERROR -> Icons.Rounded.Warning
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = bannerColor.copy(alpha = if (isDark) 0.16f else 0.09f),
        border = BorderStroke(1.dp, bannerColor.copy(alpha = if (isDark) 0.45f else 0.30f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.size(32.dp),
                shape = CircleShape,
                color = bannerColor.copy(alpha = 0.18f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = bannerColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun LabChip(
    selected: Boolean,
    onClick: () -> Unit,
    accentColor: Color,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = label,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = accentColor.copy(alpha = if (isDark) 0.28f else 0.14f),
            selectedLabelColor = accentColor,
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            labelColor = MaterialTheme.colorScheme.onSurface
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            selectedBorderColor = accentColor,
            selectedBorderWidth = 1.5.dp,
            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        )
    )
}

@Composable
fun LabSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    accentColor: Color,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        steps = steps,
        enabled = enabled,
        modifier = modifier,
        colors = SliderDefaults.colors(
            thumbColor = accentColor,
            activeTrackColor = accentColor,
            inactiveTrackColor = accentColor.copy(alpha = 0.22f),
            activeTickColor = Color.White.copy(alpha = 0.7f),
            inactiveTickColor = accentColor.copy(alpha = 0.45f)
        )
    )
}

@Composable
fun InteractiveLabHost(
    activity: StemActivity,
    onLabInteracted: () -> Unit
) {
    val labAccent = activity.subject.adaptiveAccent()
    val buttonAccent = activity.subject.accentColor
    when (activity.labType) {
        LabType.WATER_PURIFICATION -> WaterPurificationLab(labAccent, buttonAccent, onLabInteracted)
        LabType.WIND_CRANE -> WindCraneLab(labAccent, buttonAccent, onLabInteracted)
        LabType.REACTION_TIME -> ReactionTimeLab(labAccent, buttonAccent, onLabInteracted)
        LabType.HAND_TENDONS -> HandTendonsLab(labAccent, buttonAccent, onLabInteracted)
        LabType.STATIC_BALLOON -> StaticBalloonLab(labAccent, buttonAccent, onLabInteracted)
        LabType.MARBLE_TRACK -> MarbleTrackLab(labAccent, buttonAccent, onLabInteracted)
        LabType.VIBRATING_ROBOT -> VibratingRobotLab(labAccent, buttonAccent, onLabInteracted)
        LabType.BIRD_FEEDER -> BirdFeederLab(labAccent, buttonAccent, onLabInteracted)
        LabType.TILE_GCF -> TileGcfLab(labAccent, buttonAccent, onLabInteracted)
        LabType.TRUCK_LCM -> TruckLcmLab(labAccent, buttonAccent, onLabInteracted)
        LabType.FIELD_FRACTIONS -> FieldFractionsLab(labAccent, buttonAccent, onLabInteracted)
        LabType.HUMMUS_DECIMALS -> HummusDecimalsLab(labAccent, buttonAccent, onLabInteracted)
        LabType.CARPET_AREA -> CarpetAreaLab(labAccent, buttonAccent, onLabInteracted)
        LabType.CANDY_SPINNER -> CandySpinnerLab(labAccent, buttonAccent, onLabInteracted)
        LabType.ICE_CREAM_FRACTIONS -> IceCreamFractionsLab(labAccent, buttonAccent, onLabInteracted)
        LabType.STADIUM_DECIMALS -> StadiumDecimalsLab(labAccent, buttonAccent, onLabInteracted)
        LabType.BOX_VOLUME -> BoxVolumeLab(labAccent, buttonAccent, onLabInteracted)
        LabType.PUZZLING_GRAPHS -> PuzzlingGraphsLab(labAccent, buttonAccent, onLabInteracted)
    }
}
