
package com.afghansmartkeyboard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private val backgroundColor = 0xFF0E1012.toInt()
    private val goldColor = 0xFFC9B180.toInt()
    private val whiteColor = 0xFFF2F3F4.toInt()
    private val panelColor = 0xFF1D2125.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 30, 24, 30)
            setBackgroundColor(backgroundColor)
        }

        val title = TextView(this).apply {
            text = "AFGHAN SMART KEYBOARD"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(goldColor)
        }

        val subtitle = TextView(this).apply {
            text = "پښتو • فارسی • العربية • English"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(whiteColor)
            setPadding(0, 20, 0, 35)
        }

        layout.addView(title)
        layout.addView(subtitle)

        layout.addView(createButton("فعالول / Enable Keyboard") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })

        layout.addView(createButton("کیبورډ انتخابول / Select Keyboard") {
            val manager = getSystemService(
                Context.INPUT_METHOD_SERVICE
            ) as InputMethodManager

            manager.showInputMethodPicker()
        })

        val info = TextView(this).apply {
            text = "\nTITANIUM PREMIUM\n\nOffline Keyboard Core\n\nPashto • Persian • Arabic • English"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(whiteColor)
            setPadding(0, 35, 0, 0)
        }

        layout.addView(info)
        setContentView(layout)
    }

    private fun createButton(
        label: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            textSize = 17f
            isAllCaps = false
            setTextColor(whiteColor)
            setBackgroundColor(panelColor)
            setOnClickListener { action() }

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                65
            ).apply {
                setMargins(0, 10, 0, 10)
            }
        }
    }
}
