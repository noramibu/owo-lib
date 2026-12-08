package io.wispforest.owo.braid.core;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import io.wispforest.owo.Owo;
import io.wispforest.owo.ui.core.OwoUIPipelines;
import net.minecraft.client.gui.GuiPipeline;

public class BraidRenderPipelines {
    public static final GuiPipeline TEXTURED_DEFAULT = GuiPipeline.of(() -> RenderPipeline.builder(OwoUIPipelines.GUI_TEXTURED_SNIPPET)
        .withLocation(Owo.id("pipeline/braid_textured_default"))
        .build());

    public static final GuiPipeline TEXTURED_NEAREST = GuiPipeline.of(() -> RenderPipeline.builder(OwoUIPipelines.GUI_TEXTURED_SNIPPET)
        .withLocation(Owo.id("pipeline/braid_textured_nearest"))
        .build());

    public static final GuiPipeline TEXTURED_BILINEAR = GuiPipeline.of(() -> RenderPipeline.builder(OwoUIPipelines.GUI_TEXTURED_SNIPPET)
        .withLocation(Owo.id("pipeline/braid_textured_bilinear"))
        .build());
}
