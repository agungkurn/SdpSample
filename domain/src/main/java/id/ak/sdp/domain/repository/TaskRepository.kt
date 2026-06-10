package id.ak.sdp.domain.repository

import id.ak.sdp.domain.entity.TaskDetails
import id.ak.sdp.domain.entity.TaskStatus
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    suspend fun getStatus(): List<TaskStatus>
    fun getTasks(statusId: List<Int>): Flow<List<TaskDetails>>
    fun getTaskByIdFlow(id: Int): Flow<TaskDetails?>
    suspend fun getTaskById(id: Int): TaskDetails?
    suspend fun createTask(title: String, description: String?, statusId: Int)
    suspend fun updateTask(
        id: Int,
        title: String,
        description: String?,
        statusId: Int
    )

    suspend fun deleteTask(taskId: Int)
}