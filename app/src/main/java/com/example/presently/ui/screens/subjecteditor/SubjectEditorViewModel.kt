package com.example.presently.ui.screens.subjecteditor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.presently.data.model.SaveSubjectResult
import com.example.presently.data.model.ScheduleDraft
import com.example.presently.data.model.TimeFormat
import com.example.presently.data.repository.PresentlyRepository
import com.example.presently.ui.theme.SubjectPalette
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SubjectEditorUiState(
    val subjectId: Long = 0L,
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val name: String = "",
    val code: String = "",
    val notes: String = "",
    val colorHex: Long = SubjectPalette.first(),
    val useCustomTarget: Boolean = false,
    val targetPercentText: String = "75",
    val schedules: List<ScheduleDraft> = emptyList(),
    // Draft builder for quickly adding 1 or more days with the same time slot
    val draftDays: Set<Int> = setOf(1),
    val draftStartMinute: Int = 9 * 60,
    val draftEndMinute: Int = 10 * 60,
    val draftRoom: String = "",
    val slotError: String? = null,
    val errorMessage: String? = null,
    val isSaving: Boolean = false,
    val showDeleteConfirm: Boolean = false,
    val savedSuccessfully: Boolean = false,
    val deletedSuccessfully: Boolean = false
)

class SubjectEditorViewModel(
    private val repository: PresentlyRepository,
    private val initialSubjectId: Long
) : ViewModel() {

    private var nextLocalKey = 1L

    private val _uiState = MutableStateFlow(
        SubjectEditorUiState(
            subjectId = initialSubjectId,
            isEditing = initialSubjectId > 0L,
            isLoading = initialSubjectId > 0L
        )
    )
    val uiState: StateFlow<SubjectEditorUiState> = _uiState.asStateFlow()

    init {
        if (initialSubjectId > 0L) {
            viewModelScope.launch {
                val relation = repository.getSubjectWithSchedules(initialSubjectId)
                if (relation != null) {
                    val drafts = relation.schedules
                        .sortedWith(compareBy({ it.dayOfWeek }, { it.startMinute }))
                        .map {
                            ScheduleDraft(
                                localKey = nextLocalKey++,
                                id = it.id,
                                dayOfWeek = it.dayOfWeek,
                                startMinute = it.startMinute,
                                endMinute = it.endMinute,
                                room = it.room
                            )
                        }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            name = relation.subject.name,
                            code = relation.subject.code,
                            notes = relation.subject.notes,
                            colorHex = relation.subject.colorHex,
                            useCustomTarget = relation.subject.targetPercent != null,
                            targetPercentText = (relation.subject.targetPercent ?: 75).toString(),
                            schedules = drafts
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Subject not found."
                        )
                    }
                }
            }
        }
    }

    fun updateName(value: String) {
        if (value.length <= 60) {
            _uiState.update { it.copy(name = value, errorMessage = null) }
        }
    }

    fun updateCode(value: String) {
        if (value.length <= 20) {
            _uiState.update { it.copy(code = value, errorMessage = null) }
        }
    }

    fun updateNotes(value: String) {
        if (value.length <= 200) {
            _uiState.update { it.copy(notes = value, errorMessage = null) }
        }
    }

    fun selectColor(hex: Long) {
        _uiState.update { it.copy(colorHex = hex) }
    }

    fun toggleCustomTarget(enabled: Boolean) {
        _uiState.update { it.copy(useCustomTarget = enabled, errorMessage = null) }
    }

    fun updateTargetPercentText(value: String) {
        if (value.all { it.isDigit() } && value.length <= 3) {
            _uiState.update { it.copy(targetPercentText = value, errorMessage = null) }
        }
    }

    fun toggleDraftDay(isoDay: Int) {
        _uiState.update { state ->
            val updated = if (isoDay in state.draftDays) {
                state.draftDays - isoDay
            } else {
                state.draftDays + isoDay
            }
            state.copy(draftDays = updated, slotError = null)
        }
    }

    fun updateDraftStartTime(minutes: Int) {
        _uiState.update { state ->
            val adjustedEnd = if (state.draftEndMinute <= minutes) {
                (minutes + 60).coerceAtMost(24 * 60)
            } else {
                state.draftEndMinute
            }
            state.copy(
                draftStartMinute = minutes.coerceIn(0, 23 * 60 + 59),
                draftEndMinute = adjustedEnd,
                slotError = null
            )
        }
    }

    fun updateDraftEndTime(minutes: Int) {
        _uiState.update { it.copy(draftEndMinute = minutes.coerceIn(1, 24 * 60), slotError = null) }
    }

    fun updateDraftRoom(room: String) {
        if (room.length <= 40) {
            _uiState.update { it.copy(draftRoom = room, slotError = null) }
        }
    }

    fun addDraftSlots() {
        val state = _uiState.value
        if (state.draftDays.isEmpty()) {
            _uiState.update { it.copy(slotError = "Select at least one day of the week.") }
            return
        }
        if (state.draftEndMinute <= state.draftStartMinute) {
            _uiState.update { it.copy(slotError = "End time must be after start time.") }
            return
        }

        // Check overlaps against already-added slots
        for (day in state.draftDays.sorted()) {
            val conflict = state.schedules.firstOrNull { existing ->
                existing.dayOfWeek == day &&
                    existing.startMinute < state.draftEndMinute &&
                    state.draftStartMinute < existing.endMinute
            }
            if (conflict != null) {
                _uiState.update {
                    it.copy(
                        slotError = "Overlaps existing class on ${TimeFormat.dayFullLabel(day)} " +
                            "(${TimeFormat.formatRange(conflict.startMinute, conflict.endMinute)})."
                    )
                }
                return
            }
        }

        val newSlots = state.draftDays.sorted().map { day ->
            ScheduleDraft(
                localKey = nextLocalKey++,
                id = 0L,
                dayOfWeek = day,
                startMinute = state.draftStartMinute,
                endMinute = state.draftEndMinute,
                room = state.draftRoom.trim()
            )
        }

        _uiState.update {
            it.copy(
                schedules = (it.schedules + newSlots).sortedWith(
                    compareBy({ s -> s.dayOfWeek }, { s -> s.startMinute })
                ),
                slotError = null,
                errorMessage = null
            )
        }
    }

    fun removeSlot(localKey: Long) {
        _uiState.update { state ->
            state.copy(
                schedules = state.schedules.filterNot { it.localKey == localKey },
                slotError = null,
                errorMessage = null
            )
        }
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving) return

        val parsedTarget = if (state.useCustomTarget) {
            val value = state.targetPercentText.toIntOrNull()
            if (value == null || value !in 1..100) {
                _uiState.update {
                    it.copy(errorMessage = "Custom target must be a whole number from 1 to 100.")
                }
                return
            }
            value
        } else {
            null
        }

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }

        viewModelScope.launch {
            when (
                val result = repository.saveSubject(
                    id = state.subjectId,
                    name = state.name,
                    code = state.code,
                    colorHex = state.colorHex,
                    notes = state.notes,
                    targetPercent = parsedTarget,
                    schedules = state.schedules
                )
            ) {
                is SaveSubjectResult.Success -> {
                    _uiState.update { it.copy(isSaving = false, savedSuccessfully = true) }
                }
                is SaveSubjectResult.ValidationError -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun requestDelete() {
        _uiState.update { it.copy(showDeleteConfirm = true) }
    }

    fun dismissDelete() {
        _uiState.update { it.copy(showDeleteConfirm = false) }
    }

    fun confirmDelete() {
        val id = _uiState.value.subjectId
        if (id <= 0L) return
        _uiState.update { it.copy(showDeleteConfirm = false, isSaving = true) }
        viewModelScope.launch {
            repository.deleteSubject(id)
            _uiState.update { it.copy(isSaving = false, deletedSuccessfully = true) }
        }
    }

    companion object {
        fun factory(
            repository: PresentlyRepository,
            subjectId: Long
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SubjectEditorViewModel(repository, subjectId) as T
            }
        }
    }
}
