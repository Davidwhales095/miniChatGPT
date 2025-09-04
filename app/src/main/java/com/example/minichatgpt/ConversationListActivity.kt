
package com.example.minichatgpt

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.Button

class ConversationListActivity : AppCompatActivity() {

    private lateinit var repo: ChatRepository
    private lateinit var adapter: ConversationAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conversation_list)

        val toolbar = findViewById<Toolbar>(R.id.topToolbar)
        setSupportActionBar(toolbar)

        repo = ChatRepository(this)
        adapter = ConversationAdapter(mutableListOf(),
            onClick = { conv ->
                val i = Intent(this, MainActivity::class.java)
                i.putExtra("conversation_id", conv.id)
                startActivity(i)
            },
            onLongClick = { conv ->
                android.app.AlertDialog.Builder(this)
                    .setTitle("Delete chat")
                    .setMessage("Delete this conversation?")
                    .setPositiveButton(android.R.string.ok) { _, _ ->
                        repo.deleteConversation(conv.id); load()
                    }
                    .setNegativeButton(android.R.string.cancel, null)
                    .show()
            })

        val rv = findViewById<RecyclerView>(R.id.convRecycler)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        findViewById<Button>(R.id.btnNewChat).setOnClickListener {
            val id = repo.createConversation("New Chat")
            val i = Intent(this, MainActivity::class.java)
            i.putExtra("conversation_id", id)
            startActivity(i)
        }
    }

    override fun onResume() { super.onResume(); load() }

    private fun load() {
        try { adapter.setAll(repo.getConversations(200)) }
        catch (e: Exception) {
            android.widget.Toast.makeText(this, "List load error: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_conversation_list, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> { startActivity(Intent(this, SettingsActivity::class.java)); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
