package com.chiu.finance.domain.tag

/**
 * The fixed colour palette shared by categories and tags. The order is stable so a new
 * entity can pick the "next" colour deterministically and old tags migrate predictably.
 */
object TagPalette {

  val colors: List<String> =
    listOf(
      "#E99537",
      "#4DA568",
      "#6471EB",
      "#DB5A54",
      "#DF4E92",
      "#C44FE9",
      "#EB5429",
      "#61C9EA",
      "#805DEE",
      "#6AD28A",
    )

  fun colorAt(index: Int): String = colors[Math.floorMod(index, colors.size)]
}
