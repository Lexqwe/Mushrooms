package com.example.mushrooms.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mushrooms.data.entity.FilterItem
import com.example.mushrooms.databinding.ItemParameterLayoutBinding

class ParametersAdapter(
    private val onParameterClick: (FilterItem) -> Unit
) : ListAdapter<FilterItem, ParametersAdapter.ParameterViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ParameterViewHolder {
        val binding = ItemParameterLayoutBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ParameterViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ParameterViewHolder, position: Int) {
        val filterItem = getItem(position)
        holder.bind(filterItem)
    }

    inner class ParameterViewHolder(
        private val binding: ItemParameterLayoutBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(filterItem: FilterItem) {
            binding.parameterName.text = filterItem.parameter.displayName

            if (filterItem.displayValue.isNotEmpty()) {
                binding.selectedValue.text = filterItem.displayValue
                binding.selectedValue.visibility = View.VISIBLE
            } else {
                binding.selectedValue.text = "Не выбрано"
            }

            binding.root.setOnClickListener {
                onParameterClick(filterItem)
            }
            binding.root.isClickable = true
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<FilterItem>() {
            override fun areItemsTheSame(oldItem: FilterItem, newItem: FilterItem): Boolean {
                return oldItem.parameter == newItem.parameter
            }

            override fun areContentsTheSame(oldItem: FilterItem, newItem: FilterItem): Boolean {
                return oldItem == newItem
            }
        }
    }
}