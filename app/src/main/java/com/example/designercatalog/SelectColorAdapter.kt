package com.example.designercatalog

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

data class SelectableColor(val colorHex: String, var isSelected: Boolean = false)

class SelectColorAdapter(private val colors: List<SelectableColor>) :
    RecyclerView.Adapter<SelectColorAdapter.ColorHolder>() {

    class ColorHolder(view: View) : RecyclerView.ViewHolder(view) {
        val circle: View = view.findViewById(R.id.viewColorCircle)
        val check: ImageView = view.findViewById(R.id.ivCheck)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ColorHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_color_select, parent, false)
        return ColorHolder(view)
    }

    override fun onBindViewHolder(holder: ColorHolder, position: Int) {
        val item = colors[position]

        try {
            val drawable = GradientDrawable()
            drawable.shape = GradientDrawable.OVAL
            drawable.setColor(Color.parseColor(item.colorHex))
            drawable.setStroke(2, Color.LTGRAY)
            holder.circle.background = drawable
        } catch (e: Exception) {
            holder.circle.setBackgroundColor(Color.GRAY)
        }

        holder.check.visibility = if (item.isSelected) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener {
            item.isSelected = !item.isSelected
            notifyItemChanged(position)
        }
    }

    override fun getItemCount() = colors.size

    fun getSelectedColors(): List<String> {
        return colors.filter { it.isSelected }.map { it.colorHex }
    }
}