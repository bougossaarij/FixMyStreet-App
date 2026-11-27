package com.example.fixmystreet.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.example.fixmystreet.R
import com.example.fixmystreet.ui.theme.VioletDark
import com.example.fixmystreet.ui.theme.VioletPrimary

@Composable
fun BrandText(
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleLarge
) {
    val prefix = stringResource(R.string.brand_prefix)
    val suffix = stringResource(R.string.brand_suffix)

    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = VioletDark)) { append(prefix) }
            withStyle(SpanStyle(color = VioletPrimary)) { append(suffix) }
        },
        style = style,
        modifier = modifier
    )
}