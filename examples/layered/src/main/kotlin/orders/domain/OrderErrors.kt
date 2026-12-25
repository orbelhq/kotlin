package app.orders.domain

/**
 * What the domain refuses. [app.orders.orderModule] says how HTTP answers each one, and the
 * compiler asks for all.
 */
sealed class OrderError(
    message: String,
) : Exception(message)

class OrderNotFound : OrderError("No order has this id.")

/** The order was paid or cancelled: it changes no more. */
class OrderClosed(
    status: OrderStatus,
) : OrderError("The order is already ${status.name.lowercase()}.")

/** The order is no longer the one that the client read. */
class OrderChanged : OrderError("The order changed since you read it: read it again.")
