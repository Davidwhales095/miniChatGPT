// ConversationListActivity.kt (핵심 부분 교체/추가)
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

    private var currentSelectionCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conversation_list)

        val toolbar = findViewById<Toolbar>(R.id.topToolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = getString(R.string.app_name)

        repo = ChatRepository(this)
        adapter = ConversationAdapter(
                mutableListOf(),
                onOpen = { conv ->
                    // 일반 모드에서만 열기
                    if (!adapter.selectionMode) {
                        val i = Intent(this, MainActivity::class.java)
                        i.putExtra("conversation_id", conv.id)
                        startActivity(i)
                    }
                },
                onSelectionChanged = { count ->
                    currentSelectionCount = count
                    if (adapter.selectionMode) {
                        supportActionBar?.title = "$count selected"
                    } else {
                        supportActionBar?.title = getString(R.string.app_name)
                    }
                    invalidateOptionsMenu() // 메뉴 가시성 갱신
                }
        )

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

    override fun onResume() {
        super.onResume()
        load()
    }

    private fun load() {
        try {
            adapter.setAll(repo.getConversations(200))
        } catch (e: Exception) {
            android.widget.Toast.makeText(this, "List load error: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_conversation_list, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        menu ?: return super.onPrepareOptionsMenu(menu)
        val inSelection = adapter.selectionMode

        // 일반 모드: 설정만 보여줌
        menu.findItem(R.id.action_settings)?.isVisible = !inSelection

        // 선택 모드: 선택/해제/삭제 보여줌
        menu.findItem(R.id.action_select_all)?.isVisible = inSelection
        menu.findItem(R.id.action_clear_selection)?.isVisible = inSelection
        menu.findItem(R.id.action_delete_selected)?.isVisible = inSelection

        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java)); true
            }
            R.id.action_select_all -> {
                adapter.selectAll(); true
            }
            R.id.action_clear_selection -> {
                adapter.clearSelection(); true
            }
            R.id.action_delete_selected -> {
                val ids = adapter.getSelectedIds()
                if (ids.isNotEmpty()) {
                    android.app.AlertDialog.Builder(this)
                            .setTitle("Delete")
                            .setMessage("Delete $currentSelectionCount selected conversation(s)?")
                            .setPositiveButton(android.R.string.ok) { _, _ ->
                                try {
                                    repo.deleteConversations(ids)
                                    adapter.clearSelection()
                                    load()
                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(this, "Delete error: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            }
                            .setNegativeButton(android.R.string.cancel, null)
                            .show()
                }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onBackPressed() {
        if (adapter.selectionMode) {
            adapter.clearSelection()
        } else {
            super.onBackPressed()
        }
    }
}
