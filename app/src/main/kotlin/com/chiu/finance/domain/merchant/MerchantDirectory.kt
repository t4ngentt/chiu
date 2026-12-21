package com.chiu.finance.domain.merchant

/** One distinct merchant known from the local ledger. */
data class MerchantCandidate(
  val name: String,
  val useCount: Int,
  val lastUsedEpochDay: Long,
)

/** Inline completion for a merchant field; the suffix is visual only until accepted. */
data class MerchantCompletion(val completedName: String, val suffix: String)

object MerchantCompletionResolver {

  const val MIN_PREFIX_LENGTH = 4

  fun resolve(input: String, candidates: List<MerchantCandidate>): MerchantCompletion? {
    if (input.length < MIN_PREFIX_LENGTH) return null
    val best =
      candidates
        .asSequence()
        .filter { candidate ->
          candidate.name.length > input.length &&
            candidate.name.startsWith(input, ignoreCase = true)
        }
        .sortedWith(
          compareByDescending<MerchantCandidate> { it.useCount }
            .thenByDescending { it.lastUsedEpochDay }
            .thenBy { it.name.lowercase() }
            .thenBy { it.name }
        )
        .firstOrNull() ?: return null
    return MerchantCompletion(
      completedName = best.name,
      suffix = best.name.substring(input.length),
    )
  }
}
