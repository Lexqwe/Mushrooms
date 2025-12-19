package com.example.mushrooms

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mushrooms.data.AppDatabase
import com.example.mushrooms.data.entity.FilterItem
import com.example.mushrooms.data.entity.FilterOption
import com.example.mushrooms.data.entity.FilterParameter
import com.example.mushrooms.databinding.SearchLayoutBinding
import com.example.mushrooms.ui.adapters.ParametersAdapter

class SearchFragment : Fragment() {

    private var _binding: SearchLayoutBinding? = null
    private val binding get() = _binding!!

    private lateinit var database: AppDatabase
    private lateinit var parametersAdapter: ParametersAdapter

    // Статическое поле для сохранения фильтров между экземплярами фрагмента
    companion object {
        @JvmStatic
        fun newInstance() = SearchFragment()

        private val selectedFilters = mutableMapOf<FilterParameter, FilterItem>()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = SearchLayoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = AppDatabase.getDatabase(requireContext())

        setupRecyclerView()
        setupClickListeners()
        loadParameters()
    }

    private fun setupRecyclerView() {
        parametersAdapter = ParametersAdapter(
            onParameterClick = { filterItem ->
                openParameterOptions(filterItem)
            }
        )

        binding.parametersRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = parametersAdapter
            setHasFixedSize(true)
        }
    }

    private fun loadParameters() {
        val allParameters = FilterParameter.values().map { parameter ->
            selectedFilters[parameter] ?: FilterItem(parameter) // Если нет выбранного - пустой
        }

        parametersAdapter.submitList(allParameters)
    }

    private fun openParameterOptions(filterItem: FilterItem) {
        val optionsFragment = ParameterOptionsFragment.Companion.newInstance(
            parameter = filterItem.parameter,
            currentSelection = filterItem.selectedValues
        )

        // Устанавливаем callback для получения результата
        optionsFragment.onOptionSelected = { selectedOption ->
            updateFilterSelection(filterItem.parameter, selectedOption)
        }

        (requireActivity() as MainActivity).setFragment(optionsFragment)
    }

    private fun updateFilterSelection(parameter: FilterParameter, selectedOption: FilterOption) {
        if (selectedOption.id == -1L) {
            // Очищаем выбранное значение
            selectedFilters.remove(parameter)
        } else {
            // Сохраняем новое значение
            val filterItem = FilterItem(
                parameter = parameter,
                selectedValues = listOf(selectedOption.id),
                displayValue = selectedOption.name
            )
            selectedFilters[parameter] = filterItem
        }

        loadParameters()
    }

    private fun performSearch() {
        if (selectedFilters.isNotEmpty()) {
            val resultsFragment = SearchResultsFragment.newInstance(
                filters = selectedFilters.values.toList()
            )
            (requireActivity() as MainActivity).setFragment(resultsFragment)
        } else {
            Toast.makeText(
                requireContext(),
                "Выберите хотя бы один параметр",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun clearAllFilters() {
        selectedFilters.clear()
        loadParameters()
    }

    private fun setupClickListeners() {
        binding.searchButton.setOnClickListener {
            performSearch()
        }
        binding.clearButton.setOnClickListener {
            clearAllFilters()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}