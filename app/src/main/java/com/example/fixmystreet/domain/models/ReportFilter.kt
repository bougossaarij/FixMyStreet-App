package com.example.fixmystreet.domain.models

data class ReportFilter(
    val query: String = "",
    val category: ReportCategory? = null,
    val status: ReportStatus? = null,
    val authorId: String? = null
)