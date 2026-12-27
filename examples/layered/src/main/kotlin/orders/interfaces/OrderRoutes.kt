package app.orders.interfaces

import com.orbelhq.orbel.routing.Routes
import com.orbelhq.orbel.routing.routes

/**
 * The routes of the orders, for the module to declare.
 *
 * They are an example, open to anyone: before you put the API online, protect them with `requireSession(sessions)`. An
 * `Idempotency-Key` belongs to the account of the session, or else to the `Authorization` of the request. Without
 * either, as here, all the clients share the keys: they send random ones, such as UUIDs.
 */
fun orderRoutes(orders: OrderController): Routes =
    routes {
        post("/orders") {
            summary = "Place an order, once per Idempotency-Key"
            idempotent()
            handle(orders::create)
        }
        get("/orders/{id:uuid}") {
            summary = "Show an order"
            handle(orders::show)
        }
        post("/orders/{id:uuid}/pay") {
            summary = "Pay an order"
            requirePrecondition()
            handle(orders::pay)
        }
        post("/orders/{id:uuid}/cancel") {
            summary = "Cancel an order"
            requirePrecondition()
            handle(orders::cancel)
        }
    }
