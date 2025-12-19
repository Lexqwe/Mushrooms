package com.example.mushrooms.data.dao

import androidx.room.*
import com.example.mushrooms.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FilterDao {

    // Формы шляпки
    @Query("SELECT id, name, image FROM cap_forms ORDER BY id")
    fun getCapForms(): Flow<List<FilterOption>>

    // Цвета
    @Query("SELECT id, name, hex_code as hexCode FROM colors ORDER BY id")
    fun getColors(): Flow<List<FilterOption>>

    // Поверхности шляпки
    @Query("SELECT id, name, image FROM cap_surfaces ORDER BY id")
    fun getCapSurfaces(): Flow<List<FilterOption>>

    // Края шляпки
    @Query("SELECT id, name, image FROM cap_edges ORDER BY id")
    fun getCapEdges(): Flow<List<FilterOption>>

    // Типы гименофора
    @Query("SELECT id, name, image FROM backcap_hymenophore_types ORDER BY id")
    fun getHymenophoreTypes(): Flow<List<FilterOption>>

    // Прикрепления пластинок
    @Query("SELECT id, name, image FROM backcap_plate_attachments ORDER BY id")
    fun getPlateAttachments(): Flow<List<FilterOption>>

    // Частоты пластинок
    @Query("SELECT id, name, image FROM backcap_plate_frequencies ORDER BY id")
    fun getPlateFrequencies(): Flow<List<FilterOption>>

    // Формы ножки
    @Query("SELECT id, name, image FROM stem_forms ORDER BY id")
    fun getStemForms(): Flow<List<FilterOption>>

    // Поверхности ножки
    @Query("SELECT id, name, image FROM stem_surfaces ORDER BY id")
    fun getStemSurfaces(): Flow<List<FilterOption>>

    // Типы колец
    @Query("SELECT id, name, image FROM ring_types ORDER BY id")
    fun getRingTypes(): Flow<List<FilterOption>>

    // Изменения цвета на срезе
    @Query("SELECT id, name, image FROM cut_color_changes ORDER BY id")
    fun getColorChanges(): Flow<List<FilterOption>>

    // Консистенции мякоти
    @Query("SELECT id, name, image FROM cut_flesh_consistencies ORDER BY id")
    fun getFleshConsistencies(): Flow<List<FilterOption>>

    // Поверхности роста
    @Query("SELECT id, name, image FROM growth_surfaces ORDER BY id")
    fun getGrowthSurfaces(): Flow<List<FilterOption>>

    // Среды роста
    @Query("SELECT id, name, image FROM growth_environments ORDER BY id")
    fun getGrowthEnvironments(): Flow<List<FilterOption>>

    // Паттерны роста
    @Query("SELECT id, name, image FROM growth_patterns ORDER BY id")
    fun getGrowthPatterns(): Flow<List<FilterOption>>
}