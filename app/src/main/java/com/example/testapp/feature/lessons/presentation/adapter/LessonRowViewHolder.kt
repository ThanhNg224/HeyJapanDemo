package com.example.testapp.feature.lessons.presentation.adapter

import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import coil.load
import com.example.testapp.R
import com.example.testapp.databinding.ItemLessonIconBinding
import com.example.testapp.feature.lessons.domain.entities.Lesson
import com.example.testapp.feature.lessons.domain.entities.LessonRow

class LessonRowViewHolder(
    parent: ViewGroup
) {
    private val context = parent.context
    private val itemWidth: Int by lazy { calculateItemWidth() }
    private val spacing: Int by lazy { dpToPx(8) }

    fun createAndBindView(lessonRow: LessonRow): View {
        val rowLayout = createRowContainer()

        lessonRow.lessons.forEachIndexed { index, lesson ->
            val lessonView = createLessonView(lesson)
            rowLayout.addView(lessonView)

            // Add spacing between items (but not after the last item)
            if (index < lessonRow.lessons.size - 1) {
                rowLayout.addView(createSpacingView())
            }
        }

        return rowLayout
    }

    private fun createRowContainer(): LinearLayout {
        return LinearLayout(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(
                dpToPx(12),
                dpToPx(4),
                dpToPx(12),
                dpToPx(4)
            )
        }
    }

    private fun createLessonView(lesson: Lesson): View {
        val binding = ItemLessonIconBinding.inflate(
            LayoutInflater.from(context),
            null,
            false
        )

        // Set dynamic width
        binding.lessonItemContainer.layoutParams = LinearLayout.LayoutParams(
            itemWidth,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        // Set image size
        val paddingPx = dpToPx(8)
        val imageSize = itemWidth - paddingPx
        binding.imageLessonIcon.layoutParams = binding.imageLessonIcon.layoutParams.apply {
            width = imageSize
            height = imageSize
        }

        // Bind data
        binding.textLessonName.text = lesson.name
        binding.imageLessonIcon.load(lesson.iconUrl) {
            crossfade(true)
            placeholder(R.drawable.ic_placeholder)
            error(R.drawable.ic_placeholder)
        }

        return binding.root
    }

    private fun createSpacingView(): View {
        return View(context).apply {
            layoutParams = LinearLayout.LayoutParams(spacing, 0)
        }
    }

    private fun calculateItemWidth(): Int {
        val displayMetrics = context.resources.displayMetrics
        val screenWidthPx = displayMetrics.widthPixels
        val totalPaddingPx = dpToPx(24)
        val totalSpacingPx = dpToPx(8) * (3 - 1)
        val availableWidth = screenWidthPx - totalPaddingPx - totalSpacingPx
        return availableWidth / 3
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * context.resources.displayMetrics.density).toInt()
    }
}

