package app.users

import com.orbelhq.orbel.validation.Email
import com.orbelhq.orbel.validation.Max
import com.orbelhq.orbel.validation.Min
import com.orbelhq.orbel.validation.OneOf
import kotlinx.serialization.Serializable

/** What a request that creates a user must give. */
@Serializable
data class CreateUserParams(
    @Email @Max(254) val email: String,
    @Min(1) @Max(80) val name: String,
)

/** What a change of a user may give: only the fields sent change. */
@Serializable
data class UpdateUserParams(
    @Email @Max(254) val email: String? = null,
    @Min(1) @Max(80) val name: String? = null,
)

/** How a list of users is filtered and sorted: `?name=Ada&sort=-id`. */
@Serializable
data class ListUsersParams(
    val name: String? = null,
    @OneOf("id", "-id", "name", "-name") val sort: String = "id",
)
