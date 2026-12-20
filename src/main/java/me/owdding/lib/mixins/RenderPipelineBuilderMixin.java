package me.owdding.lib.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import me.owdding.lib.accessor.RenderPipelineBuilderAccessor;
import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.resources.Identifier;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import java.util.Optional;

@Mixin(RenderPipeline.Builder.class)
public class RenderPipelineBuilderMixin implements RenderPipelineBuilderAccessor {

    @Unique
    private Identifier meowddingchroma$identifier;

    @Shadow
    private Optional<ShaderDefines.Builder> definesBuilder;

    @Override
    public void meowddinglib$overrideLocation(Identifier identifier) {
        this.meowddingchroma$identifier = identifier;
    }

    @Override
    public void meowddinglib$define(String name, String value) {
        if (this.definesBuilder.isEmpty()) {
            this.definesBuilder = Optional.of(ShaderDefines.builder());
        }
        this.definesBuilder.get().define(name, value);
    }

    @WrapOperation(
        method = "build",
        at = @At(value = "FIELD", target = "Lcom/mojang/blaze3d/pipeline/RenderPipeline$Builder;location:Ljava/util/Optional;", opcode = Opcodes.GETFIELD)
    )
    public Optional<Identifier> build(RenderPipeline.Builder instance, Operation<Optional<Identifier>> original) {
        return meowddingchroma$identifier != null ? Optional.of(meowddingchroma$identifier) : original.call(instance);
    }
}
