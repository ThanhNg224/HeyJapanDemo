package com.example.testapp.feature.lessons.presentation.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.testapp.R
import com.example.testapp.databinding.FragmentLessonsBinding
import com.example.testapp.feature.lessons.presentation.adapter.LessonRowsAdapter
import com.example.testapp.feature.lessons.presentation.viewmodel.LessonsUiState
import com.example.testapp.feature.lessons.presentation.viewmodel.LessonsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LessonsFragment : Fragment() {

    private var _binding: FragmentLessonsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LessonsViewModel by viewModels()

    private val rowsAdapter by lazy {
        LessonRowsAdapter { lesson ->
            // Handle lesson click - navigate with lesson id and name
            Toast.makeText(
                requireContext(),
                "Lesson clicked: ${lesson.name} (ID: ${lesson.id})",
                Toast.LENGTH_SHORT
            ).show()
            // TODO: Navigate to lesson detail screen
            // findNavController().navigate(
            //     LessonsFragmentDirections.actionLessonsFragmentToLessonDetailFragment(
            //         lessonId = lesson.id,
            //         lessonName = lesson.name
            //     )
            // )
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

        setupRecyclerView()
        observeUiState()

        // Load lessons
        viewModel.loadLessons()

        // Retry button click
        binding.buttonRetry.setOnClickListener {
            viewModel.retry()
        }

        // Switch to Fragment2 button
        binding.buttonSwitchToFragment2.setOnClickListener {
            Log.d("LessonsFragment", "Switching to LessonsFragment2")
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, LessonsFragment2())
                .addToBackStack(null)
                .commit()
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

