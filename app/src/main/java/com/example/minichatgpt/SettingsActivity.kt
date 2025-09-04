
package com.example.minichatgpt

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val prefs = getSharedPreferences("chat_settings", MODE_PRIVATE)
        val editApiKey = findViewById<EditText>(R.id.editApiKey)
        val editDuration = findViewById<EditText>(R.id.editDuration)
        val editStrength = findViewById<EditText>(R.id.editStrength)
        val btnSave = findViewById<Button>(R.id.btnSave)

        editApiKey.setText(prefs.getString("api_key", ""))
        editDuration.setText(prefs.getInt("vibrate_duration", 100).toString())
        editStrength.setText(prefs.getInt("vibrate_strength", 255).toString())

        btnSave.setOnClickListener {
            val apiKey = editApiKey.text.toString().trim()
            val duration = editDuration.text.toString().toIntOrNull() ?: 100
            val strength = editStrength.text.toString().toIntOrNull() ?: 255
            prefs.edit()
                .putString("api_key", apiKey)
                .putInt("vibrate_duration", duration)
                .putInt("vibrate_strength", strength)
                .apply()
            finish()
        }
    }
}
