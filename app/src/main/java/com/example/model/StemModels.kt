package com.example.model

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.MathTerracotta
import com.example.ui.theme.MathTerracottaLuminous
import com.example.ui.theme.MathTerracottaSoft
import com.example.ui.theme.ScienceCobalt
import com.example.ui.theme.ScienceCobaltLuminous
import com.example.ui.theme.ScienceCobaltSoft
import com.example.ui.theme.TechEmerald
import com.example.ui.theme.TechEmeraldLuminous
import com.example.ui.theme.TechEmeraldSoft

enum class SubjectCategory(
    val arabicName: String,
    val accentColor: Color,
    val luminousColor: Color,
    val softColor: Color
) {
    SCIENCE("العلوم", ScienceCobalt, ScienceCobaltLuminous, ScienceCobaltSoft),
    TECHNOLOGY("التكنولوجيا", TechEmerald, TechEmeraldLuminous, TechEmeraldSoft),
    MATHEMATICS("الرياضيات", MathTerracotta, MathTerracottaLuminous, MathTerracottaSoft);

    @Composable
    fun adaptiveAccent(): Color = if (isSystemInDarkTheme()) luminousColor else accentColor
}

enum class LabType {
    WATER_PURIFICATION,
    WIND_CRANE,
    REACTION_TIME,
    HAND_TENDONS,
    STATIC_BALLOON,
    MARBLE_TRACK,
    VIBRATING_ROBOT,
    BIRD_FEEDER,
    TILE_GCF,
    TRUCK_LCM,
    FIELD_FRACTIONS,
    HUMMUS_DECIMALS,
    CARPET_AREA,
    CANDY_SPINNER,
    ICE_CREAM_FRACTIONS,
    STADIUM_DECIMALS,
    BOX_VOLUME,
    PUZZLING_GRAPHS
}

data class GuideQuestion(
    val id: String,
    val sourceSection: String, // e.g., "نشرة الطالب", "التقييم", "التوسع", "تأمل الطالب"
    val question: String,
    val modelAnswer: String,
    val keyConcept: String
)

data class FiveEPhase(
    val phaseName: String,
    val duration: String,
    val summary: String
)

data class StemActivity(
    val id: String,
    val code: String,
    val title: String,
    val unitTitle: String,
    val subject: SubjectCategory,
    val startPage: Int, // 1-based page number in PDF
    val endPage: Int,
    val labType: LabType,
    val badgeTitle: String,
    val overview: String,
    val objectives: List<String>,
    val materials: List<String>,
    val fiveEPlan: List<FiveEPhase>,
    val questions: List<GuideQuestion>
)
