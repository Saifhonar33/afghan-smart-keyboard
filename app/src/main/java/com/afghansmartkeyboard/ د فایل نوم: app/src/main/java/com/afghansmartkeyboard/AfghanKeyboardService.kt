
package com.afghansmartkeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.KeyEvent
import android.widget.LinearLayout
import android.widget.TextView

class AfghanKeyboardService : InputMethodService() {

    private val background = Color.rgb(14, 16, 18)
    private val keyColor = Color.rgb(35, 40, 46)
    private val gold = Color.rgb(201, 177, 128)
    private val white = Color.WHITE

    private var language = 0
    private var shift = false
    private var symbols = false

    private val languages = listOf(
        listOf(
            listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"),
            listOf("ش","س","ی","ب","ل","ا","ت","ن","م","ک","ګ"),
            listOf("ظ","ط","ژ","ز","ر","ذ","د","پ","و","ږ")
        ),
        listOf(
            listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"),
            listOf("ش","س","ی","ب","ل","ا","ت","ن","م","ک"),
            listOf("ظ","ط","ز","ر","ذ","د","پ","و")
        ),
        listOf(
            listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"),
            listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك"),
            listOf("ظ","ط","ز","ر","ذ","د","پ","و")
        ),
        listOf(
            listOf("q","w","e","r","t","y","u","i","o","p"),
            listOf("a","s","d","f","g","h","j","k","l"),
            listOf("⇧","z","x","c","v","b","n","m","⌫")
        )
    )

    override fun onCreateInputView(): View {
        return createKeyboard()
    }

    private fun createKeyboard(): View {
        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(4, 8, 4, 8)
            setBackgroundColor(background)
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        addKey(toolbar, "AFGHAN", gold) {
            language = (language + 1) % 4
            symbols = false
            refresh()
        }

        addKey(toolbar, "123", white) {
            symbols = !symbols
            refresh()
        }

        addKey(toolbar, "⇧", white) {
            shift = !shift
            refresh()
        }

        main.addView(toolbar)

        val rows = if (symbols) {
            listOf(
                listOf("1","2","3","4","5","6","7","8","9","0"),
                listOf("@","#","$","%","&","-","+","(",")","/"),
                listOf("!","?","*","\"","'",";",":","⌫")
            )
        } else {
            languages[language].map { row ->
                row.map {
                    if (language == 3 && shift) it.uppercase()
                    else it
                }
            }
        }

        rows.forEach { row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            row.forEach { character ->
                addKey(line, character, white) {
                    when (character) {
                        "⌫" -> deleteCharacter()
                        "⇧" -> {
                            shift = !shift
                            refresh()
                        }
                        else -> commit(character)
                    }
                }
            }

            main.addView(line)
        }

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        addKey(bottom, "پښتو", gold) {
            language = 0
            symbols = false
            refresh()
        }

        addKey(bottom, "فارسی", white) {
            language = 1
            symbols = false
            refresh()
        }

        addKey(bottom, "عربي", white) {
            language = 2
            symbols = false
            refresh()
        }

        addKey(bottom, "EN", white) {
            language = 3
            symbols = false
            refresh()
        }

        addKey(bottom, "SPACE", white) {
            commit(" ")
        }

        addKey(bottom, "↵", gold) {
            currentInputConnection?.sendKeyEvent(
                KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER)
            )
        }

        main.addView(bottom)

        return main
    }

    private fun addKey(
        parent: LinearLayout,
        label: String,
        color: Int,
        action: () -> Unit
    ) {
        val button = TextView(this).apply {
            text = label
            textSize = if (label.length > 2) 12f else 20f
            gravity = Gravity.CENTER
            setTextColor(color)
            typeface = Typeface.create(
                "sans-serif",
                Typeface.NORMAL
            )

            background = GradientDrawable().apply {
                setColor(keyColor)
                cornerRadius = 9f
                setStroke(1, Color.rgb(55, 60, 67))
            }

            setOnClickListener {
                action()
            }
        }

        val params = LinearLayout.LayoutParams(
            0,
            52,
            1f
        )

        params.setMargins(2, 3, 2, 3)
        parent.addView(button, params)
    }

    private fun commit(value: String) {
        currentInputConnection?.commitText(value, 1)

        if (language == 3 && shift) {
            shift = false
            refresh()
        }
    }

    private fun deleteCharacter() {
        currentInputConnection?.deleteSurroundingText(1, 0)
    }

    private fun refresh() {
        setInputView(createKeyboard())
    }
}
