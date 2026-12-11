package com.chiu.finance.domain.tag

/**
 * A cross-cutting label. Tags are optional, have no kind or hierarchy, and are archived
 * rather than deleted so transaction history keeps its labels.
 */
data class Tag(
  val id: String,
  val name: String,
  val icon: String? = null,
  val color: String = "#5B616B",
  val archived: Boolean = false,
) {
  init {
    require(id.isNotBlank()) { "Tag id must not be blank" }
    require(name.isNotBlank()) { "Tag name must not be blank" }
  }
}
