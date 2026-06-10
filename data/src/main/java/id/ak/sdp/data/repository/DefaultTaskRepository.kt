package id.ak.sdp.data.repository

import id.ak.sdp.data.local.TaskDao
import id.ak.sdp.data.room_entity.TaskEntity
import id.ak.sdp.data.room_entity.TaskStatusEntity
import id.ak.sdp.data.room_entity.toDomain
import id.ak.sdp.domain.entity.TaskDetails
import id.ak.sdp.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DefaultTaskRepository @Inject constructor(private val taskDao: TaskDao) : TaskRepository {
    override suspend fun getStatus(): List<id.ak.sdp.domain.entity.TaskStatus> {
        val fromDb = taskDao.getAllStatus()
        return if (fromDb.isNotEmpty()) {
            fromDb.map { it.toDomain() }
        } else {
            val status = TaskStatusEntity.getStatus()
            taskDao.populateStatus(*status)
            status.map { it.toDomain() }
        }
    }

    override fun getTasks(statusId: List<Int>): Flow<List<TaskDetails>> {
        return taskDao.getAllTasks(statusId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getTaskByIdFlow(id: Int): Flow<TaskDetails?> {
        return taskDao.getTaskByIdFlow(id).map {
            it?.toDomain()
        }
    }

    override suspend fun getTaskById(id: Int): TaskDetails? {
        return taskDao.getTaskById(id)?.toDomain()
    }

    override suspend fun createTask(title: String, description: String?, statusId: Int) {
        taskDao.createTask(
            TaskEntity(
                title = title,
                description = description.takeIf { !it.isNullOrBlank() },
                statusId = statusId,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun updateTask(
        id: Int,
        title: String,
        description: String?,
        statusId: Int
    ) {
        taskDao.updateTask(
            id = id,
            title = title,
            description = description.takeIf { !it.isNullOrBlank() },
            statusId = statusId,
            updatedAt = System.currentTimeMillis()
        )
    }

    override suspend fun deleteTask(taskId: Int) {
        taskDao.deleteTask(taskId)
    }
}