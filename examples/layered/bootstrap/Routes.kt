package app.bootstrap

import app.orders.orderModule
import com.orbelhq.orbel.config.Config
import com.orbelhq.orbel.foundation.OrbelApp

/** The API: the routes of each domain, by version, then the seeds. `orbel make resource` adds a domain to the last one. */
fun api(config: Config): OrbelApp {
    val app = createApp(config)
    app.version(
        1,
        orderModule(app),
    )
    return app
}
