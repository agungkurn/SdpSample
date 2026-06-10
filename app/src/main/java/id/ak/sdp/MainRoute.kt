package id.ak.sdp

sealed class MainRoute {
    data object Home : MainRoute()
    data class Details(val id: Int) : MainRoute()
    data object Create : MainRoute()
    data class Edit(val id: Int) : MainRoute()
}