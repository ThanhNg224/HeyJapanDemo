package com.example.demoHeyJapan.feature.search.presentation.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.demoHeyJapan.core.presentation.viewmodel.SharedNavigationViewModel
import com.example.demoHeyJapan.core.util.applyStatusBarInsets
import com.example.demoHeyJapan.databinding.FragmentSearchBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val sharedViewModel: SharedNavigationViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Apply status bar insets to root view
        binding.root.applyStatusBarInsets()

        // Observe selected lesson data from SharedViewModel
        observeSelectedLesson()
    }

    private fun observeSelectedLesson() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                sharedViewModel.selectedLessonData.collect { lessonData ->
                    if (lessonData != null) {
                        // Display lesson information
                        val displayText = buildString {
                            appendLine("Selected Lesson Information:")
                            appendLine()
                            appendLine("Lesson Name: ${lessonData.name}")
                            appendLine("Lesson ID: ${lessonData.id}")
                            if (!lessonData.iconUrl.isNullOrEmpty()) {
                                appendLine("Icon URL: ${lessonData.iconUrl}")
                            }
                        }

                        binding.textSearchTitle.text = displayText
                    } else {
                        // Default state
                        binding.textSearchTitle.text = "Search"
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

