package com.example.mushrooms

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.mushrooms.data.AppDatabase
import com.example.mushrooms.data.dao.MushroomDao
import com.example.mushrooms.data.entity.Mushroom
import com.example.mushrooms.databinding.MushroomArticleLayoutBinding
import kotlinx.coroutines.launch
import java.io.IOException

class MushroomArticleFragment : Fragment() {

    private var _binding: MushroomArticleLayoutBinding? = null
    private val binding get() = _binding!!

    private val mushroomId: Long by lazy {
        arguments?.getLong(ARG_MUSHROOM_ID, -1) ?: -1
    }

    private val source: String by lazy {
        arguments?.getString(ARG_SOURCE, SOURCE_GLOSSARY) ?: SOURCE_GLOSSARY
    }

    private lateinit var mushroomDao: MushroomDao

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = MushroomArticleLayoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val database = AppDatabase.getDatabase(requireContext())
        mushroomDao = database.mushroomDao()

        setupClickListeners()
        loadMushroomData()
    }

    private fun setupClickListeners() {
        binding.backButton.setOnClickListener {
            returnToPreviousScreen()
        }
    }

    private fun loadMushroomData() {
        lifecycleScope.launch {
            if (mushroomId != -1L) {
                val mushroom = mushroomDao.getMushroomById(mushroomId)
                mushroom?.let {
                    bindMushroomData(it)
                } ?: run {
                    showError("Гриб не найден")
                }
            } else {
                showError("Неверный ID гриба")
            }
        }
    }

    private fun bindMushroomData(mushroom: Mushroom) {
        with(binding) {
            mushroomName.text = mushroom.name
            latinName.text = mushroom.latinName ?: ""
            folkNames.text = mushroom.folkNames ?: "Народных названий нет"
            mainInfo.text = mushroom.mainInfo ?: "Описание отсутствует"
            setMushroomImage(mushroom)
        }
    }

    private fun setMushroomImage(mushroom: Mushroom) {
        try {
            val inputStream = requireContext().assets.open("img/glossary/${mushroom.image}")
            val drawable = android.graphics.drawable.Drawable.createFromStream(inputStream, null)
            binding.mushroomImage.setImageDrawable(drawable)
            inputStream.close()
        } catch (e: IOException) {
            binding.mushroomImage.setImageResource(R.drawable.base)
        }
    }

    private fun showError(message: String) {
        binding.mushroomName.text = "Ошибка"
        binding.mainInfo.text = message
    }

    private fun returnToPreviousScreen() {
        when (source) {
            SOURCE_SEARCH -> {
                // Получаем сохраненные фильтры из SearchResultsFragment
                val savedFilters = SearchResultsFragment.getSavedFilters()

                if (savedFilters != null && savedFilters.isNotEmpty()) {
                    // Создаем новый SearchResultsFragment с сохраненными фильтрами
                    val resultsFragment = SearchResultsFragment.newInstance(savedFilters)
                    (requireActivity() as MainActivity).setFragment(resultsFragment)
                } else {
                    // Если фильтров нет, возвращаемся к поиску
                    (requireActivity() as MainActivity).setFragment(SearchFragment.newInstance())
                }
            }
            SOURCE_GLOSSARY -> {
                // Возвращаемся к глоссарию
                (requireActivity() as MainActivity).setFragment(GlossaryFragment.newInstance())
            }
            else -> {
                // По умолчанию возвращаемся к глоссарию
                (requireActivity() as MainActivity).setFragment(GlossaryFragment.newInstance())
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_MUSHROOM_ID = "mushroom_id"
        private const val ARG_SOURCE = "source"

        const val SOURCE_SEARCH = "search"
        const val SOURCE_GLOSSARY = "glossary"

        fun newInstance(mushroomId: Long, source: String = SOURCE_GLOSSARY): MushroomArticleFragment {
            return MushroomArticleFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_MUSHROOM_ID, mushroomId)
                    putString(ARG_SOURCE, source)
                }
            }
        }
    }
}