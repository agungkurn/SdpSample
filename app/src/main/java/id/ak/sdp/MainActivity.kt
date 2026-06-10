package id.ak.sdp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import dagger.hilt.android.AndroidEntryPoint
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
        entryProvider = {
            when (it) {
                MainRoute.Home -> NavEntry(it) {
                    HomeScreen(
                        openCreateTask = {
                            backstack.add(MainRoute.Create)
                        },
                        openTaskDetails = {
                            backstack.add(MainRoute.Details(it.id))
                        }
                    )
                }

                MainRoute.Create -> NavEntry(it) {
                }

                is MainRoute.Details -> NavEntry(it) {
                }

                is MainRoute.Edit -> NavEntry(it) {
                }
            }
        }
    )
}