package app.orders.interfaces

import app.orders.domain.OrderLine
import app.orders.domain.values.Money
import com.orbelhq.orbel.validation.Max
import com.orbelhq.orbel.validation.Min
import kotlinx.serialization.Serializable

/** What a request that places an order must give. */
@Serializable
data class PlaceOrderParams(
    @Min(1) @Max(80) val customer: String,
    @Min(1) @Max(50) val lines: List<LineParams>,
)

@Serializable
data class LineParams(
    @Min(1) @Max(80) val product: String,
    @Min(1) @Max(1000) val quantity: Int,
    /** In cents. */
    @Min(0) @Max(100_000_000) val unitPrice: Long,
) {
    fun toLine(): OrderLine = OrderLine(product, quantity, Money(unitPrice))
}
