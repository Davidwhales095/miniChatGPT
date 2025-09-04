
package com.example.minichatgpt

import android.content.Context
import android.net.ConnectivityManager
import android.os.AsyncTask
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.Button
import android.widget.EditText
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: ChatAdapter
    private lateinit var recycler: RecyclerView
    private lateinit var repo: ChatRepository
    private var conversationId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        if (isTablet()) requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        else requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repo = ChatRepository(this)
        conversationId = intent.getLongExtra("conversation_id", -1L)
        if (conversationId <= 0L) conversationId = repo.createConversation("New Chat")

        recycler = findViewById(R.id.chatRecycler)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = ChatAdapter(mutableListOf())
        recycler.adapter = adapter

        val history = repo.getMessages(conversationId, 1000)
        for (m in history) adapter.addMessage(m)
        if (adapter.itemCount > 0) recycler.scrollToPosition(adapter.itemCount - 1)

        val input = findViewById<EditText>(R.id.inputText)
        val send = findViewById<Button>(R.id.sendButton)

        send.setOnClickListener {
            val text = input.text.toString()
            if (text.isNotBlank()) {
                if (!isOnline()) {
                    val offlineMsg = ChatMessage(content = getString(R.string.msg_offline_needed), isUser = false)
                    repo.addMessage(conversationId, offlineMsg)
                    adapter.addMessage(offlineMsg)
                    recycler.scrollToPosition(adapter.itemCount - 1)
                    return@setOnClickListener
                }

                val prefs = getSharedPreferences("chat_settings", MODE_PRIVATE)
                val apiKey = prefs.getString("api_key", null)
                if (apiKey.isNullOrBlank()) { alert(getString(R.string.msg_api_key_missing)); return@setOnClickListener }

                val userMsg = ChatMessage(content = text, isUser = true)
                repo.addMessage(conversationId, userMsg)
                adapter.addMessage(userMsg)
                recycler.scrollToPosition(adapter.itemCount - 1)
                input.text.clear()

                ChatGPTTask(text, apiKey).execute()
            }
        }
    }

    private fun isTablet(): Boolean {
        val dm = resources.displayMetrics
        val widthDp = dm.widthPixels / dm.density
        return widthDp >= 600
    }

    private fun isOnline(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val ni = cm.activeNetworkInfo
        return ni != null && ni.isConnected
    }

    private fun alert(msg: String) {
        runOnUiThread {
            android.app.AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_title_warning))
                .setMessage(msg)
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
    }

    inner class ChatGPTTask(private val prompt: String, private val apiKey: String)
        : AsyncTask<Void, Void, String>() {

        override fun doInBackground(vararg params: Void?): String {
            return try {
                val clientBuilder = OkHttpClient.Builder()
                TLSSocketFactoryHelper.enableTls12OnPreLollipop(clientBuilder)
                TLSSocketFactoryHelper.applyConnectionSpecs(clientBuilder)
                val client = clientBuilder.build()

                val media = MediaType.parse("application/json; charset=utf-8")
                val messages = JSONArray().put(JSONObject().put("role","user").put("content", prompt))
                val bodyJson = JSONObject().put("model","gpt-3.5-turbo").put("messages", messages)
                val body = RequestBody.create(media, bodyJson.toString())

                val req = Request.Builder()
                    .url("https://api.openai.com/v1/chat/completions")
                    .post(body)
                    .addHeader("Authorization", "Bearer $apiKey")
                    .build()

                val res = client.newCall(req).execute()
                if (!res.isSuccessful) return "INVALID_API_KEY"
                val txt = res.body()?.string() ?: return "No response"
                val json = JSONObject(txt)
                json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
            } catch (e: Exception) { "Error: ${e.message}" }
        }

        override fun onPostExecute(result: String?) {
            if (result == "INVALID_API_KEY") { alert(getString(R.string.msg_api_key_invalid)); return }
            if (!result.isNullOrBlank()) {
                val botMsg = ChatMessage(content = result, isUser = false)
                repo.addMessage(conversationId, botMsg)
                adapter.addMessage(botMsg)
                recycler.scrollToPosition(adapter.itemCount - 1)

                val prefs = getSharedPreferences("chat_settings", MODE_PRIVATE)
                val duration = prefs.getInt("vibrate_duration", 100)
                val strength = prefs.getInt("vibrate_strength", 255)
                val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(android.os.VibrationEffect.createOneShot(duration.toLong(), strength))
                } else {
                    @Suppress("DEPRECATION") vibrator.vibrate(duration.toLong())
                }
            }
        }
    }
}
