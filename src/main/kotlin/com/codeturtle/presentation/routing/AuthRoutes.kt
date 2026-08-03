package com.codeturtle.presentation.routing

import com.codeturtle.application.usecase.LoginUseCase
import com.codeturtle.application.usecase.RegisterUseCase
import com.codeturtle.presentation.dto.auth.LoginRequest
import com.codeturtle.presentation.dto.auth.LoginResponse
import com.codeturtle.presentation.dto.auth.RegisterRequest
import com.codeturtle.presentation.dto.auth.RegisterResponse
import com.codeturtle.presentation.dto.common.ErrorResponse
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRoutes(registerUseCase: RegisterUseCase, loginUseCase: LoginUseCase) {
    route("/auth") {
        post("/register") {
            val payload = call.receive<RegisterRequest>()
            val email = payload.email?.trim()
            val password = payload.password
            if (email.isNullOrBlank() || password.isNullOrBlank()) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse("Email and password are required"))
                return@post
            }
            val user = registerUseCase.execute(email, password)
            call.respond(HttpStatusCode.Created, RegisterResponse(user.id))
        }

        post("/login") {
            val payload = call.receive<LoginRequest>()
            val email = payload.email?.trim()
            val password = payload.password
            if (email.isNullOrBlank() || password.isNullOrBlank()) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse("Email and password are required"))
                return@post
            }
            val token = loginUseCase.execute(email, password)
            call.respond(HttpStatusCode.OK, LoginResponse(token))
        }
    }
}