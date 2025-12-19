package com.example.mushrooms

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mushrooms.data.AppDatabase
import com.example.mushrooms.data.dao.MushroomDao
import com.example.mushrooms.data.entity.MushroomListItem
import com.example.mushrooms.databinding.GlossaryLayoutBinding
import com.example.mushrooms.ui.adapter.MushroomAdapter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

class GlossaryFragment : Fragment() {

    private var _binding: GlossaryLayoutBinding? = null
    private val binding get() = _binding!!

    private lateinit var database: AppDatabase
    private lateinit var mushroomDao: MushroomDao
    private lateinit var mushroomAdapter: MushroomAdapter

    private var searchJob: Job? = null
    private var currentSearchQuery = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = GlossaryLayoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = AppDatabase.getDatabase(requireContext())
        mushroomDao = database.mushroomDao()

        setupRecyclerView()
        setupSearchView()
        loadMushrooms()
    }

    private fun setupRecyclerView() {
        mushroomAdapter = MushroomAdapter(
            onItemClick = { mushroomId ->
                navigateToMushroomDetail(mushroomId)
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = mushroomAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let {
                    performSearch(it.trim())
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                searchJob?.cancel()

                val searchText = newText?.trim() ?: ""
                currentSearchQuery = searchText

                searchJob = lifecycleScope.launch {
                    delay(300)

                    if (searchText == currentSearchQuery) {
                        performSearch(searchText)
                    }
                }
                return false
            }
        })

        binding.searchView.setOnCloseListener {
            currentSearchQuery = ""
            loadMushrooms()
            false
        }
    }

    private fun performSearch(searchText: String) {
        if (searchText.isEmpty()) {
            loadMushrooms()
        } else {
            loadMushroomsWithSearch(searchText)
        }
    }

    private fun loadMushrooms() {
        lifecycleScope.launch {
            mushroomDao.getMushroomListItems().collect { mushrooms ->
                updateUI(mushrooms)
            }
        }
    }

    private fun loadMushroomsWithSearch(searchText: String) {
        lifecycleScope.launch {
            mushroomDao.searchMushroomListItems(searchText).collect { mushrooms ->
                updateUI(mushrooms)
            }
        }
    }

    private fun updateUI(mushrooms: List<MushroomListItem>) {
        if (mushrooms.isEmpty()) {
            if (currentSearchQuery.isNotEmpty()) {
                showEmptySearchState(currentSearchQuery)
            } else {
                showEmptyState()
            }
        } else {
            showMushroomsList()
            mushroomAdapter.submitList(mushrooms)
        }
    }

    private fun showEmptyState() {
        binding.recyclerView.visibility = View.GONE
        binding.emptyState.visibility = View.VISIBLE
        binding.emptyState.text = "В базе нет грибов"
    }

    private fun showEmptySearchState(searchQuery: String) {
        binding.recyclerView.visibility = View.GONE
        binding.emptyState.visibility = View.VISIBLE
        binding.emptyState.text = "По запросу \"$searchQuery\" ничего не найдено"
    }

    private fun showMushroomsList() {
        binding.recyclerView.visibility = View.VISIBLE
        binding.emptyState.visibility = View.GONE
    }

    private fun navigateToMushroomDetail(mushroomId: Long) {
        val detailFragment = MushroomArticleFragment.newInstance(
            mushroomId,
            MushroomArticleFragment.SOURCE_GLOSSARY
        )
        (requireActivity() as MainActivity).setFragment(detailFragment)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_SEARCH_QUERY, currentSearchQuery)
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        savedInstanceState?.getString(KEY_SEARCH_QUERY)?.let { query ->
            if (query.isNotEmpty()) {
                binding.searchView.setQuery(query, false)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
        _binding = null
    }

    companion object {
        private const val KEY_SEARCH_QUERY = "SEARCH_QUERY"

        @JvmStatic
        fun newInstance() = GlossaryFragment()
    }
}