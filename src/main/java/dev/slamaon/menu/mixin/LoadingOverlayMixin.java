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
    @Shadow private float currentProgress;
    @Shadow private long fadeOutStart;
    @Unique private final SakuraScene slamaon$scene = new SakuraScene();

    @Inject(method="registerTextures", at=@At("TAIL"))
    private static void slamaon$register(TextureManager manager, CallbackInfo ci) {
        MenuArt.registerEarlyTextures(manager);
    }

    @Inject(method="extractRenderState", at=@At("RETURN"))
    private void slamaon$draw(GuiGraphicsExtractor g, int mx, int my, float delta, CallbackInfo ci) {
        // Vanilla owns the loading screen until resources have been applied and the GPU views exist.
        if (!reload.isDone() || fadeOutStart < 0 ||
            !MenuArt.textureReady(MenuArt.LOGO) || !MenuArt.textureReady(MenuArt.WINTER_TRIM) ||
            !MenuArt.textureReady(MenuArt.BACKGROUND)) return;

        float opacity = 1 - Math.clamp((Util.getMillis() - fadeOutStart - 1000) / 1000f, 0, 1);
        if (opacity <= 0) return;
        g.nextStratum();
        int w = g.guiWidth(), h = g.guiHeight();
        g.fill(0, 0, w, h, MenuArt.fade(0xff09121c, opacity));
        slamaon$scene.draw(g, w, h, w / 2, h / 2, true, opacity);
        g.fill(0, 0, w, h, MenuArt.fade(0x7009121c, opacity));
        MenuArt.logo(g, w / 2, h / 2 - 35, Math.min(260, w - 50), opacity);
        int bw = Math.min(220, w - 60);
        if (bw <= 6) return;
        int x = (w - bw) / 2, y = h / 2 + 25;
        g.fill(x, y, x + bw, y + 10, MenuArt.fade(0xee0a1e2b, opacity));
        g.outline(x, y, bw, 10, MenuArt.fade(0xff8bb7bc, opacity));
        int progress = Math.round((bw - 6) * Math.clamp(currentProgress, 0, 1));
        if (progress > 0) {
            g.fillGradient(x + 3, y + 3, x + 3 + progress, y + 7, MenuArt.fade(0xffbdf28b, opacity),
                MenuArt.fade(0xff5da934, opacity));
        }
    }
}
