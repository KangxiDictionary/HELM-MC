package dev.helm.render;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public final class RouteRenderTypes {

    private static boolean installed;
    private static RenderType withDepth;
    private static RenderType noDepth;

    private RouteRenderTypes() {
    }

    public static void install() {
        if (installed) {
            return;
        }
        installed = true;
        withDepth = RenderTypes.LINES_TRANSLUCENT;
        noDepth = alwaysVisible();
    }

    public static RenderType forPath(boolean ignoreDepth) {
        install();
        return ignoreDepth ? noDepth : withDepth;
    }

    private static RenderType alwaysVisible() {
        RenderPipeline pipeline = RenderPipelines.register(
                RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
                        .withLocation("pipeline/helm_lines_always")
                        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                        .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                        .build());
        return RenderType.create("helm_lines_always", RenderSetup.builder(pipeline)
                .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                .createRenderSetup());
    }
}
