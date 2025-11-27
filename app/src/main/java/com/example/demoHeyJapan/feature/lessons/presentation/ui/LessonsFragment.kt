package com.example.demoHeyJapan.feature.lessons.presentation.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.demoHeyJapan.MainActivity
import com.example.demoHeyJapan.core.presentation.viewmodel.SharedNavigationViewModel
import com.example.demoHeyJapan.core.util.applyStatusBarInsets
import com.example.demoHeyJapan.databinding.FragmentLessonsBinding
import com.example.demoHeyJapan.feature.lessons.presentation.adapter.LessonRowsAdapter
import com.example.demoHeyJapan.feature.lessons.presentation.viewmodel.LessonsUiState
import com.example.demoHeyJapan.feature.lessons.presentation.viewmodel.LessonsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LessonsFragment : Fragment() {

    private var _binding: FragmentLessonsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LessonsViewModel by viewModels()
    private val sharedViewModel: SharedNavigationViewModel by activityViewModels()

    private val rowsAdapter by lazy {
        LessonRowsAdapter { lesson ->
            sharedViewModel.selectLesson(
                SharedNavigationViewModel.LessonDisplayData(
                    id = lesson.id,
                    name = lesson.name,
                    iconUrl = lesson.iconUrl
                )
            )
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLessonsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Apply status bar insets to root view
        binding.root.applyStatusBarInsets()

        setupRecyclerView()
        observeUiState()
        observeNavigationEvents()

        // Load lessons
        viewModel.loadLessons()

        // Retry button click
        binding.buttonRetry.setOnClickListener {
            viewModel.retry()
        }

//        // Switch to Fragment2 button
//        binding.buttonSwitchToFragment2.setOnClickListener {
//            Log.d("LessonsFragment", "Switching to LessonsFragment2")
//            findNavController().navigate(R.id.action_lessonsFragment_to_lessonsFragment2)
//        }
    }

    private fun observeNavigationEvents() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                sharedViewModel.navigationEvent.collect { event ->
                    when (event) {
                        is SharedNavigationViewModel.NavigationEvent.NavigateToSearch -> {
                            (requireActivity() as? MainActivity)?.switchToSearchTab()
                            sharedViewModel.clearNavigationEvent()
                        }
                        null -> {}
                    }
                }
            }
        }
    }

    private fun setupRecyclerView() {
        binding.recyclerLessonRows.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = rowsAdapter
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is LessonsUiState.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                            binding.recyclerLessonRows.visibility = View.GONE
                            binding.layoutError.visibility = View.GONE
                        }
                        is LessonsUiState.Success -> {
                            binding.progressBar.visibility = View.GONE
                            binding.recyclerLessonRows.visibility = View.VISIBLE
                            binding.layoutError.visibility = View.GONE
                            rowsAdapter.submitList(state.rows)
                        }
                        is LessonsUiState.Error -> {
                            binding.progressBar.visibility = View.GONE
                            binding.recyclerLessonRows.visibility = View.GONE
                            binding.layoutError.visibility = View.VISIBLE
                            binding.textError.text = state.message
                        }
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

