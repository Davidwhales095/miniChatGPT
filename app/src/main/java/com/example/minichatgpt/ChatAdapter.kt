
package com.example.minichatgpt

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter(private val messages: MutableList<ChatMessage>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private companion object { const val TYPE_USER = 0; const val TYPE_BOT = 1 }

    override fun getItemViewType(position: Int) =
        if (messages[position].isUser) TYPE_USER else TYPE_BOT

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val layout = if (viewType == TYPE_USER) R.layout.item_user_message else R.layout.item_bot_message
        val v = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return object : RecyclerView.ViewHolder(v) {}
    }

    override fun getItemCount() = messages.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        holder.itemView.findViewById<TextView>(R.id.messageText).text = messages[position].content
        holder.itemView.alpha = 0f
        holder.itemView.translationY = 50f
        holder.itemView.animate().alpha(1f).translationY(0f).setDuration(300).start()
    }

    fun addMessage(m: ChatMessage) { messages.add(m); notifyItemInserted(messages.size - 1) }
}
