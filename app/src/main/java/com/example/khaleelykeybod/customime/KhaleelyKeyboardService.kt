
package com.example.khaleelykeybod.customime

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

class KhaleelyKeyboardService : InputMethodService() {

    private val letters = listOf(
        "Δ", "ს", "ζ", "δ", "Ξ", "ʃ", "Ց", "ჩ", "¿", "ι",
        "λ", "ℓ", "რ", "ห", "◎", "φ", "ბ", "я", "ξ", "፲",
        "ч", "√", "ฬ", "χ", "უ", "չ"
    )

    private val symbols = listOf(
        "👮", "✴️", "✧", "♻", "◆", "▣",
        "■", "※", "◈", "☑", "🚐", "🏍️"
    )

    private val paleBlue = Color.rgb(218, 239, 250)

    override fun onCreateInputView(): View {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 7, 5, 7)
            setBackgroundColor(paleBlue)
        }

        addRow(layout, symbols, 39)
        addRow(layout, letters.subList(0, 10), 47)
        addRow(layout, letters.subList(10, 20), 47)
        addRow(layout, letters.subList(20, 26), 47)

        val controls = LinearLayout(this)
        controls.orientation = LinearLayout.HORIZONTAL

        addKey(controls, "_", 1f)
        addKey(controls, "⌫", 1f)
        addKey(controls, "SPACE", 3f)
        addKey(controls, "↵", 1f)

        layout.addView(
            controls,
            LinearLayout.LayoutParams(-1, 51)
        )

        return layout
    }

    private fun addRow(
        parent: LinearLayout,
        keys: List<String>,
        height: Int
    ) {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL

        keys.forEach {
            addKey(row, it, 1f)
        }

        parent.addView(
            row,
            LinearLayout.LayoutParams(-1, height).apply {
                bottomMargin = 4
            }
        )
    }

    private fun addKey(
        parent: LinearLayout,
        value: String,
        weight: Float
    ) {
        val key = TextView(this).apply {
            text = value
            textSize = if (value in symbols) 18f else 21f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(28, 54, 68))

            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = 7f
                setStroke(1, Color.rgb(116, 177, 207))
            }

            setOnClickListener {
                val ic = currentInputConnection ?: return@setOnClickListener

                when (value) {
                    "⌫" -> ic.deleteSurroundingText(1, 0)
                    "SPACE" -> ic.commitText(" ", 1)
                    "↵" -> {
                        val action = currentInputEditorInfo?.imeOptions
                            ?.and(EditorInfo.IME_MASK_ACTION)
                        if (action != null &&
                            action != EditorInfo.IME_ACTION_NONE &&
                            action != EditorInfo.IME_ACTION_UNSPECIFIED
                        ) {
                            ic.performEditorAction(action)
                        } else {
                            ic.commitText("\n", 1)
                        }
                    }
                    else -> ic.commitText(value, 1)
                }
            }
        }

        parent.addView(
            key,
            LinearLayout.LayoutParams(0, -1, weight).apply {
                setMargins(2, 0, 2, 0)
            }
        )
    }
}
