package com.codeturtle.presentation.plugins

import com.codeturtle.application.usecase.GetChatHistoryUseCase
import com.codeturtle.application.usecase.DeleteUserUseCase
import com.codeturtle.application.usecase.ListUsersUseCase
import com.codeturtle.application.usecase.LoginUseCase
import com.codeturtle.application.usecase.RegisterUseCase
import com.codeturtle.application.usecase.SendMessageUseCase
import com.codeturtle.presentation.dto.chat.ChatRequest
import com.codeturtle.presentation.dto.common.ErrorResponse
import com.codeturtle.presentation.routing.adminRoutes
import com.codeturtle.presentation.routing.authRoutes
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.plugins.ContentTransformationException as KtorContentTransformationException
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject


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
            post("/chat/{userId?}") {
                val userId: String? = call.parameters["userId"]?.trim()
                if (userId.isNullOrBlank()) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing userId"))
                    return@post
                }
                try {
                    val payload = call.receive<ChatRequest>()
                    val content = payload.content?.trim()
                    if (content.isNullOrBlank()) {
                        call.respond(HttpStatusCode.BadRequest, ErrorResponse("Message content is required"))
                        return@post
                    }
                    val created = sendMessageUseCase.execute(userId = userId, content = content)
                    call.respond(created)
                } catch (_: KtorContentTransformationException) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid request payload"))
                } catch (e: IllegalArgumentException) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse(e.message ?: "Invalid input"))
                }
            }

            get("/chat/history") {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing userId"))
            }

            get("/chat/{userId?}/history") {
                val userId: String? = call.parameters["userId"]?.trim()
                if (userId.isNullOrBlank()) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing userId"))
                    return@get
                }
                val rawLimit = call.request.queryParameters["limit"]
                val limit = when {
                    rawLimit == null -> 20
                    rawLimit.toIntOrNull() != null -> rawLimit.toInt()
                    else -> return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid limit value"))
                }
                val history = getChatHistoryUseCase.execute(userId = userId, limit = limit)
                call.respond(history)
            }
        }
    }
}