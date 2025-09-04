
package com.example.minichatgpt

import android.content.ContentValues
import android.content.Context
import android.database.Cursor

class ChatRepository(context: Context) {
    private val db = ChatDbHelper(context).writableDatabase

    fun createConversation(title: String = "New Chat"): Long {
        val now = System.currentTimeMillis()
        val v = ContentValues().apply {
            put("title", title)
            put("created_ts", now)
            put("last_updated_ts", now)
        }
        return db.insert("conversations", null, v)
    }

    fun getConversations(limit: Int = 100): List<Conversation> {
        val out = ArrayList<Conversation>()
        val c: Cursor = db.rawQuery(
            "SELECT id, title, created_ts, last_updated_ts FROM conversations ORDER BY last_updated_ts DESC LIMIT ?",
            arrayOf(limit.toString())
        )
        c.use {
            while (it.moveToNext()) {
                out.add(Conversation(it.getLong(0), it.getString(1), it.getLong(2), it.getLong(3)))
            }
        }
        return out
    }

    fun renameConversation(id: Long, newTitle: String) {
        val v = ContentValues().apply { put("title", newTitle) }
        db.update("conversations", v, "id=?", arrayOf(id.toString()))
    }

    fun deleteConversation(id: Long) {
        db.delete("messages", "conversation_id=?", arrayOf(id.toString()))
        db.delete("conversations", "id=?", arrayOf(id.toString()))
    }

    fun addMessage(conversationId: Long, msg: ChatMessage): Long {
        val v = ContentValues().apply {
            put("conversation_id", conversationId)
            put("role", if (msg.isUser) "user" else "assistant")
            put("content", msg.content)
            put("ts", msg.timestamp)
        }
        val row = db.insert("messages", null, v)
        touchConversation(conversationId)
        return row
    }

    fun getMessages(conversationId: Long, limit: Int = 1000): List<ChatMessage> {
        val out = ArrayList<ChatMessage>()
        val c: Cursor = db.rawQuery(
            "SELECT id, role, content, ts FROM messages WHERE conversation_id=? ORDER BY ts ASC LIMIT ?",
            arrayOf(conversationId.toString(), limit.toString())
        )
        c.use {
            while (it.moveToNext()) {
                out.add(ChatMessage(it.getLong(0), it.getString(2), it.getString(1) == "user", it.getLong(3)))
            }
        }
        return out
    }

    fun clearAllMessages(conversationId: Long) {
        db.delete("messages", "conversation_id=?", arrayOf(conversationId.toString()))
    }

    private fun touchConversation(id: Long) {
        val v = ContentValues().apply { put("last_updated_ts", System.currentTimeMillis()) }
        db.update("conversations", v, "id=?", arrayOf(id.toString()))
    }
}
