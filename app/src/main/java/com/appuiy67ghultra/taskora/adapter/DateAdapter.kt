package com.appuiy67ghultra.taskora.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.appuiy67ghultra.taskora.R
import com.appuiy67ghultra.taskora.databinding.ItemDateBinding

class DateAdapter(
    private val dates: List<Pair<String, String>>, // Pair<DateString (d/M/yyyy), DayText (MON)>
    private val onDateClick: (dateString: String, position: Int) -> Unit
) : RecyclerView.Adapter<DateAdapter.DateViewHolder>() {

    private var selectedPosition = 0

    inner class DateViewHolder(val binding: ItemDateBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    setSelectedPosition(position)
                    onDateClick(dates[position].first, position)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DateViewHolder {
        val binding = ItemDateBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DateViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DateViewHolder, position: Int) {
        val (dateString, dayText) = dates[position]
        holder.binding.apply {
            tvDayName.text = dayText
            tvDayNumber.text = dateString.substringBefore("/")

            if (position == selectedPosition) {
                root.setCardBackgroundColor(ContextCompat.getColor(root.context, R.color.mint))
                tvDayName.setTextColor(ContextCompat.getColor(root.context, R.color.white))
                tvDayNumber.setTextColor(ContextCompat.getColor(root.context, R.color.white))
                dotIndicator.visibility = View.VISIBLE
            } else {
                root.setCardBackgroundColor(ContextCompat.getColor(root.context, R.color.white))
                tvDayName.setTextColor(ContextCompat.getColor(root.context, R.color.text_secondary))
                tvDayNumber.setTextColor(ContextCompat.getColor(root.context, R.color.text_primary))
                dotIndicator.visibility = View.INVISIBLE
            }
        }
    }

    override fun getItemCount(): Int = dates.size

    fun setSelectedPosition(position: Int) {
        val previousPosition = selectedPosition
        selectedPosition = position
        notifyItemChanged(previousPosition)
        notifyItemChanged(selectedPosition)
    }
}
