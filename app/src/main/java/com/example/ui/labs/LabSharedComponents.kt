package com.example.ui.labs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LabType
import com.example.model.StemActivity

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

@Composable
fun LabSectionCard(
    title: String,
    accentColor: Color,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
            if (subtitle != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun MetricPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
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
    accentColor: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = accentColor.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun InteractiveLabHost(
    activity: StemActivity,
    onLabInteracted: () -> Unit
) {
    when (activity.labType) {
        LabType.WATER_PURIFICATION -> WaterPurificationLab(activity.subject.accentColor, onLabInteracted)
        LabType.WIND_CRANE -> WindCraneLab(activity.subject.accentColor, onLabInteracted)
        LabType.REACTION_TIME -> ReactionTimeLab(activity.subject.accentColor, onLabInteracted)
        LabType.HAND_TENDONS -> HandTendonsLab(activity.subject.accentColor, onLabInteracted)
        LabType.STATIC_BALLOON -> StaticBalloonLab(activity.subject.accentColor, onLabInteracted)
        LabType.MARBLE_TRACK -> MarbleTrackLab(activity.subject.accentColor, onLabInteracted)
        LabType.VIBRATING_ROBOT -> VibratingRobotLab(activity.subject.accentColor, onLabInteracted)
        LabType.BIRD_FEEDER -> BirdFeederLab(activity.subject.accentColor, onLabInteracted)
        LabType.TILE_GCF -> TileGcfLab(activity.subject.accentColor, onLabInteracted)
        LabType.TRUCK_LCM -> TruckLcmLab(activity.subject.accentColor, onLabInteracted)
        LabType.FIELD_FRACTIONS -> FieldFractionsLab(activity.subject.accentColor, onLabInteracted)
        LabType.HUMMUS_DECIMALS -> HummusDecimalsLab(activity.subject.accentColor, onLabInteracted)
        LabType.CARPET_AREA -> CarpetAreaLab(activity.subject.accentColor, onLabInteracted)
        LabType.CANDY_SPINNER -> CandySpinnerLab(activity.subject.accentColor, onLabInteracted)
        LabType.ICE_CREAM_FRACTIONS -> IceCreamFractionsLab(activity.subject.accentColor, onLabInteracted)
        LabType.STADIUM_DECIMALS -> StadiumDecimalsLab(activity.subject.accentColor, onLabInteracted)
        LabType.BOX_VOLUME -> BoxVolumeLab(activity.subject.accentColor, onLabInteracted)
        LabType.PUZZLING_GRAPHS -> PuzzlingGraphsLab(activity.subject.accentColor, onLabInteracted)
    }
}
