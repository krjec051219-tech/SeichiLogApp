package com.example.seichilogapp.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.seichilogapp.R
import com.example.seichilogapp.data.AppDatabase
import com.example.seichilogapp.databinding.FragmentSpotListBinding
import com.example.seichilogapp.ui.adapter.SpotAdapter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SpotListFragment : Fragment() {

    private var _binding: FragmentSpotListBinding? = null
    private val binding get() = _binding!!

    private val regionFlow = MutableStateFlow("전체")
    private val queryFlow = MutableStateFlow("")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSpotListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = AppDatabase.getInstance(requireContext())
        val spotAdapter = SpotAdapter { spot ->
            findNavController().navigate(
                R.id.action_spotList_to_spotDetail,
                bundleOf("spotId" to spot.spotId)
            )
        }

        binding.rvSpots.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = spotAdapter
        }

        regionFlow.value = regionFromChipId(binding.chipGroupRegion.checkedChipId)
        queryFlow.value = binding.searchView.query?.toString().orEmpty().trim()

        binding.chipGroupRegion.setOnCheckedStateChangeListener { _, checkedIds ->
            regionFlow.value = regionFromChipId(checkedIds.firstOrNull() ?: R.id.chipAll)
        }

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                queryFlow.value = query.orEmpty().trim()
                binding.searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                queryFlow.value = newText.orEmpty().trim()
                return true
            }
        })

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    db.spotDao().getAllSpots().collect { allSpots ->
                        val totalCount = allSpots.size
                        val visitedCount = allSpots.count { it.isVisited }
                        val percent = if (totalCount == 0) 0 else (visitedCount * 100) / totalCount
                        binding.tvProgressCount.text = "${visitedCount} / ${totalCount}곳 (${percent}%)"
                        binding.progressPilgrimage.setProgressCompat(percent, true)
                    }
                }

                launch {
                    combine(regionFlow, queryFlow) { region, query ->
                        region to query
                    }.flatMapLatest { (region, query) ->
                        db.spotDao().searchSpots(region, query)
                    }.collect { spots ->
                        spotAdapter.submitList(spots)
                        binding.tvEmptySpots.visibility =
                            if (spots.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
            }
        }
    }

    private fun regionFromChipId(chipId: Int): String = when (chipId) {
        R.id.chipTokyo -> "도쿄"
        R.id.chipKansai -> "간사이"
        R.id.chipEtc -> "기타"
        else -> "전체"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}