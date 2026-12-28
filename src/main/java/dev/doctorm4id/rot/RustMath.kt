package dev.doctorm4id.rot

import com.sun.jna.Library
import com.sun.jna.Native

// Dont ask why this is here...
interface RustFunctions : Library {
    fun add(a: Int, b: Int): Int
}

object RustMath {
    private val rust = Native.load(
        requireNotNull(System.getProperty("rot.native.path")) {
            "Set -Drot.native.path to the Rust library path"
        },
        RustFunctions::class.java
    )

    fun add(a: Int, b: Int): Int = rust.add(a, b)
}