package me.owdding.lib.compat

import me.owdding.lib.events.ItemListEvent
import me.owdding.lib.mixins.compat.rei.OverlaySearchFieldAccessor
import me.owdding.lib.utils.KnownMods
import me.shedaniel.math.Rectangle
import me.shedaniel.math.impl.PointHelper
import me.shedaniel.rei.api.client.REIRuntime
import me.shedaniel.rei.api.client.gui.screen.DisplayScreen
import me.shedaniel.rei.api.client.gui.widgets.Slot
import me.shedaniel.rei.api.client.plugins.REIClientPlugin
import me.shedaniel.rei.api.client.registry.screen.ExclusionZones
import me.shedaniel.rei.api.client.registry.screen.ScreenRegistry
import me.shedaniel.rei.api.common.entry.EntryStack
import net.minecraft.client.gui.components.events.ContainerEventHandler
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.KeyEvent
import net.minecraft.world.InteractionResult
import net.minecraft.world.item.ItemStack
import tech.thatgravyboat.skyblockapi.api.SkyBlockAPI
import tech.thatgravyboat.skyblockapi.api.events.screen.ScreenKeyPressedEvent
import tech.thatgravyboat.skyblockapi.helpers.McScreen
import kotlin.jvm.optionals.getOrNull

//~ if >= 26.4 'public' -> 'internal'
internal object REICompatability : REIClientPlugin {

    init {
        SkyBlockAPI.eventBus.register<ScreenKeyPressedEvent.Post> { event -> REIRuntimeCompatability.keyPressed(event) }
    }

    override fun registerExclusionZones(zones: ExclusionZones) {
        zones.register(Screen::class.java) { screen ->
            val areas = mutableListOf<Rectangle>()
            val excludedEvent = ItemListEvent.RegisterExcludedScreen(screen).apply { post(SkyBlockAPI.eventBus) }

            ItemListEvent.RegisterExclusionZones(screen) { x, y, width, height ->
                areas.add(Rectangle(x, y, width, height))
            }.post(SkyBlockAPI.eventBus)

            if (excludedEvent.isExcluded) listOf(Rectangle(0, 0, screen.width, screen.height)) else areas
        }
    }
}

public object REIRuntimeCompatability {
    public val installed: Boolean get() = KnownMods.REI.installed

    @Deprecated("Use ItemListRegisterExclusionZonesEvent for more compatability", ReplaceWith("me.owdding.lib.events.ItemListHoveredItemKeyPressEvent"))
    public fun getReiHoveredItemStack(): ItemStack? {
        if (!installed) return null
        return getHoveredItemStack()
    }

    public fun getCurrentSearchBar(): String? {
        if (!installed) return null
        return runCatching {
            REIRuntime.getInstance().searchTextField?.text
        }.getOrNull()
    }

    public fun isSearchBarHighlighting(): Boolean {
        if (!installed) return false
        return runCatching {
            val textField = REIRuntime.getInstance().searchTextField ?: return@runCatching false
            val accessor = (textField as? OverlaySearchFieldAccessor) ?: return@runCatching false
            accessor.`mlib$isHighlighting`()
        }.getOrDefault(false)
    }

    // Taken from REI, somehow if I try to change anything it just refuses to work
    private fun shouldReturn(screen: Screen?): Boolean {
        if (screen == null) return true
        for (decider in ScreenRegistry.getInstance().getDeciders(screen)) {
            val result = decider.shouldScreenBeOverlaid(screen)
            if (result != InteractionResult.PASS) {
                return result == InteractionResult.FAIL || REIRuntime.getInstance().previousScreen == null
            }
        }
        return true
    }

    internal fun keyPressed(event: ScreenKeyPressedEvent.Post) {
        ItemListEvent.HoveredItemKeyPress(
            event.screen,
            getHoveredItemStack(),
            //~ if >= 26.4 'event.modifiers)' -> 'event.modifiers, false)'
            KeyEvent(event.key, 0, event.modifiers, false),
        )
    }

    private fun getHoveredItemStack(): ItemStack? {
        return runCatching { getItemList() ?: getRecipe() ?: getRecipeFallback() }.getOrNull()?.takeUnless { it.isEmpty }
    }

    private fun getItemList(): ItemStack? {
        fun getStack(listener: GuiEventListener): ItemStack? = when (listener) {
            is Slot -> listener.currentEntry.cheatsAs().value
            !is ContainerEventHandler -> null
            else -> listener.getChildAt(PointHelper.getMouseFloatingX(), PointHelper.getMouseFloatingY()).orElse(null)?.let(::getStack)
        }

        val overlay = REIRuntime.getInstance().overlay.getOrNull() ?: return null
        if (shouldReturn(McScreen.self)) return null
        return getStack(overlay)
    }

    private fun getRecipe(): ItemStack? {
        return ScreenRegistry.getInstance().getFocusedStack(McScreen.self, PointHelper.ofMouse())?.toStack()
    }

    private fun getRecipeFallback(): ItemStack? {
        val screen = McScreen.self as? DisplayScreen ?: return null
        return screen.resultsToNotice.firstOrNull()?.toStack()
    }

    private fun EntryStack<*>.toStack(): ItemStack? = this.value as? ItemStack ?: this.cheatsAs().value
}
