package com.example.designercatalog

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup

class CatalogFragment : Fragment(R.layout.fragment_catalog) {

    private val viewModel: DesignViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val titleView = view.findViewById<TextView>(R.id.tvCatalogTitle)
        titleView.text = when(viewModel.currentRoomType) {
            RoomType.KITCHEN -> "Кухня"
            RoomType.BATHROOM -> "Ванна"
            RoomType.BEDROOM -> "Спальня"
            else -> "Вітальня"
        }

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewCatalog)
        recyclerView.layoutManager = LinearLayoutManager(context)

        val adapter = StyleAdapter(emptyList()) { style ->
            val bundle = bundleOf("styleId" to style.id)
            findNavController().navigate(R.id.action_catalog_to_detail, bundle)
        }
        recyclerView.adapter = adapter

        viewModel.styles.observe(viewLifecycleOwner) { styles ->
            adapter.updateData(styles)
        }

        view.findViewById<ChipGroup>(R.id.chipGroupSize).setOnCheckedChangeListener { _, checkedId ->
            val selectedSize = when (checkedId) {
                R.id.chipSmall -> RoomSize.SMALL
                R.id.chipMedium -> RoomSize.MEDIUM
                R.id.chipLarge -> RoomSize.LARGE
                else -> RoomSize.ALL
            }
            viewModel.filterBySize(selectedSize)
        }

        view.findViewById<ChipGroup>(R.id.chipGroupColor).setOnCheckedChangeListener { _, checkedId ->
            val color = when (checkedId) {
                R.id.chipColorLight -> "Світлий"
                R.id.chipColorDark -> "Темний"
                R.id.chipColorBright -> "Яскравий"
                R.id.chipColorNatural -> "Натур"
                else -> "Всі"
            }
            viewModel.filterByColor(color)
        }
    }
}