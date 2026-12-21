package com.rider.rublocker

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class TransparentKeyboardService : InputMethodService() {
    private val skyBlue = Color.rgb(135, 206, 250)

    override fun onCreateInputView(): View {
        makeImeWindowTransparent()

        val keyboard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(4, 4, 4, 8)
            setBackgroundColor(Color.TRANSPARENT)
        }

        val rows = listOf(
            listOf("Q","W","E","R","T","Y","U","I","O","P"),
            listOf("A","S","D","F","G","H","J","K","L"),
            listOf("⇧","Z","X","C","V","B","N","M","⌫"),
            listOf("?123",",","SPACE",".","↵")
        )
        rows.forEachIndexed { rowIndex, keys ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                setBackgroundColor(Color.TRANSPARENT)
            }
            keys.forEach { key ->
                val label = if (key == "SPACE") " " else key
                val keyView = TextView(this).apply {
                    text = if (key == "SPACE") "space" else key
                    textSize = if (key == "SPACE") 13f else 17f
                    typeface = Typeface.MONOSPACE
                    setTextColor(skyBlue)
                    gravity = Gravity.CENTER
                    setPadding(3, 12, 3, 12)
                    setBackgroundColor(Color.TRANSPARENT)
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { handleKey(label, rowIndex) }
                }
                val weight = if (key == "SPACE") 4f else 1f
                row.addView(keyView, LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, weight
                ))
            }
            keyboard.addView(row, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        }
        keyboard.setBackgroundColor(Color.TRANSPARENT)
        return keyboard
    }

    override fun onStartInputView(info: android.view.inputmethod.EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        makeImeWindowTransparent()
    }

    private fun makeImeWindowTransparent() {
        window?.window?.let { imeWindow ->
            imeWindow.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            imeWindow.decorView.setBackgroundColor(Color.TRANSPARENT)
            imeWindow.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            imeWindow.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
            imeWindow.navigationBarColor = Color.TRANSPARENT
        }
    }

    private fun handleKey(key: String, rowIndex: Int) {
        val connection = currentInputConnection ?: return
        when (key) {
            "⌫" -> connection.deleteSurroundingText(1, 0)
            "↵" -> {
                val action = currentInputEditorInfo?.imeOptions?.and(
                    android.view.inputmethod.EditorInfo.IME_MASK_ACTION
                ) ?: android.view.inputmethod.EditorInfo.IME_ACTION_NONE
                if (action != android.view.inputmethod.EditorInfo.IME_ACTION_NONE) {
                    connection.performEditorAction(action)
                } else connection.commitText("\n", 1)
            }
            "⇧" -> { /* Terminal commands are case-insensitive. */ }
            "?123" -> connection.commitText("?123", 1)
            " " -> connection.commitText(" ", 1)
            else -> connection.commitText(key, 1)
        }
    }
}
