package org.example.berva.core.data.database

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

fun createBervaDatabase(builder: RoomDatabase.Builder<BervaDB>): BervaDB =
    builder
        .setDriver(BundledSQLiteDriver())
        .build()