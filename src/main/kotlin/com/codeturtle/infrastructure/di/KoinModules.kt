package com.codeturtle.infrastructure.di

import com.codeturtle.application.usecase.GetChatHistoryUseCase
import com.codeturtle.application.usecase.SendMessageUseCase
import com.codeturtle.domain.repository.ChatRepository
import com.codeturtle.domain.repository.UserRepository
import com.codeturtle.infrastructure.repository.InMemoryChatRepository
import com.codeturtle.infrastructure.repository.InMemoryUserRepository
import org.koin.dsl.module

val appModule = module {
    single<UserRepository> { InMemoryUserRepository() }
    single<ChatRepository> { InMemoryChatRepository() }

    factory { SendMessageUseCase(get(), get()) }
    factory { GetChatHistoryUseCase(get()) }
}

