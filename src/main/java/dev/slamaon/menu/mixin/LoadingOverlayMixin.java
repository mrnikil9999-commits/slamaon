package dev.slamaon.menu.mixin;

import dev.slamaon.menu.MenuArt;
import dev.slamaon.menu.SakuraScene;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow @Final private ReloadInstance reload;
    @Shadow @Final private boolean fadeIn;
    @Shadow private float currentProgress;
    @Shadow private long fadeOutStart;
    @Shadow private long fadeInStart;
    @Unique private final SakuraScene slamaon$scene = new SakuraScene();
    @Inject(method="registerTextures",at=@At("TAIL"))
    private static void slamaon$register(TextureManager manager,CallbackInfo ci) { MenuArt.registerEarlyTextures(manager); }
    @Inject(method="extractRenderState",at=@At("HEAD"),cancellable=true)
    private void slamaon$draw(GuiGraphicsExtractor g,int mx,int my,float delta,CallbackInfo ci) {
        // Vanilla tick still owns reload completion, exception checks and the completion callback.
        ci.cancel();
        long now=Util.getMillis();
        if(fadeIn && fadeInStart<0) fadeInStart=now;
        float out=fadeOutStart<0?-1:(now-fadeOutStart)/1000f;
        if(out>=2) { minecraft.gui.setOverlay(null);return; }
        float opacity=out>=1?1-Math.clamp(out-1,0,1):fadeIn?Math.clamp((now-fadeInStart)/500f,0,1):1;
        if(opacity<1 && minecraft.gui.screen()!=null) minecraft.gui.screen().extractRenderStateWithTooltipAndSubtitles(g,mx,my,delta);
        g.nextStratum();
        int w=g.guiWidth(),h=g.guiHeight();
        slamaon$scene.draw(g,w,h,w/2,h/2,true,opacity);
        g.fill(0,0,w,h,MenuArt.fade(0x7009121c,opacity));
        int lw=Math.min(260,w-50),lh=lw/4;
        MenuArt.image(g,MenuArt.LOADING,(w-lw)/2,h/2-lh,lw,lh,opacity);
        int bw=Math.min(220,w-60),x=(w-bw)/2,y=h/2+25;
        g.fill(x,y,x+bw,y+10,MenuArt.fade(0xee0a1e2b,opacity));
        g.outline(x,y,bw,10,MenuArt.fade(0xff8bb7bc,opacity));
        currentProgress=Math.clamp(currentProgress*.95f+reload.getActualProgress()*.05f,0,1);
        float p=reload.isDone()?1:currentProgress;
        int fill=Math.clamp((int)((bw-6)*p),0,bw-6);
        if(fill>0) g.fillGradient(x+3,y+3,x+3+fill,y+7,MenuArt.fade(0xffbdf28b,opacity),MenuArt.fade(0xff5da934,opacity));
        int tick=(int)((MenuArt.time()*.5%1)*(bw-10));
        g.fill(x+4+tick,y+14,x+7+tick,y+16,MenuArt.fade(0xffd4f9b9,opacity));
        // No font calls: fonts may not yet exist during the first resource load.
    }
}
