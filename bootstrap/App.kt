package app.bootstrap

import com.orbelhq.orbel.foundation.OrbelApp
import com.orbelhq.orbel.throttle.throttle
import kotlin.time.Duration.Companion.minutes

/** What the project adds: the middlewares, the first one outermost, and the limit of each client. Orbel finds the domains. */
fun configure(app: OrbelApp) {
    app.use(throttle(requests = 60, window = 1.minutes))
}
