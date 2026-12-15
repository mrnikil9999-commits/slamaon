package dev.slamaon.menu.mixin;

import dev.slamaon.menu.VideoBackground;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class MenuBackgroundMixin {
    @Shadow @Final protected Minecraft minecraft;
    @Shadow public abstract boolean isInGameUi();
    @Inject(method="extractBackground",at=@At("HEAD"),cancellable=true)
    private void menusalamon$videoMenu(GuiGraphicsExtractor g,int mx,int my,float delta,CallbackInfo ci){
        if(minecraft.level==null&&!isInGameUi()&&VideoBackground.isConfigured()){
            VideoBackground.draw(g,g.guiWidth(),g.guiHeight(),1);
            minecraft.gui.hud.extractDeferredSubtitles();ci.cancel();
        }
    }
}
