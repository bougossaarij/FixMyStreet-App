package com.example.fixmystreet.domain.use_cases.reports

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.common.constants.ReportConstants
import com.example.fixmystreet.data.repositories.AuthRepository
import com.example.fixmystreet.data.repositories.ReportRepository
import com.example.fixmystreet.data.repositories.models.ReportException
import com.example.fixmystreet.domain.models.NewReport
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportLocation
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class CreateReportUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        title: String,
        description: String,
        category: ReportCategory?,
        location: ReportLocation?,
        photoUri: String?
    ): Resource<Report> {
        val cleanTitle = title.trim()
        val cleanDescription = description.trim()

        if (photoUri.isNullOrBlank()) {
            return Resource.Error(throwable = ReportException.MissingPhoto)
        }
        if (cleanTitle.isEmpty()) {
            return Resource.Error(throwable = ReportException.EmptyTitle)
        }
        if (cleanTitle.length > ReportConstants.MAX_TITLE_LENGTH) {
            return Resource.Error(
                throwable = ReportException.TitleTooLong
            )
        }
        if (category == null) {
            return Resource.Error(throwable = ReportException.MissingCategory)
        }
        if (cleanDescription.isEmpty()) {
            return Resource.Error(throwable = ReportException.EmptyDescription)
        }
        if (cleanDescription.length > ReportConstants.MAX_DESCRIPTION_LENGTH) {
            return Resource.Error(throwable = ReportException.DescriptionTooLong)
        }
        if (location == null) {
            return Resource.Error(throwable = ReportException.MissingLocation)
        }

        val user = authRepository.currentUser.first()
            ?: return Resource.Error(throwable = ReportException.NotAuthenticated)

        val newReport = NewReport(
            authorId = user.id,
            title = cleanTitle,
            description = cleanDescription,
            category = category,
            location = location,
            photoUri = photoUri
        )
        return reportRepository.createReport(newReport)
    }
}