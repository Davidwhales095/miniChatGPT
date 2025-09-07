package com.example.minichatgpt

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class ConversationAdapter(
        private val items: MutableList<Conversation>,
        private val onOpen: (Conversation) -> Unit,
        private val onSelectionChanged: (Int) -> Unit // ← 마지막에 쉼표 제거
) : RecyclerView.Adapter<ConversationAdapter.VH>() {

    private val selectedIds = LinkedHashSet<Long>()
    var selectionMode: Boolean = false
        private set

    class VH(v: View): RecyclerView.ViewHolder(v) {
        val title: TextView = v.findViewById(R.id.tvTitle)
        val sub: TextView = v.findViewById(R.id.tvSubtitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_conversation, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.title.text = item.title
        holder.sub.text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                .format(Date(item.lastUpdatedTs))

        val isSelected = selectedIds.contains(item.id)
        holder.itemView.setBackgroundColor(if (isSelected) 0xFFE0F2FF.toInt() else Color.TRANSPARENT)

        holder.itemView.setOnClickListener {
            if (selectionMode) {
                toggleSelect(item.id)
            } else {
                onOpen(item)
            }
        }
        holder.itemView.setOnLongClickListener {
            if (!selectionMode) {
                selectionMode = true
                selectedIds.clear()
            }
            toggleSelect(item.id)
            true
        }
    }

    override fun getItemCount() = items.size

    fun setAll(list: List<Conversation>) {
        items.clear()
        items.addAll(list)
        selectedIds.retainAll(items.map { it.id }.toSet())
        if (selectionMode && selectedIds.isEmpty()) {
            selectionMode = false
        }
        notifyDataSetChanged()
        notifySelectionChanged()
    }

    private fun toggleSelect(id: Long) {
        if (selectedIds.contains(id)) selectedIds.remove(id) else selectedIds.add(id)
        if (selectionMode && selectedIds.isEmpty()) {
            selectionMode = false
        }
        notifyDataSetChanged()
        notifySelectionChanged()
    }

    fun selectAll() {
        selectionMode = true
        selectedIds.clear()
        selectedIds.addAll(items.map { it.id })
        notifyDataSetChanged()
        notifySelectionChanged()
    }

    fun clearSelection() {
        selectedIds.clear()
        selectionMode = false
        notifyDataSetChanged()
        notifySelectionChanged()
    }

    fun getSelectedIds(): List<Long> = selectedIds.toList()

    private fun notifySelectionChanged() = onSelectionChanged(selectedIds.size)
}
