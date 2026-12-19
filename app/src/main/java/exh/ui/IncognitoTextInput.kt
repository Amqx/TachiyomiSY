package exh.ui

import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.PlatformTextInputMethodRequest
import androidx.core.view.inputmethod.EditorInfoCompat
import eu.kanade.domain.base.BasePreferences
import tachiyomi.presentation.core.util.collectAsState

/**
 * SY-specific file
 *
 * Adds [EditorInfoCompat.IME_FLAG_NO_PERSONALIZED_LEARNING] to every Compose text field below it while
 * [BasePreferences.incognitoMode] is on, the Compose counterpart of `EditText.setIncognito`. The flag is read when
 * the keyboard connects, so a field that already has focus picks up a change the next time it is focused.
 * Some IMEs may not respect this flag.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun IncognitoTextInput(
    basePreferences: BasePreferences,
    content: @Composable () -> Unit,
) {
    val incognito by basePreferences.incognitoMode.collectAsState()
    InterceptPlatformTextInput(
        interceptor = { request, nextHandler ->
            val modifiedRequest = object : PlatformTextInputMethodRequest {
                override fun createInputConnection(outAttributes: EditorInfo): InputConnection {
                    val inputConnection = request.createInputConnection(outAttributes)
                    if (incognito) {
                        outAttributes.imeOptions = outAttributes.imeOptions or
                            EditorInfoCompat.IME_FLAG_NO_PERSONALIZED_LEARNING
                    }
                    return inputConnection
                }
            }
            nextHandler.startInputMethod(modifiedRequest)
        },
        content = content,
    )
}
