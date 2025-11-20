package com.example.testapp.feature.downloads.presentation.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.testapp.core.util.applyStatusBarInsets
import com.example.testapp.databinding.FragmentDownloadManagerBinding
import com.example.testapp.feature.downloads.presentation.adapter.DownloadLessonsAdapter
import com.example.testapp.feature.downloads.presentation.viewmodel.DownloadManagerViewModel
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DownloadManagerFragment : Fragment() {

    private var _binding: FragmentDownloadManagerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DownloadManagerViewModel by viewModels()
    private lateinit var adapter: DownloadLessonsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDownloadManagerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.root.applyStatusBarInsets()

        hideBottomNavigation()
        setupRecyclerView()
        setupClickListeners()
        observeUiState()
    }

    private fun setupRecyclerView() {
        adapter = DownloadLessonsAdapter { lessonId ->
            viewModel.onDownloadClicked(lessonId)
        }

        binding.recyclerViewLessons.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@DownloadManagerFragment.adapter
        }
    }

    private fun setupClickListeners() {
        binding.buttonBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.fabDownloadAll.setOnClickListener {
            viewModel.onDownloadAllClicked()
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderUiState(state)
                }
            }
        }
    }

    private fun renderUiState(state: com.example.testapp.feature.downloads.presentation.viewmodel.DownloadsUiState) {

        // Error state
        if (state.error != null) {
            Snackbar.make(binding.root, state.error, Snackbar.LENGTH_LONG)
                .setAction("Retry") { viewModel.retry() }
                .show()
        }

        // Update header progress text - show count of downloading items only
        val downloadingCount = state.lessons.count { it.status == com.example.testapp.feature.downloads.domain.entities.DownloadStatusUi.DOWNLOADING }
        if (downloadingCount > 0) {
            binding.textDownloadProgress.isVisible = true
            binding.textDownloadProgress.text = downloadingCount.toString()
        } else {
            binding.textDownloadProgress.isVisible = false
        }

        // Update lessons list
        adapter.submitList(state.lessons)

        // Update Download All button
        binding.fabDownloadAll.isEnabled = !state.isDownloadingAll
        binding.fabDownloadAll.text = if (state.isDownloadingAll) {
            "Downloading All..."
        } else {
            "Download All"
        }

        // Show/hide empty state
        binding.textEmptyState.isVisible = state.lessons.isEmpty() && !state.isLoading
        binding.recyclerViewLessons.isVisible = state.lessons.isNotEmpty()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        showBottomNavigation()
        _binding = null
    }

    private fun hideBottomNavigation() {
        activity?.findViewById<View>(com.example.testapp.R.id.bottom_nav_card)?.visibility = View.GONE
    }

    private fun showBottomNavigation() {
        activity?.findViewById<View>(com.example.testapp.R.id.bottom_nav_card)?.visibility = View.VISIBLE
    }
}

