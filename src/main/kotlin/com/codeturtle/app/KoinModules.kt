package com.codeturtle.app

import com.codeturtle.application.usecase.GetChatHistoryUseCase
import com.codeturtle.application.usecase.DeleteUserUseCase
import com.codeturtle.application.usecase.ListUsersUseCase
import com.codeturtle.application.usecase.LoginUseCase
import com.codeturtle.application.usecase.RegisterUseCase
import com.codeturtle.application.usecase.SendMessageUseCase
import com.codeturtle.application.service.ChatCompletionProvider
import com.codeturtle.application.service.EmbeddingProvider
import com.codeturtle.application.service.PasswordHasher
import com.codeturtle.application.service.TokenIssuer
import com.codeturtle.domain.repository.ChatRepository
import com.codeturtle.domain.repository.UserRepository
import com.codeturtle.domain.repository.VectorRepository
import com.codeturtle.infrastructure.ai.EmbeddingService
import com.codeturtle.infrastructure.ai.OpenAIClient
import com.codeturtle.infrastructure.repository.InMemoryChatRepository
import com.codeturtle.infrastructure.repository.InMemoryUserRepository
import com.codeturtle.infrastructure.repository.InMemoryVectorRepository
import com.codeturtle.infrastructure.security.JwtTokenIssuer
import com.codeturtle.infrastructure.security.Sha256PasswordHasher
import org.koin.dsl.module

val appModule = module {
    single<UserRepository> { InMemoryUserRepository() }
    single<ChatRepository> { InMemoryChatRepository() }
    single<VectorRepository> { InMemoryVectorRepository() }
    single<EmbeddingProvider> { EmbeddingService() }
    single<ChatCompletionProvider> { OpenAIClient() }
    single<PasswordHasher> { Sha256PasswordHasher() }
    single<TokenIssuer> { JwtTokenIssuer() }

    factory { RegisterUseCase(get(), get()) }
    factory { LoginUseCase(get(), get(), get()) }
    factory { ListUsersUseCase(get()) }
    factory { DeleteUserUseCase(get()) }
    factory { SendMessageUseCase(get(), get(), get(), get(), get()) }
    factory { GetChatHistoryUseCase(get()) }
}



