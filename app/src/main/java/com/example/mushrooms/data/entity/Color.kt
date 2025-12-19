package com.example.mushrooms.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "colors")
data class Color(
    @PrimaryKey(autoGenerate = true) val id: Long?,  // 🔄 Сделать nullable
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "hex_code") val hexCode: String?
)