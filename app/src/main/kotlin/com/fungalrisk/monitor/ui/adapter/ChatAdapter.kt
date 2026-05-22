package com.fungalrisk.monitor.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.fungalrisk.monitor.data.model.ChatMessage
import com.fungalrisk.monitor.databinding.ItemChatAiBinding
import com.fungalrisk.monitor.databinding.ItemChatUserBinding

class ChatAdapter(private val onReciteClick: (String) -> Unit) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var messages: List<ChatMessage> = emptyList()

    fun submitList(newMessages: List<ChatMessage>) {
        messages = newMessages
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int = if (messages[position].isUser) 0 else 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == 0) {
            UserViewHolder(ItemChatUserBinding.inflate(inflater, parent, false), onReciteClick)
        } else {
            AiViewHolder(ItemChatAiBinding.inflate(inflater, parent, false), onReciteClick)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val msg = messages[position]
        if (holder is UserViewHolder) holder.bind(msg) else (holder as AiViewHolder).bind(msg)
    }

    override fun getItemCount(): Int = messages.size

    class UserViewHolder(private val binding: ItemChatUserBinding, private val onReciteClick: (String) -> Unit) : RecyclerView.ViewHolder(binding.root) {
        fun bind(msg: ChatMessage) { 
            binding.tvMessage.text = msg.content 
            binding.root.setOnClickListener { onReciteClick(msg.content) }
        }
    }

    class AiViewHolder(private val binding: ItemChatAiBinding, private val onReciteClick: (String) -> Unit) : RecyclerView.ViewHolder(binding.root) {
        fun bind(msg: ChatMessage) { 
            binding.tvMessage.text = msg.content 
            binding.root.setOnClickListener { onReciteClick(msg.content) }
        }
    }
}
