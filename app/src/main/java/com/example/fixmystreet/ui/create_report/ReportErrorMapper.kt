package com.example.fixmystreet.ui.create_report

import androidx.annotation.StringRes
import com.example.fixmystreet.R
import com.example.fixmystreet.data.repositories.models.ReportException
import com.example.fixmystreet.data.repositories.models.LocationException


@StringRes
fun Throwable?.toReportMessageRes(): Int = when (this) {
    ReportException.MissingPhoto -> R.string.error_report_missing_photo
    ReportException.EmptyTitle -> R.string.error_report_empty_title
    ReportException.MissingCategory -> R.string.error_report_missing_category
    ReportException.EmptyDescription -> R.string.error_report_empty_description
    ReportException.DescriptionTooLong -> R.string.error_report_description_too_long
    ReportException.MissingLocation -> R.string.error_report_missing_location
    ReportException.NotAuthenticated -> R.string.error_report_not_authenticated
    ReportException.PermissionDenied -> R.string.error_report_permission_denied
    ReportException.NotFound -> R.string.error_report_not_found
    ReportException.ImageProcessingFailed -> R.string.error_report_image
    ReportException.NetworkError -> R.string.error_network
    ReportException.AlreadySupported -> R.string.error_report_already_supported
    ReportException.CannotSupportOwnReport -> R.string.error_report_own
    ReportException.NotAdmin -> R.string.error_report_not_admin
    ReportException.StatusUnchanged -> R.string.error_report_status_unchanged
    ReportException.InvalidEstimate -> R.string.error_report_invalid_estimate
    else -> R.string.error_unknown
}
@StringRes
fun Throwable?.toLocationMessageRes(): Int = when (this) {
    LocationException.PermissionDenied -> R.string.error_location_permission
    LocationException.Unavailable -> R.string.error_location_unavailable
    else -> R.string.error_unknown
}