package com.example.pulsecircle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PulseViewModel : ViewModel() {
    private val _state = MutableStateFlow(PulseState())
    val state: StateFlow<PulseState> = _state

    private var job: Job? = null

    fun toggle() {
        if (_state.value.isRunning) stop() else start()
    }

    private fun start() {
        job?.cancel()
        job = viewModelScope.launch {
            _state.update { it.copy(isRunning = true, phase = Phase.INHALE) }
            while (true) {
                val current = _state.value.phase
                delay(current.durationMs)

                when (current) {
                    Phase.INHALE -> _state.update { it.copy(phase = Phase.HOLD) }
                    Phase.HOLD -> _state.update { it.copy(phase = Phase.EXHALE) }
                    Phase.EXHALE -> _state.update {
                        it.copy(phase = Phase.INHALE, cycles = it.cycles + 1)
                    }
                }
            }
        }
    }

    private fun stop() {
        job?.cancel()
        job = null
        _state.update { it.copy(isRunning = false) }
    }

    override fun onCleared() {
        job?.cancel()
        super.onCleared()
    }
}