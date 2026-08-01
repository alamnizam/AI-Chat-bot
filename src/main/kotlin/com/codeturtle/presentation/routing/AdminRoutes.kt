package com.codeturtle.presentation.routing

import com.codeturtle.application.usecase.DeleteUserUseCase
import com.codeturtle.application.usecase.ListUsersUseCase
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class AdminUserResponse(val id: String, val email: String, val role: String)

fun Route.adminRoutes(listUsersUseCase: ListUsersUseCase, deleteUserUseCase: DeleteUserUseCase) {
    authenticate("auth-jwt") {
        route("/admin") {
            get("/users") {
                val role = call.principal<JWTPrincipal>()?.payload?.getClaim("role")?.asString()
                if (role != "admin") {
                    call.respond(HttpStatusCode.Forbidden)
                    return@get
                }

                val users = listUsersUseCase.execute().map { user ->
                    AdminUserResponse(user.id, user.email, user.role)
                }
                call.respond(users)
            }

            delete("/users/{id}") {
                val role = call.principal<JWTPrincipal>()?.payload?.getClaim("role")?.asString()
                if (role != "admin") {
                    call.respond(HttpStatusCode.Forbidden)
                    return@delete
                }

                val userId = call.parameters["id"] ?: return@delete call.respond(HttpStatusCode.BadRequest)
                val deleted = deleteUserUseCase.execute(userId)
                if (deleted) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(HttpStatusCode.NotFound)
                }
            }
        }
    }
}

