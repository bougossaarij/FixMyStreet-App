package com.example.fixmystreet.data.repositories.models

sealed class ReportException : Exception() {
    data object MissingPhoto : ReportException()
    data object EmptyTitle : ReportException()
    data object MissingCategory : ReportException()
    data object EmptyDescription : ReportException()
    data object DescriptionTooLong : ReportException()
    data object MissingLocation : ReportException()
    data object NotAuthenticated : ReportException()
    data object NotFound : ReportException()
    data object AlreadySupported : ReportException()
    data object CannotSupportOwnReport : ReportException()
    data object ImageProcessingFailed : ReportException()
    data object PermissionDenied : ReportException()
    data object NetworkError : ReportException()
    data object Unknown : ReportException()
    data object TitleTooLong : ReportException()
    data object NotAdmin : ReportException()
    data object StatusUnchanged : ReportException()
    data object InvalidEstimate : ReportException()
    data object CannotDeleteWithSupporters : ReportException()
    data object InvalidStatusForDeletion : ReportException()
}
