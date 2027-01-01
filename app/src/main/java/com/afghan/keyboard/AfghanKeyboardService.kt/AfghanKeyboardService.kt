package com.afghan.keyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.Gravity
import android.graphics.Color
import android.graphics.Typeface
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.inputmethod.EditorInfo

class AfghanKeyboardService : InputMethodService() {

    private var currentLanguage = 0

    private val languages = listOf("پښتو", "دری", "العربية", "English")

    private val rows = listOf(
        listOf("ق","و","ع","ر","ت","ی","ه","پ","ژ"),
        listOf("ا","س","د","ف","ګ","ک","ل","م","ن"),
        listOf("ش","ښ","چ","ج","ځ","ب","ړ","ټ","ډ"),
        listOf("څ","ږ","ڼ","غ","خ","ح","ض","ص")
    )

    override fun onCreateInputView(): View {
        return createKeyboard()
    }

    private fun createKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 8, 5, 8)
            setBackgroundColor(Color.rgb(235, 238, 242))
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val languageButton = Button(this).apply {
            text = languages[currentLanguage]
            textSize = 14f
            setOnClickListener {
                currentLanguage = (currentLanguage + 1) % languages.size
                setInputView(createKeyboard())
            }
        }

        val space = TextView(this).apply {
            text = "AFGHAN SMART KEYBOARD"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.DKGRAY)
        }

        toolbar.addView(languageButton)
        toolbar.addView(space, LinearLayout.LayoutParams(0, 48, 1f))
        root.addView(toolbar)

        val activeRows = when (currentLanguage) {
            0 -> rows
            1 -> listOf(
                listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ"),
                listOf("ح","ج","چ","ش","س","ی","ب","ل","ا"),
                listOf("ت","ن","م","ک","گ","پ","ژ","د")
            )
            2 -> listOf(
                listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ"),
                listOf("ح","ج","د","ر","س","ش","ت","ا"),
                listOf("ب","ل","م","ن","ك","ي","ة","ء")
            )
            else -> listOf(
                listOf("q","w","e","r","t","y","u","i","o","p"),
                listOf("a","s","d","f","g","h","j","k","l"),
                listOf("z","x","c","v","b","n","m")
            )
        }

        for (row in activeRows) {
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            for (letter in row) {
                val key = Button(this).apply {
                    text = letter
                    textSize = 22f
                    isAllCaps = false
                    setTextColor(Color.BLACK)
                    setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(Color.WHITE)
                    )
                    setOnClickListener {
                        currentInputConnection?.commitText(letter, 1)
                    }
                }

                val params = LinearLayout.LayoutParams(
                    0, 58, 1f
                )
                params.setMargins(2, 3, 2, 3)
                line.addView(key, params)
            }

            root.addView(line)
        }

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        fun addAction(label: String, action: () -> Unit, weight: Float = 1f) {
            val button = Button(this).apply {
                text = label
                textSize = 16f
                isAllCaps = false
                setOnClickListener { action() }
            }
            bottom.addView(
                button,
                LinearLayout.LayoutParams(0, 55, weight)
            )
        }

        addAction("⌫", {
            currentInputConnection?.deleteSurroundingText(1, 0)
        })

        addAction("؟123", {
            currentInputConnection?.commitText("؟", 1)
        })

        addAction("English/PS", {
            currentLanguage = (currentLanguage + 1) % languages.size
            setInputView(createKeyboard())
        })

        addAction("Space", {
            currentInputConnection?.commitText(" ", 1)
        }, 2f)

        addAction("↵", {
            currentInputConnection?.sendKeyEvent(
                android.view.KeyEvent(
                    android.view.KeyEvent.ACTION_DOWN,
                    android.view.KeyEvent.KEYCODE_ENTER
                )
            )
            currentInputConnection?.sendKeyEvent(
                android.view.KeyEvent(
                    android.view.KeyEvent.ACTION_UP,
                    android.view.KeyEvent.KEYCODE_ENTER
                )
            )
        })

        root.addView(bottom)
        return root
    }
}
