package id.ak.sdp.core

fun String.capitalizeWords(): String {
    return split(" ").joinToString(separator = " ") { it.replaceFirstChar { it.uppercase() } }
}