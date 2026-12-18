package com.example.seichilogapp.ui.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.seichilogapp.data.entity.SpotEntity
import com.example.seichilogapp.databinding.ItemSpotBinding
import com.example.seichilogapp.ui.common.RegionBannerHelper

class SpotAdapter(
    private val onItemClick: (SpotEntity) -> Unit
) : ListAdapter<SpotEntity, SpotAdapter.SpotViewHolder>(DiffCallback) {

    inner class SpotViewHolder(
        private val binding: ItemSpotBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(spot: SpotEntity) {
            val style = RegionBannerHelper.styleFor(spot.region)
            binding.layoutSpotBanner.setBackgroundResource(style.bannerRes)
            binding.tvBannerRegionCode.text = style.code
            binding.tvBannerSubtitle.text = style.subtitle

            binding.tvItemRegion.text = spot.region
            binding.tvItemSpotName.text = spot.spotName
            binding.tvItemAnimeTitle.text = spot.animeTitle

            if (spot.isVisited) {
                binding.tvItemVisited.text = "방문 완료"
                binding.tvItemVisited.backgroundTintList =
                    ColorStateList.valueOf("#DCFCE7".toColorInt())
                binding.tvItemVisited.setTextColor("#15803D".toColorInt())
            } else {
                binding.tvItemVisited.text = "미방문"
                binding.tvItemVisited.backgroundTintList =
                    ColorStateList.valueOf("#F1F5F9".toColorInt())
                binding.tvItemVisited.setTextColor("#475569".toColorInt())
            }

            binding.root.setOnClickListener { onItemClick(spot) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SpotViewHolder {
        val binding = ItemSpotBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SpotViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SpotViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<SpotEntity>() {
        override fun areItemsTheSame(oldItem: SpotEntity, newItem: SpotEntity): Boolean =
            oldItem.spotId == newItem.spotId

        override fun areContentsTheSame(oldItem: SpotEntity, newItem: SpotEntity): Boolean =
            oldItem == newItem
    }
}