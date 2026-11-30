package org.example.berva.core.domain.config
import kotlin.experimental.ExperimentalNativeApi

@OptIn(ExperimentalNativeApi::class)
actual fun isDebug(context: Any?): Boolean {
    return Platform.isDebugBinary
}