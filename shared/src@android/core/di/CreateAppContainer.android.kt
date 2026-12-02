package org.example.berva.core.di

import android.content.Context
import org.example.berva.core.data.database.getDatabaseBuilder

//  convenient way to create AppContainer object with already passed DB-builder
fun createAppContainer(context: Context) = AppContainer(getDatabaseBuilder(context))