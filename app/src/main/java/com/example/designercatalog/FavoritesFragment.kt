package com.example.designercatalog

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {

    private val viewModel: DesignViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerFavorites)
        recyclerView.layoutManager = LinearLayoutManager(context)

        val adapter = StyleAdapter(emptyList()) { style ->
            val bundle = bundleOf("styleId" to style.id)
            findNavController().navigate(R.id.action_global_detailFragment, bundle)
        }
        recyclerView.adapter = adapter

        viewModel.favorites.observe(viewLifecycleOwner) { favs ->
            adapter.updateData(favs)
        }
    }
}