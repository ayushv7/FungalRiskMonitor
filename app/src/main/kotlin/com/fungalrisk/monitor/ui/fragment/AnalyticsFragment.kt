package com.fungalrisk.monitor.ui.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.fungalrisk.monitor.data.model.SensorReading
import com.fungalrisk.monitor.databinding.FragmentAnalyticsBinding
import com.fungalrisk.monitor.ui.viewmodel.MainViewModel
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.google.android.material.tabs.TabLayout

class AnalyticsFragment : Fragment() {
    private var _binding: FragmentAnalyticsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAnalyticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupTabs()
        observeData()
    }

    private fun setupTabs() {
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("VOC"))
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Humidity"))
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Temp"))

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                viewModel.recentReadings.value?.let { updateUI(it) }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun observeData() {
        viewModel.recentReadings.observe(viewLifecycleOwner) { readings ->
            if (readings.isNotEmpty()) updateUI(readings)
        }
    }

    private fun updateUI(readings: List<SensorReading>) {
        val selectedTab = binding.tabLayout.selectedTabPosition
        val data = when (selectedTab) {
            0 -> readings.map { it.voc.toFloat() }
            1 -> readings.map { it.humidity.toFloat() }
            else -> readings.map { it.temperature.toFloat() }
        }
        
        setupChart(data)
        updateStats(data, selectedTab)
    }

    private fun setupChart(dataPoints: List<Float>) {
        val entries = dataPoints.reversed().mapIndexed { index, value -> Entry(index.toFloat(), value) }
        val dataSet = LineDataSet(entries, "Level").apply {
            color = Color.parseColor("#2E7D32")
            setCircleColor(Color.parseColor("#2E7D32"))
            lineWidth = 3f
            setDrawFilled(true)
            fillColor = Color.parseColor("#81C784")
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }

        binding.lineChart.apply {
            data = LineData(dataSet)
            description.isEnabled = false
            xAxis.isEnabled = false
            animateX(1000)
            invalidate()
        }
    }

    private fun updateStats(data: List<Float>, type: Int) {
        val unit = when(type) { 0 -> " ppb"; 1 -> "%"; else -> "°C" }
        binding.statMin.apply {
            tvStatLabel.text = "Minimum"
            tvStatValue.text = "${data.minOrNull() ?: 0.0f}$unit"
        }
        binding.statMax.apply {
            tvStatLabel.text = "Maximum"
            tvStatValue.text = "${data.maxOrNull() ?: 0.0f}$unit"
        }
        binding.statAvg.apply {
            tvStatLabel.text = "Average"
            tvStatValue.text = String.format("%.1f%s", data.average(), unit)
        }
        binding.statTrend.apply {
            tvStatLabel.text = "Current"
            tvStatValue.text = "${data.firstOrNull() ?: 0.0f}$unit"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
