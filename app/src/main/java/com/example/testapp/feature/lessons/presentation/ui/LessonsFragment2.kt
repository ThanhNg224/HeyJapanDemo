package com.example.testapp.feature.lessons.presentation.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.testapp.databinding.FragmentLessons2Binding
import com.example.testapp.feature.lessons.presentation.adapter.CustomLessonRowsAdapter
import com.example.testapp.feature.lessons.presentation.viewmodel.LessonsUiState
import com.example.testapp.feature.lessons.presentation.viewmodel.LessonsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LessonsFragment2 : Fragment() {

    private var _binding: FragmentLessons2Binding? = null
    private val binding get() = _binding!!

    private val viewModel: LessonsViewModel by viewModels()

    private val customAdapter by lazy {
        CustomLessonRowsAdapter(binding.containerLessonRows)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLessons2Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupScrollListener()
        observeUiState()

        // Load lessons
        viewModel.loadLessons()

        // Retry button click
        binding.buttonRetry.setOnClickListener {
            viewModel.retry()
        }
    }

    private fun setupScrollListener() {
        binding.scrollViewLessons.setOnScrollChangeListener(
            NestedScrollView.OnScrollChangeListener { v, _, scrollY, _, _ ->
                val contentHeight = v.getChildAt(0).height
                val viewHeight = v.height

                if (customAdapter.shouldLoadMore(scrollY, contentHeight, viewHeight)) {
                    renderNextBatch()
                }
            }
        )
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    handleUiState(state)
                }
            }
        }
    }

    private fun handleUiState(state: LessonsUiState) {
        when (state) {
            is LessonsUiState.Loading -> {
                showLoading()
            }
            is LessonsUiState.Success -> {
                showSuccess(state)
            }
            is LessonsUiState.Error -> {
                showError(state.message)
            }
        }
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.scrollViewLessons.visibility = View.GONE
        binding.layoutError.visibility = View.GONE
        binding.progressBarLoadingMore.visibility = View.GONE
    }

    private fun showSuccess(state: LessonsUiState.Success) {
        binding.progressBar.visibility = View.GONE
        binding.scrollViewLessons.visibility = View.VISIBLE
        binding.layoutError.visibility = View.GONE

        customAdapter.submitList(state.rows) {
            // Render first batch after list is submitted
            renderNextBatch()
        }
    }

    private fun showError(message: String) {
        binding.progressBar.visibility = View.GONE
        binding.scrollViewLessons.visibility = View.GONE
        binding.layoutError.visibility = View.VISIBLE
        binding.textError.text = message
        binding.progressBarLoadingMore.visibility = View.GONE
    }

    private fun renderNextBatch() {
        binding.progressBarLoadingMore.visibility = View.VISIBLE

        customAdapter.renderNextBatch {
            binding.progressBarLoadingMore.visibility = View.GONE
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

