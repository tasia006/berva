package org.example.berva.core.di

import org.example.berva.core.data.database.getDatabaseBuilder

fun createAppContainer() = AppContainer(getDatabaseBuilder())