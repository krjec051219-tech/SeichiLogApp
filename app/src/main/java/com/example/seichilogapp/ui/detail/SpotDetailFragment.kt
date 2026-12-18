package com.example.seichilogapp.ui.detail

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.graphics.toColorInt
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.seichilogapp.R
import com.example.seichilogapp.data.AppDatabase
import com.example.seichilogapp.data.entity.BookmarkEntity
import com.example.seichilogapp.databinding.FragmentSpotDetailBinding
import com.example.seichilogapp.ui.common.RegionBannerHelper
import kotlinx.coroutines.launch
import java.time.LocalDate

class SpotDetailFragment : Fragment() {

    private var _binding: FragmentSpotDetailBinding? = null
    private val binding get() = _binding!!

    private var isBookmarkedState = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSpotDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val spotId = arguments?.getInt("spotId", -1) ?: -1
        if (spotId <= 0) {
            Toast.makeText(requireContext(), "성지 정보를 찾을 수 없습니다.", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
            return
        }

        val db = AppDatabase.getInstance(requireContext())

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnBookmark.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                if (isBookmarkedState) {
                    db.bookmarkDao().deleteBookmarkBySpotId(spotId)
                    Toast.makeText(requireContext(), "가고 싶은 곳에서 해제했습니다.", Toast.LENGTH_SHORT).show()
                } else {
                    db.bookmarkDao().insertBookmark(
                        BookmarkEntity(
                            spotId = spotId,
                            priority = 1,
                            createdAt = LocalDate.now().toString()
                        )
                    )
                    Toast.makeText(requireContext(), "가고 싶은 곳에 저장했습니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnWriteRecord.setOnClickListener {
            findNavController().navigate(
                R.id.action_spotDetail_to_recordApply,
                bundleOf("spotId" to spotId)
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    db.spotDao().getSpotById(spotId).collect { spot ->
                        if (spot == null) return@collect

                        val style = RegionBannerHelper.styleFor(spot.region)
                        binding.layoutDetailBanner.setBackgroundResource(style.bannerRes)
                        binding.tvDetailBannerCode.text = style.code
                        binding.tvDetailBannerSub.text = style.subtitle

                        binding.tvRegionBadge.text = spot.region
                        binding.tvDetailSpotName.text = spot.spotName
                        binding.tvDetailAnimeTitle.text = spot.animeTitle
                        binding.tvDetailAddress.text = spot.address
                        binding.tvDetailDescription.text = spot.sceneDescription

                        if (spot.isVisited) {
                            binding.tvVisitedBadge.text = "방문 완료"
                            binding.tvVisitedBadge.backgroundTintList =
                                ColorStateList.valueOf("#DCFCE7".toColorInt())
                            binding.tvVisitedBadge.setTextColor("#15803D".toColorInt())
                            binding.btnWriteRecord.text = "추가 방문 기록 남기기"
                        } else {
                            binding.tvVisitedBadge.text = "미방문"
                            binding.tvVisitedBadge.backgroundTintList =
                                ColorStateList.valueOf("#F1F5F9".toColorInt())
                            binding.tvVisitedBadge.setTextColor("#475569".toColorInt())
                            binding.btnWriteRecord.text = "순례 방문 기록 남기기"
                        }
                    }
                }

                launch {
                    db.bookmarkDao().isBookmarked(spotId).collect { bookmarked ->
                        isBookmarkedState = bookmarked
                        binding.btnBookmark.setImageResource(
                            if (bookmarked) R.drawable.ic_bookmark_filled
                            else R.drawable.ic_bookmark_outline
                        )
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