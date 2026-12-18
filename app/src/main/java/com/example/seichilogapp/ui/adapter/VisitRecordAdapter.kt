package com.example.seichilogapp.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.seichilogapp.data.model.VisitRecordWithSpot
import com.example.seichilogapp.databinding.ItemVisitRecordBinding
import com.example.seichilogapp.ui.common.RegionBannerHelper

class VisitRecordAdapter(
    private val onSpotClick: (VisitRecordWithSpot) -> Unit,
    private val onEditClick: (VisitRecordWithSpot) -> Unit,
    private val onDeleteClick: (VisitRecordWithSpot) -> Unit
) : ListAdapter<VisitRecordWithSpot, VisitRecordAdapter.RecordViewHolder>(DiffCallback) {

    inner class RecordViewHolder(
        private val binding: ItemVisitRecordBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(record: VisitRecordWithSpot) {
            val style = RegionBannerHelper.styleFor(record.region)
            binding.viewRecordRegionBar.setBackgroundResource(style.bannerRes)

            val score = record.rating.coerceIn(1, 5)
            binding.tvRecordDate.text = record.visitDate
            binding.tvRecordRating.text = "★".repeat(score) + "☆".repeat(5 - score)
            binding.tvRecordSpotName.text = record.spotName
            binding.tvRecordAnimeTitle.text = record.animeTitle

            if (record.memo.isNullOrBlank()) {
                binding.tvRecordMemo.visibility = View.GONE
            } else {
                binding.tvRecordMemo.visibility = View.VISIBLE
                binding.tvRecordMemo.text = record.memo
            }

            binding.root.setOnClickListener { onSpotClick(record) }
            binding.btnEditRecord.setOnClickListener { onEditClick(record) }
            binding.btnDeleteRecord.setOnClickListener { onDeleteClick(record) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordViewHolder {
        val binding = ItemVisitRecordBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RecordViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<VisitRecordWithSpot>() {
        override fun areItemsTheSame(
            oldItem: VisitRecordWithSpot,
            newItem: VisitRecordWithSpot
        ): Boolean = oldItem.recordId == newItem.recordId

        override fun areContentsTheSame(
            oldItem: VisitRecordWithSpot,
            newItem: VisitRecordWithSpot
        ): Boolean = oldItem == newItem
    }
}