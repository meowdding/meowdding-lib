package me.owdding.lib.overlays

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import tech.thatgravyboat.skyblockapi.platform.drawString
import tech.thatgravyboat.skyblockapi.utils.text.TextProperties.width

public open class TextOverlay(
    override val modId: String,
    override val name: Component,
    override val position: Position,
    private val isEnabled: () -> Boolean,
    private val text: () -> Component,
) : Overlay {

    override val bounds: Pair<Int, Int> get() = text().width to 10
    override val enabled: Boolean get() = this.isEnabled()

    //~ if >= 26.4 ', mouseX: Int, mouseY: Int)' -> ')'
    override fun extract(graphics: GuiGraphicsExtractor) {
        graphics.drawString(text(), 0, 1, shadow = true)
    }
}
