package id.temuin.app.data.repository

import id.temuin.app.data.model.Category
import id.temuin.app.data.model.ReportDetail
import id.temuin.app.data.model.ReportItem

interface ReportRepository {

    suspend fun getCategories(): Result<List<Category>>

    suspend fun getReports(
        type: String? = null,
        categoryId: Int? = null,
        query: String? = null,
        limit: Long = 20,
        offset: Long = 0,
        sortDescending: Boolean = true
    ): Result<List<ReportItem>>

    suspend fun getReportDetail(reportId: String): Result<ReportDetail>

    suspend fun createReport(
        reportId: String,
        type: String,
        categoryId: Int,
        title: String,
        description: String?,
        locationName: String,
        lat: Double? = null,
        lng: Double? = null,
        eventAt: String,
        custodyNote: String? = null,
        photoBytesList: List<ByteArray>,
        question: String,
        answerKey: String
    ): Result<String>

    fun getPublicPhotoUrl(storagePath: String): String

    fun getPublicAvatarUrl(avatarPath: String): String
}
