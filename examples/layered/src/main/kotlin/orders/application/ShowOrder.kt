package app.orders.application

import app.orders.domain.Order
import app.orders.domain.OrderId
import app.orders.domain.Orders

/** Shows an order. */
class ShowOrder(
    private val orders: Orders,
) {
    suspend fun run(id: OrderId): Order = orders.find(id)
}
