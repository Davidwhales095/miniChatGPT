
package com.example.minichatgpt

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class FirstRunApiKeyActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_first_run_api_key)

        val editApiKey = findViewById<EditText>(R.id.editApiKey)
        val btnSave = findViewById<Button>(R.id.btnSave)

        btnSave.setOnClickListener {
            val apiKey = editApiKey.text.toString().trim()
            if (apiKey.isNotBlank()) {
                val prefs = getSharedPreferences("chat_settings", MODE_PRIVATE)
                prefs.edit().putString("api_key", apiKey).putBoolean("is_first_run", false).apply()
                startActivity(Intent(this, ConversationListActivity::class.java))
                finish()
            } else {
                alert(getString(R.string.msg_api_key_required))
            }
        }
    }

    private fun alert(msg: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_title_warning))
            .setMessage(msg)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }
}
