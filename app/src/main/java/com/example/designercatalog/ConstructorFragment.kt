package com.example.designercatalog

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ConstructorFragment : Fragment(R.layout.fragment_constructor) {

    private val viewModel: DesignViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnCreate = view.findViewById<FloatingActionButton>(R.id.fabCreate)
        val emptyText = view.findViewById<TextView>(R.id.tvEmptyState)
        val recycler = view.findViewById<RecyclerView>(R.id.recyclerConstructor)

        recycler.layoutManager = LinearLayoutManager(context)

        val adapter = StyleAdapter(emptyList()) { style ->
            val bundle = bundleOf("styleId" to style.id)
            findNavController().navigate(R.id.action_global_detailFragment, bundle)
        }
        recycler.adapter = adapter

        viewModel.customDesigns.observe(viewLifecycleOwner) { designs ->
            if (designs.isEmpty()) {
                emptyText.visibility = View.VISIBLE
                recycler.visibility = View.GONE
            } else {
                emptyText.visibility = View.GONE
                recycler.visibility = View.VISIBLE
                adapter.updateData(designs)
            }
        }

        btnCreate.setOnClickListener {
            findNavController().navigate(R.id.action_constructor_to_create)
        }
    }
}