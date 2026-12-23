package app.users

import com.orbelhq.orbel.domain.Refusal
import kotlinx.serialization.Serializable

@JvmInline
@Serializable
value class UserId(
    val value: Long,
)

/** What is stored of a user. The API shows it as a [UserResponse], its public contract. */
@Serializable
data class User(
    val email: String,
    val name: String,
    val isActive: Boolean = true,
    val id: UserId = UserId(0),
) {
    /** A user is deactivated once: the API answers 409 to the second time. */
    fun deactivated(): User {
        if (!isActive) throw Refusal("The user is already deactivated.")
        return copy(isActive = false)
    }
}
