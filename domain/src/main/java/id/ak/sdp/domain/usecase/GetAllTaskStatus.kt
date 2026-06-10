package id.ak.sdp.domain.usecase

import id.ak.sdp.domain.entity.TaskStatus
import id.ak.sdp.domain.repository.TaskRepository
import javax.inject.Inject

class GetAllTaskStatus @Inject constructor(private val repository: TaskRepository) {
    suspend operator fun invoke(): List<TaskStatus> {
        return repository.getStatus()
    }
}