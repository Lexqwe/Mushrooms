package com.example.mushrooms.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "edibility_types")
data class EdibilityType(
    @PrimaryKey(autoGenerate = true)
    val id: Long?,  // 🔄 Сделать nullable
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "description") val description: String?,
    @ColumnInfo(name = "image") val image: String?
)