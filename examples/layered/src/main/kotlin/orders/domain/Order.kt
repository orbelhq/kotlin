package app.orders.domain

import app.orders.domain.values.Money
import kotlin.uuid.Uuid

@JvmInline
value class OrderId(
    val value: Uuid,
)

enum class OrderStatus { PLACED, PAID, CANCELLED }

/** An order and its rules. It never changes: a rule gives the next version of it, or throws an [OrderError]. */
data class Order(
    val id: OrderId,
    val customer: String,
    val lines: List<OrderLine>,
    val status: OrderStatus = OrderStatus.PLACED,
    val version: Long = 1,
) {
    init {
        require(lines.isNotEmpty()) { "An order has a line or more." }
    }

    /** What the customer pays. */
    val total: Money get() = lines.map(OrderLine::total).reduce(Money::plus)

    /** This order, when its version is still the one that a client read. `null` accepts any version. */
    fun unchangedSince(read: Long?): Order = if (read == null || read == version) this else throw OrderChanged()

    /** An order is paid once, and never after it was cancelled. */
    fun pay(): Order = close(OrderStatus.PAID)

    /** An order is cancelled until it is paid. */
    fun cancel(): Order = close(OrderStatus.CANCELLED)

    private fun close(next: OrderStatus): Order {
        if (status != OrderStatus.PLACED) throw OrderClosed(status)
        return copy(status = next, version = version + 1)
    }
}
