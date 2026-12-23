package app.orders.domain.values

/** An amount in cents: a price in floating point would lose some. */
@JvmInline
value class Money(
    val cents: Long,
) {
    init {
        require(cents >= 0) { "An amount is not negative." }
    }

    operator fun plus(other: Money): Money = Money(Math.addExact(cents, other.cents))

    operator fun times(quantity: Int): Money = Money(Math.multiplyExact(cents, quantity.toLong()))
}
