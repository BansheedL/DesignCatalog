package com.example.designercatalog

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DetailFragment : Fragment(R.layout.fragment_detail) {

    private val viewModel: DesignViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val id = arguments?.getInt("styleId") ?: return

        viewModel.getStyleObservable(id).observe(viewLifecycleOwner) { currentStyle ->
            if (currentStyle == null) return@observe

            view.findViewById<TextView>(R.id.tvDetailName).text = currentStyle.name
            view.findViewById<TextView>(R.id.tvDetailDesc).text = currentStyle.fullDescription
            view.findViewById<TextView>(R.id.tvBudget).text = "Бюджет: ${currentStyle.budget}"

            val mainImageView = view.findViewById<ImageView>(R.id.ivDetailImage)

            if (currentStyle.userImageUri != null) {
                try {
                    mainImageView.setImageURI(Uri.parse(currentStyle.userImageUri))
                } catch (e: Exception) {
                    mainImageView.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            } else if (currentStyle.imageResIds.isNotEmpty()) {
                mainImageView.setImageResource(currentStyle.imageResIds[0])
            }

            val galleryContainer = view.findViewById<LinearLayout>(R.id.galleryContainer)
            galleryContainer.removeAllViews()

            if (currentStyle.userImageUri != null) {
                val imageView = ImageView(context)
                val params = LinearLayout.LayoutParams(300, 300)
                params.setMargins(0, 0, 16, 0)
                imageView.layoutParams = params
                imageView.setImageURI(Uri.parse(currentStyle.userImageUri))
                imageView.scaleType = ImageView.ScaleType.CENTER_CROP
                galleryContainer.addView(imageView)
            }

            for (imgRes in currentStyle.imageResIds) {
                val imageView = ImageView(context)
                val params = LinearLayout.LayoutParams(300, 300)
                params.setMargins(0, 0, 16, 0)
                imageView.layoutParams = params
                imageView.setImageResource(imgRes)
                imageView.scaleType = ImageView.ScaleType.CENTER_CROP
                galleryContainer.addView(imageView)
            }

            if (currentStyle.colorPalette.isNotEmpty()) {
                view.findViewById<CardView>(R.id.cardColor1).setCardBackgroundColor(Color.parseColor(currentStyle.colorPalette[0]))
            }
            if (currentStyle.colorPalette.size > 1) {
                view.findViewById<CardView>(R.id.cardColor2).setCardBackgroundColor(Color.parseColor(currentStyle.colorPalette[1]))
            }
            if (currentStyle.colorPalette.size > 2) {
                view.findViewById<CardView>(R.id.cardColor3).setCardBackgroundColor(Color.parseColor(currentStyle.colorPalette[2]))
            }

            val recyclerElements = view.findViewById<RecyclerView>(R.id.recyclerElements)
            recyclerElements.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            recyclerElements.adapter = ElementAdapter(currentStyle.elements)

            val btnFav = view.findViewById<Button>(R.id.btnAddToFavorites)

            updateFavButtonText(btnFav, currentStyle.isFavorite)

            btnFav.setOnClickListener {
                viewModel.toggleFavorite(currentStyle.id)
            }
        }
    }

    private fun updateFavButtonText(btn: Button, isFav: Boolean) {
        if (isFav) {
            btn.text = "❤️ В обраному"
            btn.setBackgroundColor(Color.parseColor("#FFCDD2"))
            btn.setTextColor(Color.RED)
        } else {
            btn.text = "🤍 Додати в обране"
            btn.setBackgroundColor(Color.TRANSPARENT)
            btn.setTextColor(Color.BLACK)
        }
    }
}