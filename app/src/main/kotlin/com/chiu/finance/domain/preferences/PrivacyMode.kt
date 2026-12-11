package com.chiu.finance.domain.preferences

/**
 * Privacy fails closed: before the stored preference is known, amounts must stay hidden
 * so a cold start never flashes real balances.
 */
fun bootstrapPrivacyMode(stored: Boolean?): Boolean = stored ?: true
