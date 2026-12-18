package me.owdding.lib.events

import com.mojang.serialization.MapCodec
import me.owdding.chroma.gradient.TextShader
import net.minecraft.resources.Identifier
import tech.thatgravyboat.skyblockapi.api.events.base.SkyBlockEvent

//? if < 26.4
//import me.owdding.lib.rendering.text.TextShader as OldShader

public data class RegisterTextShaderEvent(
    //? if < 26.4 {
    /*private val oldRegistry: MutableMap<Identifier, MapCodec<out OldShader>>,
    @IntroducedAt("4.3.11")*///?}
    private val newRegistry: (Identifier, MapCodec<out TextShader>) -> Unit = { _, _ -> },
) : SkyBlockEvent() {
    //? if < 26.4 {
    /*@Deprecated("Replaced with MeowddingChroma")
    public fun register(id: Identifier, codec: MapCodec<out OldShader>) {
        val previous = oldRegistry.put(id, codec)
        if (previous != null) {
            throw UnsupportedOperationException("Can't register text shader with id $id as it's already present!")
        }
    }

    @JvmName("registerNew")*///?}
    public fun register(id: Identifier, codec: MapCodec<out TextShader>) {
        newRegistry(id, codec)
    }
}
