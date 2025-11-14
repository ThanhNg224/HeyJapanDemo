package com.example.testapp.feature.lessons.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.testapp.R
import com.example.testapp.databinding.ItemLessonIconBinding
import com.example.testapp.databinding.ItemTestIconBinding
import com.example.testapp.feature.lessons.domain.entities.Lesson
import com.example.testapp.feature.lessons.domain.entities.LessonDisplayType

class LessonIconAdapter(
    private val onLessonClick: (Lesson) -> Unit
) : ListAdapter<Lesson, RecyclerView.ViewHolder>(LessonDiffCallback()) {

    private var itemWidth: Int = 0

    companion object {
        private const val VIEW_TYPE_LESSON = 1
        private const val VIEW_TYPE_TEST = 2
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position).displayType) {
            LessonDisplayType.LESSON -> VIEW_TYPE_LESSON
            LessonDisplayType.TEST -> VIEW_TYPE_TEST
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        if (itemWidth == 0) {
            itemWidth = calculateItemWidth(parent)
        }

        return when (viewType) {
            VIEW_TYPE_LESSON -> {
                val binding = ItemLessonIconBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                LessonViewHolder(binding, onLessonClick, itemWidth)
            }
            VIEW_TYPE_TEST -> {
                val binding = ItemTestIconBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                TestViewHolder(binding, onLessonClick, itemWidth)
            }
            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)
        when (holder) {
            is LessonViewHolder -> holder.bind(item)
            is TestViewHolder -> holder.bind(item)
        }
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
        private val itemWidth: Int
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

    class TestViewHolder(
        private val binding: ItemTestIconBinding,
        private val onLessonClick: (Lesson) -> Unit,
        private val itemWidth: Int
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            // Set dynamic width to match lesson items
            val layoutParams = binding.testItemContainer.layoutParams
            layoutParams.width = (1.2 * itemWidth).toInt()
            binding.testItemContainer.layoutParams = layoutParams

            // Request layout to ensure measurements are applied immediately
            binding.root.requestLayout()
        }

        fun bind(lesson: Lesson) {
            // The review pill icon and text are already in the layout
            // Just set the click listener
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

