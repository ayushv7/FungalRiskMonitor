package com.fungalrisk.monitor.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.fungalrisk.monitor.databinding.FragmentHistoryBinding
import com.fungalrisk.monitor.ui.adapter.ReadingsAdapter
import com.fungalrisk.monitor.ui.viewmodel.MainViewModel

class HistoryFragment : Fragment() {
    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()
    private val adapter = ReadingsAdapter()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvHistory.adapter = adapter
        
        binding.swipeRefreshHistory.setOnRefreshListener {
            viewModel.refreshRecentReadings()
        }

        viewModel.recentReadings.observe(viewLifecycleOwner) { readings ->
            adapter.updateReadings(readings)
            binding.swipeRefreshHistory.isRefreshing = false
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
