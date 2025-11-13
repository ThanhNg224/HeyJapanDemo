package com.example.testapp.feature.lessons.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.testapp.R
import com.example.testapp.databinding.ItemLessonIconBinding
import com.example.testapp.feature.lessons.domain.entities.Lesson

class LessonIconAdapter(
    private val onLessonClick: (Lesson) -> Unit
) : ListAdapter<Lesson, LessonIconAdapter.LessonViewHolder>(LessonDiffCallback()) {

    private var itemWidth: Int = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LessonViewHolder {
        val binding = ItemLessonIconBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        if (itemWidth == 0) {
            itemWidth = calculateItemWidth(parent)
        }

        return LessonViewHolder(binding, onLessonClick, itemWidth)
    }

    override fun onBindViewHolder(holder: LessonViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    private fun calculateItemWidth(parent: ViewGroup): Int {
        val displayMetrics = parent.context.resources.displayMetrics
        val screenWidthPx = displayMetrics.widthPixels
        // padding
        val totalPaddingDp = 24
        val totalPaddingPx = (totalPaddingDp * displayMetrics.density).toInt()

        // spacing
        val spacingDp = 8
        val totalSpacingPx = (spacingDp * (3 - 1) * displayMetrics.density).toInt()

        // width
        val availableWidth = screenWidthPx - totalPaddingPx - totalSpacingPx

        return availableWidth / 3
    }

    class LessonViewHolder(
        private val binding: ItemLessonIconBinding,
        private val onLessonClick: (Lesson) -> Unit,
        private val itemWidth: Int //tac dung private val
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            // Set dynamic width
            val layoutParams = binding.lessonItemContainer.layoutParams
            layoutParams.width = itemWidth
            binding.lessonItemContainer.layoutParams = layoutParams

            // Set image height
            val paddingPx = (8 * binding.root.context.resources.displayMetrics.density).toInt()
            val imageSize = itemWidth - paddingPx
            val imageLayoutParams = binding.imageLessonIcon.layoutParams
            imageLayoutParams.width = imageSize
            imageLayoutParams.height = imageSize
            binding.imageLessonIcon.layoutParams = imageLayoutParams

            // Request layout to ensure measurements are applied immediately
            binding.root.requestLayout()
        }

        fun bind(lesson: Lesson) {
            binding.textLessonName.text = lesson.name
            binding.imageLessonIcon.load(lesson.iconUrl) {
                crossfade(true)
                placeholder(R.drawable.ic_placeholder)
                error(R.drawable.ic_placeholder)
            }

            binding.root.setOnClickListener {
                onLessonClick(lesson)
            }
        }
    }

    private class LessonDiffCallback : DiffUtil.ItemCallback<Lesson>() {
        override fun areItemsTheSame(oldItem: Lesson, newItem: Lesson): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Lesson, newItem: Lesson): Boolean {
            return oldItem == newItem
        }
    }
}

