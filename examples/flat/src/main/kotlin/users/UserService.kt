package app.users

import com.orbelhq.orbel.data.Page
import com.orbelhq.orbel.data.PageRequest
import com.orbelhq.orbel.foundation.OrbelApp
import com.orbelhq.orbel.validation.or

/**
 * Reads and changes the users: every other domain goes through it. The API answers 404 to an id that no row has, and 422
 * to an email that another user has.
 */
class UserService(
    app: OrbelApp,
) {
    private val table = app.table<User, UserId>("users", User::email)

    suspend fun list(
        page: PageRequest,
        params: ListUsersParams,
    ): Page<User> =
        table.paginate(page) {
            User::name eqIfSent params.name
            sort(params.sort)
        }

    suspend fun find(id: UserId): User = table.find(id)

    suspend fun create(params: CreateUserParams): User = table.create(User(params.email.lowercase(), params.name))

    /** Changes the fields given, once `check` accepts what is stored. */
    suspend fun update(
        id: UserId,
        params: UpdateUserParams,
        check: (User) -> Unit = {},
    ): User =
        table.update(id, check) {
            it.copy(
                email = params.email?.lowercase().or(it.email),
                name = params.name.or(it.name),
            )
        }

    /** Deletes a user, once `check` accepts what is stored. */
    suspend fun delete(
        id: UserId,
        check: (User) -> Unit = {},
    ): Unit = table.delete(id, check)

    /** Deactivates a user in one step: of two requests at once, the second is refused. */
    suspend fun deactivate(id: UserId): User = table.update(id) { it.deactivated() }
}
