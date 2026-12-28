package com.example.plailistmaker.domain.models

data class HistoryState(
    val isVisible: Boolean,
    val items: List<Track>
)