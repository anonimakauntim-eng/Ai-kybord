package uz.aqlliklaviatura.ime

import android.annotation.SuppressLint
import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject

class UzbekAiImeService : InputMethodService() {

    private var webView: WebView? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreateInputView(): View {
        val density = resources.displayMetrics.density
        val kbHeightPx = (272 * density).toInt()

        val wv = WebView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                kbHeightPx
            )
            setBackgroundColor(Color.TRANSPARENT)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER

            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.cacheMode = WebSettings.LOAD_NO_CACHE
            settings.allowFileAccess = true

            addJavascriptInterface(ImeJsBridge(), "AndroidIME")
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    syncEditorStateToJs(currentInputEditorInfo)
                }
            }
            loadUrl("file:///android_asset/keyboard.html")
        }
        webView = wv
        return wv
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        syncEditorStateToJs(info)
        webView?.evaluateJavascript("window.onImeResetView && window.onImeResetView();", null)
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        webView?.evaluateJavascript("window.onImeFinishInput && window.onImeFinishInput();", null)
        super.onFinishInputView(finishingInput)
    }

    private fun isPasswordField(info: EditorInfo?): Boolean {
        val t = info?.inputType ?: return false
        val variation = t and InputType.TYPE_MASK_VARIATION
        return variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
               variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
               variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
               variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
    }

    private fun syncEditorStateToJs(info: EditorInfo?) {
        val sensitive = isPasswordField(info)
        val before = if (sensitive) "" else (currentInputConnection?.getTextBeforeCursor(200, 0)?.toString() ?: "")
        val safe = JSONObject.quote(before)
        mainHandler.post {
            webView?.evaluateJavascript(
                "window.onImeSetInputType && window.onImeSetInputType($sensitive);" +
                "window.onImeStartInput && window.onImeStartInput($safe);",
                null
            )
        }
    }

    inner class ImeJsBridge {
        @JavascriptInterface
        fun commitText(text: String) {
            mainHandler.post {
                currentInputConnection?.commitText(text, 1)
            }
        }

        @JavascriptInterface
        fun deleteSurroundingText(beforeLength: Int, afterLength: Int) {
            mainHandler.post {
                currentInputConnection?.deleteSurroundingText(beforeLength, afterLength)
            }
        }

        @JavascriptInterface
        fun hapticTap() {
            mainHandler.post {
                webView?.performHapticFeedback(
                    HapticFeedbackConstants.KEYBOARD_TAP,
                    HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
                )
            }
        }

        @JavascriptInterface
        fun performEditorAction() {
            mainHandler.post {
                val info = currentInputEditorInfo
                val action = (info?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
                if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                    currentInputConnection?.performEditorAction(action)
                } else {
                    currentInputConnection?.commitText("\n", 1)
                }
            }
        }

        @JavascriptInterface
        fun switchInputMethod() {
            mainHandler.post {
                val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
                imm?.showInputMethodPicker()
            }
        }
    }

    override fun onDestroy() {
        webView?.destroy()
        webView = null
        super.onDestroy()
    }
}
