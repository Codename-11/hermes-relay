package com.hermesandroid.relay.assistant

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.NativeKeyEvent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performKeyPress
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class AssistantMicButtonTest {
    @get:Rule val compose = createComposeRule()

    private var phase by mutableStateOf(AssistantSessionPhase.Speaking)
    private val clicks = mutableListOf<AssistantMicAction>()

    private fun show() = compose.setContent {
        Row {
            TextButton(onClick = {}) { Text("Before") }
            AssistantMicButton(phase) { clicks += it }
            TextButton(onClick = {}) { Text("After") }
        }
    }

    private fun mic(label: String) = compose.onNodeWithContentDescription(label)

    @Test
    fun touchPressThatOutlivesTheShownActionDoesNotClick() {
        show()
        mic("Stop speaking").performTouchInput { down(center) }
        phase = AssistantSessionPhase.Idle
        compose.waitForIdle()
        mic("Start listening").performTouchInput { up() }
        compose.waitForIdle()
        assertEquals(emptyList<AssistantMicAction>(), clicks)

        mic("Start listening").performTouchInput { down(center); up() }
        compose.waitForIdle()
        assertEquals(listOf(AssistantMicAction.Start), clicks)
    }

    @Test
    fun keyPressThatOutlivesTheShownActionDoesNotClick() {
        show()
        mic("Stop speaking").requestFocus().performKeyInput { keyDown(Key.Enter) }
        phase = AssistantSessionPhase.Idle
        compose.waitForIdle()
        mic("Start listening").performKeyInput { keyUp(Key.Enter) }
        compose.waitForIdle()
        assertEquals(emptyList<AssistantMicAction>(), clicks)
    }

    @Test
    fun keyboardFocusSurvivesActionChanges() {
        show()
        mic("Stop speaking").requestFocus().performKeyInput { pressKey(Key.Enter) }
        phase = AssistantSessionPhase.Idle
        compose.waitForIdle()
        mic("Start listening").assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        phase = AssistantSessionPhase.Listening
        compose.waitForIdle()
        mic("Stop and submit").assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        compose.waitForIdle()
        assertEquals(
            listOf(AssistantMicAction.Interrupt, AssistantMicAction.Start, AssistantMicAction.Stop),
            clicks,
        )
    }

    @Test
    fun accessibilityClicksFollowTheShownAction() {
        show()
        mic("Stop speaking").performSemanticsAction(SemanticsActions.OnClick)
        phase = AssistantSessionPhase.Idle
        compose.waitForIdle()
        mic("Start listening").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        assertEquals(listOf(AssistantMicAction.Interrupt, AssistantMicAction.Start), clicks)
    }

    @Test
    fun repeatedKeyDownKeepsTheActionShownWhenThePressBegan() {
        show()
        val enter = android.view.KeyEvent.KEYCODE_ENTER
        mic("Stop speaking").requestFocus()
            .performKeyPress(KeyEvent(NativeKeyEvent(0L, 0L, NativeKeyEvent.ACTION_DOWN, enter, 0)))
        phase = AssistantSessionPhase.Idle
        compose.waitForIdle()
        val start = mic("Start listening")
        start.performKeyPress(KeyEvent(NativeKeyEvent(0L, 0L, NativeKeyEvent.ACTION_DOWN, enter, 1)))
        start.performKeyPress(KeyEvent(NativeKeyEvent(0L, 0L, NativeKeyEvent.ACTION_UP, enter, 0)))
        compose.waitForIdle()
        assertEquals(emptyList<AssistantMicAction>(), clicks)
    }

    @Test
    fun focusMovingDuringAStaleTouchDoesNotLetTheReleaseClick() {
        show()
        mic("Stop speaking").requestFocus()
        mic("Stop speaking").performTouchInput { down(center) }
        phase = AssistantSessionPhase.Idle
        compose.waitForIdle()
        compose.onNodeWithText("After").requestFocus()
        compose.waitForIdle()
        mic("Start listening").performTouchInput { up() }
        compose.waitForIdle()
        assertEquals(emptyList<AssistantMicAction>(), clicks)
    }

    @Test
    fun accessibilityClickDuringAStaleTouchIsNotDropped() {
        show()
        mic("Stop speaking").performTouchInput { down(center) }
        phase = AssistantSessionPhase.Idle
        compose.waitForIdle()
        mic("Start listening").performSemanticsAction(SemanticsActions.OnClick)
        phase = AssistantSessionPhase.Listening
        compose.waitForIdle()
        mic("Stop and submit").performTouchInput { up() }
        compose.waitForIdle()
        assertEquals(listOf(AssistantMicAction.Start), clicks)
    }

    @Test
    fun aTouchThatStaysOnOneActionStillClicksAfterAnEarlierStaleTouch() {
        show()
        mic("Stop speaking").performTouchInput { down(center) }
        phase = AssistantSessionPhase.Idle
        compose.waitForIdle()
        mic("Start listening").performTouchInput { up() }
        mic("Start listening").performTouchInput { down(center) }
        mic("Start listening").performTouchInput { up() }
        compose.waitForIdle()
        assertEquals(listOf(AssistantMicAction.Start), clicks)
    }
}
