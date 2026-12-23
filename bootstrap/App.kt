package app.bootstrap

import com.orbelhq.orbel.config.Config
import com.orbelhq.orbel.foundation.OrbelApp
import com.orbelhq.orbel.throttle.throttle
import kotlin.time.Duration.Companion.minutes

/** What every domain shares: the middlewares, the first one outermost, and the limit of each client. */
fun createApp(config: Config): OrbelApp = OrbelApp(config).apply { use(throttle(requests = 60, window = 1.minutes)) }
