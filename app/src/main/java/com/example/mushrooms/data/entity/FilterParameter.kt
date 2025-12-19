package com.example.mushrooms.data.entity

enum class FilterParameter(
    val displayName: String,
    val tableName: String,
    val columnName: String,
    val hasImage: Boolean = true,
    val isMultipleChoice: Boolean = false,
    val isColor: Boolean = false,
    val matchWeight: Int  // Вес параметра в баллах
) {
    GROWTH_PATTERN("Паттерн роста", "growth_patterns", "growth_pattern_ids", true, true, false, 2),
    GROWTH_SURFACE("Поверхность роста", "growth_surfaces", "growth_surface_ids", false, true, false, 1),
    GROWTH_ENVIRONMENT("Среда роста", "growth_environments", "growth_environment_ids", false, true, false, 1),

    CAP_FORM("Форма шляпки", "cap_forms", "cap_form_id", true, false, false, 3),
    CAP_EDGE("Край шляпки", "cap_edges", "cap_edge_id", true, false, false, 2),
    CAP_COLOR("Цвет шляпки", "colors", "cap_color_ids", false, true, true, 3),
    CAP_SURFACE("Поверхность шляпки", "cap_surfaces", "cap_surface_id", true, false, false, 2),

    STEM_FORM("Форма ножки", "stem_forms", "stem_form_id", true, false, false, 3),
    STEM_COLOR("Цвет ножки", "colors", "stem_color_ids", false, true, true, 3),
    STEM_SURFACE("Поверхность ножки", "stem_surfaces", "stem_surface_id", true, false, false, 2),

    RING_TYPE("Тип кольца", "ring_types", "ring_type_id", true, false, false, 2),
    RING_COLOR("Цвет кольца", "colors", "ring_color_ids", false, true, true, 2),

    HYMENOPHORE("Тип гименофора", "backcap_hymenophore_types", "backcap_hymenophore_type_id", true, false, false, 2),
    PLATE_ATTACHMENT("Прикрепление пластинок", "backcap_plate_attachments", "backcap_plate_attachment_id", true, false, false, 2),
    PLATE_FREQUENCY("Частота пластинок", "backcap_plate_frequencies", "backcap_plate_frequency_id", false, false, false, 2),

    FLESH_CONSISTENCY("Консистенция мякоти", "cut_flesh_consistencies", "cut_flesh_consistency_id", true, false, false, 3),
    COLOR_CHANGE("Изменение цвета на срезе", "cut_color_changes", "cut_color_change_id", false, false, false, 3),
}