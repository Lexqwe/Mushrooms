package com.example.mushrooms

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mushrooms.data.AppDatabase
import com.example.mushrooms.data.entity.*
import com.example.mushrooms.databinding.FragmentSearchResultsBinding
import com.example.mushrooms.ui.adapter.MushroomAdapter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SearchResultsFragment : Fragment() {

    private var _binding: FragmentSearchResultsBinding? = null
    private val binding get() = _binding!!

    private lateinit var database: AppDatabase
    private lateinit var mushroomAdapter: MushroomAdapter

    companion object {
        private const val ARG_FILTERS = "filters"

        // Статическое поле для сохранения фильтров
        private var savedFilters: List<FilterItem>? = null

        @JvmStatic
        fun newInstance(filters: List<FilterItem>): SearchResultsFragment {
            // Сохраняем фильтры
            savedFilters = filters
            return SearchResultsFragment().apply {
                arguments = Bundle().apply {
                    putSerializable(ARG_FILTERS, ArrayList(filters))
                }
            }
        }

        @JvmStatic
        fun getSavedFilters(): List<FilterItem>? {
            return savedFilters
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentSearchResultsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = AppDatabase.getDatabase(requireContext())

        setupRecyclerView()
        setupClickListeners()
        performScoredSearch()
    }

    private fun setupRecyclerView() {
        mushroomAdapter = MushroomAdapter { mushroomId ->
            navigateToMushroomDetail(mushroomId)
        }

        binding.resultsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = mushroomAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupClickListeners() {
        binding.backButton.setOnClickListener {
            returnToSearch()
        }
    }

    private fun performScoredSearch() {
        viewLifecycleOwner.lifecycleScope.launch {
            binding.emptyState.visibility = View.GONE
            binding.resultsRecyclerView.visibility = View.GONE

            try {
                // Получаем фильтры из аргументов
                val filters = arguments?.getSerializable(ARG_FILTERS) as? List<FilterItem> ?: emptyList()

                // Получаем все грибы для оценки
                val allMushrooms = database.mushroomDao().getAllMushrooms().first()

                // Оцениваем каждый гриб по фильтрам
                val searchResults = allMushrooms.map { mushroom ->
                    calculateMatchScore(mushroom, filters)
                }.filter { it.matchPercentage > 0 } // Фильтруем нулевые совпадения
                    .sortedByDescending { it.matchPercentage } // Сортируем по убыванию совпадения


                if (searchResults.isEmpty()) {
                    showEmptyState()
                } else {
                    val mushroomListItems = searchResults.map { result ->
                        MushroomListItem(
                            id = result.mushroom.id,
                            name = result.mushroom.name,
                            latin_name = result.mushroom.latin_name,
                            image = result.mushroom.image
                        )
                    }
                    mushroomAdapter.submitList(mushroomListItems)
                    binding.resultsRecyclerView.visibility = View.VISIBLE
                    binding.emptyState.visibility = View.GONE

                }
            } catch (e: Exception) {
                showEmptyState()
                Toast.makeText(requireContext(), "Ошибка при поиске: ${e.message}", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }
    }

    private fun calculateMatchScore(mushroom: Mushroom, filters: List<FilterItem>): SearchResult {
        var totalScore = 0
        var maxPossibleScore = 0
        val matchedParameters = mutableListOf<FilterParameter>()

        filters.forEach { filterItem ->
            val parameter = filterItem.parameter
            maxPossibleScore += parameter.matchWeight

            val isMatch = when (parameter) {
                // Одиночные выборы (один ID)
                FilterParameter.CAP_FORM ->
                    mushroom.capFormId != null && filterItem.selectedValues.contains(mushroom.capFormId)

                FilterParameter.CAP_SURFACE ->
                    mushroom.capSurfaceId != null && filterItem.selectedValues.contains(mushroom.capSurfaceId)

                FilterParameter.CAP_EDGE ->
                    mushroom.capEdgeId != null && filterItem.selectedValues.contains(mushroom.capEdgeId)

                FilterParameter.HYMENOPHORE ->
                    mushroom.backcapHymenophoreTypeId != null && filterItem.selectedValues.contains(mushroom.backcapHymenophoreTypeId)

                FilterParameter.PLATE_ATTACHMENT ->
                    mushroom.backcapPlateAttachmentId != null && filterItem.selectedValues.contains(mushroom.backcapPlateAttachmentId)

                FilterParameter.PLATE_FREQUENCY ->
                    mushroom.backcapPlateFrequencyId != null && filterItem.selectedValues.contains(mushroom.backcapPlateFrequencyId)

                FilterParameter.STEM_FORM ->
                    mushroom.stemFormId != null && filterItem.selectedValues.contains(mushroom.stemFormId)

                FilterParameter.STEM_SURFACE ->
                    mushroom.stemSurfaceId != null && filterItem.selectedValues.contains(mushroom.stemSurfaceId)

                FilterParameter.RING_TYPE ->
                    mushroom.ringTypeId != null && filterItem.selectedValues.contains(mushroom.ringTypeId)

                FilterParameter.COLOR_CHANGE ->
                    mushroom.cutColorChangeId != null && filterItem.selectedValues.contains(mushroom.cutColorChangeId)

                FilterParameter.FLESH_CONSISTENCY ->
                    mushroom.cutFleshConsistencyId != null && filterItem.selectedValues.contains(mushroom.cutFleshConsistencyId)

                // Множественные выборы (список ID в строке через запятую)
                FilterParameter.CAP_COLOR ->
                    checkMultipleChoiceMatch(mushroom.capColorIds, filterItem.selectedValues)

                FilterParameter.STEM_COLOR ->
                    checkMultipleChoiceMatch(mushroom.stemColorIds, filterItem.selectedValues)

                FilterParameter.RING_COLOR ->
                    checkMultipleChoiceMatch(mushroom.ringColorIds, filterItem.selectedValues)

                FilterParameter.GROWTH_SURFACE ->
                    checkMultipleChoiceMatch(mushroom.growthSurfaceIds, filterItem.selectedValues)

                FilterParameter.GROWTH_ENVIRONMENT ->
                    checkMultipleChoiceMatch(mushroom.growthEnvironmentIds, filterItem.selectedValues)

                FilterParameter.GROWTH_PATTERN ->
                    checkMultipleChoiceMatch(mushroom.growthPatternIds, filterItem.selectedValues)
            }

            if (isMatch) {
                totalScore += parameter.matchWeight
                matchedParameters.add(parameter)
            }
        }

        val matchPercentage = if (maxPossibleScore > 0) {
            (totalScore * 100 / maxPossibleScore).coerceIn(0, 100)
        } else {
            0
        }

        return SearchResult(
            mushroom = MushroomListItem(
                id = mushroom.id ?: 0,
                name = mushroom.name,
                latin_name = mushroom.latinName,
                image = mushroom.image
            ),
            matchPercentage = matchPercentage,
            matchedParameters = matchedParameters,
            totalScore = totalScore
        )
    }

    private fun checkMultipleChoiceMatch(mushroomIdsString: String?, selectedValues: List<Long>): Boolean {
        if (mushroomIdsString.isNullOrEmpty() || selectedValues.isEmpty()) return false

        val mushroomIds = mushroomIdsString.split(",").mapNotNull { it.trim().toLongOrNull() }
        return selectedValues.any { it in mushroomIds }
    }

    private fun showEmptyState() {
        if (_binding == null) return

        binding.emptyState.visibility = View.VISIBLE
        binding.resultsRecyclerView.visibility = View.GONE

    }

    private fun navigateToMushroomDetail(mushroomId: Long) {
        val detailFragment = MushroomArticleFragment.newInstance(mushroomId, MushroomArticleFragment.SOURCE_SEARCH)
        (requireActivity() as MainActivity).setFragment(detailFragment)
    }

    private fun returnToSearch() {
        (requireActivity() as MainActivity).setFragment(SearchFragment.newInstance())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}