package com.example.designercatalog

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface DesignDao {

    @Query("SELECT * FROM styles_table ORDER BY id DESC")
    fun getAllStyles(): LiveData<List<InteriorStyle>>

    @Query("SELECT * FROM styles_table WHERE id = :id")
    fun getStyleByIdLiveData(id: Int): LiveData<InteriorStyle>

    @Query("SELECT * FROM styles_table WHERE id = :id LIMIT 1")
    fun getStyleByIdSync(id: Int): InteriorStyle?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(style: InteriorStyle)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(styles: List<InteriorStyle>)

    @Update
    suspend fun update(style: InteriorStyle)

    @Delete
    suspend fun delete(style: InteriorStyle)

    @Query("SELECT COUNT(*) FROM styles_table")
    suspend fun getCount(): Int
}