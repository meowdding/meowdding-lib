package me.owdding.lib.dev

import me.owdding.chroma.ChromaCodecs
import me.owdding.chroma.gradient.TextShaders
import me.owdding.chroma.gradient.textShader
import me.owdding.chroma.gradient.util.GradientShader
import me.owdding.ktmodules.Module
import me.owdding.lib.events.MeowddingLibRegisterCommandsEvent
import me.owdding.lib.utils.type.EnumArgumentType
import net.minecraft.ChatFormatting
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.helpers.McClient.clipboard
import tech.thatgravyboat.skyblockapi.utils.json.Json.toJsonOrThrow
import tech.thatgravyboat.skyblockapi.utils.json.Json.toPrettyString
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.Text.send

@Module
//~ if >= 26.4 'public' -> 'internal'
internal object TestCommands {

    @Subscription
    internal fun onCommand(event: MeowddingLibRegisterCommandsEvent) {
        event.register("dev test") {
            thenCallback("display") {
                McClient.setScreenAsync { DisplayTest }
            }
            then("enum enum", EnumArgumentType(ChatFormatting::class)) {
                callback {
                    val enum = getArgument("enum", ChatFormatting::class.java)
                    Text.of(enum.name).send()
                }
            }
            thenCallback("boop") {
                Text.of("Meow") {
                    this.textShader = GradientShader(listOf(0, 0xFF, 0xFF00, 0xFF0000, 0xFF00FF, 0))
                }.send()
            }
            thenCallback("shader_serialization") {
                Text.of("Click to copy") {
                    clipboard = GradientShader(listOf(1, 2, 3, 4, 5, 6, 7, 8)).toJsonOrThrow(ChromaCodecs.TEXT_SHADER_CODEC).toPrettyString()
                }.send()
            }
        }
    }

}
