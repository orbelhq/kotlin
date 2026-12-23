package app.orders.application

import app.orders.domain.Order
import app.orders.domain.OrderId
import app.orders.domain.Orders

/** Cancels an order, unless it changed since the version that the client read. */
class CancelOrder(
    private val orders: Orders,
) {
    suspend fun run(
        id: OrderId,
        read: Long?,
    ): Order = orders.change(id) { it.unchangedSince(read).cancel() }
}
