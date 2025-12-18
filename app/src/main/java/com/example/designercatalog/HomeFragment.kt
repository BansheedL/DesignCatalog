package com.example.designercatalog

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController

class HomeFragment : Fragment(R.layout.fragment_home) {

    private val viewModel: DesignViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.cardKitchen).setOnClickListener { openCatalog(RoomType.KITCHEN) }
        view.findViewById<View>(R.id.cardBathroom).setOnClickListener { openCatalog(RoomType.BATHROOM) }
        view.findViewById<View>(R.id.cardBedroom).setOnClickListener { openCatalog(RoomType.BEDROOM) }
        view.findViewById<View>(R.id.cardLivingRoom).setOnClickListener { openCatalog(RoomType.LIVING_ROOM) }
    }

    private fun openCatalog(type: RoomType) {
        viewModel.selectRoomType(type)
        findNavController().navigate(R.id.action_home_to_catalog)
    }
}