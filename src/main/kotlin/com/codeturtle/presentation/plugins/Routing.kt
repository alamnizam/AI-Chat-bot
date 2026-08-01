package com.codeturtle.presentation.plugins

import com.codeturtle.application.usecase.GetChatHistoryUseCase
import com.codeturtle.application.usecase.SendMessageUseCase
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import org.koin.ktor.ext.inject

@Serializable
data class ChatRequest(val content: String)

fun Application.configureRouting() {
    val sendMessageUseCase by inject<SendMessageUseCase>()
    val getChatHistoryUseCase by inject<GetChatHistoryUseCase>()

    routing {
        get("/") {
            call.respondText("Hello, World!")
        }
        get("/json/kotlinx-serialization") {
            call.respond(mapOf("hello" to "world"))
        }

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

