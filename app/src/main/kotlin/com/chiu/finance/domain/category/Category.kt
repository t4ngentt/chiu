package com.chiu.finance.domain.category

enum class CategoryKind {
  EXPENSE,
  INCOME,
}

/**
 * A spending or income category. Phase 2 uses this static catalog; Phase 3 replaces it with
 * a user-editable table. Transactions store only the stable [id], so that swap is safe.
 */
data class Category(val id: String, val name: String, val kind: CategoryKind)

object Categories {

  val Food = Category("food", "Food", CategoryKind.EXPENSE)
  val Rent = Category("rent", "Rent", CategoryKind.EXPENSE)
  val Transport = Category("transport", "Transport", CategoryKind.EXPENSE)
  val Shopping = Category("shopping", "Shopping", CategoryKind.EXPENSE)
  val Bills = Category("bills", "Bills", CategoryKind.EXPENSE)
  val Health = Category("health", "Health", CategoryKind.EXPENSE)
  val Entertainment = Category("entertainment", "Entertainment", CategoryKind.EXPENSE)
  val Education = Category("education", "Education", CategoryKind.EXPENSE)
  val Other = Category("other", "Other", CategoryKind.EXPENSE)

  val Salary = Category("salary", "Salary", CategoryKind.INCOME)
  val Freelance = Category("freelance", "Freelance", CategoryKind.INCOME)
  val Interest = Category("interest", "Interest", CategoryKind.INCOME)
  val Gift = Category("gift", "Gift", CategoryKind.INCOME)

  val Expense: List<Category> =
    listOf(Food, Rent, Transport, Shopping, Bills, Health, Entertainment, Education, Other)

  val Income: List<Category> = listOf(Salary, Freelance, Interest, Gift)

  val all: List<Category> = Expense + Income

  fun byId(id: String): Category? = all.firstOrNull { it.id == id }
}
