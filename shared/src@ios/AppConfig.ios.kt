package org.example.berva
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform

@OptIn(ExperimentalNativeApi::class)
actual fun isDebug(context: Any?): Boolean {
    return Platform.isDebugBinary
}