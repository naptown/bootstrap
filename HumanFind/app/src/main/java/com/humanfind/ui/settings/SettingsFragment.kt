package com.humanfind.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.humanfind.databinding.FragmentSettingsBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeState()

        binding.btnSaveKeys.setOnClickListener {
            val hunterKey = binding.etHunterKey.text?.toString()?.trim() ?: ""
            val numverifyKey = binding.etNumverifyKey.text?.toString()?.trim() ?: ""
            viewModel.saveKeys(hunterKey, numverifyKey)
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.hunterKey.collect { key ->
                        if (binding.etHunterKey.text.isNullOrBlank() && key.isNotBlank()) {
                            binding.etHunterKey.setText(key)
                        }
                    }
                }
                launch {
                    viewModel.numverifyKey.collect { key ->
                        if (binding.etNumverifyKey.text.isNullOrBlank() && key.isNotBlank()) {
                            binding.etNumverifyKey.setText(key)
                        }
                    }
                }
                launch {
                    viewModel.saved.collect { saved ->
                        if (saved) {
                            Snackbar.make(binding.root, "API keys saved!", Snackbar.LENGTH_SHORT).show()
                            viewModel.resetSaved()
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
