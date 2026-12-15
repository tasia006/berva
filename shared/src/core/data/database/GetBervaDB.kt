package org.example.berva.core.data.database

import androidx.room.RoomDatabase
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import org.example.berva.core.domain.model.WaterLimits
import org.example.berva.core.util.TimestampUtils.now

fun createBervaDatabase(builder: RoomDatabase.Builder<BervaDB>): BervaDB =
    builder
        .setDriver(BundledSQLiteDriver())
        .addCallback(object : RoomDatabase.Callback() {
            override fun onCreate(connection: SQLiteConnection) {
                super.onCreate(connection)
                val now = now()
                connection.execSQL(
                    "INSERT INTO water_goals (goal_liters, timestamp) VALUES (${WaterLimits.DEFAULT_LITERS}, $now)"
                )
            }
        })
        .build()