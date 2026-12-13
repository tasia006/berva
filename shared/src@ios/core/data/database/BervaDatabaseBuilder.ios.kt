package org.example.berva.core.data.database

import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSHomeDirectory
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
fun getDatabaseBuilder(): RoomDatabase.Builder<BervaDB> {
    val dir = NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true, // эту папку система сама не создаёт
        error = null,
    )
    val path = dir?.path ?: (NSHomeDirectory() + "/Documents")
    return Room.databaseBuilder<BervaDB>(
        name = "$path/berva.db",
        factory = { BervaDBConstructor.initialize() },
    )
}