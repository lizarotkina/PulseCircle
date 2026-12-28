package com.example.pulsecircle

enum class Phase(val label: String, val durationMs: Long) {
    INHALE("Вдох", 4000),
    HOLD("Задержка", 4000),
    EXHALE("Выдох", 4000)
}

data class PulseState(
    val isRunning: Boolean = false,
    val phase: Phase = Phase.INHALE,
    val cycles: Int = 0
)