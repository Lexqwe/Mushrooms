package com.example.mushrooms.data.dao

import androidx.annotation.Nullable
import androidx.room.*
import com.example.mushrooms.data.entity.Mushroom
import com.example.mushrooms.data.entity.MushroomListItem
import kotlinx.coroutines.flow.Flow

@Dao
interface MushroomDao {

    // Получение всех грибов
    @Query("SELECT * FROM mushrooms ORDER BY name ASC")
    fun getAllMushrooms(): Flow<List<Mushroom>>

    @Query("SELECT * FROM mushrooms WHERE id = :id")
    suspend fun getMushroomById(id: Long): Mushroom?

    @Query("SELECT id, name, latin_name, image FROM mushrooms ORDER BY name ASC")
    fun getMushroomListItems(): Flow<List<MushroomListItem>>

    @Query("""
    SELECT id, name, latin_name, image 
    FROM mushrooms 
    WHERE LOWER(name) LIKE '%' || LOWER(:searchText) || '%' 
       OR LOWER(latin_name) LIKE '%' || LOWER(:searchText) || '%'
    ORDER BY 
        CASE 
            WHEN LOWER(name) LIKE LOWER(:searchText) || '%' THEN 1
            WHEN LOWER(latin_name) LIKE LOWER(:searchText) || '%' THEN 2
            ELSE 3
        END,
        name
    """)
    fun searchMushroomListItems(searchText: String): Flow<List<MushroomListItem>>

    @Query("""
        SELECT * FROM mushrooms 
        WHERE 
        (:capFormId IS NULL OR cap_form_id = :capFormId)
        AND (:capSurfaceId IS NULL OR cap_surface_id = :capSurfaceId)
        AND (:capEdgeId IS NULL OR cap_edge_id = :capEdgeId)
        AND (:hymenophoreTypeId IS NULL OR backcap_hymenophore_type_id = :hymenophoreTypeId)
        AND (:plateAttachmentId IS NULL OR backcap_plate_attachment_id = :plateAttachmentId)
        AND (:plateFrequencyId IS NULL OR backcap_plate_frequency_id = :plateFrequencyId)
        AND (:stemFormId IS NULL OR stem_form_id = :stemFormId)
        AND (:stemSurfaceId IS NULL OR stem_surface_id = :stemSurfaceId)
        AND (:ringTypeId IS NULL OR ring_type_id = :ringTypeId)
        AND (:colorChangeId IS NULL OR cut_color_change_id = :colorChangeId)
        AND (:fleshConsistencyId IS NULL OR cut_flesh_consistency_id = :fleshConsistencyId)
        AND (:capColorId IS NULL OR (',' || cap_color_ids || ',') LIKE '%,' || :capColorId || ',%')
        AND (:stemColorId IS NULL OR (',' || stem_color_ids || ',') LIKE '%,' || :stemColorId || ',%')
        AND (:ringColorId IS NULL OR (',' || ring_color_ids || ',') LIKE '%,' || :ringColorId || ',%')
        AND (:growthSurfaceId IS NULL OR (',' || growth_surface_ids || ',') LIKE '%,' || :growthSurfaceId || ',%')
        AND (:growthEnvironmentId IS NULL OR (',' || growth_environment_ids || ',') LIKE '%,' || :growthEnvironmentId || ',%')
        AND (:growthPatternId IS NULL OR (',' || growth_pattern_ids || ',') LIKE '%,' || :growthPatternId || ',%')
        ORDER BY name ASC
    """)
    fun searchMushrooms(
        capFormId: Long? = null,
        capSurfaceId: Long? = null,
        capEdgeId: Long? = null,
        hymenophoreTypeId: Long? = null,
        plateAttachmentId: Long? = null,
        plateFrequencyId: Long? = null,
        stemFormId: Long? = null,
        stemSurfaceId: Long? = null,
        ringTypeId: Long? = null,
        colorChangeId: Long? = null,
        fleshConsistencyId: Long? = null,
        capColorId: Long? = null,
        stemColorId: Long? = null,
        ringColorId: Long? = null,
        growthSurfaceId: Long? = null,
        growthEnvironmentId: Long? = null,
        growthPatternId: Long? = null
    ): Flow<List<Mushroom>>
}

