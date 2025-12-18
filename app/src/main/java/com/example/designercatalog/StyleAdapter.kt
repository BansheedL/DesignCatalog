package com.example.designercatalog

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class StyleAdapter(
    private var styles: List<InteriorStyle>,
    private val onClick: (InteriorStyle) -> Unit
) : RecyclerView.Adapter<StyleAdapter.StyleViewHolder>() {

    class StyleViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvStyleName)
        val desc: TextView = view.findViewById(R.id.tvStyleDesc)
        val image: ImageView = view.findViewById(R.id.ivStyleImage)
        val badgeRoom: TextView = view.findViewById(R.id.tvBadgeRoom)
        val badgeBudget: TextView = view.findViewById(R.id.tvBadgeBudget)
        val badgeSize: TextView = view.findViewById(R.id.tvBadgeSize)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StyleViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_style, parent, false)
        return StyleViewHolder(view)
    }

    override fun onBindViewHolder(holder: StyleViewHolder, position: Int) {
        val style = styles[position]
        holder.name.text = style.name
        holder.desc.text = style.description

        if (style.userImageUri != null) {
            holder.image.setImageURI(Uri.parse(style.userImageUri))
        } else if (style.imageResIds.isNotEmpty()) {
            holder.image.setImageResource(style.imageResIds[0])
        } else {
            holder.image.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        holder.badgeRoom.text = when(style.roomType) {
            RoomType.KITCHEN -> "Кухня"
            RoomType.BATHROOM -> "Ванна"
            RoomType.BEDROOM -> "Спальня"
            RoomType.LIVING_ROOM -> "Вітальня"
            RoomType.CUSTOM -> "Мій Мікс"
        }

        holder.badgeBudget.text = style.budget
        holder.badgeSize.text = "Custom"

        holder.itemView.setOnClickListener { onClick(style) }
    }

    override fun getItemCount() = styles.size

    fun updateData(newStyles: List<InteriorStyle>) {
        styles = newStyles
        notifyDataSetChanged()
    }
}