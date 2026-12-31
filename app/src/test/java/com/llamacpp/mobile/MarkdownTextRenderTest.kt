package com.llamacpp.mobile

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.llamacpp.mobile.ui.components.MarkdownText
import com.llamacpp.mobile.ui.components.StreamingMarkdownText
import com.llamacpp.mobile.ui.theme.LlamaChatTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MarkdownTextRenderTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rendersFinishedFencedYamlCodeBlockWithoutCrashing() {
        val content = "SearXNG is a metasearch engine.\n\n$yamlFence"

        composeRule.setContent {
            LlamaChatTheme {
                MarkdownText(content = content)
            }
        }
        waitForText("searxng/searxng:latest")

        composeRule.onNodeWithText("services:", substring = true).assertExists()
        composeRule.onNodeWithText("searxng/searxng:latest", substring = true).assertExists()
        assertHasHorizontalScroll()
    }

    @Test
    fun rendersClosedFenceInStreamingMarkdownWithoutCrashing() {
        val content = "$yamlFence\n\nDone."

        composeRule.setContent {
            LlamaChatTheme {
                StreamingMarkdownText(content = content)
            }
        }
        waitForText("Done.")

        composeRule.onNodeWithText("searxng/searxng:latest", substring = true).assertExists()
        composeRule.onNodeWithText("Done.", substring = true).assertExists()
    }

    @Test
    fun rendersIndentedCodeBlockWithoutCrashing() {
        val content = """
            Example configuration:

                val answer = 42
                println(answer)
        """.trimIndent()

        composeRule.setContent {
            LlamaChatTheme {
                MarkdownText(content = content)
            }
        }
        waitForText("val answer = 42")

        composeRule.onNodeWithText("val answer = 42", substring = true).assertExists()
        assertHasHorizontalScroll()
    }

    @Test
    fun streamingCodeFenceTailRemainsHorizontallyScrollableForLongLines() {
        val longLine = "very_long_streaming_line=" + "x".repeat(200)
        val content = "```yaml\n$longLine"

        composeRule.setContent {
            LlamaChatTheme {
                StreamingMarkdownText(content = content)
            }
        }
        waitForText("very_long_streaming_line")
        assertHasHorizontalScroll()
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(text, substring = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    private fun horizontalScrollNodes() = composeRule
        .onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange),
            useUnmergedTree = true,
        )
        .fetchSemanticsNodes()

    private fun assertHasHorizontalScroll() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            horizontalScrollNodes().isNotEmpty()
        }
        assertTrue(
            "Expected a horizontally scrollable code block",
            horizontalScrollNodes().isNotEmpty(),
        )
    }

    private companion object {
        val yamlFence = """
            ```yaml
            services:
              searxng:
                image: searxng/searxng:latest
                ports:
                  - "8080:8080"
            ```
        """.trimIndent()
    }
}
