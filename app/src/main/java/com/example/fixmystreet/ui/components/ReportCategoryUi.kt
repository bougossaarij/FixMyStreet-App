package com.example.fixmystreet.ui.components

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.fixmystreet.R
import com.example.fixmystreet.domain.models.ReportCategory

@StringRes
fun ReportCategory.labelRes(): Int = when (this) {
    ReportCategory.ROADS -> R.string.category_roads
    ReportCategory.LIGHTING -> R.string.category_lighting
    ReportCategory.WASTE -> R.string.category_waste
    ReportCategory.WATER -> R.string.category_water
    ReportCategory.SIDEWALKS -> R.string.category_sidewalks
    ReportCategory.OTHER -> R.string.category_other
}

fun ReportCategory.icon(): ImageVector = when (this) {
    ReportCategory.ROADS -> Icons.Filled.DirectionsCar
    ReportCategory.LIGHTING -> Icons.Filled.Lightbulb
    ReportCategory.WASTE -> Icons.Filled.Delete
    ReportCategory.WATER -> Icons.Filled.WaterDrop
    ReportCategory.SIDEWALKS -> Icons.Filled.Warning
    ReportCategory.OTHER -> Icons.Filled.MoreHoriz
}