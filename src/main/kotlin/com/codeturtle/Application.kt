package com.codeturtle

  import com.codeturtle.app.configureKoin
import com.codeturtle.infrastructure.database.configurePostgres
import com.codeturtle.infrastructure.security.configureSecurity
import com.codeturtle.presentation.plugins.configureHttp
import com.codeturtle.presentation.plugins.configureRateLimiting
import com.codeturtle.presentation.plugins.configureResources
import com.codeturtle.presentation.plugins.configureRouting
import com.codeturtle.presentation.plugins.configureSerialization
import io.ktor.server.application.*

fun Application.configure() {
    configureHttp()
    configureSerialization()
    configureKoin()
    configureSecurity()
    configureResources()
    configurePostgres()
    configureRateLimiting()
    configureRouting()
}

