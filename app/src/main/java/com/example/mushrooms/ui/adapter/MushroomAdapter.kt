package com.example.mushrooms.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mushrooms.data.entity.MushroomListItem
import com.example.mushrooms.R
import android.widget.ImageView
import android.widget.TextView

class MushroomAdapter(
    private val onItemClick: (Long) -> Unit
) : ListAdapter<MushroomListItem, MushroomAdapter.MushroomViewHolder>(MushroomDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MushroomViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mushroom_layout, parent, false)
        return MushroomViewHolder(view)
    }

    override fun onBindViewHolder(holder: MushroomViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MushroomViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val mushroomImage: ImageView = itemView.findViewById(R.id.mushroomImage)
        private val mushroomName: TextView = itemView.findViewById(R.id.mushroomName)
        private val mushroomLatinName: TextView = itemView.findViewById(R.id.mushroomLatinName)

        fun bind(mushroom: MushroomListItem) {
            mushroomName.text = mushroom.name
            mushroomLatinName.text = mushroom.latin_name ?: ""
            loadImageFromAssets(itemView.context, mushroom.image, mushroomImage)

            itemView.setOnClickListener {
                onItemClick(mushroom.id)
            }
        }
    }

    private fun loadImageFromAssets(context: android.content.Context, imageName: String?, imageView: android.widget.ImageView) {
        try {
            val inputStream = context.assets.open("img/glossary/$imageName")
            val drawable = android.graphics.drawable.Drawable.createFromStream(inputStream, null)
            imageView.setImageDrawable(drawable)
            inputStream.close()
        } catch (e: java.io.IOException) {
            imageView.setImageResource(R.drawable.base)
        }
    }

    class MushroomDiffCallback : DiffUtil.ItemCallback<MushroomListItem>() {
        override fun areItemsTheSame(oldItem: MushroomListItem, newItem: MushroomListItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: MushroomListItem, newItem: MushroomListItem): Boolean {
            return oldItem == newItem
        }
    }
}