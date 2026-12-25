package io.github.serpro69.kfaker.regex

import kotlin.random.Random

/** Validates the complete input before making any choices on the owner’s stream. */
internal class PortableRegex(private val random: Random) {
    fun generate(regex: Regex): String {
        require(regex.options.isEmpty()) { "Unsupported regex options: ${regex.options}" }
        return generate(regex.pattern)
    }

    fun generate(pattern: String): String {
        val root = RegexParser(pattern).parse()
        return buildString { appendNode(root) }
    }

    private fun StringBuilder.appendNode(node: RegexNode) {
        when (node) {
            is RegexNode.Text -> append(node.value)
            is RegexNode.Characters -> append(node.values[random.nextInt(node.values.length)])
            is RegexNode.Sequence -> node.children.forEach { appendNode(it) }
            is RegexNode.Alternative -> appendNode(node.branches[random.nextInt(node.branches.size)])
            is RegexNode.Repetition -> {
                val count = if (node.first == node.last) node.first else random.nextInt(node.first, node.last + 1)
                repeat(count) { appendNode(node.body) }
            }
        }
    }
}
