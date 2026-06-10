package id.ak.sdp.data.room_entity

import androidx.room.Entity
import id.ak.sdp.domain.entity.TaskDetails

@Entity
data class TaskDetailsEntity(
    val id: Int,
    val title: String,
    val description: String?,
    val statusId: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val statusName: String
)

fun TaskDetailsEntity.toDomain() = TaskDetails(
    id = id,
    title = title,
    description = description,
    statusId = statusId,
    createdAt = createdAt,
    updatedAt = updatedAt,
    statusName = statusName
)
