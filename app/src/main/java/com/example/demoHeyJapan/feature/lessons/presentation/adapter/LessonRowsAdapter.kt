package com.example.demoHeyJapan.feature.lessons.presentation.adapter

import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.LinearSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.demoHeyJapan.databinding.ItemRowLessonsBinding
import com.example.demoHeyJapan.feature.lessons.domain.entities.Lesson
import com.example.demoHeyJapan.feature.lessons.domain.entities.LessonRow

class LessonRowsAdapter(
    private val onLessonClick: (Lesson) -> Unit
) : ListAdapter<LessonRow, LessonRowsAdapter.RowViewHolder>(RowDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowViewHolder {
        val binding = ItemRowLessonsBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RowViewHolder(binding, onLessonClick)
    }

    override fun onBindViewHolder(holder: RowViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class RowViewHolder(
        binding: ItemRowLessonsBinding,
        onLessonClick: (Lesson) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private val lessonIconAdapter = LessonIconAdapter(onLessonClick)
        private val recyclerView = binding.recyclerLessons

        init {
            recyclerView.apply {
                layoutManager = LinearLayoutManager(
                    context,
                    LinearLayoutManager.HORIZONTAL,
                    false
                )
                adapter = lessonIconAdapter

                addItemDecoration(CenteringItemDecoration(8))

                // Add snap helper for smooth scrolling
                LinearSnapHelper().attachToRecyclerView(this)
            }
        }

        fun bind(lessonRow: LessonRow) {
            lessonIconAdapter.submitList(lessonRow.lessons) {
                // After list is submitted and items are measured, refresh decorations
                recyclerView.post {
                    recyclerView.invalidateItemDecorations()
                }
            }
        }
    }

    private class RowDiffCallback : DiffUtil.ItemCallback<LessonRow>() {
        override fun areItemsTheSame(oldItem: LessonRow, newItem: LessonRow): Boolean {
            return oldItem.rowIndex == newItem.rowIndex
        }

        override fun areContentsTheSame(oldItem: LessonRow, newItem: LessonRow): Boolean {
            return oldItem == newItem
        }
    }


    // centering items in the row and adding equal spacing between them

    private class CenteringItemDecoration(
        private val spacingDp: Int
    ) : RecyclerView.ItemDecoration() {

        override fun getItemOffsets(
            outRect: Rect,
            view: View,
            parent: RecyclerView,
            state: RecyclerView.State
        ) {
            val position = parent.getChildAdapterPosition(view)
            val itemCount = parent.adapter?.itemCount ?: 0

            if (itemCount == 0 || position == RecyclerView.NO_POSITION) return

            // Convert dp to pixels
            val spacing = (spacingDp * parent.context.resources.displayMetrics.density).toInt()

            // Calculate total width of all items
            val itemWidth = view.layoutParams.width
            if (itemWidth <= 0) return

            val totalItemsWidth = itemWidth * itemCount
            val totalSpacingWidth = spacing * (itemCount - 1)
            val totalContentWidth = totalItemsWidth + totalSpacingWidth

            val parentWidth = parent.width - parent.paddingStart - parent.paddingEnd


            if (totalContentWidth < parentWidth) {
                val remainingSpace = parentWidth - totalContentWidth
                val sidePadding = remainingSpace / 2

                // Add padding to left
                if (position == 0) {
                    outRect.left = sidePadding
                }

                // Add spacing between items
                if (position < itemCount - 1) {
                    outRect.right = spacing
                }

                // Add padding to right
                if (position == itemCount - 1) {
                    outRect.right = sidePadding
                }
            } else {

                if (position < itemCount - 1) {
                    outRect.right = spacing
                }
            }
        }
    }
}


