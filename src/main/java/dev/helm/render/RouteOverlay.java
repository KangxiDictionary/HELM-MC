package dev.helm.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import dev.helm.navigate.NavigatorAgent;
import dev.helm.setting.PathSettings;
import dev.helm.setting.Settings;

public final class RouteOverlay {

    private RouteOverlay() {
    }

    public static void submit(LevelRenderState level, SubmitNodeCollector collector) {
        var agent = NavigatorAgent.instance();
        if (!agent.pilot().isWalking()) {
            return;
        }
        var route = agent.pilot().route();
        if (route == null) {
            return;
        }
        PathSettings settings = Settings.holder().path();
        CameraRenderState camera = level == null ? null : level.cameraRenderState;
        ViewOffset view = ViewOffset.of(camera);
        PoseStack pose = new PoseStack();
        int step = agent.pilot().stepIndex();
        if (settings.blocksToPlace()) {
            collector.submitCustomGeometry(pose,
                    RouteRenderTypes.forPath(settings.blocksIgnoreDepth()),
                    (entry, consumer) -> new RoutePainter(settings).paintBlocks(
                            new LineBatch(consumer, entry), route.blocksToPlace(),
                            LineColour.PLACE, view));
        }
        collector.submitCustomGeometry(pose,
                RouteRenderTypes.forPath(settings.pathIgnoreDepth()),
                (entry, consumer) -> new RoutePainter(settings).paint(
                        new LineBatch(consumer, entry), route, step, LineColour.PATH, view));
    }
}
