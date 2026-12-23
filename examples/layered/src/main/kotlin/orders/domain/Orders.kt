package app.orders.domain

/** Where the orders are kept: a port, that `infrastructure/` implements. */
interface Orders {
    /** Throws an [OrderNotFound] when none has the id. */
    suspend fun find(id: OrderId): Order

    suspend fun add(order: Order)

    /**
     * Applies a rule to the stored order in one step, and gives what it became: of two calls at once, the second reads
     * what the first stored. Throws as [find] and the rule do.
     */
    suspend fun change(
        id: OrderId,
        rule: (Order) -> Order,
    ): Order
}
