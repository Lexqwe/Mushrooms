package com.example.mushrooms.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "seasons")
data class Season(
    @PrimaryKey(autoGenerate = true)
    val id: Long?,  // 🔄 Сделать nullable
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "months") val months: String?,
    @ColumnInfo(name = "image") val image: String?
)