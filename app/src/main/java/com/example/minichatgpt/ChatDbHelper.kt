
package com.example.minichatgpt

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class ChatDbHelper(context: Context) : SQLiteOpenHelper(context, "chat_history.db", null, 3) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE conversations(
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              title TEXT NOT NULL,
              created_ts INTEGER NOT NULL,
              last_updated_ts INTEGER NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE messages(
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              conversation_id INTEGER NOT NULL,
              role TEXT NOT NULL,
              content TEXT NOT NULL,
              ts INTEGER NOT NULL,
              FOREIGN KEY(conversation_id) REFERENCES conversations(id) ON DELETE CASCADE
            )
        """.trimIndent())

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_messages_conv_ts ON messages(conversation_id, ts)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("CREATE TABLE IF NOT EXISTS conversations(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,created_ts INTEGER NOT NULL,last_updated_ts INTEGER)")
            val now = System.currentTimeMillis()
            val values = ContentValues().apply {
                put("title", "New Chat")
                put("created_ts", now)
                put("last_updated_ts", now)
            }
            val convId = db.insert("conversations", null, values)

            db.execSQL("""
                CREATE TABLE IF NOT EXISTS messages_new(
                  id INTEGER PRIMARY KEY AUTOINCREMENT,
                  conversation_id INTEGER NOT NULL,
                  role TEXT NOT NULL,
                  content TEXT NOT NULL,
                  ts INTEGER NOT NULL,
                  FOREIGN KEY(conversation_id) REFERENCES conversations(id) ON DELETE CASCADE
                )
            """.trimIndent())
            try {
                db.execSQL("INSERT INTO messages_new (id, conversation_id, role, content, ts) SELECT id, %d as conversation_id, role, content, ts FROM messages".format(convId))
                db.execSQL("DROP TABLE messages")
                db.execSQL("ALTER TABLE messages_new RENAME TO messages")
            } catch (e: Exception) {
                db.execSQL("DROP TABLE IF EXISTS messages_new")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS messages(
                      id INTEGER PRIMARY KEY AUTOINCREMENT,
                      conversation_id INTEGER NOT NULL,
                      role TEXT NOT NULL,
                      content TEXT NOT NULL,
                      ts INTEGER NOT NULL,
                      FOREIGN KEY(conversation_id) REFERENCES conversations(id) ON DELETE CASCADE
                    )
                """.trimIndent())
            }
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_messages_conv_ts ON messages(conversation_id, ts)")
        }
        if (oldVersion < 3) {
            try { db.execSQL("ALTER TABLE conversations ADD COLUMN last_updated_ts INTEGER") } catch (_: Exception) {}
            db.execSQL("""
                UPDATE conversations SET last_updated_ts = (
                    COALESCE((SELECT MAX(ts) FROM messages m WHERE m.conversation_id = conversations.id), created_ts)
                )
            """.trimIndent())
            db.execSQL("UPDATE conversations SET last_updated_ts = created_ts WHERE last_updated_ts IS NULL")
        }
    }

    // ChatDbHelper.kt
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        try { db.execSQL("PRAGMA foreign_keys=ON") } catch (_: Exception) {}
    }

}
