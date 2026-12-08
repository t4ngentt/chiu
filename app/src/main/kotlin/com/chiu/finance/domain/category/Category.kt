package com.chiu.finance.domain.category

import kotlinx.coroutines.flow.Flow

enum class CategoryKind {
  EXPENSE,
  INCOME,
}

/**
 * A spending or income category. Categories are never hard-deleted once used; they are
 * archived so transaction history keeps a stable [id]. A non-null [parentId] makes this a
 * subcategory of that parent.
 */
data class Category(
  val id: String,
  val name: String,
  val kind: CategoryKind,
  val parentId: String? = null,
  val icon: String? = null,
  val color: String? = null,
  val sortOrder: Int = 0,
  val archived: Boolean = false,
) {
  init {
    require(id.isNotBlank()) { "Category id must not be blank" }
    require(name.isNotBlank()) { "Category name must not be blank" }
    require(parentId == null || parentId != id) { "A category cannot be its own parent" }
  }
}

/**
 * The built-in catalog. These ids are also the seed for the editable category table, so a
 * transaction recorded before Phase 3 keeps resolving after the table takes over.
 */
object Categories {

  val Food = Category("food", "Food", CategoryKind.EXPENSE, icon = "food", color = "#B34700", sortOrder = 0)
  val Rent = Category("rent", "Rent", CategoryKind.EXPENSE, icon = "home", color = "#0072B2", sortOrder = 1)
  val Transport = Category("transport", "Transport", CategoryKind.EXPENSE, icon = "transport", color = "#2E7FA3", sortOrder = 2)
  val Shopping = Category("shopping", "Shopping", CategoryKind.EXPENSE, icon = "shopping", color = "#A85C8A", sortOrder = 3)
  val Bills = Category("bills", "Bills", CategoryKind.EXPENSE, icon = "bills", color = "#8A5A00", sortOrder = 4)
  val Health = Category("health", "Health", CategoryKind.EXPENSE, icon = "health", color = "#007A5A", sortOrder = 5)
  val Entertainment = Category("entertainment", "Entertainment", CategoryKind.EXPENSE, icon = "play", color = "#613A73", sortOrder = 6)
  val Education = Category("education", "Education", CategoryKind.EXPENSE, icon = "education", color = "#0072B2", sortOrder = 7)
  val Other = Category("other", "Other", CategoryKind.EXPENSE, icon = "other", color = "#5B616B", sortOrder = 8)

  val Salary = Category("salary", "Salary", CategoryKind.INCOME, icon = "salary", color = "#007A5A", sortOrder = 0)
  val Freelance = Category("freelance", "Freelance", CategoryKind.INCOME, icon = "freelance", color = "#0072B2", sortOrder = 1)
  val Interest = Category("interest", "Interest", CategoryKind.INCOME, icon = "interest", color = "#A85F00", sortOrder = 2)
  val Gift = Category("gift", "Gift", CategoryKind.INCOME, icon = "gift", color = "#A85C8A", sortOrder = 3)

  val Expense: List<Category> =
    listOf(Food, Rent, Transport, Shopping, Bills, Health, Entertainment, Education, Other)

  val Income: List<Category> = listOf(Salary, Freelance, Interest, Gift)

  val all: List<Category> = Expense + Income

  fun byId(id: String): Category? = all.firstOrNull { it.id == id }
}

/** Persistence boundary for the editable category catalog. */
interface CategoryRepository {

  fun observeAll(): Flow<List<Category>>

  fun observeActive(): Flow<List<Category>>

  suspend fun getById(id: String): Category?

  suspend fun save(category: Category)

  suspend fun archive(id: String)
}
