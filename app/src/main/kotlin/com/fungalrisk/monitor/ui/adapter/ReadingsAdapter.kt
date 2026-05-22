package com.fungalrisk.monitor.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.fungalrisk.monitor.R
import com.fungalrisk.monitor.data.model.SensorReading
import com.fungalrisk.monitor.databinding.ItemReadingPremiumBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReadingsAdapter : RecyclerView.Adapter<ReadingsAdapter.ReadingViewHolder>() {

    private var readings: List<SensorReading> = emptyList()

    fun updateReadings(newReadings: List<SensorReading>) {
        readings = newReadings
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReadingViewHolder {
        val binding = ItemReadingPremiumBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReadingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReadingViewHolder, position: Int) = holder.bind(readings[position])

    override fun getItemCount() = readings.size

    class ReadingViewHolder(private val binding: ItemReadingPremiumBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(reading: SensorReading) {
            binding.apply {
                tvTimestampPremium.text = formatTimestamp(reading.timestamp)
                tvReadingMain.text = "${reading.humidity}%"
                tvStatusSummary.text = "VOC: ${reading.voc} ppb | Temp: ${reading.temperature}°C"
                
                val riskColor = if (reading.humidity > 70 || reading.voc > 200) R.color.critical_red else R.color.safe_green
                riskIndicator.setBackgroundColor(root.context.getColor(riskColor))
            }
        }

        private fun formatTimestamp(timestamp: Long): String {
            val format = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
            return format.format(Date(timestamp * 1000))
        }
    }
}
