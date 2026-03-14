package com.humanfind.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.humanfind.R
import com.humanfind.data.models.SearchType
import com.humanfind.databinding.FragmentHomeBinding
import com.humanfind.ui.SearchUiState
import com.humanfind.ui.SearchViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SearchViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupSearchTypeTabs()
        setupSearchInput()
        observeState()
    }

    private fun setupSearchTypeTabs() {
        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val type = when (checkedIds.firstOrNull()) {
                R.id.chipName -> SearchType.NAME
                R.id.chipPhone -> SearchType.PHONE
                R.id.chipEmail -> SearchType.EMAIL
                R.id.chipUsername -> SearchType.USERNAME
                else -> SearchType.NAME
            }
            viewModel.setSearchType(type)
            updateHint(type)
        }
        binding.chipName.isChecked = true
    }

    private fun updateHint(type: SearchType) {
        binding.searchInputLayout.hint = when (type) {
            SearchType.NAME -> "Enter full name (e.g. John Doe)"
            SearchType.PHONE -> "Enter phone number (e.g. +14155552671)"
            SearchType.EMAIL -> "Enter email address"
            SearchType.USERNAME -> "Enter username or handle"
        }
    }

    private fun setupSearchInput() {
        binding.btnSearch.setOnClickListener { triggerSearch() }
        binding.searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                triggerSearch()
                true
            } else false
        }
    }

    private fun triggerSearch() {
        val query = binding.searchInput.text?.toString()?.trim() ?: return
        if (query.isBlank()) {
            binding.searchInputLayout.error = "Please enter a search query"
            return
        }
        binding.searchInputLayout.error = null
        hideKeyboard()
        viewModel.search(query)
    }

    private fun hideKeyboard() {
        val imm = ContextCompat.getSystemService(requireContext(), InputMethodManager::class.java)
        imm?.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is SearchUiState.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                            binding.btnSearch.isEnabled = false
                        }
                        is SearchUiState.Success -> {
                            binding.progressBar.visibility = View.GONE
                            binding.btnSearch.isEnabled = true
                            findNavController().navigate(R.id.action_home_to_results)
                        }
                        is SearchUiState.Error -> {
                            binding.progressBar.visibility = View.GONE
                            binding.btnSearch.isEnabled = true
                            binding.searchInputLayout.error = state.message
                        }
                        else -> {
                            binding.progressBar.visibility = View.GONE
                            binding.btnSearch.isEnabled = true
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
