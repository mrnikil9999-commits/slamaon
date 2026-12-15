package dev.slamaon.menu.mixin;

import dev.slamaon.menu.VideoBackground;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftCloseMixin {
    @Inject(method="close",at=@At("HEAD"))
    private void menusalamon$closeVideo(CallbackInfo ci){VideoBackground.close();}
}
