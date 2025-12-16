package org.example

import kotlinx.coroutines.runBlocking
import org.example.emulation.startEmulation

fun main() = runBlocking<Unit> {
    startEmulation()
}