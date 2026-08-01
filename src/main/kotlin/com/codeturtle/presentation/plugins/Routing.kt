package com.codeturtle.presentation.plugins

import com.codeturtle.application.usecase.GetChatHistoryUseCase
import com.codeturtle.application.usecase.DeleteUserUseCase
import com.codeturtle.application.usecase.ListUsersUseCase
import com.codeturtle.application.usecase.LoginUseCase
import com.codeturtle.application.usecase.RegisterUseCase
import com.codeturtle.application.usecase.SendMessageUseCase
import com.codeturtle.presentation.routing.adminRoutes
import com.codeturtle.presentation.routing.authRoutes
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import org.koin.ktor.ext.inject

@Serializable
data class ChatRequest(val content: String)

fun Application.configureRouting() {
    val registerUseCase by inject<RegisterUseCase>()
    val loginUseCase by inject<LoginUseCase>()
    val listUsersUseCase by inject<ListUsersUseCase>()
    val deleteUserUseCase by inject<DeleteUserUseCase>()
    val sendMessageUseCase by inject<SendMessageUseCase>()
    val getChatHistoryUseCase by inject<GetChatHistoryUseCase>()

    routing {
        authRoutes(registerUseCase, loginUseCase)
        adminRoutes(listUsersUseCase, deleteUserUseCase)

        get("/") {
            call.respondText("Hello, World!")
        }
        get("/json/kotlinx-serialization") {
            call.respond(mapOf("hello" to "world"))
        }

        authenticate("auth-jwt") {
            post("/chat/{userId}") {
                val userId = call.parameters["userId"] ?: return@post call.respondText(
                    text = "Missing userId",
                    status = io.ktor.http.HttpStatusCode.BadRequest
                )
                val payload = call.receive<ChatRequest>()
                val created = sendMessageUseCase.execute(userId = userId, content = payload.content)
                call.respond(created)
            }

            get("/chat/{userId}/history") {
                val userId = call.parameters["userId"] ?: return@get call.respondText(
                    text = "Missing userId",
                    status = io.ktor.http.HttpStatusCode.BadRequest
                )
                val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 20
                val history = getChatHistoryUseCase.execute(userId = userId, limit = limit)
                call.respond(history)
            }
        }
    }
}

