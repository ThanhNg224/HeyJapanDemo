package com.example.demoHeyJapan.core.util

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

/**
 * Apply status bar insets to this view's top padding.
 * This ensures the view's content doesn't overlap with the status bar or camera cutout.
 * The original padding of the view is preserved and added to the inset value.
 */
fun View.applyStatusBarInsets() {
    val originalPaddingTop = paddingTop
    val originalPaddingBottom = paddingBottom
    val originalPaddingStart = paddingStart
    val originalPaddingEnd = paddingEnd

    ViewCompat.setOnApplyWindowInsetsListener(this) { view, windowInsets ->
        val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
        view.updatePadding(
            top = originalPaddingTop + insets.top,
            bottom = originalPaddingBottom,
            left = originalPaddingStart,
            right = originalPaddingEnd
        )
        windowInsets
    }
}

