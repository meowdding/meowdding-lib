//~gui_extraction
package me.owdding.lib.layouts

import earth.terrarium.olympus.client.components.base.BaseParentWidget
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget

public class ExpandingWidget(public val widget: AbstractWidget, public val margin: Int) :
    BaseParentWidget(widget.width + margin * 2, widget.height + margin * 2) {

    init {
        this.addRenderableWidget(widget)
    }

    override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor) {
        //~ if >= 26.4 'mouseX' -> 'graphics.mouseX()', 'mouseY' -> 'graphics.mouseY()'
        if (widget.isMouseOver(graphics.mouseX().toDouble(), graphics.mouseY().toDouble())) {
            widget.setPosition(this.x, this.y)
            widget.setSize(this.width, this.height)
        } else {
            widget.setPosition(this.x + margin, this.y + margin)
            widget.setSize(this.width - margin * 2, this.height - margin * 2)
        }
        super.extractWidgetRenderState(graphics)
    }
}
