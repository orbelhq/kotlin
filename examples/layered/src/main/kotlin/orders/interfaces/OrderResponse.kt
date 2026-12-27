package app.orders.interfaces

import app.orders.domain.Order
import app.orders.domain.OrderLine
import com.orbelhq.orbel.http.Versioned
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

/** The JSON of an order, whose `ETag` is its version. The amounts are in cents. */
@Serializable
data class OrderResponse(
    val id: Uuid,
    val customer: String,
    val lines: List<LineResponse>,
    val status: String,
    val total: Long,
    override val version: Long,
) : Versioned

@Serializable
data class LineResponse(
    val product: String,
    val quantity: Int,
    val unitPrice: Long,
)

fun Order.toResponse(): OrderResponse =
    OrderResponse(
        id = id.value,
        customer = customer,
        lines = lines.map(OrderLine::toResponse),
        status = status.name.lowercase(),
        total = total.cents,
        version = version,
    )

private fun OrderLine.toResponse() = LineResponse(product, quantity, unitPrice.cents)
