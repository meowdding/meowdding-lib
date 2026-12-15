package me.owdding.lib.rendering.text.serialization

import eu.pb4.placeholders.api.ParserContext
import eu.pb4.placeholders.api.parsers.TagParser
import eu.pb4.placeholders.api.parsers.tag.TagRegistry
import eu.pb4.placeholders.api.parsers.tag.TextTag
import me.owdding.lib.MeowddingLib
import me.owdding.lib.generated.EnumCodec
import me.owdding.lib.rendering.text.PrideShader
import me.owdding.lib.rendering.text.builtin.GradientTextShader
import me.owdding.lib.rendering.text.serialization.nodes.GradientNode
import me.owdding.lib.rendering.text.serialization.nodes.PrideGradientNode
import me.owdding.lib.rendering.text.textShader
import me.owdding.lib.utils.GradientDirection
import me.owdding.lib.utils.MeowddingLogger
import me.owdding.lib.utils.MeowddingLogger.Companion.featureLogger
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.TextColor
import java.util.*
import kotlin.jvm.optionals.getOrNull

// TODO: idfk what to do with this
public object TagComponentSerialization : MeowddingLogger by MeowddingLib.featureLogger() {

    //~ if >= 26.4 'public' -> 'internal'
    public val context: ParserContext = ParserContext.of()

    //~ if >= 26.4 'public' -> 'internal'
    public val tagParser: TagParser by lazy {
        val default = TagRegistry.DEFAULT
        val copies = listOf(
            listOf(
                "bold",
                "italic",
                "obfuscated",
                "underlined",
                "strikethrough",
                "color",
                "player",
                "atlas",
                "font",
            ),

            ChatFormatting.entries.filter { it <= ChatFormatting.WHITE }.map {
                it.name.lowercase()
            },
        ).flatten()
        val tagRegistry = TagRegistry.builder().apply {
            copies.forEach {
                val tag = default.getTag(it)
                if (tag == null) {
                    warn("Unable to get tag $it from default registry")
                    return@forEach
                }
                this.add(tag)
            }
            add(
                TextTag.enclosing("gradient", "gradient") { node, data, _ ->
                    val colors = mutableListOf<TextColor>()
                    val direction = data.get(
                        "dir",
                        EnumCodec.forKCodec(GradientDirection.entries.toTypedArray()),
                    ).resultOrPartial().getOrNull() ?: GradientDirection.RIGHT
                    val speed = data.get("speed", "1").toFloatOrNull() ?: 1f

                    while (true) {
                        val current = data.getNext("0") ?: break
                        val color = TextColor.parseColor(current).result().getOrNull() ?: continue
                        colors.add(color)
                    }

                    val colorList = colors.map { it.value }.toList()
                    GradientNode(node, direction, speed) { colorList }
                },
            )

            PrideShader.entries.forEach {
                add(
                    TextTag.enclosing(it.name.lowercase(), "gradient") { node, data, _ ->
                        val direction = data.get(
                            "dir",
                            EnumCodec.forKCodec(GradientDirection.entries.toTypedArray()),
                        ).resultOrPartial().getOrNull() ?: GradientDirection.RIGHT
                        val speed = data.get("speed", "1").toFloatOrNull() ?: 1f
                        PrideGradientNode(node, it, direction, speed)
                    },
                )
            }
        }.build()
        TagParser.createQuickText(tagRegistry)
    }

    public fun serialize(component: Component): String {
        val builder = StringBuilder()
        val styleStack = LinkedList<Style>()
        val openTags = LinkedList<Array<String>>()

        fun peek() = styleStack.peek() ?: Style.EMPTY
        fun pop() = if (styleStack.isNotEmpty()) styleStack.pop() else Style.EMPTY
        fun push(style: Style) = styleStack.push(style)

        fun popTags() = if (openTags.isNotEmpty()) openTags.pop() else emptyArray<String>()
        fun pushTags(vararg tags: String) = openTags.push(tags.toList().toTypedArray())
        fun applyCloseTags(tags: Iterable<String>) =
            tags.reversed().map { it.substringBefore(" ") }.forEach { builder.append("</$it>") }

        component.visualOrderText.accept { _, style, codepoint ->
            run {
                if (peek() == style) {
                    return@run
                }

                pop()
                val poppedTags = popTags().toList()
                if (peek() == style) {
                    applyCloseTags(poppedTags)
                    return@run
                } else {
                    val tags = style.toTags()
                    val duplicates = poppedTags.filter(tags::contains)
                    applyCloseTags(poppedTags.filterNot(duplicates::contains))
                    tags.filterNot(duplicates::contains).forEach { tag -> builder.append("<$tag>") }
                    pushTags(*tags.toTypedArray())
                    push(style)
                }
            }
            val chars = Character.toChars(codepoint)
            builder.append(chars.concatToString())

            true
        }
        applyCloseTags(openTags.flatMap { it.toList() }.distinct())

        return builder.toString()
    }

    private fun Style.toTags(): List<String> {
        val list = mutableListOf<String>()

        if (color != null) {
            val color = color!!.serialize()
            if (color.startsWith("#")) {
                list.add("color $color")
            } else {
                list.add(color)
            }
        }
        if (this.textShader() != null) {
            when (val shader = this.textShader()) {
                is GradientTextShader if PrideShader.entries.any {
                    it.getColors().toIntArray().contentEquals(shader.gradient.getColors().toIntArray())
                } -> {
                    val gradient = PrideShader.entries.first { it.getColors().toIntArray().contentEquals(shader.gradient.getColors().toIntArray()) }
                    list.add(
                        buildString {
                            append(gradient.name.lowercase())
                            shader.serializeProperties().takeUnless { it.isEmpty() }?.let(::append)
                        },
                    )
                }

                is GradientTextShader -> list.add(
                    buildString {
                        append("gradient")

                        shader.serializeProperties().takeUnless { it.isEmpty() }?.let(::append)

                        for (i in shader.gradient.getColors()) {
                            append(" #").append(i.toHexString().dropWhile { char -> char == '0' }.takeUnless { it.isEmpty() } ?: "0")
                        }
                    },
                )

                is PrideShader -> list.add(shader.name.lowercase())
            }
        }

        if (isBold) list.add("bold")
        if (isItalic) list.add("italic")
        if (isObfuscated) list.add("obfuscated")
        if (isUnderlined) list.add("underlined")
        if (isStrikethrough) list.add("strikethrough")

        return list
    }

    public fun GradientTextShader.serializeProperties(): String = buildString {
        if (gradientDirection != GradientDirection.RIGHT) {
            append(" dir:").append(gradientDirection.name.lowercase())
        }
        if (speed != 1f) {
            append(" speed:").append(speed.toString().removeSuffix(".0"))
        }
    }

    public fun deserialize(text: String): Component = tagParser.parseComponent(text, context)

}
