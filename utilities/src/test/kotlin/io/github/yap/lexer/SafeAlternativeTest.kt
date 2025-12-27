package io.github.yap.lexer

import io.github.yap.utilities.SafeAlternativeVoid
import io.kotest.assertions.throwables.shouldThrow
import org.junit.jupiter.api.Test

class SafeAlternativeTest {

    class Dummy {
        fun unsafeFunction(): String {
            throw IllegalStateException("Unsafe function called")
        }

        val safeFunction by SafeAlternativeVoid { unsafeFunction() }
    }

    @Test
    fun testSafeAlternative() {
        val dummy = Dummy()
        shouldThrow<IllegalStateException> {
            dummy.unsafeFunction()
        }
        val result = dummy.safeFunction()
        assert(result == null)
    }
}