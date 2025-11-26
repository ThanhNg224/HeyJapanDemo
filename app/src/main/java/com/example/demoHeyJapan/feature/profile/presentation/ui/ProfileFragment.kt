package com.example.demoHeyJapan.feature.profile.presentation.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.demoHeyJapan.R
import com.example.demoHeyJapan.core.util.applyStatusBarInsets
import com.example.demoHeyJapan.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Apply status bar insets to root view
        binding.root.applyStatusBarInsets()

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.itemPaymentMethod.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_paymentMethodsFragment)
        }

        binding.itemDownloadManager.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_downloadManagerFragment)
        }

        // Other items can be implemented later
        binding.itemAccountSettings.setOnClickListener {
            // Navigate to account settings
        }

        binding.itemNotifications.setOnClickListener {
            // Navigate to notifications
        }

        binding.itemPrivacyPolicy.setOnClickListener {
            // Navigate to privacy policy
        }

        binding.itemHelpSupport.setOnClickListener {
            // Navigate to help & support
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

