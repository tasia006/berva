package org.example.berva.core.data.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<BervaDB> {
//    no matter if application or activity context was passed,
//    .applicationContext retrieves application context
    val appContext = context.applicationContext
//    built-in method which allows to retrieve the File of database
//    and of course the path to it
    val dbFile = appContext.getDatabasePath("berva.db")

//    returning the RoomDatabaseBuilder<BervaDB>
    return Room.databaseBuilder<BervaDB>(
        context = appContext,
        name = dbFile.absolutePath,
        factory = { BervaDBConstructor.initialize() },
    )
}