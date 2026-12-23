package app.users

import com.orbelhq.orbel.data.Page
import com.orbelhq.orbel.data.PageRequest
import com.orbelhq.orbel.http.Precondition
import com.orbelhq.orbel.routing.Created
import com.orbelhq.orbel.routing.shown

/** Answers the routes of the users. */
class UserController(
    private val service: UserService,
) {
    /** A page of the users, filtered and sorted: `?name=Ada&sort=-id`. */
    suspend fun list(
        page: PageRequest,
        params: ListUsersParams,
    ): Page<UserResponse> = service.list(page, params).map(User::toResponse)

    suspend fun show(id: UserId): UserResponse = service.find(id).toResponse()

    /** Answers 201, with the location of what was created. */
    suspend fun create(params: CreateUserParams): Created<UserResponse> = Created(service.create(params).toResponse())

    /** Changes the fields sent, unless `If-Match` names another version. */
    suspend fun update(
        id: UserId,
        params: UpdateUserParams,
        precondition: Precondition,
    ): UserResponse = service.update(id, params) { precondition.shown(it.toResponse()) }.toResponse()

    /** Deletes, unless `If-Match` names another version. */
    suspend fun delete(
        id: UserId,
        precondition: Precondition,
    ): Unit = service.delete(id) { precondition.shown(it.toResponse()) }

    /** Deactivates a user, once: the second time answers 409. */
    suspend fun deactivate(id: UserId): UserResponse = service.deactivate(id).toResponse()
}
