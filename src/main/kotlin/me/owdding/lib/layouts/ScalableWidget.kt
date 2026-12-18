//~gui_extraction
package me.owdding.lib.layouts

import earth.terrarium.olympus.client.components.base.BaseParentWidget
import me.owdding.lib.extensions.floor
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.navigation.ScreenDirection
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.input.*
import tech.thatgravyboat.skyblockapi.utils.extentions.scaled
import java.util.Deque
import java.util.LinkedList
import kotlin.properties.Delegates.observable

//? if >= 26.4
import tech.thatgravyboat.skyblockapi.utils.extentions.withMousePos
//? if < 26.4
//import net.minecraft.client.gui.narration.NarratableEntry

public class ScalableWidget(public val original: AbstractWidget) : BaseParentWidget(original.width, original.height), Scalable {

    public constructor(original: LayoutElement) : this(original.asWidget())

    private var scale by observable(1.0) { _, _, scale ->
        super.width = (original.width * scale).floor()
        super.height = (original.height * scale).floor()
    }

    init {
        x = original.x
        y = original.y
        width = original.width
        height = original.height
        message = original.message
    }

    override fun setPosition(p0: Int, p1: Int) {
        super.setPosition(p0, p1)
        original.x = (this@ScalableWidget.x / scale).floor()
        original.y = (this@ScalableWidget.y / scale).floor()
    }

    override fun setX(p0: Int) {
        super.setX(p0)
        original.x = (this@ScalableWidget.x / scale).floor()
    }

    override fun setY(p0: Int) {
        super.setY(p0)
        original.y = (this@ScalableWidget.y / scale).floor()
    }

    override fun getWidth(): Int {
        updateWidthHeight()
        return super.getWidth()
    }

    override fun getHeight(): Int {
        updateWidthHeight()
        return super.getHeight()
    }

    private fun updateWidthHeight() {
        width = (original.width * scale).floor()
        height = (original.height * scale).floor()
    }

    override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor) {
        this@ScalableWidget.updateWidthHeight()

        val currentTooltip = original.tooltip.get()
        val currentTooltipDelay = original.tooltip.delay
        this.setTooltip(currentTooltip)
        this.setTooltipDelay(currentTooltipDelay)

        original.setTooltip(null)

        graphics.scaled(scale, scale) {
            original.x = (this@ScalableWidget.x / scale).floor()
            original.y = (this@ScalableWidget.y / scale).floor()

            currentScale.addLast(scale)
            //? if >= 26.4 {
            graphics.withMousePos((graphics.mouseX() / scale).floor(), (graphics.mouseY() / scale).floor()) {
                original.extractRenderState(graphics)
            }
            //?} else
            //original.extractRenderState(graphics, (mouseX / scale).floor(), (mouseY / scale).floor(), partialTicks)
            currentScale.removeLast()
        }

        original.setTooltip(currentTooltip)
        original.setTooltipDelay(currentTooltipDelay)
    }

    override fun scale(scale: Double) {
        require(scale > 0) { "Scale must be greater than 0." }
        this.scale = scale
    }

    public fun <T> translated(originalMouseX: Double, originalMouseY: Double, consumer: (translatedMouseX: Double, translatedMouseY: Double) -> T): T {
        return consumer(originalMouseX / scale, originalMouseY / scale)
    }

    public fun <T> translated(event: MouseButtonEvent, consumer: (event: MouseButtonEvent) -> T): T {
        return consumer(MouseButtonEvent(event.x / scale, event.y / scale, event.buttonInfo))
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean = translated(event) {
        original.mouseClicked(it, doubleClick)
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean = translated(event) { original.mouseReleased(it) }

    override fun mouseDragged(event: MouseButtonEvent, deltaX: Double, deltaY: Double): Boolean = translated(event) {
        original.mouseDragged(it, deltaX / scale, deltaY / scale)
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean = translated(mouseX, mouseY) { x, y ->
        original.mouseScrolled(x, y, scrollX * scale, scrollY * scale)
    }

    override fun mouseMoved(mouseX: Double, mouseY: Double): Unit = translated(mouseX, mouseY) { x, y ->
        original.mouseMoved(x, y)
    }

    override fun isMouseOver(mouseX: Double, mouseY: Double): Boolean = translated(mouseX, mouseY) { x, y ->
        original.isMouseOver(x, y)
    }

    override fun keyPressed(event: KeyEvent): Boolean = original.keyPressed(event)
    override fun keyReleased(event: KeyEvent): Boolean = original.keyReleased(event)
    override fun charTyped(event: CharacterEvent): Boolean = original.charTyped(event)

    override fun getRectangle(): ScreenRectangle? {
        val original = original.rectangle ?: return null
        return ScreenRectangle(this.x, this.y, (original.width() * scale).floor(), (original.height() * scale).floor())
    }

    override fun getBorderForArrowNavigation(direction: ScreenDirection): ScreenRectangle? {
        val original = original.getBorderForArrowNavigation(direction) ?: return null
        return ScreenRectangle(this.x, this.y, (original.width() * scale).floor(), (original.height() * scale).floor())
    }

    override fun setFocused(focused: GuiEventListener?) {
        super.setFocused(focused)
        original.isFocused = focused == original || focused == this
    }

    override fun setFocused(focused: Boolean) {
        super.setFocused(focused)
        original.isFocused = focused
    }

    //? if < 26.4
    //override fun narrationPriority(): NarratableEntry.NarrationPriority? = original.narrationPriority()

    override fun updateWidgetNarration(narrationElementOutput: NarrationElementOutput) {
        original.updateNarration(narrationElementOutput)
    }

    public companion object {
        private val currentScale: Deque<Double> = LinkedList<Double>()
        public fun getCurrentScale(): Double = if (currentScale.isEmpty()) 1.0 else currentScale.reduce { first, second -> first * second }
    }
}
