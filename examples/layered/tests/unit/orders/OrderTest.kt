package app.orders

import app.orders.domain.Order
import app.orders.domain.OrderChanged
import app.orders.domain.OrderClosed
import app.orders.domain.OrderId
import app.orders.domain.OrderLine
import app.orders.domain.OrderStatus
import app.orders.domain.values.Money
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.uuid.Uuid

class OrderTest {
    private val lines = listOf(OrderLine("Lamp", 2, Money(3550)), OrderLine("Desk", 1, Money(12_000)))

    private val order = Order(OrderId(Uuid.random()), "Ada", lines)

    @Test
    fun `costs the sum of its lines`() = assertEquals(Money(19_100), order.total)

    @Test
    fun `gives its next version, and stays as it was`() {
        val paid = order.pay()
        assertEquals(OrderStatus.PAID to 2L, paid.status to paid.version)
        assertEquals(OrderStatus.PLACED to 1L, order.status to order.version)
    }

    @Test
    fun `changes no more once it is closed`() {
        assertEquals("The order is already paid.", assertFailsWith<OrderClosed> { order.pay().cancel() }.message)
        assertEquals("The order is already cancelled.", assertFailsWith<OrderClosed> { order.cancel().pay() }.message)
    }

    @Test
    fun `is left alone when it changed since it was read`() {
        assertFailsWith<OrderChanged> { order.unchangedSince(2) }
        assertEquals(listOf(order, order), listOf(order.unchangedSince(1), order.unchangedSince(null)))
    }

    @Test
    fun `refuses what is no order`() {
        assertFailsWith<IllegalArgumentException> { order.copy(lines = emptyList()) }
        assertFailsWith<IllegalArgumentException> { OrderLine("Lamp", 0, Money(1)) }
        assertFailsWith<IllegalArgumentException> { Money(-1) }
    }
}
