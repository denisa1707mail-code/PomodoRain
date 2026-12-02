package com.example.pomodorain.ui.history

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
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pomodorain.databinding.FragmentHistoryBinding
import com.example.pomodorain.ui.common.applyStatusBarPadding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding: FragmentHistoryBinding
        get() = requireNotNull(_binding) {
            "FragmentHistoryBinding for HistoryFragment must not be null"
        }

    private val viewModel: HistoryViewModel by viewModels()

    private val sessionAdapter = SessionAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvSessions.applyStatusBarPadding()

        setupRecyclerView()
        observeState()
    }

    private fun setupRecyclerView() {
        binding.rvSessions.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = sessionAdapter
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::render)
            }
        }
    }

    private fun render(state: HistoryUiState) {
        with(binding) {
            when (state) {
                is HistoryUiState.Loading -> {
                    llEmptyHistory.isVisible = false
                    rvSessions.isVisible = false
                }

                is HistoryUiState.Empty,
                is HistoryUiState.Error -> {
                    llEmptyHistory.isVisible = true
                    rvSessions.isVisible = false
                    sessionAdapter.submitList(emptyList())
                }

                is HistoryUiState.Success -> {
                    llEmptyHistory.isVisible = false
                    rvSessions.isVisible = true
                    sessionAdapter.submitList(state.sessions)
                }
            }
        }
    }

    override fun onDestroyView() {
        binding.rvSessions.adapter = null
        super.onDestroyView()
        _binding = null
    }
}