package dev.slamaon.menu.mixin;

import dev.slamaon.menu.MenuArt;
import dev.slamaon.menu.PlayIconRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.pip.GuiSkinRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(GuiGraphicsExtractor.class)
public abstract class PlayIconStateMixin {
    @ModifyArg(method="skin",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/state/gui/GuiRenderState;addPicturesInPictureState(Lnet/minecraft/client/renderer/state/gui/pip/PictureInPictureRenderState;)V"),index=0)
    private PictureInPictureRenderState menusalamon$ownSurface(PictureInPictureRenderState state){
        return state instanceof GuiSkinRenderState skin&&skin.texture().equals(MenuArt.WHITE)?new PlayIconRenderer.State(skin):state;
    }
}
