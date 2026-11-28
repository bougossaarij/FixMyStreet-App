package com.example.fixmystreet.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.fixmystreet.ui.theme.LavenderPale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Affiche une photo stockée en Base64. Un fond lavande s'affiche pendant le décodage. */
@Composable
fun ReportPhoto(
    photoBase64: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val image by produceState<ImageBitmap?>(initialValue = null, photoBase64) {
        value = withContext(Dispatchers.Default) { decodeBase64Image(photoBase64) }
    }

    val bitmap = image
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        Box(modifier = modifier.background(LavenderPale))
    }
}

private fun decodeBase64Image(data: String): ImageBitmap? =
    try {
        val bytes = Base64.decode(data, Base64.NO_WRAP)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (e: IllegalArgumentException) {
        null
    }