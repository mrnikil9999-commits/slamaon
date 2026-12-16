package dev.slamaon.gametest.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.slamaon.gametest.WardrobeGameTest;
import dev.slamaon.menu.CosmeticCatalog;
import dev.slamaon.menu.CosmeticModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CosmeticModel.class)
public abstract class AppearanceProbe {
    @Inject(method="submit", at=@At("RETURN"))
    private static void track(CosmeticCatalog.Cosmetic item, PoseStack pose, SubmitNodeCollector collector,
                              int light, int outline, CallbackInfo info) {
        WardrobeGameTest.recordRendered(item.slot());
    }
}
