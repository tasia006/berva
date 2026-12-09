package org.example.berva.core.di

import org.koin.core.context.startKoin
import org.koin.core.module.Module

expect val platformModule: Module

fun initKoin() {
    startKoin {
        modules(platformModule, appModule)
    }
}