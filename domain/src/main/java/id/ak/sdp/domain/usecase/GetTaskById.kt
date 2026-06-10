package id.ak.sdp.domain.usecase

import id.ak.sdp.domain.entity.TaskDetails
import id.ak.sdp.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTaskById @Inject constructor(private val repository: TaskRepository) {
    fun asFlow(id: Int): Flow<TaskDetails?> {
        return repository.getTaskByIdFlow(id)
    }

    suspend fun asOneShot(id: Int): TaskDetails? {
        return repository.getTaskById(id)
    }
}