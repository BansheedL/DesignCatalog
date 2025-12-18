package com.example.designercatalog

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DesignViewModel(application: Application) : AndroidViewModel(application) {

    private val dao: DesignDao
    private val allStylesFromDb: LiveData<List<InteriorStyle>>

    private val _displayedStyles = MediatorLiveData<List<InteriorStyle>>()
    val styles: LiveData<List<InteriorStyle>> = _displayedStyles

    private val _favoriteStyles = MediatorLiveData<List<InteriorStyle>>()
    val favorites: LiveData<List<InteriorStyle>> = _favoriteStyles

    private val _customDesigns = MediatorLiveData<List<InteriorStyle>>()
    val customDesigns: LiveData<List<InteriorStyle>> = _customDesigns

    var currentRoomType: RoomType = RoomType.KITCHEN
    var currentSizeFilter: RoomSize = RoomSize.ALL
    var currentColorFilter: String = "Всі"

    init {
        val db = AppDatabase.getDatabase(application)
        dao = db.designDao()
        allStylesFromDb = dao.getAllStyles()

        _displayedStyles.addSource(allStylesFromDb) { list -> updateFilteredList(list) }

        _favoriteStyles.addSource(allStylesFromDb) { list ->
            _favoriteStyles.value = list.filter { it.isFavorite }
        }

        _customDesigns.addSource(allStylesFromDb) { list ->
            _customDesigns.value = list.filter { it.isCustom }
        }

        viewModelScope.launch(Dispatchers.IO) {
            if (dao.getCount() == 0) populateDatabase()
        }
    }

    fun getStyleObservable(id: Int): LiveData<InteriorStyle> {
        return dao.getStyleByIdLiveData(id)
    }

    private suspend fun populateDatabase() {
        val initialData = listOf(
            InteriorStyle(
                name = "Скандинавська Кухня", roomType = RoomType.KITCHEN,
                description = "Світло та дерево", fullDescription = "Ідеальне поєднання білого кольору...",
                imageResIds = listOf(R.drawable.kitchen_scandi_main, R.drawable.scandi_kitchen_1, R.drawable.scandi_kitchen_2),
                compatibleSizes = listOf(RoomSize.SMALL, RoomSize.MEDIUM),
                colorPalette = listOf("#FFFFFF", "#D7CCC8"), mainColorCategory = "Світлий",
                elements = listOf(DesignElement("Стілець Eames", "Білий", R.drawable.elem_chair), DesignElement("Стіл", "Дуб", R.drawable.elem_table), DesignElement("Полиці", "Навісні", R.drawable.elem_shelves)),
                budget = "$$", isCustom = false
            ),
            InteriorStyle(
                name = "Лофт Вітальня", roomType = RoomType.LIVING_ROOM,
                description = "Цегла і метал", fullDescription = "Індустріальний стиль.",
                imageResIds = listOf(R.drawable.livingroom),
                compatibleSizes = listOf(RoomSize.MEDIUM, RoomSize.LARGE),
                colorPalette = listOf("#424242", "#FF5722"), mainColorCategory = "Темний",
                elements = listOf(DesignElement("Диван", "Шкіра", R.drawable.elem_chair), DesignElement("Лампа", "Метал", R.drawable.elem_table)),
                budget = "$$$", isCustom = false
            ),
            InteriorStyle(
                name = "Спальня Relax", roomType = RoomType.BEDROOM,
                description = "Затишок", fullDescription = "М'які тони.",
                imageResIds = listOf(R.drawable.bedroom),
                compatibleSizes = listOf(RoomSize.SMALL),
                colorPalette = listOf("#E1BEE7"), mainColorCategory = "Яскравий",
                elements = listOf(DesignElement("Ліжко", "King Size", R.drawable.elem_chair)),
                budget = "$$", isCustom = false
            ),
            InteriorStyle(
                name = "Ванна Spa", roomType = RoomType.BATHROOM,
                description = "Релакс", fullDescription = "Як у спа.",
                imageResIds = listOf(R.drawable.bathroom),
                compatibleSizes = listOf(RoomSize.MEDIUM),
                colorPalette = listOf("#E0F7FA"), mainColorCategory = "Світлий",
                elements = listOf(DesignElement("Дзеркало", "Кругле", R.drawable.elem_shelves)),
                budget = "$$$", isCustom = false
            )
        )
        dao.insertAll(initialData)
    }

    fun getAllAvailableElements(): List<DesignElement> {
        val list = allStylesFromDb.value ?: emptyList()
        val allElements = mutableListOf<DesignElement>()
        list.forEach { style ->
            style.elements.forEach { elem -> allElements.add(elem.copy(isSelected = false)) }
        }
        if (allElements.isEmpty()) {
            return listOf(DesignElement("Стілець", "Базовий", R.drawable.elem_chair), DesignElement("Стіл", "Базовий", R.drawable.elem_table))
        }
        return allElements.distinctBy { it.name }
    }

    fun createCustomDesign(
        name: String, roomType: RoomType, imageUri: String?,
        selectedColors: List<String>, selectedElements: List<DesignElement>
    ) {
        val typeDesc = when(roomType) {
            RoomType.CUSTOM -> "Унікальний мікс"
            RoomType.KITCHEN -> "Кухня (Custom)"
            RoomType.BATHROOM -> "Ванна (Custom)"
            RoomType.BEDROOM -> "Спальня (Custom)"
            RoomType.LIVING_ROOM -> "Вітальня (Custom)"
        }
        val newStyle = InteriorStyle(
            name = name, roomType = roomType, description = typeDesc, fullDescription = "Авторський проект: $name",
            imageResIds = emptyList(), userImageUri = imageUri, compatibleSizes = listOf(RoomSize.SMALL, RoomSize.MEDIUM, RoomSize.LARGE),
            colorPalette = selectedColors, mainColorCategory = "Власний", elements = selectedElements, budget = "Індивідуальний",
            isFavorite = false, isCustom = true
        )
        viewModelScope.launch(Dispatchers.IO) { dao.insert(newStyle) }
    }

    fun toggleFavorite(styleId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val style = dao.getStyleByIdSync(styleId)
            style?.let {
                val updatedStyle = it.copy(isFavorite = !it.isFavorite)
                dao.update(updatedStyle)
            }
        }
    }

    fun selectRoomType(type: RoomType) { currentRoomType = type; updateFilteredList(allStylesFromDb.value) }
    fun filterBySize(size: RoomSize) { currentSizeFilter = size; updateFilteredList(allStylesFromDb.value) }
    fun filterByColor(color: String) { currentColorFilter = color; updateFilteredList(allStylesFromDb.value) }

    private fun updateFilteredList(list: List<InteriorStyle>?) {
        if (list == null) return
        var filtered = list.filter { !it.isCustom }
        filtered = filtered.filter { it.roomType == currentRoomType }
        if (currentSizeFilter != RoomSize.ALL) filtered = filtered.filter { it.compatibleSizes.contains(currentSizeFilter) }
        if (currentColorFilter != "Всі") filtered = filtered.filter { it.mainColorCategory == currentColorFilter }
        _displayedStyles.value = filtered
    }
}