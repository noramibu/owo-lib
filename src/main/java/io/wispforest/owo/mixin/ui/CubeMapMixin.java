package io.wispforest.owo.mixin.ui;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import io.wispforest.owo.ui.renderstate.CubeMapElementRenderState;
import net.minecraft.client.renderer.CubeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;
import java.util.function.Supplier;

@Mixin(CubeMap.class)
public class CubeMapMixin {

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/commands/CommandEncoder;createRenderPass(Ljava/util/function/Supplier;Lcom/mojang/renderpearl/api/pipeline/RenderPassLayout;Lcom/mojang/renderpearl/api/textures/GpuTextureView;[Lcom/mojang/renderpearl/api/textures/GpuTextureView;)Lcom/mojang/renderpearl/api/commands/RenderPass;"))
    private RenderPass owo$redirectOutput(CommandEncoder encoder, Supplier<String> label, RenderPassLayout layout,
                                         GpuTextureView color, GpuTextureView[] attachments, Operation<RenderPass> original) {
        var output = CubeMapElementRenderState.outputOverride;
        return output == null
            ? original.call(encoder, label, layout, color, attachments)
            : encoder.createRenderPass(label, layout, output.color(), Optional.of(output.resetColor()));
    }
}
