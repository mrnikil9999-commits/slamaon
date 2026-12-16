package dev.slamaon.menu.mixin;

import dev.slamaon.menu.PlayIconRenderer;
import dev.slamaon.menu.WardrobePreviewRenderer;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import java.util.ArrayList;
import java.util.List;

@Mixin(GuiRenderer.class)
public abstract class PlayIconRendererMixin {
    @ModifyVariable(method="<init>",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private static List<PictureInPictureRenderer<?>> menusalamon$registerIcon(List<PictureInPictureRenderer<?>> renderers){
        var all=new ArrayList<>(renderers);all.add(new PlayIconRenderer());all.add(new WardrobePreviewRenderer());return all;
    }
}
