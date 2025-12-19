package com.example.mushrooms

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mushrooms.data.AppDatabase
import com.example.mushrooms.data.entity.FilterOption
import com.example.mushrooms.data.entity.FilterParameter
import com.example.mushrooms.databinding.FragmentParameterOptionsBinding
import com.example.mushrooms.ui.adapters.OptionsAdapter
import kotlinx.coroutines.CancellationException

class ParameterOptionsFragment : Fragment() {

    private var _binding: FragmentParameterOptionsBinding? = null
    private val binding get() = _binding!!

    private lateinit var database: AppDatabase
    private lateinit var optionsAdapter: OptionsAdapter
    private lateinit var currentParameter: FilterParameter
    private var currentSelection: List<Long> = emptyList()

    var onOptionSelected: ((FilterOption) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentParameterOptionsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Получаем параметры из аргументов (ОДИН РАЗ)
        currentParameter = arguments?.getSerializable(ARG_PARAMETER) as? FilterParameter
            ?: throw IllegalArgumentException("Parameter is required")
        currentSelection = arguments?.getLongArray(ARG_CURRENT_SELECTION)?.toList() ?: emptyList()

        database = AppDatabase.getDatabase(requireContext())

        setupUI()
        setupRecyclerView()
        setupClickListeners()
        loadOptionsFromDatabase()
    }

    private fun setupUI() {
        // Устанавливаем заголовок
        binding.titleText.text = currentParameter.displayName
    }

    private fun setupRecyclerView() {
        optionsAdapter = OptionsAdapter(
            hasImages = currentParameter.hasImage,
            isColor = currentParameter.isColor,
            onOptionClick = { option ->
                onOptionSelected(option)
            }
        )

        binding.optionsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = optionsAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupClickListeners() {
        binding.closeButton.setOnClickListener {
            returnToSearch()
        }
    }

    private fun loadOptionsFromDatabase() {
        lifecycleScope.launchWhenStarted {
            try {
                val flow = when (currentParameter) {
                    FilterParameter.CAP_FORM -> database.filterDao().getCapForms()
                    FilterParameter.CAP_COLOR -> database.filterDao().getColors()
                    FilterParameter.CAP_SURFACE -> database.filterDao().getCapSurfaces()
                    FilterParameter.CAP_EDGE -> database.filterDao().getCapEdges()
                    FilterParameter.HYMENOPHORE -> database.filterDao().getHymenophoreTypes()
                    FilterParameter.PLATE_ATTACHMENT -> database.filterDao().getPlateAttachments()
                    FilterParameter.PLATE_FREQUENCY -> database.filterDao().getPlateFrequencies()
                    FilterParameter.STEM_FORM -> database.filterDao().getStemForms()
                    FilterParameter.STEM_SURFACE -> database.filterDao().getStemSurfaces()
                    FilterParameter.STEM_COLOR -> database.filterDao().getColors()
                    FilterParameter.RING_TYPE -> database.filterDao().getRingTypes()
                    FilterParameter.RING_COLOR -> database.filterDao().getColors()
                    FilterParameter.COLOR_CHANGE -> database.filterDao().getColorChanges()
                    FilterParameter.FLESH_CONSISTENCY -> database.filterDao().getFleshConsistencies()
                    FilterParameter.GROWTH_SURFACE -> database.filterDao().getGrowthSurfaces()
                    FilterParameter.GROWTH_ENVIRONMENT -> database.filterDao().getGrowthEnvironments()
                    FilterParameter.GROWTH_PATTERN -> database.filterDao().getGrowthPatterns()
                }

                flow.collect { options ->
                    val optionsWithClear = mutableListOf<FilterOption>().apply {
                        add(
                            FilterOption(
                                id = -1,
                                name = "Очистить",
                                image = null
                            )
                        )
                        addAll(options)
                    }
                    optionsAdapter.submitList(optionsWithClear)
                }

            } catch (e: Exception) {
                if (e is CancellationException) {
                    return@launchWhenStarted
                }
            }
        }
    }

    private fun onOptionSelected(option: FilterOption) {
        if (option.id == -1L) {
            onClearSelected()
        } else {
            onOptionSelected?.invoke(option)
        }
        returnToSearch()
    }

    private fun onClearSelected() {
        onOptionSelected?.invoke(
            FilterOption(
                id = -1,
                name = "",
                image = null
            )
        )
    }

    private fun returnToSearch() {
        (requireActivity() as MainActivity).setFragment(SearchFragment.newInstance())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_PARAMETER = "parameter"
        private const val ARG_CURRENT_SELECTION = "currentSelection"

        @JvmStatic
        fun newInstance(parameter: FilterParameter, currentSelection: List<Long> = emptyList()): ParameterOptionsFragment {
            return ParameterOptionsFragment().apply {
                arguments = Bundle().apply {
                    putSerializable(ARG_PARAMETER, parameter)
                    putLongArray(ARG_CURRENT_SELECTION, currentSelection.toLongArray())
                }
            }
        }
    }
}