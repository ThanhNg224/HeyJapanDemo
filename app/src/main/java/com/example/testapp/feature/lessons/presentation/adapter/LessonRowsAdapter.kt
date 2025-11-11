package com.example.testapp.feature.lessons.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.testapp.databinding.ItemRowLessonsBinding
import com.example.testapp.feature.lessons.domain.entities.Lesson
import com.example.testapp.feature.lessons.domain.entities.LessonRow
import com.example.testapp.feature.lessons.presentation.adapter.LessonIconAdapter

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
        private val binding: ItemRowLessonsBinding,
        private val onLessonClick: (Lesson) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private val lessonIconAdapter = LessonIconAdapter(onLessonClick)

        init {
            binding.recyclerLessons.apply {
                layoutManager = LinearLayoutManager(
                    context,
                    LinearLayoutManager.HORIZONTAL,
                    false
                )
                adapter = lessonIconAdapter
            }
        }

        fun bind(lessonRow: LessonRow) {
            lessonIconAdapter.submitList(lessonRow.lessons)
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
}

