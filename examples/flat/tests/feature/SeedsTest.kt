package app

import app.bootstrap.api
import com.orbelhq.orbel.domain.TakenValue
import com.orbelhq.orbel.testing.testApp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SeedsTest {
    @Test
    fun `adds 20 users, once`() =
        testApp(::api) { app ->
            assertEquals(mapOf("users" to 20), app.seed())
            assertFailsWith<TakenValue> { app.seed() }
        }
}
