package id.ak.sdp.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.ak.sdp.domain.entity.TaskStatus
import id.ak.sdp.domain.usecase.CreateTask
import id.ak.sdp.domain.usecase.GetAllTaskStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateTaskViewModel @Inject constructor(
    private val createTaskUseCase: CreateTask,
    private val getAllTaskStatusUseCase: GetAllTaskStatus
) : ViewModel() {
    private val _taskStatus = MutableStateFlow(listOf<TaskStatus>())
    val taskStatus = _taskStatus.asStateFlow()

    private val _title = MutableStateFlow("")
    val title = _title.asStateFlow()

    private val _description = MutableStateFlow("")
    val description = _description.asStateFlow()

    private val _selectedTaskStatus = MutableStateFlow<TaskStatus?>(null)
    val selectedTaskStatus = _selectedTaskStatus.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved = _saved.asStateFlow()

    fun fetchTaskStatus() {
        viewModelScope.launch {
            _taskStatus.value = getAllTaskStatusUseCase()
            _selectedTaskStatus.value = _taskStatus.value.first()
        }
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

    fun save() {
        viewModelScope.launch {
            createTaskUseCase(
                title = _title.value,
                description = _description.value,
                statusId = _selectedTaskStatus.value?.id ?: 1
            )
            _saved.value = true

            delay(500)
            resetValues()
        }
    }

    private fun resetValues() {
        _saved.value = false
        _title.value = ""
        _description.value = ""
        _selectedTaskStatus.value = _taskStatus.value.first()
    }
}