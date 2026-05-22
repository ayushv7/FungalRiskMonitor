package com.fungalrisk.monitor.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.fungalrisk.monitor.R
import com.fungalrisk.monitor.databinding.FragmentRiskDetailBinding
import com.fungalrisk.monitor.ui.viewmodel.MainViewModel

class RiskDetailFragment : Fragment() {
    private var _binding: FragmentRiskDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRiskDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.toolbar.setNavigationOnClickListener { findNavController().popBackStack() }
        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.riskScore.observe(viewLifecycleOwner) { score ->
            binding.tvRiskScoreDetail.text = "Score: $score/100"
            val colorRes = when {
                score < 30 -> R.color.safe_green
                score < 60 -> R.color.moderate_yellow
                score < 85 -> R.color.warning_orange
                else -> R.color.critical_red
            }
            binding.cardRiskStatus.setCardBackgroundColor(requireContext().getColor(colorRes))
        }

        viewModel.riskAnalysis.observe(viewLifecycleOwner) { analysis ->
            analysis?.let {
                binding.tvRiskLevelDetail.text = it.riskLevel
                binding.tvExplanationDetail.text = it.explanation
                binding.tvRecommendationDetail.text = it.recommendation
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
