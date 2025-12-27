package io.github.yap.lexer

import io.github.yap.utilities.SafeAlternativeVoid

class CharStream(private val input: String) {
    private var position: Int = 0
    private var line: Int = 0
    private var column: Int = 0

    val nextSafe by SafeAlternativeVoid { next() }

    fun next(): Char =
        if (this.position >= input.length) {
            throw IndexOutOfBoundsException("End of input reached")
        } else {
            val ch = input[this.position++]
            if (ch == '\n') {
                line++
                column = 0
            } else {
                column++
            }

            ch
        }

    fun peek(index: Int = 0): Char? =
        if (this.position + index >= input.length) {
            null
        } else {
            input[this.position + index]
        }

    fun eof(): Boolean = peek() == null

    fun croak(msg: String): LexerError =
        LexerError(
            msg,
            line + 1,
            column + 1
        )

    fun readWhile(predicate: (Char) -> Boolean): String {
        var str = ""
        while (!eof() && (peek()?.let { predicate(it) } ?: false)) {
            str += next()
        }
        return str
    }

    fun consumeWhile(predicate: (Char) -> Boolean, consumeFun: (Char) -> Unit) {
        while (!eof() && (peek()?.let { predicate(it) } ?: false)) {
            consumeFun(next())
        }
    }
}