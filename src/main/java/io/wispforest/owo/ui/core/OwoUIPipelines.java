package io.wispforest.owo.ui.core;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.UniformType;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class OwoUIPipelines {

    public static final RenderPipeline.Snippet GUI_SNIPPET = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withVertexShader("core/gui")
        .withFragmentShader("core/gui")
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
        .buildSnippet();

    public static final RenderPipeline.Snippet GUI_TEXTURED_SNIPPET = RenderPipeline.builder(GUI_SNIPPET)
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withVertexShader("core/position_tex_color")
        .withFragmentShader("core/position_tex_color")
        .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
        .buildSnippet();

    private OwoUIPipelines() {}

    public static final RenderPipeline.Snippet HSV_SNIPPET = RenderPipeline.builder(GUI_SNIPPET)
        .withVertexShader(Identifier.withDefaultNamespace("core/gui"))
        .withFragmentShader(Identifier.fromNamespaceAndPath("owo", "core/spectrum"))
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
        .buildSnippet();

    public static final GuiPipeline GUI_HSV = GuiPipeline.of(() -> RenderPipeline.builder(HSV_SNIPPET)
        .withLocation(Identifier.fromNamespaceAndPath("owo", "pipeline/gui_hsv"))
        .build());

    public static final GuiPipeline GUI_BLUR = GuiPipeline.of(() -> RenderPipeline.builder(GUI_SNIPPET)
        .withLocation(Identifier.fromNamespaceAndPath("owo", "pipeline/gui_blur"))
        .withVertexBinding(0, DefaultVertexFormat.POSITION)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withVertexShader(Identifier.fromNamespaceAndPath("owo", "core/blur"))
        .withFragmentShader(Identifier.fromNamespaceAndPath("owo", "core/blur"))
        .withBindGroupLayout(BindGroupLayout.builder()
            .withUniform("InputSampler", UniformType.COMBINED_IMAGE_SAMPLER)
            .withUniform("BlurSettings", UniformType.UNIFORM_BUFFER)
            .build())
        .build());

    public static final GuiPipeline GUI_TRIANGLE_FAN = GuiPipeline.of(() -> RenderPipeline.builder(GUI_SNIPPET)
        .withLocation(Identifier.fromNamespaceAndPath("owo", "pipeline/gui_triangle_fan"))
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
        .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_FAN)
        .build());

    public static final GuiPipeline GUI_TRIANGLE_STRIP = GuiPipeline.of(() -> RenderPipeline.builder(GUI_SNIPPET)
        .withLocation(Identifier.fromNamespaceAndPath("owo", "pipeline/gui_triangle_strip"))
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
        .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
        .build());

    public static final GuiPipeline GUI_TEXTURED_NO_BLEND = GuiPipeline.of(() -> RenderPipeline.builder(GUI_TEXTURED_SNIPPET)
        .withLocation(Identifier.fromNamespaceAndPath("owo", "pipeline/gui_textured"))
        .withColorTargetState(ColorTargetState.DEFAULT)
        .build());
}
