package id.ak.sdp.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ak.sdp.domain.entity.TaskDetails
import id.ak.sdp.features.home.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    openCreateTask: () -> Unit,
    openTaskDetails: (TaskDetails) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel = viewModel<HomeViewModel>()

    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val selectedStatus by viewModel.selectedTaskStatus.collectAsStateWithLifecycle()
    val allStatus by viewModel.taskStatus.collectAsStateWithLifecycle()

    val showStatusInList by remember(allStatus, selectedStatus) {
        derivedStateOf { selectedStatus.size == allStatus.size }
    }

    LaunchedEffect(Unit) {
        viewModel.fetchTaskStatus()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text = stringResource(R.string.home_title))
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = openCreateTask
            ) {
                Icon(
                    painterResource(R.drawable.baseline_add_24),
                    contentDescription = "create task"
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .padding(it)
                .consumeWindowInsets(it)
                .padding(top = 16.dp, start = 16.dp, end = 16.dp)
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                allStatus.forEach {
                    val selected = remember(it, selectedStatus) { it in selectedStatus }

                    FilterChip(
                        selected = selected,
                        label = { Text(text = it.name) },
                        leadingIcon = {
                            AnimatedVisibility(visible = selected) {
                                Icon(
                                    painterResource(id.ak.sdp.common.ui.R.drawable.baseline_check_24),
                                    contentDescription = it.name
                                )
                            }
                        },
                        onClick = {
                            viewModel.setStatus(it)
                        }
                    )
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (tasks.isNotEmpty()) {
                    items(tasks) { task ->
                        TaskItem(
                            modifier = Modifier
                                .fillParentMaxWidth()
                                .animateContentSize(),
                            taskEntity = task,
                            showStatus = showStatusInList,
                            onClick = {
                                openTaskDetails(task)
                            }
                        )
                    }
                } else {
                    item {
                        val status = remember(selectedStatus) {
                            selectedStatus.map { it.name }.joinToString()
                        }
                        Text(text = stringResource(R.string.home_empty_task, status))
                    }
                }
            }
        }
    }
}

@Composable
fun TaskItem(
    taskEntity: TaskDetails,
    showStatus: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = taskEntity.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            taskEntity.description?.let {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (showStatus) {
                val background = remember(taskEntity) {
                    when (taskEntity.statusId) {
                        1 -> Color.Gray
                        2 -> Color.Green.copy(green = .5f)
                        else -> Color.Black
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(background)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = taskEntity.statusName, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}