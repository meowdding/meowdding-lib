package me.owdding.lib.overlays

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.platform.drawFilledBox
import tech.thatgravyboat.skyblockapi.utils.text.CommonText

public class EditOverlaysScreen(public val modId: String? = null, public val parent: Screen? = null) : Screen(CommonText.EMPTY) {

    override fun extractBackground(guiGraphics: GuiGraphicsExtractor, i: Int, j: Int, f: Float) {
        guiGraphics.drawFilledBox(0, 0, width, height, 0x40000000)
        guiGraphics.centeredText(font, "Edit Overlays", width / 2, height / 2, 0xFFFFFF)
    }

    override fun onClose() {
        val parent = this.parent ?: return super.onClose()
        McClient.setScreen(parent)
    }
}
