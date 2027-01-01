package com.afghansmartkeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

class AfghanKeyboardService : InputMethodService() {

    private var languageIndex = 0
    private var shifted = false

    private val languages = listOf(
        listOf(
            listOf("ق","و","ع","ر","ت","ې","ي","ړ","ږ","ژ"),
            listOf("ا","س","د","ف","ګ","ه","ج","ک","ل"),
            listOf("ز","خ","څ","چ","پ","ب","ن","م")
        ),
        listOf(
            listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح"),
            listOf("ش","س","ي","ب","ل","ا","ت","ن","م"),
            listOf("ظ","ط","ذ","د","ز","ر","و","ى")
        ),
        listOf(
            listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح"),
            listOf("ش","س","ي","ب","ل","ا","ت","ن","م"),
            listOf("ظ","ط","ذ","د","ز","ر","و","ى")
        ),
        listOf(
            listOf("q","w","e","r","t","y","u","i","o","p"),
            listOf("a","s","d","f","g","h","j","k","l"),
            listOf("z","x","c","v","b","n","m")
        )
    )

    private val languageNames =
        listOf("پښتو", "فارسی", "العربية", "English")

    override fun onCreateInputView(): View {
        return buildKeyboard()
    }

    private fun buildKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 8, 5, 8)
            setBackgroundColor(Color.rgb(14, 16, 18))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        header.addView(makeButton("AFGHAN SMART", 1f) {
            languageIndex = (languageIndex + 1) % languages.size
            refreshKeyboard()
        })

        header.addView(makeButton(languageNames[languageIndex], 1f) {
            languageIndex = (languageIndex + 1) % languages.size
            refreshKeyboard()
        })

        root.addView(header)

        languages[languageIndex].forEach { row ->
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            row.forEach { key ->
                val shown = if (shifted) key.uppercase() else key
                rowLayout.addView(makeButton(shown, 1f) {
                    currentInputConnection?.commitText(shown, 1)
                    if (shifted) {
                        shifted = false
                        refreshKeyboard()
                    }
                })
            }

            root.addView(rowLayout)
        }

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        controls.addView(makeButton("⇧", 1f) {
            shifted = !shifted
            refreshKeyboard()
        })

        controls.addView(makeButton("123", 1f) {
            currentInputConnection?.commitText("123", 1)
        })

        controls.addView(makeButton("؟", 1f) {
            currentInputConnection?.commitText("؟", 1)
        })

        controls.addView(makeButton("Space", 2f) {
            currentInputConnection?.commitText(" ", 1)
        })

        controls.addView(makeButton("⌫", 1f) {
            currentInputConnection?.deleteSurroundingText(1, 0)
        })

        controls.addView(makeButton("↵", 1f) {
            val info = currentInputEditorInfo
            val action = info?.imeOptions?.and(
                EditorInfo.IME_MASK_ACTION
            ) ?: EditorInfo.IME_ACTION_NONE

            if (action != EditorInfo.IME_ACTION_NONE &&
                action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                currentInputConnection?.performEditorAction(action)
            } else {
                currentInputConnection?.commitText("\n", 1)
            }
        })

        root.addView(controls)

        return root
    }

    private fun makeButton(
        label: String,
        weight: Float,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            textSize = 17f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                    Color.rgb(36, 42, 49)
                )
            )
            isAllCaps = false
            setPadding(1, 2, 1, 2)

            layoutParams = LinearLayout.LayoutParams(
                0,
                dp(49),
                weight
            ).apply {
                setMargins(2, 3, 2, 3)
            }

            setOnClickListener { action() }
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun refreshKeyboard() {
        setInputView(buildKeyboard())
    }
}
