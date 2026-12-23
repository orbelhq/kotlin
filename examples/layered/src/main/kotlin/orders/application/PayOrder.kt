package app.orders.application

import app.orders.domain.Order
import app.orders.domain.OrderId
import app.orders.domain.Orders

/** Pays an order, unless it changed since the version that the client read. */
class PayOrder(
    private val orders: Orders,
) {
    suspend fun run(
        id: OrderId,
        read: Long?,
    ): Order = orders.change(id) { it.unchangedSince(read).pay() }
}
