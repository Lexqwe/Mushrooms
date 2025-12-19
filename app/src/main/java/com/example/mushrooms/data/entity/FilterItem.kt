package com.example.mushrooms.data.entity

data class FilterItem(
    val parameter: FilterParameter,
    val selectedValues: List<Long> = emptyList(),
    val displayValue: String = ""
) {
    fun getDisplayText(): String {
        return if (displayValue.isNotEmpty()) {
            "${parameter.displayName}: $displayValue"
        } else {
            parameter.displayName
        }
    }
}

data class FilterOption(
    val id: Long,
    val name: String,
    val image: String? = null,
    val hexCode: String? = null // для цветов
)

data class FilterState(
    val activeFilters: List<FilterItem> = emptyList(),
    val isLoading: Boolean = false
)

data class SearchResult(
    val mushroom: MushroomListItem,
    val matchPercentage: Int, // 0-100%
    val matchedParameters: List<FilterParameter>, // Какие параметры совпали
    val totalScore: Int // Общее количество баллов
) {
    fun getMatchDescription(): String {
        return when {
            matchPercentage >= 90 -> "Очень высокое совпадение"
            matchPercentage >= 70 -> "Высокое совпадение"
            matchPercentage >= 50 -> "Среднее совпадение"
            matchPercentage >= 30 -> "Низкое совпадение"
            else -> "Минимальное совпадение"
        }
    }
}