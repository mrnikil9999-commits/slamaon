package dev.slamaon.menu;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.GuiSkinRenderer;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.gui.pip.GuiSkinRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

/** Separate render target: the native skin renderer supports one live surface per state type. */
public final class PlayIconRenderer extends PictureInPictureRenderer<PlayIconRenderer.State> {
    public record State(GuiSkinRenderState skin) implements PictureInPictureRenderState {
        public int x0(){return skin.x0();} public int y0(){return skin.y0();}
        public int x1(){return skin.x1();} public int y1(){return skin.y1();}
        public float scale(){return skin.scale();}
        public ScreenRectangle scissorArea(){return skin.scissorArea();}
        public ScreenRectangle bounds(){return skin.bounds();}
    }
    private static final class Painter extends GuiSkinRenderer {
        void paint(GuiSkinRenderState state,PoseStack pose,SubmitNodeCollector collector){super.renderToTexture(state,pose,collector);}
    }
    private final Painter painter=new Painter();
    @Override public Class<State> getRenderStateClass(){return State.class;}
    @Override protected void renderToTexture(State state,PoseStack pose,SubmitNodeCollector collector){painter.paint(state.skin(),pose,collector);}
    @Override protected String getTextureLabel(){return "MenuSalamoN play icon";}
    @Override public void close(){super.close();painter.close();}
}
