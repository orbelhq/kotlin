package app.bootstrap

import app.database.seeds.seedUsers
import com.orbelhq.orbel.foundation.OrbelApp
import com.orbelhq.orbel.throttle.throttle
import kotlin.time.Duration.Companion.minutes

/** What the project adds: the middlewares, the first one outermost, then the seeds. Orbel finds the domains. */
fun configure(app: OrbelApp) {
    app.use(throttle(requests = 60, window = 1.minutes))
    app.seeds(::seedUsers)
}
