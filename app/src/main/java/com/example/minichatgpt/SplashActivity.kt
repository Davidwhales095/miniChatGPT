
package com.example.minichatgpt

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        android.os.Handler(Looper.getMainLooper()).postDelayed({
            val prefs = getSharedPreferences("chat_settings", MODE_PRIVATE)
            val isFirst = prefs.getBoolean("is_first_run", true)
            val next = if (isFirst) Intent(this, FirstRunApiKeyActivity::class.java)
                       else Intent(this, ConversationListActivity::class.java)
            next.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(next)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
            finish()
        }, 1000)
    }
}
