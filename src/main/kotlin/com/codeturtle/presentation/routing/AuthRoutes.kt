package com.codeturtle.presentation.routing

import com.codeturtle.application.usecase.DuplicateEmailException
import com.codeturtle.application.usecase.InvalidCredentialsException
import com.codeturtle.application.usecase.LoginUseCase
import com.codeturtle.application.usecase.RegisterUseCase
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(val email: String, val password: String)

@Serializable
data class RegisterResponse(val userId: String)

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class LoginResponse(val token: String)

fun Route.authRoutes(registerUseCase: RegisterUseCase, loginUseCase: LoginUseCase) {
    route("/auth") {
        post("/register") {
            val payload = call.receive<RegisterRequest>()
            try {
                val user = registerUseCase.execute(payload.email, payload.password)
                call.respond(HttpStatusCode.Created, RegisterResponse(user.id))
            } catch (_: DuplicateEmailException) {
                call.respond(HttpStatusCode.Conflict)
            } catch (_: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest)
            }
        }

        post("/login") {
            val payload = call.receive<LoginRequest>()
            try {
                val token = loginUseCase.execute(payload.email, payload.password)
                call.respond(HttpStatusCode.OK, LoginResponse(token))
            } catch (_: InvalidCredentialsException) {
                call.respond(HttpStatusCode.Unauthorized)
            }
        }
    }
}


