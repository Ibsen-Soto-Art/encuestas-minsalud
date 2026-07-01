package com.ministeriosalud.encuestas.presentation.conflictos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ministeriosalud.encuestas.data.local.entity.LogConflictoEntity
import com.ministeriosalud.encuestas.data.repository.SyncRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ConflictosViewModel @Inject constructor(
    syncRepository: SyncRepository
) : ViewModel() {

    val conflictos: StateFlow<List<LogConflictoEntity>> = syncRepository.observarConflictos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
