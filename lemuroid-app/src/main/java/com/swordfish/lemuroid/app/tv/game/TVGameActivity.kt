package com.swordfish.lemuroid.app.tv.game

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.shared.game.BaseGameActivity
import com.swordfish.lemuroid.app.shared.game.BaseGameScreenViewModel
import com.swordfish.lemuroid.app.shared.input.GamePadDebug
import com.swordfish.lemuroid.app.tv.gamemenu.TVGameMenuActivity
import com.swordfish.lemuroid.common.coroutines.launchOnState
import com.swordfish.lemuroid.common.coroutines.safeCollect
import com.swordfish.lemuroid.common.displayToast
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter

class TVGameActivity : BaseGameActivity() {
    override fun getDialogClass() = TVGameMenuActivity::class.java

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initializeFlows()
        showGamePadDebug()
    }

    private fun showGamePadDebug() {
        val view =
            TextView(this).apply {
                setTextColor(Color.GREEN)
                setBackgroundColor(Color.argb(200, 0, 0, 0))
                textSize = 14f
                isFocusable = false
            }
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT
        val params = FrameLayout.LayoutParams(wrap, wrap, Gravity.TOP or Gravity.START)
        params.setMargins(48, 32, 48, 32)
        addContentView(view, params)

        launchOnState(Lifecycle.State.CREATED) {
            combine(inputDeviceManager.getEnabledInputsObservable(), GamePadDebug.lines) { devices, lines ->
                val players = devices.mapIndexed { index, device -> "P${index + 1}=${device.name}#${device.id}" }
                val header = "TEST 2 WITH FIX, Android ${Build.VERSION.RELEASE}: press Start"
                listOf(header, "GAMEPADS: ${players.ifEmpty { listOf("none") }.joinToString()}") + lines
            }.safeCollect { view.text = it.joinToString("\n") }
        }
    }
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.repeatCount == 0) {
            val action = if (event.action == KeyEvent.ACTION_DOWN) "DOWN" else "UP"
            val key = KeyEvent.keyCodeToString(event.keyCode)
            val sources = Integer.toHexString(event.device?.sources ?: 0)
            GamePadDebug.log("$action $key scan=${event.scanCode} ${event.device?.name}#${event.deviceId} src=$sources")
        }
        return super.dispatchKeyEvent(event)
    }

    @Composable
    override fun GameScreen(viewModel: BaseGameScreenViewModel) {
        TVGameScreen(viewModel)
    }

    private fun initializeFlows() {
        launchOnState(Lifecycle.State.CREATED) {
            initializeShortcutToastFlow()
        }
    }

    private suspend fun initializeShortcutToastFlow() {
        inputDeviceManager
            .getEnabledInputsObservable()
            .filter { it.isEmpty() }
            .safeCollect {
                displayToast(R.string.tv_game_message_missing_gamepad)
            }
    }
}
