package org.example.berva.core.domain.config

import android.content.Context
import android.content.pm.ApplicationInfo

actual fun isDebug(context: Any?): Boolean {
    val ctx = context as? Context ?: return false
    return (ctx.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
}