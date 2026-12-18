package com.example.seichilogapp.ui.record

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.room.withTransaction
import com.example.seichilogapp.R
import com.example.seichilogapp.data.AppDatabase
import com.example.seichilogapp.data.entity.VisitRecordEntity
import com.example.seichilogapp.databinding.FragmentRecordApplyBinding
import kotlinx.coroutines.launch
import java.time.LocalDate

class RecordApplyFragment : Fragment() {

    private var _binding: FragmentRecordApplyBinding? = null
    private val binding get() = _binding!!

    private var selectedDate: LocalDate = LocalDate.now()
    private var isFormInitialized = false
    private var isSaving = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecordApplyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val spotId = arguments?.getInt("spotId", -1) ?: -1
        val recordId = arguments?.getInt("recordId", -1) ?: -1
        val isEditMode = recordId > 0

        if (spotId <= 0) {
            Toast.makeText(requireContext(), "성지 정보를 찾을 수 없습니다.", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
            return
        }

        if (savedInstanceState != null) {
            val savedDate = savedInstanceState.getString(KEY_SELECTED_DATE)
            if (!savedDate.isNullOrBlank()) {
                selectedDate = LocalDate.parse(savedDate)
            }
            isFormInitialized = savedInstanceState.getBoolean(KEY_FORM_INITIALIZED, false)
        }

        val db = AppDatabase.getInstance(requireContext())

        if (isEditMode) {
            binding.tvRecordFormTitle.text = "순례 방문 기록 수정"
            binding.btnSaveRecord.text = "수정 완료"
        }

        binding.btnPickDate.text = selectedDate.toString()
        binding.tvRatingValue.text = "${binding.ratingBar.rating.toInt().coerceAtLeast(1)}점"

        binding.btnPickDate.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
                    binding.btnPickDate.text = selectedDate.toString()
                },
                selectedDate.year,
                selectedDate.monthValue - 1,
                selectedDate.dayOfMonth
            ).show()
        }

        binding.ratingBar.setOnRatingBarChangeListener { _, rating, _ ->
            if (rating < 1f) {
                binding.ratingBar.rating = 1f
            }
            val score = binding.ratingBar.rating.toInt().coerceIn(1, 5)
            binding.tvRatingValue.text = "${score}점"
        }

        binding.etMemo.doAfterTextChanged {
            if (!it.isNullOrBlank()) {
                binding.tilMemo.error = null
            }
        }

        binding.btnBackRecord.setOnClickListener { findNavController().popBackStack() }
        binding.btnCancelRecord.setOnClickListener { findNavController().popBackStack() }

        binding.btnSaveRecord.setOnClickListener {
            if (isSaving) return@setOnClickListener

            val memoText = binding.etMemo.text?.toString()?.trim().orEmpty()
            if (memoText.isEmpty()) {
                binding.tilMemo.error = "한줄 소감을 입력해 주세요."
                return@setOnClickListener
            }

            val score = binding.ratingBar.rating.toInt().coerceIn(1, 5)
            val dateText = selectedDate.toString()

            isSaving = true
            binding.btnSaveRecord.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    db.withTransaction {
                        if (isEditMode) {
                            db.visitRecordDao().updateRecord(
                                VisitRecordEntity(
                                    recordId = recordId,
                                    spotId = spotId,
                                    visitDate = dateText,
                                    rating = score,
                                    memo = memoText
                                )
                            )
                        } else {
                            db.visitRecordDao().insertRecord(
                                VisitRecordEntity(
                                    spotId = spotId,
                                    visitDate = dateText,
                                    rating = score,
                                    memo = memoText
                                )
                            )
                            db.spotDao().updateVisitedStatus(spotId, true)
                        }
                    }

                    if (isEditMode) {
                        Toast.makeText(requireContext(), "방문 기록을 수정했습니다.", Toast.LENGTH_SHORT).show()
                        findNavController().popBackStack()
                    } else {
                        Toast.makeText(requireContext(), "방문 기록을 저장했습니다.", Toast.LENGTH_SHORT).show()
                        findNavController().navigate(R.id.action_recordApply_to_myPilgrimage)
                    }
                } catch (e: Exception) {
                    isSaving = false
                    _binding?.btnSaveRecord?.isEnabled = true
                    Toast.makeText(
                        requireContext(),
                        "저장 중 오류가 발생했습니다: ${e.localizedMessage}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                db.spotDao().getSpotById(spotId).collect { spot ->
                    if (spot != null) {
                        binding.tvTargetSpotName.text = spot.spotName
                        binding.tvTargetAnime.text = spot.animeTitle
                    }
                }
            }
        }

        if (isEditMode && !isFormInitialized) {
            viewLifecycleOwner.lifecycleScope.launch {
                val existing = db.visitRecordDao().getRecordById(recordId)
                if (existing != null && _binding != null) {
                    selectedDate = LocalDate.parse(existing.visitDate)
                    binding.btnPickDate.text = selectedDate.toString()
                    val score = existing.rating.coerceIn(1, 5)
                    binding.ratingBar.rating = score.toFloat()
                    binding.tvRatingValue.text = "${score}점"
                    binding.etMemo.setText(existing.memo.orEmpty())
                    isFormInitialized = true
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_SELECTED_DATE, selectedDate.toString())
        outState.putBoolean(KEY_FORM_INITIALIZED, isFormInitialized)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val KEY_SELECTED_DATE = "selectedDate"
        const val KEY_FORM_INITIALIZED = "isFormInitialized"
    }
}