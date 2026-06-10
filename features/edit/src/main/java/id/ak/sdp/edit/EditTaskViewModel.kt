package id.ak.sdp.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.ak.sdp.domain.entity.TaskDetails
import id.ak.sdp.domain.entity.TaskStatus
import id.ak.sdp.domain.usecase.GetAllTaskStatus
import id.ak.sdp.domain.usecase.GetTaskById
import id.ak.sdp.domain.usecase.UpdateTask
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditTaskViewModel @Inject constructor(
    private val getAllTaskStatusUseCase: GetAllTaskStatus,
    private val updateTaskUseCase: UpdateTask,
    private val getTaskByIdUseCase: GetTaskById
) : ViewModel() {
    private val _title = MutableStateFlow("")
    val title = _title.asStateFlow()

    private val _description = MutableStateFlow("")
    val description = _description.asStateFlow()

    private val _selectedTaskStatus = MutableStateFlow<TaskStatus?>(null)
    val selectedTaskStatus = _selectedTaskStatus.asStateFlow()

    private val _currentTask = MutableStateFlow<TaskDetails?>(null)
    val currentTask = _currentTask.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved = _saved.asStateFlow()

    private val _taskStatus = MutableStateFlow(listOf<TaskStatus>())
    val taskStatus = _taskStatus.asStateFlow()

    fun setCurrentData(taskDetails: TaskDetails) {
        _currentTask.value = taskDetails
    }

    fun selectStatus(status: TaskStatus) {
        _selectedTaskStatus.value = status
    }

    fun setTitle(title: String) {
        _title.value = title
    }

    fun setDescription(description: String) {
        _description.value = description
    }

    fun prefill(taskId: Int) {
        viewModelScope.launch {
            _taskStatus.value = getAllTaskStatusUseCase()
            _currentTask.value = getTaskByIdUseCase.asOneShot(taskId)
            _currentTask.value?.let { details ->
                _title.value = details.title
                _description.value = details.description.orEmpty()
                _selectedTaskStatus.value = taskStatus.value.firstOrNull {
                    it.id == details.statusId
                }
            }
        }

    }

    fun save() {
        viewModelScope.launch {
            _currentTask.value?.let {
                updateTaskUseCase(
                    id = it.id,
                    title = title.value,
                    description = description.value,
                    statusId = selectedTaskStatus.value?.id ?: 1
                )
                _saved.value = true

                delay(500)
                resetValues()
            }
        }
    }

    private fun resetValues() {
        _saved.value = false
        _title.value = ""
        _description.value = ""
        _selectedTaskStatus.value = _taskStatus.value.first()
    }
}