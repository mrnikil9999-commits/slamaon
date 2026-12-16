package dev.slamaon.menu.mixin;

import dev.slamaon.menu.MenuArt;
import dev.slamaon.menu.PlayIconRenderer;
import dev.slamaon.menu.WardrobePreviewRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiSkinRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GuiGraphicsExtractor.class)
public abstract class PlayIconStateMixin {
    @Redirect(method="skin",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/state/gui/GuiRenderState;addPicturesInPictureState(Lnet/minecraft/client/renderer/state/gui/pip/PictureInPictureRenderState;)V"))
    private void slamaon$submitSkin(GuiRenderState target, PictureInPictureRenderState state) {
        if (state instanceof GuiSkinRenderState skin) {
            if (WardrobePreviewRenderer.capture(skin)) return;
            if (skin.texture().equals(MenuArt.PLAY_ICON)) state = new PlayIconRenderer.State(skin);
        }
        target.addPicturesInPictureState(state);
    }
}
