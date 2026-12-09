package dev.banatext.app.data

data class ProjectSummary(
    val id: String,
    val title: String,
    val updatedAt: Long,
    val thumbnailPath: String?,
)
