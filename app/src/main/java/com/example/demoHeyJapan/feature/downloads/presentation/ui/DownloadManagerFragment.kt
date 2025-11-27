package com.example.demoHeyJapan.feature.downloads.presentation.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.demoHeyJapan.core.util.applyStatusBarInsets
import com.example.demoHeyJapan.databinding.FragmentDownloadManagerBinding
import com.example.demoHeyJapan.feature.downloads.presentation.adapter.DownloadLessonsAdapter
import com.example.demoHeyJapan.feature.downloads.presentation.viewmodel.DownloadManagerViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DownloadManagerFragment : Fragment() {

    private var _binding: FragmentDownloadManagerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DownloadManagerViewModel by viewModels()
    private lateinit var adapter: DownloadLessonsAdapter

    private val backPressedCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            handleBackPress()
        }
    }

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
        setupBackPress()
        setupRecyclerView()
        setupClickListeners()
        observeUiState()
    }

    private fun setupBackPress() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            backPressedCallback
        )
    }

    private fun setupRecyclerView() {
        adapter = DownloadLessonsAdapter { lessonId ->
            viewModel.onDownloadClicked(lessonId)
        }

        binding.recyclerViewLessons.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@DownloadManagerFragment.adapter
            (itemAnimator as? androidx.recyclerview.widget.SimpleItemAnimator)?.supportsChangeAnimations = false
        }
    }

    private fun setupClickListeners() {
        binding.buttonBack.setOnClickListener {
            handleBackPress()
        }

        binding.fabDownloadAll.setOnClickListener {
            viewModel.onDownloadAllClicked()
        }
    }

    private fun handleBackPress() {
        val currentState = viewModel.uiState.value

        if (currentState.hasOngoingDownload) {
            showExitConfirmationDialog()
        } else {
            findNavController().navigateUp()
        }
    }

    private fun showExitConfirmationDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Exit Download Manager")
            .setMessage("If you exit, all download processes will be stopped. Do you want to exit?")
            .setPositiveButton("Exit") { dialog, _ ->
                viewModel.cancelAllDownloads()
                dialog.dismiss()
                findNavController().navigateUp()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(true)
            .show()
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

    private fun renderUiState(state: com.example.demoHeyJapan.feature.downloads.presentation.viewmodel.DownloadsUiState) {
//error
        if (state.error != null) {
            Snackbar.make(binding.root, state.error, Snackbar.LENGTH_LONG)
                .setAction("Retry") { viewModel.retry() }
                .show()
        }
// header download progress
        val downloadingCount = state.lessons.count { it.status == com.example.demoHeyJapan.feature.downloads.domain.entities.DownloadStatusUi.DOWNLOADING }
        if (downloadingCount > 0) {
            binding.layoutDownloadProgressContainer.isVisible = true
            binding.textDownloadProgress.text = downloadingCount.toString()
        } else {
            binding.layoutDownloadProgressContainer.isVisible = false
        }

// Update list
        adapter.submitList(state.lessons)

        binding.fabDownloadAll.isEnabled = !state.isDownloadingAll


        // Show/hide empty state
        binding.textEmptyState.isVisible = state.lessons.isEmpty() && !state.isLoading
        binding.recyclerViewLessons.isVisible = state.lessons.isNotEmpty()
    }

    override fun onResume() {
        super.onResume()

        viewLifecycleOwner.lifecycleScope.launch {

            viewModel.retry()
            kotlinx.coroutines.delay(500)
            viewModel.retry()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        showBottomNavigation()
        _binding = null
    }

    private fun hideBottomNavigation() {
        activity?.findViewById<View>(com.example.demoHeyJapan.R.id.bottom_nav_card)?.visibility = View.GONE
    }

    private fun showBottomNavigation() {
        activity?.findViewById<View>(com.example.demoHeyJapan.R.id.bottom_nav_card)?.visibility = View.VISIBLE
    }
}

