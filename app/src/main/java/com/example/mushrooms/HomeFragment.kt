package com.example.mushrooms

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.mushrooms.databinding.HomeLayoutBinding


class HomeFragment : Fragment() {

    private var _binding: HomeLayoutBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = HomeLayoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.homeButtonSearch.setOnClickListener {
            (requireActivity() as MainActivity).setFragmentNavSelect(
                SearchFragment.newInstance(),
                R.id.Search
            )
        }
        binding.homeButtonGuide.setOnClickListener {
            (requireActivity() as MainActivity).setFragment(
                GuideFragment.newInstance()
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        @JvmStatic
        fun newInstance() = HomeFragment()
    }
}