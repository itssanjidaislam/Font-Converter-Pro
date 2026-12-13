package com.fontconverterpro.keyboard.service

import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import com.fontconverterpro.keyboard.actions.Composer
import com.fontconverterpro.typing.dictionary.Dictionary

/** Plain Views for low latency. Nothing typed is stored, logged or sent anywhere. */
class BanglaKeyboardService : InputMethodService() {
    private val composer = Composer()
    private val handler = Handler(Looper.getMainLooper())
    private var bangla = true
    private var shift = false
    private var symbols = false
    private var sensitive = false
    private var vibrate = true
    private var candidateRow: LinearLayout? = null
    private var root: LinearLayout? = null

    private val dark get() =
        resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
    private val textColor get() = if (dark) Color.WHITE else Color.rgb(24, 32, 30)
    private val keyColor get() = if (dark) Color.rgb(38, 49, 46) else Color.WHITE
    private val boardColor get() = if (dark) Color.rgb(15, 21, 19) else Color.rgb(222, 230, 227)

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onCreateInputView(): View = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        root = this
        render()
    }

    override fun onStartInput(info: EditorInfo, restarting: Boolean) {
        super.onStartInput(info, restarting)
        composer.clear()
        val words = Dictionary.load(this)
        composer.lookup = words::lookup
        val prefs = getSharedPreferences("keyboard", MODE_PRIVATE)
        bangla = prefs.getBoolean("bangla", true)
        vibrate = prefs.getBoolean("vibrate", true)
        val type = info.inputType
        val variation = type and InputType.TYPE_MASK_VARIATION
        val textClass = type and InputType.TYPE_MASK_CLASS
        sensitive = textClass == InputType.TYPE_CLASS_TEXT && variation in listOf(
            InputType.TYPE_TEXT_VARIATION_PASSWORD, InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD, InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_URI,
        ) || textClass == InputType.TYPE_CLASS_NUMBER && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
        symbols = textClass == InputType.TYPE_CLASS_NUMBER || textClass == InputType.TYPE_CLASS_PHONE
        shift = false
    }

    override fun onStartInputView(info: EditorInfo, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        render()
    }

    override fun onFinishInput() {
        composer.clear()
        super.onFinishInput()
    }

    override fun onUpdateSelection(
        oldSelStart: Int, oldSelEnd: Int, newSelStart: Int, newSelEnd: Int, candidatesStart: Int, candidatesEnd: Int,
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        // The user moved the cursor away from the word being composed.
        if (!composer.isEmpty && (newSelStart != candidatesEnd || newSelEnd != candidatesEnd)) {
            composer.clear()
            currentInputConnection?.finishComposingText()
            showCandidates()
        }
    }

    private val phonetic get() = bangla && !sensitive

    private fun render() {
        val view = root ?: return
        view.removeAllViews()
        view.setBackgroundColor(boardColor)
        view.setPadding(dp(3), dp(3), dp(3), dp(6))

        val row = LinearLayout(this).also { candidateRow = it }
        view.addView(HorizontalScrollView(this).apply { addView(row) }, LinearLayout.LayoutParams(-1, dp(44)))
        showCandidates()

        val letters = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
        val rows = if (symbols) listOf("1234567890", "@#৳%&-+()/", "*\"':;!?=_^")
        else listOf("1234567890") + letters
        rows.forEachIndexed { index, chars ->
            val line = newRow(view)
            val isLast = index == rows.lastIndex
            if (isLast && !symbols) key(line, if (shift) "⬆" else "⇧", 1.5f) { shift = !shift; render() }
            chars.forEach { c ->
                val shown = if (shift) c.uppercaseChar() else c
                key(line, shown.toString()) { typeChar(shown) }
            }
            if (isLast) key(line, "⌫", 1.5f, repeat = true) { backspace() }
        }
        val bottom = newRow(view)
        key(bottom, if (symbols) "ABC" else "?123", 1.5f) { symbols = !symbols; render() }
        key(bottom, if (sensitive) "EN" else if (bangla) "বাং" else "EN", 1.3f) {
            finishWord(); bangla = !bangla; render()
        }
        key(bottom, ",") { typeChar(',') }
        key(bottom, if (phonetic) "বাংলা" else "English", 4f) { finishWord(); commit(" ") }
        key(bottom, if (phonetic) "।" else ".") { typeChar('.') }
        key(bottom, "⏎", 1.5f) { enter() }
    }

    private fun newRow(parent: LinearLayout) = LinearLayout(this).also {
        parent.addView(it, LinearLayout.LayoutParams(-1, dp(if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) 36 else 50)))
    }

    private fun key(row: LinearLayout, label: String, weight: Float = 1f, repeat: Boolean = false, action: () -> Unit) {
        val view = TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = if (label.length > 2) 14f else 20f
            setTextColor(textColor)
            background = GradientDrawable().apply { setColor(keyColor); cornerRadius = dp(8).toFloat() }
            isClickable = true
            contentDescription = label
        }
        if (repeat) {
            val again = object : Runnable {
                override fun run() {
                    action()
                    handler.postDelayed(this, 60)
                }
            }
            view.setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        tap(v)
                        action()
                        handler.postDelayed(again, 400)
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> handler.removeCallbacks(again)
                }
                true
            }
        } else {
            view.setOnClickListener {
                tap(it)
                action()
            }
        }
        row.addView(view, LinearLayout.LayoutParams(0, -1, weight).apply { setMargins(dp(2), dp(3), dp(2), dp(3)) })
    }

    private fun tap(view: View) {
        if (vibrate) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    private fun showCandidates() {
        val row = candidateRow ?: return
        row.removeAllViews()
        composer.candidates().forEach { word ->
            row.addView(TextView(this).apply {
                text = word
                textSize = 18f
                gravity = Gravity.CENTER
                setTextColor(textColor)
                setPadding(dp(18), 0, dp(18), 0)
                setOnClickListener {
                    currentInputConnection?.commitText("$word ", 1)
                    composer.clear()
                    showCandidates()
                }
            }, LinearLayout.LayoutParams(-2, dp(44)))
        }
    }

    private fun typeChar(c: Char) {
        if (phonetic && composer.accepts(c)) {
            composer.type(c)
            currentInputConnection?.setComposingText(composer.bangla, 1)
            showCandidates()
        } else {
            finishWord()
            val text = if (!phonetic) c.toString()
            else when (c) {
                '.' -> "।"
                in '0'..'9' -> ('০' + (c - '0')).toString()
                else -> c.toString()
            }
            commit(text)
        }
        if (shift) { shift = false; render() }
    }

    private fun commit(text: String) {
        currentInputConnection?.commitText(text, 1)
    }

    private fun finishWord() {
        if (composer.isEmpty) return
        currentInputConnection?.finishComposingText()
        composer.clear()
        showCandidates()
    }

    private fun backspace() {
        if (composer.isEmpty) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            return
        }
        composer.backspace()
        if (composer.isEmpty) currentInputConnection?.commitText("", 1)
        else currentInputConnection?.setComposingText(composer.bangla, 1)
        showCandidates()
    }

    private fun enter() {
        finishWord()
        val options = currentInputEditorInfo?.imeOptions ?: 0
        val action = options and EditorInfo.IME_MASK_ACTION
        if (options and EditorInfo.IME_FLAG_NO_ENTER_ACTION == 0 &&
            action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED
        ) currentInputConnection?.performEditorAction(action)
        else sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
