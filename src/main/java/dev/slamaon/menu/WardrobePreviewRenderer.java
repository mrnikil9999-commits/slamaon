package dev.slamaon.menu;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.slamaon.menu.mixin.GuiGraphicsStateAccessor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.GuiSkinRenderer;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.gui.pip.GuiSkinRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

import java.util.ArrayList;
import java.util.List;

public final class WardrobePreviewRenderer extends PictureInPictureRenderer<WardrobePreviewRenderer.State> {
    private static final ThreadLocal<List<GuiSkinRenderState>> CAPTURE = new ThreadLocal<>();

    public record State(List<GuiSkinRenderState> layers) implements PictureInPictureRenderState {
        private GuiSkinRenderState first() { return layers.getFirst(); }
        public int x0() { return first().x0(); }
        public int y0() { return first().y0(); }
        public int x1() { return first().x1(); }
        public int y1() { return first().y1(); }
        public float scale() { return first().scale(); }
        public ScreenRectangle scissorArea() { return first().scissorArea(); }
        public ScreenRectangle bounds() { return first().bounds(); }
    }

    public static boolean capture(GuiSkinRenderState state) {
        var capture = CAPTURE.get();
        if (capture == null) return false;
        capture.add(state);
        return true;
    }

    public static void draw(GuiGraphicsExtractor graphics, Runnable models) {
        List<GuiSkinRenderState> layers = new ArrayList<>();
        CAPTURE.set(layers);
        try {
            models.run();
        } finally {
            CAPTURE.remove();
        }
        if (!layers.isEmpty()) {
            ((GuiGraphicsStateAccessor) (Object) graphics).slamaon$renderState()
                .addPicturesInPictureState(new State(List.copyOf(layers)));
        }
    }

    private static final class Painter extends GuiSkinRenderer {
        void paint(GuiSkinRenderState state, PoseStack pose, SubmitNodeCollector collector) {
            super.renderToTexture(state, pose, collector);
        }
    }

    private final Painter painter = new Painter();
    @Override public Class<State> getRenderStateClass() { return State.class; }
    @Override protected String getTextureLabel() { return "MenuSalamoN wardrobe avatar"; }
    @Override protected void renderToTexture(State state, PoseStack pose, SubmitNodeCollector collector) {
        for (var layer : state.layers()) {
            pose.pushPose();
            try {
                painter.paint(layer, pose, collector);
            } finally {
                pose.popPose();
            }
        }
    }
    @Override public void close() {
        super.close();
        painter.close();
    }
}
