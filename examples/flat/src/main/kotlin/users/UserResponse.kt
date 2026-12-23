package app.users

import kotlinx.serialization.Serializable

/** The JSON of a user. A stored field that is not listed here is never sent. */
@Serializable
data class UserResponse(
    val id: UserId,
    val email: String,
    val name: String,
    val isActive: Boolean,
)

fun User.toResponse(): UserResponse =
    UserResponse(
        id = id,
        email = email,
        name = name,
        isActive = isActive,
    )
