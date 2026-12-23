package app.orders.infrastructure

import app.orders.domain.Order
import app.orders.domain.OrderId
import app.orders.domain.OrderNotFound
import app.orders.domain.OrderStatus
import app.orders.domain.Orders
import com.orbelhq.orbel.data.Changed
import com.orbelhq.orbel.foundation.OrbelApp
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

/** A row of the table `orders`, whose lines are kept in JSON. */
@Serializable
private data class OrderRow(
    val id: Uuid,
    val customer: String,
    val lines: List<LineRow>,
    val status: OrderStatus,
    val version: Long,
)

/** The orders in the SQL database of the API. */
class SqlOrders(
    app: OrbelApp,
) : Orders {
    private val table = app.table<OrderRow, Uuid>("orders")

    override suspend fun find(id: OrderId): Order {
        val row = table.findOrNull(id.value) ?: throw OrderNotFound()
        return row.toOrder()
    }

    override suspend fun add(order: Order) {
        table.create(order.toRow())
    }

    override suspend fun change(
        id: OrderId,
        rule: (Order) -> Order,
    ): Order =
        when (val changed = table.change<Nothing>(id.value) { Changed.To(rule(it.toOrder()).toRow()) }) {
            is Changed.To -> changed.row.toOrder()
            else -> throw OrderNotFound()
        }
}

private fun OrderRow.toOrder(): Order = Order(OrderId(id), customer, lines.map(LineRow::toLine), status, version)

private fun Order.toRow(): OrderRow = OrderRow(id.value, customer, lines.map(::rowOf), status, version)
