//~gui_extraction
package me.owdding.lib.displays

import earth.terrarium.olympus.client.components.base.BaseWidget
import earth.terrarium.olympus.client.components.base.renderer.WidgetRenderer
import earth.terrarium.olympus.client.components.base.renderer.WidgetRendererContext
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import tech.thatgravyboat.skyblockapi.platform.scale
import tech.thatgravyboat.skyblockapi.utils.extentions.translated

public class DisplayWidget(private val display: Display): BaseWidget() {
    private var renderer: WidgetRenderer<DisplayWidget?> = WidgetRenderer.empty()

    init {
        active = false
        width = display.getWidth()
        height = display.getHeight()
    }

    override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor) {
        display.extract(graphics, x, y)
        //~ if >= 26.4 'mouseX' -> 'graphics.mouseX()', 'mouseY' -> 'graphics.mouseY()', 'partialTicks' -> 'graphics.partialTicks()'
        renderer.render(graphics, WidgetRendererContext<DisplayWidget?>(this, graphics.mouseX(), graphics.mouseY()), graphics.partialTicks())
    }

    public fun withRenderer(renderer: WidgetRenderer<DisplayWidget?>): DisplayWidget {
        this.renderer = renderer
        return this
    }

    override fun withSize(width: Int, height: Int): DisplayWidget = super.withSize(width, height) as DisplayWidget

    public companion object {
        public fun <T : AbstractWidget> displayRenderer(display: Display): WidgetRenderer<T> = WidgetRenderer<T> { graphics, context, _ ->
            graphics.translated(context.x, context.y) {
                graphics.scale(context.width.toFloat() / display.getWidth().toFloat(), context.height.toFloat() / display.getHeight().toFloat())
                display.extract(graphics, 0, 0)
            }
        }
    }
}
