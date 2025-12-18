package com.example.designercatalog

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ElementAdapter(private val elements: List<DesignElement>) :
    RecyclerView.Adapter<ElementAdapter.ElementViewHolder>() {

    class ElementViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.ivElementImage)
        val title: TextView = view.findViewById(R.id.tvElementTitle)
        val desc: TextView = view.findViewById(R.id.tvElementDesc)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ElementViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_element, parent, false)
        return ElementViewHolder(view)
    }

    override fun onBindViewHolder(holder: ElementViewHolder, position: Int) {
        val item = elements[position]
        holder.title.text = item.name
        holder.desc.text = item.description
        holder.img.setImageResource(item.imageResId)
    }

    override fun getItemCount() = elements.size
}