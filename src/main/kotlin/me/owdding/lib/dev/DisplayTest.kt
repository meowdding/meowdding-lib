//~gui_extraction
package me.owdding.lib.dev

import com.teamresourceful.resourcefulconfig.client.components.ModSprites
import earth.terrarium.olympus.client.components.Widgets
import earth.terrarium.olympus.client.utils.ListenableState
import earth.terrarium.olympus.client.utils.State
import me.owdding.chroma.gradient.GradientFill
import me.owdding.chroma.gradient.GradientFill.animatedGradient
import me.owdding.chroma.gradient.PrideShader
import me.owdding.chroma.gradient.TexturedGradient
import me.owdding.chroma.gradient.textShader
import me.owdding.chroma.gradient.util.GradientDirection
import me.owdding.chroma.gradient.util.GradientShader
import me.owdding.lib.MeowddingLib
import me.owdding.lib.builder.DisplayFactory
import me.owdding.lib.displays.Alignment
import me.owdding.lib.displays.Display
import me.owdding.lib.displays.Displays
import me.owdding.lib.displays.circle.roundedTextureDisplay
import me.owdding.lib.displays.withOutline
import me.owdding.lib.layouts.withPadding
import me.owdding.lib.rendering.text.serialization.TagComponentSerialization
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.player.RemotePlayer
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.network.chat.CommonComponents
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.helpers.McPlayer
import tech.thatgravyboat.skyblockapi.platform.drawString
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.Text.asComponent
import tech.thatgravyboat.skyblockapi.utils.text.TextBuilder.append
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.italic
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.strikethrough

//~ if >= 26.4 'public' -> 'internal'
internal object DisplayTest : Screen(CommonComponents.EMPTY) {

    public val state: ListenableState<String> = ListenableState("")
    public val mappedState: State<Display> = state.map({ Displays.text(TagComponentSerialization.deserialize(it)) }, { "" })

    public val entity: Display = Displays.entity(RemotePlayer(McClient.self.level!!, McPlayer.self!!.gameProfile), 50, 100, 100 / 3)

    override fun init() {
        addRenderableWidget(Widgets.textInput(state).withPosition(200, 300).withSize(100, 10))
        addRenderableWidget(Widgets.textInput(state).withSize(100, 10).withPadding(50).apply { setPosition(250, 300) })
        super.init()
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor) {
        super.extractRenderState(graphics)

        entity.extract(graphics, 300, 100)

        GradientDirection.entries.map {
            GradientShader(
                listOf(
                    0xFF55CDFC.toInt(),
                    0xFFF7A8B8.toInt(),
                    0xFFFFFFFF.toInt(),
                    0xFFF7A8B8.toInt(),
                    0xFF55CDFC.toInt(),
                ),
                it,
                4f,
            )
        }.forEachIndexed { index, shader ->
            val text = Text.of("Hello, ") {
                append("World") {
                    this.textShader = shader
                    this.italic = true
                }
                append(" and other World") {
                    this.textShader = shader
                    this.strikethrough = true
                }
                append("!")
            }
            repeat(4) {
                graphics.drawString(text, 10, 10 + 10 * it + 45 * index)
            }

        }

        mappedState.get().extract(graphics, 200, 310)

        DisplayFactory.vertical {
            val width = 200
            display(Displays.background(0x88FFFFFFu, Displays.empty(width, 5)))
            val meow = "meow meow so viel meow, mrrp mraow miau :3".asComponent()
            display(Displays.wrappedText(meow, width, textAlignment = Alignment.START).withOutline())
            display(Displays.wrappedText(meow, width, textAlignment = Alignment.CENTER).withOutline())
            display(Displays.wrappedText(meow, width, textAlignment = Alignment.END).withOutline())
        }.extract(graphics, 200, 200)

        graphics.animatedGradient(width / 2 + 30, 10, 20, 20, colors = PrideShader.TRANS)

        graphics.blitSprite(
            TexturedGradient.guiTexturedGradient(colors = PrideShader.TRANS, grayscale = false),
            ModSprites.EYE_DROPPER,
            width / 2,
            10,
            16,
            16,
            -1,
        )

        DisplayFactory.vertical {
            display(
                roundedTextureDisplay(
                    64,
                    64,
                    MeowddingLib.id("background"),
                ),
            )
            display(
                roundedTextureDisplay(
                    100,
                    100,
                    MeowddingLib.id("background"),
                ),
            )
        }.extract(graphics, 500, 200)
    }

    override fun isPauseScreen(): Boolean {
        return false
    }
}
