package io.github.yap.lexer

enum class TokenType(val value: String?, val isKeyword: Boolean) {
    IDENTIFIER(null, false),
    INTEGER(null, false),
    FLOAT(null, false),
    STRING(null, false),
    PLUS("+", false),
    MINUS("-", false),
    TIMES("*", false),
    DIVIDE("/", false),
    LPAREN("(", false),
    RPAREN(")", false),
    LET("let", true),
    ASSIGN("=", false),
    COMMA(",", false),
    COMMENT_START("/*", false),
    COMMENT_END("*/", false),
    LINE_COMMENT_START("//", false),
    WHITESPACE(null, false),
    END_LINE("\n", false),
    ERROR(null, false),
    EOF(null, false);

    companion object {
        internal fun isKeyword(text: String): Boolean =
            entries.any { it.isKeyword && it.value == text }

        internal fun Char.isIdStart(): Boolean =
            isLetter() || this == '_'

        internal fun Char.isId(): Boolean =
            isIdStart() || isDigit() || "-><=?!".contains(this)

        internal fun Char.isOpChar(): Boolean =
            "+-*/".contains(this)

        internal fun Char.isPunc(): Boolean =
            "(),=".contains(this)

        internal fun Char.isWhitespace(): Boolean =
            " \t\n".contains(this)
    }
}
