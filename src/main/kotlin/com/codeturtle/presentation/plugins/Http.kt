package com.codeturtle.presentation.plugins

import com.codeturtle.application.usecase.DuplicateEmailException
import com.codeturtle.application.usecase.InvalidCredentialsException
import com.codeturtle.presentation.dto.common.ErrorResponse
import com.codeturtle.presentation.routing.AdminRoleRequiredException
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.*
import io.ktor.server.plugins.defaultheaders.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import org.slf4j.event.Level
import io.ktor.server.plugins.calllogging.*
import java.util.*

fun Application.configureHttp() {
    install(CallLogging) {
        level = Level.INFO
        mdc("requestId") { UUID.randomUUID().toString() }
        mdc("userId") { call ->
            call.request.headers["Authorization"]?.take(10) ?: "anonymous"
        }
    }

    install(DefaultHeaders) {
        header("X-Engine", "Ktor") // will send this header with each response
    }

    install(StatusPages) {
        exception<ContentTransformationException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid request payload"))
        }
        exception<BadRequestException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid request payload"))
        }
        exception<IllegalArgumentException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse(cause.message ?: "Invalid input"))
        }
        exception<DuplicateEmailException> { call, _ ->
            call.respond(HttpStatusCode.Conflict, ErrorResponse("Email already exists"))
        }
        exception<InvalidCredentialsException> { call, _ ->
            call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Invalid email or password"))
        }
        exception<AdminRoleRequiredException> { call, cause ->
            call.respond(HttpStatusCode.Forbidden, ErrorResponse(cause.message ?: "Admin role required"))
        }
        exception<NotFoundException> { call, cause ->
            call.respond(HttpStatusCode.NotFound, ErrorResponse(cause.message ?: "Resource not found"))
        }
        exception<Throwable> { call, cause ->
            call.application.log.error("Unhandled exception", cause)
            call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Internal server error"))
        }
    }
}

