package me.owdding.lib.layouts

import earth.terrarium.olympus.client.components.base.BaseParentWidget
import earth.terrarium.olympus.client.ui.UIIcons
import me.owdding.lib.MeowddingLib
import me.owdding.lib.builder.LayoutFactory
import me.owdding.lib.builder.MIDDLE
import me.owdding.lib.displays.Displays
import me.owdding.lib.displays.Displays.background
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.layouts.Layout
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.input.*
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import kotlin.math.max

public class ClickToExpandWidget(title: LayoutElement, body: LayoutElement, public val onClick: () -> Unit, public val bodyOffset: Int = 7) :
    BaseParentWidget() {
    public var allowBodyClick: Boolean = true

    public val title: AbstractWidget = LayoutFactory.horizontal(alignment = MIDDLE) {
        display(
            Displays.supplied {
                val chevron = if (expanded) UIIcons.CHEVRON_DOWN else MeowddingLib.id("chevron_right")
                background(chevron, Displays.empty(10, 10), TextColor.DARK_GRAY)
            },
        )
        spacer(2)
        widget(title)
    }.asWidget()
    public val body: AbstractWidget = body.asWidget()
    public var expanded: Boolean = false

    init {
        this.addRenderableWidget(this.title)
        this.addRenderableWidget(this.body)
    }

    override fun getWidth(): Int = if (expanded) max(body.width + bodyOffset, title.width) else title.width
    override fun getHeight(): Int = title.height + if (expanded) body.height else 0

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        if ((title.isMouseOver(event.x, event.y) || (allowBodyClick && body.isMouseOver(event.x, event.y))) && event.isLeft) {
            expanded = !expanded
            title.isFocused = expanded
            body.visible = expanded
            body.isFocused = expanded
            onClick()
            return true
        }

        return super.mouseClicked(event, doubleClick)
    }

    override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTicks: Float) {
        title.setPosition(this.x, this.y)
        title.extractRenderState(graphics, mouseX, mouseY, partialTicks)
        if (expanded) {
            body.setPosition(this.x + bodyOffset, this.y + title.height)
            body.extractRenderState(graphics, mouseX, mouseY, partialTicks)
        }

        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTicks)
    }
}
