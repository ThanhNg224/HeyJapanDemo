package com.example.testapp.feature.downloads.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.testapp.R
import com.example.testapp.databinding.ItemDownloadLessonBinding
import com.example.testapp.feature.downloads.domain.entities.DownloadStatusUi
import com.example.testapp.feature.downloads.domain.entities.DownloadableLesson

class DownloadLessonsAdapter(
    private val onDownloadClick: (String) -> Unit
) : ListAdapter<DownloadableLesson, DownloadLessonsAdapter.DownloadLessonViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DownloadLessonViewHolder {
        val binding = ItemDownloadLessonBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DownloadLessonViewHolder(binding, onDownloadClick)
    }

    override fun onBindViewHolder(holder: DownloadLessonViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DownloadLessonViewHolder(
        private val binding: ItemDownloadLessonBinding,
        private val onDownloadClick: (String) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(lesson: DownloadableLesson) {
            binding.textLessonName.text = lesson.name

            // Load icon
            binding.imageLessonIcon.load(lesson.iconUrl) {
                crossfade(true)
                placeholder(R.drawable.ic_placeholder)
                error(R.drawable.ic_placeholder)
            }

            // Update UI based on download status
            when (lesson.status) {
                DownloadStatusUi.NOT_DOWNLOADED -> {
                    binding.buttonDownload.visibility = android.view.View.VISIBLE
                    binding.progressContainer.visibility = android.view.View.GONE
                    binding.buttonDownload.setImageResource(android.R.drawable.stat_sys_download)
                    binding.buttonDownload.contentDescription = "Download"
                }
                DownloadStatusUi.DOWNLOADING -> {
                    binding.buttonDownload.visibility = android.view.View.GONE
                    binding.progressContainer.visibility = android.view.View.VISIBLE

                    // Update circular progress
                    binding.progressDownload.progress = lesson.progress

                    // Update percentage text
                    binding.textProgress.text = "${lesson.progress}%"
                }
                DownloadStatusUi.DOWNLOADED -> {
                    binding.buttonDownload.visibility = android.view.View.VISIBLE
                    binding.progressContainer.visibility = android.view.View.GONE
                    binding.buttonDownload.setImageResource(android.R.drawable.ic_menu_delete)
                    binding.buttonDownload.contentDescription = "Delete"
                }
            }

            binding.buttonDownload.setOnClickListener {
                onDownloadClick(lesson.id)
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<DownloadableLesson>() {
        override fun areItemsTheSame(
            oldItem: DownloadableLesson,
            newItem: DownloadableLesson
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: DownloadableLesson,
            newItem: DownloadableLesson
        ): Boolean {
            return oldItem == newItem
        }
    }
}

