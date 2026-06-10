package id.ak.sdp.data.room_entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import id.ak.sdp.domain.entity.TaskStatus

@Entity
data class TaskStatusEntity(
    val name: String,
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0
) {
    companion object {
        fun getStatus() = arrayOf(
            TaskStatusEntity(name = "Pending"),
            TaskStatusEntity(name = "Completed")
        )
    }
}

fun TaskStatusEntity.toDomain() = TaskStatus(id = id, name = name)
