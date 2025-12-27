package io.github.yap.lexer

import io.github.yap.lexer.TokenType.Companion.isId
import io.github.yap.lexer.TokenType.Companion.isIdStart
import io.github.yap.lexer.TokenType.Companion.isKeyword
import io.github.yap.lexer.TokenType.Companion.isOpChar
import io.github.yap.lexer.TokenType.Companion.isPunc

class Lexer(
    private val chars: CharStream,
    private val ignoreTokens: Set<TokenType> = emptySet(),
    private val throwOnError: Boolean = false
) {

    private fun readNumber(): Token {
        var hasDot = false
        val number = chars.readWhile {
            if (it == '.') {
                if (hasDot) {
                    false
                } else {
                    hasDot = true
                    true
                }
            } else {
                it.isDigit()
            }
        }
        return Token(if (hasDot) TokenType.FLOAT else TokenType.INTEGER, number)
    }

    private fun readIdentifier(): Token {
        val id = chars.readWhile { it.isId() }
        val type = if (isKeyword(id)) {
            TokenType.entries.first { it.isKeyword && it.value == id }
        } else {
            TokenType.IDENTIFIER
        }
        return Token(type, id)
    }

    private fun takeEscaped(end: Char): String {
        var escaped = false
        var str = ""
        chars.next()
        while(!chars.eof()) {
            val ch = chars.next()
            if (escaped) {
                str += when (ch) {
                    'n' -> '\n'
                    't' -> '\t'
                    'r' -> '\r'
                    else -> ch
                }
                escaped = false
            } else if (ch == '\\') {
                escaped = true
            } else if (ch == end) {
                break
            } else {
                str += ch
            }
        }
        return str
    }

    private fun readString(): Token {
        val str = takeEscaped('"')
        return Token(TokenType.STRING, str)
    }

    private fun skipMultiLineComment() {
        chars.next()
        chars.next()
        while (!chars.eof()) {
            val ch = chars.next()
            if (ch == '*') {
                if (chars.peek() == '/') {
                    chars.next()
                    break
                }
            }
        }
    }

    private fun skipLineComment() {
        chars.readWhile { it != '\n' }
    }

    private fun readPunc(ch: Char) : Token {
        val punc = chars.readWhile { it.isPunc() }
        return when (ch) {
            '(' -> Token(TokenType.LPAREN, punc)
            ')' -> Token(TokenType.RPAREN, punc)
            ',' -> Token(TokenType.COMMA, punc)
            '=' -> Token(TokenType.ASSIGN, punc)
            else -> fail("Unknown punctuation: $ch")
        }
    }

    private fun readOp(ch: Char): Token {
        val op = chars.readWhile { it.isOpChar() }
        return when (ch) {
            '+' -> Token(TokenType.PLUS, op)
            '-' -> Token(TokenType.MINUS, op)
            '*' -> Token(TokenType.TIMES, op)
            '/' -> Token(TokenType.DIVIDE, op)
            else -> fail("Unknown operator: $ch")
        }
    }

    private fun getToken(): Token {
        val whitespaces = chars.readWhile { it.isWhitespace() }
        if (!whitespaces.isEmpty()) return Token(TokenType.WHITESPACE, whitespaces)
        if (chars.eof()) return Token(TokenType.EOF, null)
        val ch = chars.peek()!!
        return when {
            isLineComment(ch) -> {
                skipLineComment()
                getToken()
            }
            isMultilineComment(ch) -> {
                skipMultiLineComment()
                getToken()
            }
            ch.isIdStart() -> readIdentifier()
            ch == '"' -> readString()
            ch.isPunc() -> readPunc(ch)
            ch.isDigit() -> readNumber()
            ch.isOpChar() -> readOp(ch)
            else -> fail("Can't handle character: $ch")
        }
    }

    private fun isMultilineComment(ch: Char): Boolean = ch == '/' && chars.peek(1) == '*'

    private fun isLineComment(ch: Char): Boolean = ch == '/' && chars.peek(1) == '/'

    fun readNext() : Token? {
        val token = getToken()
        return if (token.type in ignoreTokens) {
            readNext()
        } else {
            token
        }
    }

    fun toTokenList(): List<Token> {
        val tokens = mutableListOf<Token>()
        while (!chars.eof()) {
            val token = readNext() ?: break
            tokens.add(token)
            if (token.type == TokenType.EOF) break
        }
        if (!ignoreTokens.contains(TokenType.EOF)) {
            tokens.add(Token(TokenType.EOF, null))
        }
        return tokens
    }

    fun fail(message: String): Token {
        val error = chars.croak(message)
        if (throwOnError) {
            throw error
        } else {
            return Token(TokenType.ERROR, error.message)
        }
    }
}