package com.fungalrisk.monitor.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.fungalrisk.monitor.R
import com.fungalrisk.monitor.databinding.FragmentHomeBinding
import com.fungalrisk.monitor.ui.adapter.ReadingsAdapter
import com.fungalrisk.monitor.ui.viewmodel.MainViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()
    private val adapter = ReadingsAdapter()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        binding.rvRecentDashboard.apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = this@HomeFragment.adapter
        }

        binding.btnViewAnalysis.setOnClickListener {
            findNavController().navigate(R.id.navigation_risk_detail)
        }
        
        binding.btnViewHistory.setOnClickListener {
            findNavController().navigate(R.id.navigation_analytics)
        }
    }

    private fun observeViewModel() {
        viewModel.riskScore.observe(viewLifecycleOwner) { score ->
            binding.riskMeterProgress.progress = score
            binding.tvRiskScore.text = score.toString()
            
            val (status, color) = when {
                score < 30 -> "SAFE" to R.color.safe_green
                score < 60 -> "MODERATE" to R.color.moderate_yellow
                score < 85 -> "WARNING" to R.color.warning_orange
                else -> "CRITICAL" to R.color.critical_red
            }
            binding.tvRiskStatus.text = status
            binding.tvRiskStatus.setTextColor(requireContext().getColor(color))
        }

        viewModel.currentReading.observe(viewLifecycleOwner) { reading ->
            reading?.let {
                binding.tvVocDashboard.text = "${it.voc} ppb"
                binding.tvHumDashboard.text = "${it.humidity}%"
            }
        }

        viewModel.recentReadings.observe(viewLifecycleOwner) { readings ->
            adapter.updateReadings(readings.take(5))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
