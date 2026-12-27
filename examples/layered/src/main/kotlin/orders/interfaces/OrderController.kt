package app.orders.interfaces

import app.orders.application.CancelOrder
import app.orders.application.PayOrder
import app.orders.application.PlaceOrder
import app.orders.application.ShowOrder
import app.orders.domain.OrderId
import com.orbelhq.orbel.http.Precondition
import com.orbelhq.orbel.routing.Created
import kotlin.uuid.Uuid

/** The use cases that the routes of the orders call. */
data class OrderUseCases(
    val place: PlaceOrder,
    val show: ShowOrder,
    val pay: PayOrder,
    val cancel: CancelOrder,
)

/** Answers the routes of the orders. */
class OrderController(
    private val useCases: OrderUseCases,
) {
    /** Places an order, and answers 201 with its location. */
    suspend fun create(params: PlaceOrderParams): Created<OrderResponse> {
        val order = useCases.place.run(params.customer, params.lines.map(LineParams::toLine))
        return Created(order.toResponse())
    }

    suspend fun show(id: Uuid): OrderResponse = useCases.show.run(OrderId(id)).toResponse()

    /** Pays an order, once: the second time answers 409. */
    suspend fun pay(
        id: Uuid,
        precondition: Precondition,
    ): OrderResponse = useCases.pay.run(OrderId(id), precondition.expectedVersion()).toResponse()

    /** Cancels an order that is not paid. */
    suspend fun cancel(
        id: Uuid,
        precondition: Precondition,
    ): OrderResponse = useCases.cancel.run(OrderId(id), precondition.expectedVersion()).toResponse()
}
