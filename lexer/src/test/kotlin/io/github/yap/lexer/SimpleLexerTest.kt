package io.github.yap.lexer

import io.github.subjekt.Subjekt
import io.github.yap.lexer.utils.LexerTokenTest
import org.junit.jupiter.api.Test

class SimpleLexerTest {

    @Test
    fun test() {
        val subjektSourceYaml = this::class.java.getResource("/testCases/simple.yaml")!!.readText()
        val subjekt = Subjekt.fromYaml(subjektSourceYaml)
            .customFunctions(LexerTokenTest.subjektFunctions)

        LexerTokenTest(setOf(TokenType.WHITESPACE, TokenType.EOF)).runFromSubjekt(subjekt)
    }
}