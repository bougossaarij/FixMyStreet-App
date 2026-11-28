package com.example.fixmystreet.ui.report_list.ui_elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.fixmystreet.R
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.ui.components.labelRes
import com.example.fixmystreet.ui.theme.Lavender
import com.example.fixmystreet.ui.theme.VioletDark

@Composable
fun CategoryFilterRow(
    selected: ReportCategory?,
    onSelected: (ReportCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterOption(
                label = stringResource(R.string.report_filter_all),
                selected = selected == null,
                onClick = { onSelected(null) }
            )
        }
        items(ReportCategory.entries) { category ->
            FilterOption(
                label = stringResource(category.labelRes()),
                selected = selected == category,
                onClick = { onSelected(category) }
            )
        }
    }
}

@Composable
fun StatusFilterRow(
    selected: ReportStatus?,
    onSelected: (ReportStatus?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterOption(
                label = stringResource(R.string.report_filter_all_statuses),
                selected = selected == null,
                onClick = { onSelected(null) }
            )
        }
        items(ReportStatus.entries) { status ->
            FilterOption(
                label = stringResource(status.labelRes()),
                selected = selected == status,
                onClick = { onSelected(status) }
            )
        }
    }
}

@Composable
private fun FilterOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Lavender,
            selectedLabelColor = VioletDark
        )
    )
}