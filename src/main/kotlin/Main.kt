package app

import app.bootstrap.api
import com.orbelhq.orbel.console.orbel
import kotlin.system.exitProcess

suspend fun main(arguments: Array<String>): Unit = exitProcess(orbel(arguments, ::api))
