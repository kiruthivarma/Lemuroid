package com.swordfish.lemuroid.app.shared.input

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Test builds only: the last gamepad events, shown on top of the game. */
object GamePadDebug {
    private const val MAX_LINES = 10

    val lines = MutableStateFlow<List<String>>(emptyList())

    fun log(line: String) = lines.update { (it + line).takeLast(MAX_LINES) }
}
