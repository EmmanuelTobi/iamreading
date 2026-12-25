package org.exceptos.iamreading.di

import io.ktor.client.HttpClient
import org.exceptos.iamreading.data.remote.AuthApi
import org.exceptos.iamreading.data.remote.createHttpClient
import org.exceptos.iamreading.repo.AuthRepository
import org.koin.dsl.module

fun networkModule() = module {

    single<HttpClient> { createHttpClient() }

    single { AuthApi(client = get()) }

    single { AuthRepository(
        authApi = get(), 
        persist = get()) 
    }

}
