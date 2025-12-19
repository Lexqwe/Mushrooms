package com.example.mushrooms.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "mushrooms",
    foreignKeys = [
        ForeignKey(entity = EdibilityType::class, parentColumns = ["id"], childColumns = ["edibility_type_id"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = Season::class, parentColumns = ["id"], childColumns = ["season_id"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = CapForm::class, parentColumns = ["id"], childColumns = ["cap_form_id"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = CapSurface::class, parentColumns = ["id"], childColumns = ["cap_surface_id"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = CapEdge::class, parentColumns = ["id"], childColumns = ["cap_edge_id"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = BackcapHymenophoreType::class, parentColumns = ["id"], childColumns = ["backcap_hymenophore_type_id"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = BackcapPlateAttachment::class, parentColumns = ["id"], childColumns = ["backcap_plate_attachment_id"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = BackcapPlateFrequency::class, parentColumns = ["id"], childColumns = ["backcap_plate_frequency_id"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = StemForm::class, parentColumns = ["id"], childColumns = ["stem_form_id"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = StemSurface::class, parentColumns = ["id"], childColumns = ["stem_surface_id"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = RingType::class, parentColumns = ["id"], childColumns = ["ring_type_id"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = CutColorChange::class, parentColumns = ["id"], childColumns = ["cut_color_change_id"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = CutFleshConsistency::class, parentColumns = ["id"], childColumns = ["cut_flesh_consistency_id"], onDelete = ForeignKey.SET_NULL)
    ]
)
data class Mushroom(
    @PrimaryKey(autoGenerate = true)
    val id: Long?,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "latin_name")
    val latinName: String?,

    @ColumnInfo(name = "red_book_status", defaultValue = "0")
    val redBookStatus: Int = 0,

    @ColumnInfo(name = "folk_names")
    val folkNames: String?,

    @ColumnInfo(name = "main_info")
    val mainInfo: String?,

    // Все внешние ключи
    @ColumnInfo(name = "edibility_type_id")
    val edibilityTypeId: Long?,

    @ColumnInfo(name = "season_id")
    val seasonId: Long?,

    @ColumnInfo(name = "cap_form_id")
    val capFormId: Long?,

    @ColumnInfo(name = "cap_color_ids")
    val capColorIds: String?,

    @ColumnInfo(name = "cap_surface_id")
    val capSurfaceId: Long?,

    @ColumnInfo(name = "cap_edge_id")
    val capEdgeId: Long?,

    @ColumnInfo(name = "backcap_hymenophore_type_id")
    val backcapHymenophoreTypeId: Long?,

    @ColumnInfo(name = "backcap_plate_attachment_id")
    val backcapPlateAttachmentId: Long?,

    @ColumnInfo(name = "backcap_plate_frequency_id")
    val backcapPlateFrequencyId: Long?,

    @ColumnInfo(name = "stem_form_id")
    val stemFormId: Long?,

    @ColumnInfo(name = "stem_surface_id")
    val stemSurfaceId: Long?,

    @ColumnInfo(name = "stem_color_ids")
    val stemColorIds: String?,

    @ColumnInfo(name = "ring_type_id")
    val ringTypeId: Long?,

    @ColumnInfo(name = "ring_color_ids")
    val ringColorIds: String?,

    @ColumnInfo(name = "cut_color_change_id")
    val cutColorChangeId: Long?,

    @ColumnInfo(name = "cut_flesh_consistency_id")
    val cutFleshConsistencyId: Long?,

    @ColumnInfo(name = "growth_surface_ids")
    val growthSurfaceIds: String?,

    @ColumnInfo(name = "growth_environment_ids")
    val growthEnvironmentIds: String?,

    @ColumnInfo(name = "growth_pattern_ids")
    val growthPatternIds: String?,

    @ColumnInfo(name = "created_at")
    val createdAt: String?, // ← Оставить как String?ф

    @ColumnInfo(name = "image")
    val image: String?
)

data class MushroomListItem(
    val id: Long,
    val name: String,
    val latin_name: String?,
    val image: String?
)