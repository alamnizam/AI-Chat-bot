package com.codeturtle.presentation.routing

import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.routing.*

class AdminRoleRequiredException : RuntimeException("Admin role required")

private val AdminOnlyPlugin = createRouteScopedPlugin("AdminOnlyPlugin") {
    on(AuthenticationChecked) { call ->
        val role = call.principal<JWTPrincipal>()
            ?.payload
            ?.getClaim("role")
            ?.asString()

        if (role != "admin") {
            throw AdminRoleRequiredException()
        }
    }
}

fun Route.adminOnly(build: Route.() -> Unit): Route {
    return authenticate("auth-jwt") {
        install(AdminOnlyPlugin)
        build()
    }
}




