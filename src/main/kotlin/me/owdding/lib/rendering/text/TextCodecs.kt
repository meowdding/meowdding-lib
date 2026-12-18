package me.owdding.lib.rendering.text

import com.mojang.serialization.MapCodec
import me.owdding.chroma.ChromaCodecEntrypoint
import me.owdding.chroma.gradient.TextShader
import me.owdding.lib.events.RegisterTextShaderEvent
import net.minecraft.resources.Identifier
import net.minecraft.util.ExtraCodecs
import tech.thatgravyboat.skyblockapi.api.SkyBlockAPI

public object TextCodecs : ChromaCodecEntrypoint {
    override fun registerTextShaderCodecs(idMapper: ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<out TextShader>>) {
        RegisterTextShaderEvent(
            //? if < 26.4
            //TextShaders.codecRegistry,
            idMapper::put,
        ).post(SkyBlockAPI.eventBus)
    }
}
