package org.example.berva

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
