package io.github.yap.lexer

data class LexerError(
    override val message: String,
    val line: Int,
    val column: Int
) : Exception("LexerError at $line:$column: $message")