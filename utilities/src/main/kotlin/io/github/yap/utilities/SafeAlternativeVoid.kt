package io.github.yap.utilities

import kotlin.reflect.KProperty

class SafeAlternativeVoid<T>(private val unsafe: () -> T) {
    operator fun getValue(thisRef: Any?, property: KProperty<*>): () -> T? =
        {
            try {
                unsafe()
            } catch (_: Exception) {
                null
            }
        }
}

class SafeAlternativeArg1<A1, T>(private val unsafe: (A1) -> T) {
    operator fun getValue(thisRef: Any?, property: KProperty<*>): (A1) -> T? =
        {
            try {
                unsafe(it)
            } catch (_: Exception) {
                null
            }
        }
}