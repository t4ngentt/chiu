package com.chiu.finance.domain.category

/**
 * The small starter set seeded only when the database is first created. Existing installs
 * keep the legacy [Categories] catalog untouched.
 */
object StarterCategories {

  val Food =
    Category(
      "food",
      "Food & Drink",
      CategoryKind.EXPENSE,
      icon = "food",
      color = "#E99537",
      sortOrder = 0,
    )
  val Transport =
    Category(
      "transport",
      "Transport",
      CategoryKind.EXPENSE,
      icon = "transport",
      color = "#61C9EA",
      sortOrder = 1,
    )
  val Bills =
    Category(
      "bills",
      "Bills & Utilities",
      CategoryKind.EXPENSE,
      icon = "bills",
      color = "#6471EB",
      sortOrder = 2,
    )
  val Shopping =
    Category(
      "shopping",
      "Shopping",
      CategoryKind.EXPENSE,
      icon = "shopping",
      color = "#DF4E92",
      sortOrder = 3,
    )
  val Salary =
    Category(
      "salary",
      "Salary",
      CategoryKind.INCOME,
      icon = "salary",
      color = "#4DA568",
      sortOrder = 0,
    )

  val all: List<Category> = listOf(Food, Transport, Bills, Shopping, Salary)
}
