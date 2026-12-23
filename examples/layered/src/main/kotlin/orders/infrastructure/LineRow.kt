package app.orders.infrastructure

import app.orders.domain.OrderLine
import app.orders.domain.values.Money
import kotlinx.serialization.Serializable

/** A line of an order, as its row keeps it. */
@Serializable
internal data class LineRow(
    val product: String,
    val quantity: Int,
    val unitPrice: Long,
) {
    fun toLine(): OrderLine = OrderLine(product, quantity, Money(unitPrice))
}

internal fun rowOf(line: OrderLine): LineRow = LineRow(line.product, line.quantity, line.unitPrice.cents)
