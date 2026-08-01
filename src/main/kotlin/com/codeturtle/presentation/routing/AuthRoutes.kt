package com.codeturtle.presentation.routing

import com.codeturtle.application.usecase.DuplicateEmailException
import com.codeturtle.application.usecase.InvalidCredentialsException
import com.codeturtle.application.usecase.LoginUseCase
import com.codeturtle.application.usecase.RegisterUseCase
import com.codeturtle.presentation.dto.auth.LoginRequest
import com.codeturtle.presentation.dto.auth.LoginResponse
import com.codeturtle.presentation.dto.auth.RegisterRequest
import com.codeturtle.presentation.dto.auth.RegisterResponse
import com.codeturtle.presentation.dto.common.ErrorResponse
import io.ktor.http.*
import io.ktor.server.plugins.ContentTransformationException as KtorContentTransformationException
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRoutes(registerUseCase: RegisterUseCase, loginUseCase: LoginUseCase) {
    route("/auth") {
        post("/register") {
            try {
                val payload = call.receive<RegisterRequest>()
                val email = payload.email?.trim()
                val password = payload.password
                if (email.isNullOrBlank() || password.isNullOrBlank()) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Email and password are required"))
                    return@post
                }
                val user = registerUseCase.execute(email, password)
                call.respond(HttpStatusCode.Created, RegisterResponse(user.id))
            } catch (_: DuplicateEmailException) {
                call.respond(HttpStatusCode.Conflict, ErrorResponse("Email already exists"))
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse(e.message ?: "Invalid input"))
            } catch (_: KtorContentTransformationException) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid request payload"))
            }
        }

        post("/login") {
            try {
                val payload = call.receive<LoginRequest>()
                val email = payload.email?.trim()
                val password = payload.password
                if (email.isNullOrBlank() || password.isNullOrBlank()) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Email and password are required"))
                    return@post
                }
                val token = loginUseCase.execute(email, password)
                call.respond(HttpStatusCode.OK, LoginResponse(token))
            } catch (_: InvalidCredentialsException) {
                call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Invalid email or password"))
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse(e.message ?: "Invalid input"))
            } catch (_: KtorContentTransformationException) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid request payload"))
            }
        }
    }
}