package com.codeturtle

import io.ktor.server.engine.*
import io.ktor.server.netty.*

fun main() {
    embeddedServer(Netty, port = 8080, module = { configure() })
        .start(wait = true)
}