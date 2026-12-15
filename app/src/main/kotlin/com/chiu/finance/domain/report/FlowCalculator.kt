package com.chiu.finance.domain.report

import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.MoneyFormatter
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Category

data class FlowNode(val id: String, val label: String, val amountMinorUnits: Long)

data class FlowLink(
  val fromId: String,
  val fromLabel: String,
  val toId: String,
  val toLabel: String,
  val amountMinorUnits: Long,
)

data class FlowRow(
  val from: String,
  val to: String,
  val amountMinorUnits: Long,
  val fromId: String? = null,
  val toId: String? = null,
)

data class FlowReport(
  val currency: Currency,
  val totalInMinorUnits: Long,
  val totalOutMinorUnits: Long,
  /** Both sides of the diagram sum to this. */
  val totalMinorUnits: Long,
  val incomeNodes: List<FlowNode>,
  val expenseNodes: List<FlowNode>,
  val links: List<FlowLink>,
  val rows: List<FlowRow>,
  /** Plain-language takeaway; charts also expose [rows] as the data table. */
  val summary: String,
)

/**
 * Builds the monthly income → outflow Sankey. Both sides are balanced: a deficit becomes
 * a "Deficit" source, a surplus becomes a "Saved" sink, so every link starts and ends at
 * the same total.
 */
object FlowCalculator {

  /** The Flow screen keeps at most six outflow nodes (five categories + Other). */
  private const val MAX_SINKS = 6

  fun build(
    period: ReportPeriod,
    currency: Currency,
    accounts: List<Account>,
    transactions: List<Transaction>,
    categories: List<Category>,
  ): FlowReport {
    val accountIds = accounts.filter { it.currency == currency }.map { it.id }.toSet()
    val categoriesById = categories.associateBy { it.id }
    val inPeriod = transactions.filter { it.accountId in accountIds && period.contains(it.date) }

    val incomeGroups =
      inPeriod.filter { it.type == TransactionType.INCOME }
        .groupBy { it.categoryId }
        .map { (id, rows) ->
          node(id, id?.let(categoriesById::get)?.name, rows.sumOf { it.amountMinorUnits }, "income")
        }
    val outflowGroups =
      inPeriod.filter { it.type == TransactionType.EXPENSE }
        .groupBy { it.categoryId }
        .map { (id, rows) ->
          node(id, id?.let(categoriesById::get)?.name, rows.sumOf { it.amountMinorUnits }, "expense")
        }

    val totalIn = incomeGroups.sumOf { it.amountMinorUnits }
    val totalOut = outflowGroups.sumOf { it.amountMinorUnits }
    val total = maxOf(totalIn, totalOut)
    if (total == 0L) {
      return FlowReport(
        currency = currency,
        totalInMinorUnits = 0,
        totalOutMinorUnits = 0,
        totalMinorUnits = 0,
        incomeNodes = emptyList(),
        expenseNodes = emptyList(),
        links = emptyList(),
        rows = emptyList(),
        summary = "No money moved in ${period.label}.",
      )
    }

    val sources = incomeGroups.toMutableList()
    if (totalOut > totalIn) {
      sources += FlowNode("deficit", "Deficit", totalOut - totalIn)
    }
    val sinks =
      if (outflowGroups.size <= MAX_SINKS) {
        outflowGroups.toMutableList()
      } else {
        val ranked = outflowGroups.sortedByDescending { it.amountMinorUnits }
        val kept = ranked.take(MAX_SINKS - 1).toMutableList()
        kept +=
          FlowNode(
            id = "expense-other",
            label = "Other",
            amountMinorUnits = ranked.drop(MAX_SINKS - 1).sumOf { it.amountMinorUnits },
          )
        kept
      }
    if (totalIn > totalOut) {
      sinks += FlowNode("saved", "Saved", totalIn - totalOut)
    }

    val links = mutableListOf<FlowLink>()
    var sourceRemaining = total
    sources.forEachIndexed { index, source ->
      val sourceAmount = if (index == sources.lastIndex) sourceRemaining else source.amountMinorUnits
      sourceRemaining -= sourceAmount
      var sinkRemaining = sourceAmount
      sinks.forEachIndexed { sinkIndex, sink ->
        val amount =
          if (sinkIndex == sinks.lastIndex) sinkRemaining
          else sourceAmount * sink.amountMinorUnits / total
        sinkRemaining -= amount
        if (amount > 0) {
          links +=
            FlowLink(
              fromId = source.id,
              fromLabel = source.label,
              toId = sink.id,
              toLabel = sink.label,
              amountMinorUnits = amount,
            )
        }
      }
    }

    val biggest = sinks.filter { it.id != "saved" }.maxByOrNull { it.amountMinorUnits }
    val summary =
      "In ${period.label}, ${MoneyFormatter.format(totalIn, currency)} came in and " +
        "${MoneyFormatter.format(totalOut, currency)} went out." +
        (biggest?.let { " Biggest outflow: ${it.label} ${MoneyFormatter.format(it.amountMinorUnits, currency)}." }
          ?: "")

    return FlowReport(
      currency = currency,
      totalInMinorUnits = totalIn,
      totalOutMinorUnits = totalOut,
      totalMinorUnits = total,
      incomeNodes = sources,
      expenseNodes = sinks,
      links = links,
      rows =
        links.map {
          FlowRow(
            from = it.fromLabel,
            to = it.toLabel,
            amountMinorUnits = it.amountMinorUnits,
            fromId = it.fromId,
            toId = it.toId,
          )
        },
      summary = summary,
    )
  }

  private fun node(id: String?, name: String?, amount: Long, prefix: String): FlowNode =
    FlowNode(
      id = "$prefix-${id ?: "__uncategorized__"}",
      label = name ?: "Uncategorized",
      amountMinorUnits = amount,
    )
}
