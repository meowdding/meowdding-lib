package me.owdding.lib.rendering.text.serialization

import eu.pb4.placeholders.api.ParserContext
import eu.pb4.placeholders.api.parsers.TagParser
import eu.pb4.placeholders.api.parsers.tag.TagRegistry
import me.owdding.chroma.compat.placeholder.GradientNode
import me.owdding.chroma.compat.placeholder.PrideGradientNode
import me.owdding.chroma.gradient.PrideShader
import me.owdding.chroma.gradient.textShader
import me.owdding.chroma.gradient.util.GradientDirection
import me.owdding.chroma.gradient.util.GradientShader
import me.owdding.lib.MeowddingLib
import me.owdding.lib.utils.MeowddingLogger
import me.owdding.lib.utils.MeowddingLogger.Companion.featureLogger
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import java.util.*

//? if < 26.4
//import me.owdding.lib.rendering.text.builtin.GradientTextShader
import kotlin.collections.contentEquals

public object TagComponentSerialization : MeowddingLogger by MeowddingLib.featureLogger() {

    //~ if >= 26.4 'public' -> 'internal'
    internal val context: ParserContext = ParserContext.of()

    //~ if >= 26.4 'public' -> 'internal'
    internal val tagParser: TagParser by lazy {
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
            add(GradientNode.tag)

            PrideGradientNode.prideTags.forEach(::add)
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
                is GradientShader if PrideShader.entries.any {
                    it.getColors().toIntArray().contentEquals(shader.provider.getColors().toIntArray())
                } -> {
                    val gradient = PrideShader.entries.first { it.getColors().toIntArray().contentEquals(shader.provider.getColors().toIntArray()) }
                    list.add(
                        buildString {
                            append(gradient.name.lowercase())
                            shader.properties().takeUnless { it.isEmpty() }?.let(::append)
                        },
                    )
                }

                is GradientShader -> list.add(
                    buildString {
                        append("gradient")

                        shader.properties().takeUnless { it.isEmpty() }?.let(::append)

                        for (i in shader.provider.getColors()) {
                            append(" #").append(i.toHexString().dropWhile { char -> char == '0' }.takeUnless { it.isEmpty() } ?: "0")
                        }
                    },
                )

                is PrideShader -> list.add(shader.name.lowercase())
            }
        }
        //? if < 26.4 {
        /*else if (this.`meowddinglib$getTextShader`() != null) {
            when (val shader = this.`meowddinglib$getTextShader`()) {
                is GradientTextShader if PrideShader.entries.any {
                    it.getColors().toIntArray().contentEquals(shader.gradientProvider.getColors().toIntArray())
                } -> {
                    val gradient = PrideShader.entries.first { it.getColors().toIntArray().contentEquals(shader.gradientProvider.getColors().toIntArray()) }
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

                        for (i in shader.gradientProvider.getColors()) {
                            append(" #").append(i.toHexString().dropWhile { char -> char == '0' }.takeUnless { it.isEmpty() } ?: "0")
                        }
                    },
                )

                is me.owdding.lib.rendering.text.PrideShader -> list.add(shader.name.lowercase())
            }
        }*///?}

        if (isBold) list.add("bold")
        if (isItalic) list.add("italic")
        if (isObfuscated) list.add("obfuscated")
        if (isUnderlined) list.add("underlined")
        if (isStrikethrough) list.add("strikethrough")

        return list
    }

    public fun GradientShader.properties(): String = buildString {
        if (direction != GradientDirection.RIGHT) {
            append(" dir:").append(direction.name.lowercase())
        }
        if (speed != 1f) {
            append(" speed:").append(speed.toString().removeSuffix(".0"))
        }
    }

    //? if < 26.4 {
    /*public fun GradientTextShader.serializeProperties(): String = buildString {
        if (gradientDirection != me.owdding.lib.utils.GradientDirection.RIGHT) {
            append(" dir:").append(direction.name.lowercase())
        }
        if (speed != 1f) {
            append(" speed:").append(speed.toString().removeSuffix(".0"))
        }
    }
    *///? }

    public fun deserialize(text: String): Component = tagParser.parseComponent(text, context)

}
