package com.example.designercatalog

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText

class CreateDesignFragment : Fragment(R.layout.fragment_create_design) {

    private val viewModel: DesignViewModel by activityViewModels()
    private var selectedImageUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            view?.findViewById<ImageView>(R.id.ivSelectedCover)?.setImageURI(it)
            view?.findViewById<View>(R.id.layoutAddPhotoHint)?.visibility = View.GONE
            view?.findViewById<TextView>(R.id.tvAddPhotoHint)?.visibility = View.GONE
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        try {
            val etName = view.findViewById<TextInputEditText>(R.id.etDesignName)
            val coverCard = view.findViewById<View>(R.id.cardAddPhoto)
            val chipGroupRoom = view.findViewById<ChipGroup>(R.id.chipGroupRoomType)
            val recyclerElements = view.findViewById<RecyclerView>(R.id.recyclerSelectElements)
            val recyclerColors = view.findViewById<RecyclerView>(R.id.recyclerColors)
            val btnSave = view.findViewById<Button>(R.id.btnSaveDesign)

            coverCard?.setOnClickListener {
                pickImageLauncher.launch("image/*")
            }

            val allElements = viewModel.getAllAvailableElements()
            allElements.forEach { it.isSelected = false }

            val elementsAdapter = SelectElementsAdapter(allElements)
            if (recyclerElements != null) {
                recyclerElements.layoutManager = GridLayoutManager(context, 2)
                recyclerElements.adapter = elementsAdapter
            } else {
                Log.e("CreateDesign", "recyclerSelectElements not found in XML")
            }

            val colorList = listOf(
                SelectableColor("#FFFFFF"), SelectableColor("#000000"),
                SelectableColor("#F44336"), SelectableColor("#4CAF50"),
                SelectableColor("#2196F3"), SelectableColor("#FFEB3B")
            )
            val colorAdapter = SelectColorAdapter(colorList)

            if (recyclerColors != null) {
                recyclerColors.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
                recyclerColors.adapter = colorAdapter
            } else {
                Log.e("CreateDesign", "recyclerColors not found in XML. Update fragment_create_design.xml")
            }

            btnSave?.setOnClickListener {
                val name = etName?.text.toString()
                if (name.isEmpty()) {
                    Toast.makeText(context, "Введіть назву", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val roomType = when(chipGroupRoom?.checkedChipId) {
                    R.id.chipKitchen -> RoomType.KITCHEN
                    R.id.chipBath -> RoomType.BATHROOM
                    R.id.chipBedroom -> RoomType.BEDROOM
                    R.id.chipLiving -> RoomType.LIVING_ROOM
                    else -> RoomType.CUSTOM
                }

                val selectedElements = elementsAdapter.getSelectedItems()
                val selectedColors = colorAdapter.getSelectedColors().ifEmpty { listOf("#FFFFFF") }

                viewModel.createCustomDesign(
                    name = name,
                    roomType = roomType,
                    imageUri = selectedImageUri?.toString(),
                    selectedColors = selectedColors,
                    selectedElements = selectedElements
                )

                Toast.makeText(context, "Готово!", Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }

        } catch (e: Exception) {
            Log.e("CreateDesign", "Error in onViewCreated", e)
            Toast.makeText(context, "Помилка інтерфейсу: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}