package com.humanfind.ui.results

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.humanfind.databinding.FragmentResultsBinding
import com.humanfind.ui.SearchUiState
import com.humanfind.ui.SearchViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ResultsFragment : Fragment() {

    private var _binding: FragmentResultsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SearchViewModel by activityViewModels()
    private lateinit var adapter: ResultsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResultsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecycler()
        observeState()

        binding.btnNewSearch.setOnClickListener {
            viewModel.reset()
            findNavController().navigateUp()
        }
    }

    private fun setupRecycler() {
        adapter = ResultsAdapter { result ->
            val action = ResultsFragmentDirections.actionResultsToDetail(result)
            findNavController().navigate(action)
        }
        binding.recyclerResults.adapter = adapter
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is SearchUiState.Success -> {
                            binding.tvQueryLabel.text = "Results for: \"${viewModel.currentQuery.value}\""
                            adapter.submitList(state.results)
                            binding.recyclerResults.visibility = View.VISIBLE
                            binding.emptyView.visibility = View.GONE
                        }
                        is SearchUiState.Error -> {
                            binding.emptyView.visibility = View.VISIBLE
                            binding.recyclerResults.visibility = View.GONE
                            binding.tvEmpty.text = state.message
                        }
                        else -> {}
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
