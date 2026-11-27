package com.example.fixmystreet.common.extensions

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp

/**
 * Fait chevaucher l'élément sur le contenu placé juste au-dessus de lui,
 * tout en réduisant d'autant l'espace qu'il occupe dans la mise en page.
 */
fun Modifier.overlapTop(overlap: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val overlapPx = overlap.roundToPx()
    layout(placeable.width, placeable.height - overlapPx) {
        placeable.placeRelative(0, -overlapPx)
    }
}