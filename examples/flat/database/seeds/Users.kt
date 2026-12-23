package app.database.seeds

import app.users.CreateUserParams
import app.users.UserService
import com.orbelhq.orbel.foundation.Seeder

/** Adds 20 fake users, for `./orbel db seed`. */
suspend fun seedUsers(seeder: Seeder) {
    val users = UserService(seeder.app)
    seeder.add("users", 20) { fake, number -> users.create(CreateUserParams("user$number@example.com", fake.name())) }
}
