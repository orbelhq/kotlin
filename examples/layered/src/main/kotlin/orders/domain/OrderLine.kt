package app.orders.domain

import app.orders.domain.values.Money

/** What a customer orders of one product. */
data class OrderLine(
    val product: String,
    val quantity: Int,
    val unitPrice: Money,
) {
    init {
        require(quantity > 0) { "A line orders one product or more." }
    }

    val total: Money get() = unitPrice * quantity
}
