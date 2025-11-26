package com.example.demoHeyJapan.feature.downloads.presentation.adapter

import android.animation.ObjectAnimator
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.demoHeyJapan.R
import com.example.demoHeyJapan.databinding.ItemDownloadLessonBinding
import com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadStatusUi
import com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadableLesson

class DownloadLessonsAdapter(
    private val onDownloadClick: (String) -> Unit
) : ListAdapter<DownloadableLesson, DownloadLessonsAdapter.DownloadLessonViewHolder>(DiffCallback) {

    init {
        setHasStableIds(true)
    }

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

    override fun getItemId(position: Int): Long {
        return getItem(position).id.hashCode().toLong()
    }

    class DownloadLessonViewHolder(
        private val binding: ItemDownloadLessonBinding,
        private val onDownloadClick: (String) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(lesson: DownloadableLesson) {
            binding.textLessonName.text = lesson.name

            // Load icon
            binding.imageLessonIcon.load(lesson.iconUrl) {
                crossfade(false)
                placeholder(R.drawable.ic_placeholder)
                error(R.drawable.ic_placeholder)
            }

            // Update UI based on download status
            when (lesson.status) {
                DownloadStatusUi.NOT_DOWNLOADED -> {
                    binding.buttonDownload.visibility = android.view.View.VISIBLE
                    binding.lottiePreparing.visibility = android.view.View.GONE
                    binding.progressContainer.visibility = android.view.View.GONE

                    if (binding.lottiePreparing.isAnimating) {
                        binding.lottiePreparing.pauseAnimation()
                    }

                    binding.buttonDownload.setImageResource(android.R.drawable.stat_sys_download)
                    binding.buttonDownload.setColorFilter(
                        binding.root.context.getColor(R.color.green),
                        android.graphics.PorterDuff.Mode.SRC_IN
                    )
                    binding.buttonDownload.contentDescription = "Download"

                    binding.cardContainer.setCardBackgroundColor(
                        binding.root.context.getColor(android.R.color.white)
                    )
                }
                DownloadStatusUi.FETCHING_DETAIL -> {
                    binding.buttonDownload.visibility = android.view.View.GONE
                    binding.progressContainer.visibility = android.view.View.GONE
                    binding.lottiePreparing.visibility = android.view.View.VISIBLE

                    // Set animation speed to 1.5x for faster, more frequent blinking
                    binding.lottiePreparing.speed = 1.5f
                    if (!binding.lottiePreparing.isAnimating) {
                        binding.lottiePreparing.playAnimation()
                    }

                    binding.cardContainer.setCardBackgroundColor(
                        binding.root.context.getColor(android.R.color.white)
                    )
                }
                DownloadStatusUi.DOWNLOADING -> {
                    binding.buttonDownload.visibility = android.view.View.GONE
                    binding.lottiePreparing.visibility = android.view.View.GONE
                    binding.progressContainer.visibility = android.view.View.VISIBLE

                    if (binding.lottiePreparing.isAnimating) {
                        binding.lottiePreparing.pauseAnimation()
                    }

                    animateProgress(lesson.progress)

                    binding.cardContainer.setCardBackgroundColor(
                        binding.root.context.getColor(android.R.color.white)
                    )
                }
                DownloadStatusUi.DOWNLOADED -> {
                    binding.buttonDownload.visibility = android.view.View.VISIBLE
                    binding.lottiePreparing.visibility = android.view.View.GONE
                    binding.progressContainer.visibility = android.view.View.GONE

                    if (binding.lottiePreparing.isAnimating) {
                        binding.lottiePreparing.pauseAnimation()
                    }

                    binding.buttonDownload.setImageResource(R.drawable.ic_delete)
                    binding.buttonDownload.setColorFilter(
                        binding.root.context.getColor(R.color.grey_600),
                        android.graphics.PorterDuff.Mode.SRC_IN
                    )
                    binding.buttonDownload.contentDescription = "Delete"

                    binding.cardContainer.setCardBackgroundColor(
                        binding.root.context.getColor(R.color.light_green)
                    )
                }
            }


            binding.itemContainer.setOnClickListener {
                onDownloadClick(lesson.id)
            }
        }

        private fun animateProgress(newProgress: Int) {
            val lastProgress = (binding.progressDownload.tag as? Int) ?: binding.progressDownload.progress
            binding.progressDownload.tag = newProgress

            if (newProgress == lastProgress) {
                binding.textProgress.text = "$newProgress%"
                return
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                binding.progressDownload.setProgress(newProgress, true)
            } else {
                ObjectAnimator.ofInt(binding.progressDownload, "progress", lastProgress, newProgress).apply {
                    duration = 250
                    interpolator = DecelerateInterpolator()
                }.start()
            }

            binding.textProgress.text = "$newProgress%"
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

