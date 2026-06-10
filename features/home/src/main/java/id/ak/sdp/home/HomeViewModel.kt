package id.ak.sdp.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.ak.sdp.domain.entity.TaskStatus
import id.ak.sdp.domain.usecase.GetAllTaskStatus
import id.ak.sdp.domain.usecase.GetAllTasks
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getAllTaskStatusUseCase: GetAllTaskStatus,
    private val getAllTasksUseCase: GetAllTasks
) : ViewModel() {
    private val _selectedTaskStatus = MutableStateFlow(listOf<TaskStatus>())
    val selectedTaskStatus = _selectedTaskStatus.asStateFlow()

    private val _taskStatus = MutableStateFlow(listOf<TaskStatus>())
    val taskStatus = _taskStatus.asStateFlow()

    val tasks = selectedTaskStatus.flatMapLatest {
        val ids = it.map { it.id }
        getAllTasksUseCase(ids)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun fetchTaskStatus() {
        viewModelScope.launch {
            _taskStatus.value = getAllTaskStatusUseCase()
            _selectedTaskStatus.value = _taskStatus.value
        }
    }

    fun setStatus(taskStatus: TaskStatus) {
        _selectedTaskStatus.value = _selectedTaskStatus.value.let {
            if (taskStatus in it) {
                if (it.size == 1) return@let it
                it.filter { it.id != taskStatus.id }
            } else {
                it + listOf(taskStatus)
            }
        }
    }
}