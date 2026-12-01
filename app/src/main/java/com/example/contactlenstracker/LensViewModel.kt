package com.example.contactlenstracker

import android.app.Application
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.contactlenstracker.data.Eye
import com.example.contactlenstracker.data.LensChange
import com.example.contactlenstracker.widget.EyeWidget
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LensViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = lensRepository(app)

    val changes: StateFlow<List<LensChange>> = repository.changes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch { EyeWidget().updateAll(app) }
    }

    /** Logs a change for each eye at the same moment; [onIgnored] when every eye was a misclick. */
    fun logChange(eyes: List<Eye>, onIgnored: () -> Unit) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val saved = eyes.map { repository.logChange(it, now) }
            if (saved.none { it }) onIgnored()
        }
    }

    fun delete(change: LensChange) {
        viewModelScope.launch { repository.delete(change) }
    }
}
