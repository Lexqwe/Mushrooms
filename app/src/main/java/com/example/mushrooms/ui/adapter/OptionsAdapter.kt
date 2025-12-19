package com.example.mushrooms.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mushrooms.databinding.ItemOptionLayoutBinding

class OptionsAdapter(
    private val hasImages: Boolean,
    private val isColor: Boolean,
    private val onOptionClick: (com.example.mushrooms.data.entity.FilterOption) -> Unit
) : ListAdapter<com.example.mushrooms.data.entity.FilterOption, OptionsAdapter.OptionViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OptionViewHolder {
        val binding = ItemOptionLayoutBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OptionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OptionViewHolder, position: Int) {
        val option = getItem(position)
        holder.bind(option)
    }

    inner class OptionViewHolder(
        private val binding: ItemOptionLayoutBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(option: com.example.mushrooms.data.entity.FilterOption) {
            binding.optionName.text = option.name
            when {
                hasImages && option.image != null -> {
                    binding.optionIcon.visibility = android.view.View.VISIBLE
                    loadImageFromAssets(binding.root.context, option.image, binding.optionIcon)

                    // Стандартный размер для картинок
                    val layoutParams = binding.optionIcon.layoutParams
                    layoutParams.width = 200
                    layoutParams.height = 200
                    binding.optionIcon.layoutParams = layoutParams
                    binding.optionIcon.background = null
                }
                isColor && option.hexCode != null -> {
                    binding.optionIcon.visibility = android.view.View.VISIBLE
                    val color = android.graphics.Color.parseColor(option.hexCode)
                    binding.optionIcon.setImageDrawable(null)

                    val layoutParams = binding.optionIcon.layoutParams
                    layoutParams.width = 64
                    layoutParams.height = 64
                    binding.optionIcon.layoutParams = layoutParams

                    binding.optionIcon.background = createCircleDrawable(color)
                }
                else -> {
                    binding.optionIcon.visibility = android.view.View.GONE
                }
            }

            binding.root.setOnClickListener {
                onOptionClick(option)
            }
        }

        private fun loadImageFromAssets(context: android.content.Context, imageName: String, imageView: android.widget.ImageView) {
            try {
                val inputStream = context.assets.open("img/filter/$imageName")
                val drawable = android.graphics.drawable.Drawable.createFromStream(inputStream, null)
                imageView.setImageDrawable(drawable)
                inputStream.close()
            } catch (e: java.io.IOException) {
                imageView.visibility = android.view.View.GONE
            }
        }

        private fun createCircleDrawable(color: Int): android.graphics.drawable.Drawable {
            val shape = android.graphics.drawable.GradientDrawable()
            shape.shape = android.graphics.drawable.GradientDrawable.OVAL
            shape.setColor(color)
            shape.setSize(64, 64)
            return shape
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<com.example.mushrooms.data.entity.FilterOption>() {
            override fun areItemsTheSame(oldItem: com.example.mushrooms.data.entity.FilterOption, newItem: com.example.mushrooms.data.entity.FilterOption): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: com.example.mushrooms.data.entity.FilterOption, newItem: com.example.mushrooms.data.entity.FilterOption): Boolean {
                return oldItem == newItem
            }
        }
    }
}