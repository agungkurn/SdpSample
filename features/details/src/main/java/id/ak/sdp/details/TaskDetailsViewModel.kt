package id.ak.sdp.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.ak.sdp.domain.entity.TaskDetails
import id.ak.sdp.domain.entity.TaskStatus
import id.ak.sdp.domain.usecase.DeleteTask
import id.ak.sdp.domain.usecase.GetAllTaskStatus
import id.ak.sdp.domain.usecase.GetTaskById
import id.ak.sdp.domain.usecase.UpdateTask
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskDetailsViewModel @Inject constructor(
    private val getAllTaskStatusUseCase: GetAllTaskStatus,
    private val getTaskByIdUseCase: GetTaskById,
    private val updateTaskUseCase: UpdateTask,
    private val deleteTaskUseCase: DeleteTask
) : ViewModel() {
    private val _taskId = MutableStateFlow<Int?>(null)

    val task = _taskId.flatMapLatest {
        it?.let { id ->
            getTaskByIdUseCase.asFlow(id)
        } ?: flowOf(null)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _taskStatus = MutableStateFlow(listOf<TaskStatus>())
    val taskStatus = _taskStatus.asStateFlow()

    private val _statusChanged = MutableStateFlow(false)
    val statusChanged = _statusChanged.asStateFlow()

    private val _deleted = MutableStateFlow(false)
    val deleted = _deleted.asStateFlow()

    fun populateData(taskId: Int) {
        _taskId.value = taskId

        viewModelScope.launch {
            _taskStatus.value = getAllTaskStatusUseCase()
        }
    }

    fun updateStatus(taskStatus: TaskStatus, existingData: TaskDetails) {
        viewModelScope.launch {
            _statusChanged.value = false
            updateTaskUseCase(
                id = existingData.id,
                title = existingData.title,
                description = existingData.description,
                statusId = taskStatus.id
            )
            _statusChanged.value = true
        }
    }

    fun delete() {
        viewModelScope.launch {
            _taskId.value?.let {
                deleteTaskUseCase(it)
                _deleted.value = true
            }

            delay(500)
            reset()
        }
    }

    private fun reset() {
        _deleted.value = false
        _statusChanged.value = false
        _taskId.value = null
    }
}