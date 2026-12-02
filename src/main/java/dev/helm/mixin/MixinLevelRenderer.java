package dev.helm.mixin;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.helm.outline.Silhouettes;
import dev.helm.render.RouteOverlay;

@Mixin(LevelRenderer.class)
public abstract class MixinLevelRenderer {

    @Inject(method = "submitFeatures", at = @At("TAIL"))
    private void helmSubmitFeatures(LevelRenderState levelRenderState,
                                    SubmitNodeCollector submitNodeCollector,
                                    boolean renderOutline, CallbackInfo callback) {
        Silhouettes.draw(levelRenderState, submitNodeCollector);
        RouteOverlay.submit(levelRenderState, submitNodeCollector);
    }
}
