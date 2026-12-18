package com.example.seichilogapp.ui.journal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.room.withTransaction
import com.example.seichilogapp.R
import com.example.seichilogapp.data.AppDatabase
import com.example.seichilogapp.data.entity.SpotEntity
import com.example.seichilogapp.data.model.VisitRecordWithSpot
import com.example.seichilogapp.databinding.FragmentMyPilgrimageBinding
import com.example.seichilogapp.ui.adapter.SpotAdapter
import com.example.seichilogapp.ui.adapter.VisitRecordAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MyPilgrimageFragment : Fragment() {

    private var _binding: FragmentMyPilgrimageBinding? = null
    private val binding get() = _binding!!

    private val isVisitsTabFlow = MutableStateFlow(true)
    private val sortByRatingFlow = MutableStateFlow(false)

    private data class JournalUiState(
        val visits: List<VisitRecordWithSpot>,
        val bookmarks: List<SpotEntity>,
        val isVisitsTab: Boolean,
        val sortByRating: Boolean
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyPilgrimageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (savedInstanceState != null) {
            sortByRatingFlow.value = savedInstanceState.getBoolean(KEY_SORT_BY_RATING, false)
        }

        val db = AppDatabase.getInstance(requireContext())

        val visitRecordAdapter = VisitRecordAdapter(
            onSpotClick = { record ->
                findNavController().navigate(
                    R.id.action_myPilgrimage_to_spotDetail,
                    bundleOf("spotId" to record.spotId)
                )
            },
            onEditClick = { record ->
                findNavController().navigate(
                    R.id.action_myPilgrimage_to_recordApply,
                    bundleOf(
                        "spotId" to record.spotId,
                        "recordId" to record.recordId
                    )
                )
            },
            onDeleteClick = { record ->
                confirmDelete(db, record)
            }
        )

        val bookmarkAdapter = SpotAdapter { spot ->
            findNavController().navigate(
                R.id.action_myPilgrimage_to_spotDetail,
                bundleOf("spotId" to spot.spotId)
            )
        }

        binding.rvJournal.layoutManager = LinearLayoutManager(requireContext())

        isVisitsTabFlow.value =
            binding.chipGroupJournal.checkedChipId != R.id.chipTabBookmarks

        binding.chipGroupJournal.setOnCheckedStateChangeListener { _, checkedIds ->
            isVisitsTabFlow.value = checkedIds.firstOrNull() != R.id.chipTabBookmarks
        }

        binding.btnSortRecords.setOnClickListener { anchor ->
            showSortMenu(anchor)
        }

        var lastRenderedSort: Boolean? = null

        val visitsFlow = sortByRatingFlow.flatMapLatest { byRating ->
            if (byRating) db.visitRecordDao().getAllRecordsWithSpotByRating()
            else db.visitRecordDao().getAllRecordsWithSpot()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(
                    visitsFlow,
                    db.bookmarkDao().getBookmarkedSpots(),
                    isVisitsTabFlow,
                    sortByRatingFlow
                ) { visits, bookmarks, isVisitsTab, sortByRating ->
                    JournalUiState(visits, bookmarks, isVisitsTab, sortByRating)
                }.collect { state ->
                    binding.tvJournalSummary.text =
                        "방문 기록 ${state.visits.size}건 · 가고 싶은 곳 ${state.bookmarks.size}곳"

                    if (state.isVisitsTab) {
                        binding.btnSortRecords.visibility = View.VISIBLE
                        binding.btnSortRecords.text =
                            if (state.sortByRating) "별점순 ▾" else "최신순 ▾"

                        if (binding.rvJournal.adapter !== visitRecordAdapter) {
                            binding.rvJournal.adapter = visitRecordAdapter
                        }

                        val sortChanged =
                            lastRenderedSort != null && lastRenderedSort != state.sortByRating
                        lastRenderedSort = state.sortByRating

                        visitRecordAdapter.submitList(state.visits) {
                            if (sortChanged) {
                                _binding?.rvJournal?.scrollToPosition(0)
                            }
                        }

                        binding.tvEmptyJournal.text = "아직 저장된 방문 기록이 없습니다."
                        binding.tvEmptyJournal.visibility =
                            if (state.visits.isEmpty()) View.VISIBLE else View.GONE
                    } else {
                        binding.btnSortRecords.visibility = View.GONE

                        if (binding.rvJournal.adapter !== bookmarkAdapter) {
                            binding.rvJournal.adapter = bookmarkAdapter
                        }
                        bookmarkAdapter.submitList(state.bookmarks)

                        binding.tvEmptyJournal.text = "가고 싶은 곳으로 저장한 성지가 없습니다."
                        binding.tvEmptyJournal.visibility =
                            if (state.bookmarks.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
            }
        }
    }

    private fun showSortMenu(anchor: View) {
        val popup = PopupMenu(requireContext(), anchor)
        popup.menu.add(0, SORT_LATEST, 0, "최신순")
        popup.menu.add(0, SORT_RATING, 1, "별점순")
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                SORT_LATEST -> {
                    sortByRatingFlow.value = false
                    true
                }
                SORT_RATING -> {
                    sortByRatingFlow.value = true
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun confirmDelete(db: AppDatabase, record: VisitRecordWithSpot) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("방문 기록 삭제")
            .setMessage("'${record.spotName}' 방문 기록을 삭제할까요?")
            .setNegativeButton("취소", null)
            .setPositiveButton("삭제") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    db.withTransaction {
                        db.visitRecordDao().deleteRecordById(record.recordId)
                        val remainingCount = db.visitRecordDao().countRecordsBySpot(record.spotId)
                        db.spotDao().updateVisitedStatus(record.spotId, remainingCount > 0)
                    }
                    Toast.makeText(requireContext(), "방문 기록을 삭제했습니다.", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_SORT_BY_RATING, sortByRatingFlow.value)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val SORT_LATEST = 1
        const val SORT_RATING = 2
        const val KEY_SORT_BY_RATING = "sortByRating"
    }
}