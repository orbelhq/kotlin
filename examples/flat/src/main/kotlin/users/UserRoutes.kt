package app.users

import com.orbelhq.orbel.foundation.OrbelApp
import com.orbelhq.orbel.routing.Routes
import com.orbelhq.orbel.routing.routes

/**
 * The routes of the users, that `bootstrap/Routes.kt` lists in a version. Anyone may call them: before you put the
 * API online, protect those that change something with `requireSession(sessions)`.
 */
fun userRoutes(app: OrbelApp): Routes {
    val users = UserController(UserService(app))
    return routes {
        get("/users") {
            summary = "List the users"
            handle(users::list)
        }
        get("/users/{id:int}") {
            summary = "Show a user"
            handle(users::show)
        }
        post("/users") {
            summary = "Create a user"
            handle(users::create)
        }
        patch("/users/{id:int}") {
            summary = "Change a user"
            handle(users::update)
        }
        delete("/users/{id:int}") {
            summary = "Delete a user"
            handle(users::delete)
        }
        post("/users/{id:int}/deactivate") {
            summary = "Deactivate a user"
            handle(users::deactivate)
        }
    }
}
