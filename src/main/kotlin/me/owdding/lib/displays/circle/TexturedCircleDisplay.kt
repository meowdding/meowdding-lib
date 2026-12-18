package me.owdding.lib.displays.circle

import me.owdding.lib.displays.Display
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.resources.Identifier

//~ if >= 26.4 'public' -> 'internal'
internal class TexturedCircleDisplay(@JvmField internal val width: Int, @JvmField internal val height: Int, private val texture: Identifier) : Display {
    override fun getHeight(): Int = height
    override fun getWidth(): Int = width

    override fun extract(graphics: GuiGraphicsExtractor) {
        val bounds = ScreenRectangle(0, 0, width, height).transformMaxBounds(graphics.pose())

        graphics.guiRenderState.addPicturesInPictureState(
            TexturedCircleState(
                bounds,
                graphics.scissorStack.peek(),
                graphics.pose(),
                texture,
            ),
        )
    }
}

internal fun roundedTextureDisplay(width: Int, height: Int, texture: Identifier): Display = TexturedCircleDisplay(width, height, texture)
