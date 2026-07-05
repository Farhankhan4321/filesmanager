package com.farhan.files.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.farhan.files.R
import com.farhan.files.model.FileItem

class FileAdapter(
    private var items: List<FileItem>,
    private val onClick: (FileItem) -> Unit,
    private val onMoreClick: (FileItem, View) -> Unit
) : RecyclerView.Adapter<FileAdapter.FileViewHolder>() {

    inner class FileViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.iconView)
        val name: TextView = view.findViewById(R.id.nameView)
        val detail: TextView = view.findViewById(R.id.detailView)
        val more: ImageView = view.findViewById(R.id.moreButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_file, parent, false)
        return FileViewHolder(view)
    }

    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        val item = items[position]
        holder.name.text = item.name
        holder.detail.text = if (item.isDirectory) "Folder" else item.readableSize()
        holder.icon.setImageResource(
            if (item.isDirectory) android.R.drawable.ic_menu_agenda
            else android.R.drawable.ic_menu_save
        )
        holder.itemView.setOnClickListener { onClick(item) }
        holder.more.setOnClickListener { onMoreClick(item, holder.more) }
    }

    override fun getItemCount(): Int = items.size

    fun updateItems(newItems: List<FileItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
