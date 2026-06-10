package id.ak.sdp.domain.entity

data class TaskDetails(
    val id: Int,
    val title: String,
    val description: String?,
    val statusId: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val statusName: String
)
