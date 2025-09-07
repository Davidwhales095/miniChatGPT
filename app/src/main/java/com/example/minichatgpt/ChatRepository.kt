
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

   /* fun deleteConversation(id: Long) {
        db.delete("messages", "conversation_id=?", arrayOf(id.toString()))
        db.delete("conversations", "id=?", arrayOf(id.toString()))
    } */ // 구코드 삭제

    // ChatRepository.kt (하단에 추가)
    fun deleteConversations(ids: Collection<Long>) {
        if (ids.isEmpty()) return
        val db = this.javaClass.getDeclaredField("db").apply { isAccessible = true }.get(this) as android.database.sqlite.SQLiteDatabase
        db.beginTransaction()
        try {
            val idStr = ids.joinToString(",")
            // 메시지 먼저 삭제 (외래키 CASCADE가 항상 켜져있지 않을 수 있으므로 안전하게 직접 삭제)
            db.execSQL("DELETE FROM messages WHERE conversation_id IN ($idStr)")
            db.execSQL("DELETE FROM conversations WHERE id IN ($idStr)")
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }


    fun addMessage(conversationId: Long, msg: ChatMessage): Long {
        val v = ContentValues().apply {
            put("conversation_id", conversationId)
            put("role", if (msg.isUser) "user" else "assistant")
            put("content", msg.content)
            put("ts", msg.timestamp)
        }
        val row = db.insert("messages", null, v)

        // 🟢 사용자 메시지라면 세션 제목을 '마지막 입력'으로 요약/갱신
        if (msg.isUser) {
            val newTitle = summarizeTitle(msg.content, 12) // 12글자 제한
            val t = ContentValues().apply { put("title", newTitle) }
            db.update("conversations", t, "id=?", arrayOf(conversationId.toString()))
        }

        touchConversation(conversationId)
        return row
    }

    private fun summarizeTitle(text: String, maxLen: Int = 12): String {
        // 줄바꿈/탭 등 공백을 하나로 정리
        val clean = text.replace("\\s+".toRegex(), " ").trim()
        if (clean.isEmpty()) return "New Chat"

        // 유니코드 코드포인트 기준으로 12글자 제한
        val cpCount = clean.codePointCount(0, clean.length)
        return if (cpCount > maxLen) {
            val endIdx = clean.offsetByCodePoints(0, maxLen)
            clean.substring(0, endIdx) + "..."
        } else {
            clean
        }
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
