package com.nunuchek.tradernet.domain.model

sealed interface QuotesUpdate {
    data class Snapshot(
        val quotes: List<QuoteDomain>,
    ) : QuotesUpdate

    data object Disconnected : QuotesUpdate
}
