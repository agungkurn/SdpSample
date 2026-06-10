package id.ak.sdp.edit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ak.sdp.features.edit.R
import id.ak.sdp.ui.compsables.ConfirmChangesDialog
import id.ak.sdp.ui.compsables.TaskStatusDropdown

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskScreen(
    taskId: Int,
    close: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel = viewModel<EditTaskViewModel>()

    val taskStatus by viewModel.taskStatus.collectAsStateWithLifecycle()
    val taskStatusDisplay by remember {
        derivedStateOf {
            taskStatus.map { it.name }
        }
    }

    val selectedStatus by viewModel.selectedTaskStatus.collectAsStateWithLifecycle()
    val selectedStatusIndex = remember(taskStatus, selectedStatus) {
        taskStatus.indexOf(selectedStatus).takeIf { it > -1 }
    }

    val title by viewModel.title.collectAsStateWithLifecycle()
    val description by viewModel.description.collectAsStateWithLifecycle()

    val existingData by viewModel.currentTask.collectAsStateWithLifecycle()
    val hasUnsavedChanges by remember {
        derivedStateOf {
            existingData?.let {
                title != it.title || selectedStatus?.id != it.statusId || description != it.description
            } == true
        }
    }

    val saved by viewModel.saved.collectAsStateWithLifecycle()

    var showUnsavedChangesDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.prefill(taskId)
    }

    LaunchedEffect(saved) {
        if (saved) {
            close()
        }
    }

    BackHandler(enabled = hasUnsavedChanges) {
        showUnsavedChangesDialog = true
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text = stringResource(R.string.edit_title))
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            painterResource(id.ak.sdp.common.ui.R.drawable.outline_arrow_back_24),
                            contentDescription = "back"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (title.isNotBlank() && selectedStatus != null) {
                FloatingActionButton(onClick = viewModel::save) {
                    Icon(
                        painterResource(id.ak.sdp.common.ui.R.drawable.baseline_check_24),
                        contentDescription = "done"
                    )
                }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .padding(it)
                .consumeWindowInsets(it)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TaskStatusDropdown(
                text = selectedStatus?.name.orEmpty(),
                items = taskStatusDisplay,
                selectedIndex = selectedStatusIndex,
                onClick = {
                    viewModel.selectStatus(taskStatus[it])
                }
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = title,
                onValueChange = viewModel::setTitle,
                label = {
                    Text(text = stringResource(R.string.create_title_label))
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                )
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = description,
                onValueChange = viewModel::setDescription,
                label = { Text(text = stringResource(R.string.create_description_label)) },
                minLines = 3,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                )
            )
        }

        if (showUnsavedChangesDialog) {
            ConfirmChangesDialog(
                onDismiss = { showUnsavedChangesDialog = false },
                onConfirm = {
                    viewModel.save()
                    showUnsavedChangesDialog = false
                    close()
                },
                onDeny = {
                    showUnsavedChangesDialog = false
                    close()
                }
            )
        }
    }
}