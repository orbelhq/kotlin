package app.orders.application

import app.orders.domain.Order
import app.orders.domain.OrderId
import app.orders.domain.OrderLine
import app.orders.domain.Orders
import kotlin.uuid.Uuid

/** Places an order for a customer. */
class PlaceOrder(
    private val orders: Orders,
) {
    suspend fun run(
        customer: String,
        lines: List<OrderLine>,
    ): Order {
        val order = Order(OrderId(Uuid.random()), customer, lines)
        orders.add(order)
        return order
    }
}
