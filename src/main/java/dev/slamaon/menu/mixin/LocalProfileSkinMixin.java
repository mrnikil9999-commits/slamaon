package dev.slamaon.menu.mixin;

import com.mojang.authlib.GameProfile;
import dev.slamaon.menu.LocalSkin;
import dev.slamaon.menu.SkinLookup;
import dev.slamaon.menu.SlamaonClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;
import java.util.function.Supplier;

@Mixin(SkinManager.class)
public abstract class LocalProfileSkinMixin {
    @Inject(method="createLookup", at=@At("RETURN"), cancellable=true)
    private void slamaon$localAppearance(GameProfile profile, boolean secure, CallbackInfoReturnable<Supplier<PlayerSkin>> cir) {
        Supplier<PlayerSkin> original = cir.getReturnValue();
        cir.setReturnValue(() -> {
            var client = Minecraft.getInstance();
            if (client == null || !profile.id().equals(client.getGameProfile().id())) return original.get();
            PlayerSkin local = LocalSkin.current();
            if (local != null) return local;
            String name = SlamaonClient.settings.skinName;
            if (SkinLookup.valid(name)) {
                var named = SkinLookup.load(name, false).getNow(Optional.empty());
                if (named.isPresent()) return named.get();
            }
            return original.get();
        });
    }
}
