package com.example.myapp

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * MainActivity - A simple tap counter app.
 *
 * This is the entry point of the app. It shows:
 * - A welcome title
 * - A counter that increments every time you tap the button
 * - A reset button to set the counter back to 0
 */
class MainActivity : AppCompatActivity() {

    // The current tap count
    private var counter = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Load the layout file: activity_main.xml
        setContentView(R.layout.activity_main)

        // Find the UI elements by their IDs (defined in activity_main.xml)
        val counterText = findViewById<TextView>(R.id.counterText)
        val tapButton = findViewById<Button>(R.id.tapButton)
        val resetButton = findViewById<Button>(R.id.resetButton)

        // When the user taps the button, increase the counter
        tapButton.setOnClickListener {
            counter++
            counterText.text = getString(R.string.counter_format, counter)
        }

        // When the user taps reset, set the counter back to 0
        resetButton.setOnClickListener {
            counter = 0
            counterText.text = getString(R.string.counter_format, counter)
        }
    }
}
