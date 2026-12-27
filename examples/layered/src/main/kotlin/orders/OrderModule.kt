package app.orders

import app.orders.application.CancelOrder
import app.orders.application.PayOrder
import app.orders.application.PlaceOrder
import app.orders.application.ShowOrder
import app.orders.domain.OrderChanged
import app.orders.domain.OrderClosed
import app.orders.domain.OrderError
import app.orders.domain.OrderNotFound
import app.orders.infrastructure.SqlOrders
import app.orders.interfaces.OrderController
import app.orders.interfaces.OrderUseCases
import app.orders.interfaces.orderRoutes
import com.orbelhq.orbel.foundation.OrbelApp
import com.orbelhq.orbel.http.ProblemType
import com.orbelhq.orbel.routing.Routes

/** The orders: gives the errors of the domain a status, binds its port to its adapter, and declares its routes. */
fun orderModule(app: OrbelApp): Routes {
    app.problems<OrderError> { error ->
        when (error) {
            is OrderNotFound -> ProblemType(404)
            is OrderClosed -> ProblemType(409, "The order is closed")
            is OrderChanged -> ProblemType(412)
        }
    }
    val orders = SqlOrders(app)
    val useCases = OrderUseCases(PlaceOrder(orders), ShowOrder(orders), PayOrder(orders), CancelOrder(orders))
    return orderRoutes(OrderController(useCases))
}
