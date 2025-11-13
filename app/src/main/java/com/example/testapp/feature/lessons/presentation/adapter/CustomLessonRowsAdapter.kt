package com.example.testapp.feature.lessons.presentation.adapter

import android.util.Log
import android.view.ViewGroup
import com.example.testapp.feature.lessons.domain.entities.LessonRow

class CustomLessonRowsAdapter(
    private val container: ViewGroup
) {
    private val viewHolder = LessonRowViewHolder(container)

    private var allRows: List<LessonRow> = emptyList()
    private var currentlyRenderedRows: Int = 0
    private val rowsPerBatch = 10
    private var isLoadingMore = false

    val hasMoreRows: Boolean
        get() = currentlyRenderedRows < allRows.size

    fun submitList(rows: List<LessonRow>, onSubmitted: () -> Unit = {}) {
        allRows = rows
        currentlyRenderedRows = 0
        isLoadingMore = false
        container.removeAllViews()
        onSubmitted()
    }

    fun renderNextBatch(onCompleted: () -> Unit) {
        if (isLoadingMore || !hasMoreRows) {
            onCompleted()
            return
        }

        isLoadingMore = true

        val endIndex = minOf(currentlyRenderedRows + rowsPerBatch, allRows.size)
        val rowsToRender = allRows.subList(currentlyRenderedRows, endIndex)

        // Use post to avoid blocking UI
        container.post {
            rowsToRender.forEach { row ->
                val rowView = viewHolder.createAndBindView(row)
                container.addView(rowView)
            }

            currentlyRenderedRows = endIndex
            isLoadingMore = false
            onCompleted()
        }
    }

    fun shouldLoadMore(scrollY: Int, contentHeight: Int, viewHeight: Int): Boolean {
        if (isLoadingMore || !hasMoreRows) return false

        val bottom = contentHeight - viewHeight
        //  80%
        return scrollY >= bottom * 0.8
    }
}

