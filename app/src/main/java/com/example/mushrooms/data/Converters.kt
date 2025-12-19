package com.example.mushrooms.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromStringToList(value: String?): List<Long>? {
        return value?.removeSurrounding("[", "]")?.split(",")?.map { it.trim().toLong() }
    }

    @TypeConverter
    fun fromListToString(list: List<Long>?): String? {
        return list?.joinToString(separator = ",", prefix = "[", postfix = "]")
    }
}