package id.ak.sdp.domain.usecase

import id.ak.sdp.domain.entity.TaskDetails
import id.ak.sdp.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllTasks @Inject constructor(private val repository: TaskRepository) {
    operator fun invoke(statusIds: List<Int>): Flow<List<TaskDetails>> {
        return repository.getTasks(statusIds)
    }
}