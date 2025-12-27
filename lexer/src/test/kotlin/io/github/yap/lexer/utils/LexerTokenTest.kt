package io.github.yap.lexer.utils

import io.github.subjekt.Subjekt
import io.github.subjekt.core.SubjektFunction
import io.github.subjekt.core.value.Value.Companion.asStringValue
import io.github.yap.lexer.CharStream
import io.github.yap.lexer.Lexer
import io.github.yap.lexer.Token
import io.github.yap.lexer.TokenType
import io.kotest.matchers.shouldBe

class LexerTokenTest(val ignoreTokens: Set<TokenType> = emptySet()) {

    data class TestCase(
        val input: String,
        val expectedTokens: List<Token>
    )

    fun runFromSubjekt(subjekt: Subjekt) {
        subjekt.resolvedSuite!!.resolvedSubjects.flatMap { subject ->
            val input = subject.name!!.value.castToString().value
            splitIntoInputAndTokens(input)
        }.forEach {
            val chars = CharStream(it.input)
            val actualTokens = Lexer(chars, ignoreTokens).toTokenList()

            actualTokens shouldBe it.expectedTokens
        }
    }

    fun runFromFile(testCaseResourcePath: String, testCaseConsumer: (TestCase, List<Token>) -> Unit) {
        val testFileContent = this::class.java.getResource(testCaseResourcePath)!!.readText()
        // splits the test file content into multiple test cases, alternating between input and expected output
        // separated by empty lines
        val testCases = splitIntoInputAndTokens(testFileContent)

        testCases.forEach { testCase ->
            val chars = CharStream(testCase.input)
            val actualTokens = Lexer(chars, ignoreTokens).toTokenList()
            testCaseConsumer(testCase, actualTokens)
        }
    }

    private fun splitIntoInputAndTokens(testFileContent: String): List<TestCase> {
        val sections = testFileContent.split(Regex("\\n\\s*\\n")).map { it.trim() }.filter { it.isNotEmpty() }
        assert(sections.size % 2 == 0) { "Test file must contain pairs of input and expected output sections." }
        val testCases = sections.indices.step(2).map { i ->
            val input = sections[i]
            val expectedOutput = sections[i + 1]
            val expectedTokens = extractTokens(expectedOutput)
            TestCase(input, expectedTokens)
        }
        return testCases
    }

    private fun extractTokens(expectedOutput: String): List<Token> =
        expectedOutput.split(",", "\n").map { token ->
            val tokenType = TokenType.valueOf(
                token
                    .trim()
                    .substringBefore("(", token.trim())
                    .uppercase()
            )
            val tokenValue = token
                .trim()
                .substringAfter("(")
                .substringBefore(")", tokenType.value ?: "")
            Token(tokenType, tokenValue)
        }

    companion object {
        val subjektFunctions = listOf(
            SubjektFunction("getOpName") { args ->
                when(args[0].castToString().value) {
                    "+" -> "PLUS".asStringValue()
                    "-" -> "MINUS".asStringValue()
                    "*" -> "TIMES".asStringValue()
                    "/" -> "DIVIDE".asStringValue()
                    else -> "UNKNOWN_OP".asStringValue()
                }
            }
        )
    }
}