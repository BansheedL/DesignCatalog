package com.example.designercatalog

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

enum class RoomSize {
    SMALL, MEDIUM, LARGE, ALL
}

enum class RoomType {
    KITCHEN, BATHROOM, BEDROOM, LIVING_ROOM, CUSTOM
}

data class DesignElement(
    val name: String,
    val description: String,
    val imageResId: Int,
    var isSelected: Boolean = false
) : Serializable

@Entity(tableName = "styles_table")
data class InteriorStyle(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,
    val roomType: RoomType,
    val description: String,
    val fullDescription: String,
    val imageResIds: List<Int>,
    val userImageUri: String? = null,
    val compatibleSizes: List<RoomSize>,
    val colorPalette: List<String>,
    val mainColorCategory: String,
    val elements: List<DesignElement>,
    val budget: String,
    var isFavorite: Boolean = false,

    val isCustom: Boolean = false
) : Serializable