package id.ak.sdp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import dagger.hilt.android.AndroidEntryPoint
import id.ak.sdp.create.CreateTaskScreen
import id.ak.sdp.details.TaskDetailsScreen
import id.ak.sdp.edit.EditTaskScreen
import id.ak.sdp.home.HomeScreen
import id.ak.sdp.ui.theme.SdpSampleTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SdpSampleTheme {
                MainContent()
            }
        }
    }
}

@Composable
fun MainContent(modifier: Modifier = Modifier) {
    val backstack = remember { mutableStateListOf<MainRoute>(MainRoute.Home) }

    NavDisplay(
        modifier = modifier,
        backStack = backstack,
        onBack = backstack::removeLastOrNull,
        transitionSpec = {
            ContentTransform(
                targetContentEnter = slideInVertically { it } + fadeIn(),
                initialContentExit = ExitTransition.None
            )
        },
        popTransitionSpec = {
            ContentTransform(
                targetContentEnter = EnterTransition.None,
                initialContentExit = slideOutVertically { it } + fadeOut()
            )
        },
        predictivePopTransitionSpec = {
            ContentTransform(
                targetContentEnter = EnterTransition.None,
                initialContentExit = slideOutVertically { it } + fadeOut()
            )
        },
        entryProvider = { route ->
            when (route) {
                MainRoute.Home -> NavEntry(route) {
                    HomeScreen(
                        modifier = Modifier.fillMaxSize(),
                        openCreateTask = {
                            backstack.add(MainRoute.Create)
                        },
                        openTaskDetails = {
                            backstack.add(MainRoute.Details(it.id))
                        }
                    )
                }

                MainRoute.Create -> NavEntry(route) {
                    CreateTaskScreen(
                        modifier = Modifier.fillMaxSize(),
                        close = {
                            backstack.removeLastOrNull()
                        },
                        onNavigateUp = {
                            backstack.removeLastOrNull()
                        }
                    )
                }

                is MainRoute.Details -> NavEntry(route) {
                    TaskDetailsScreen(
                        taskId = route.id,
                        close = {
                            backstack.removeLastOrNull()
                        },
                        onNavigateUp = {
                            backstack.removeLastOrNull()
                        },
                        onEdit = {
                            backstack.add(MainRoute.Edit(route.id))
                        }
                    )
                }

                is MainRoute.Edit -> NavEntry(route) {
                    EditTaskScreen(
                        taskId = route.id,
                        close = {
                            backstack.removeLastOrNull()
                        },
                        onNavigateUp = {
                            backstack.removeLastOrNull()
                        }
                    )
                }
            }
        }
    )
}