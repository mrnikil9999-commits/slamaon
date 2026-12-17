package dev.slamaon.menu.mixin;

import dev.slamaon.menu.LocalAppearanceLayer;
import dev.slamaon.menu.CosmeticCatalog.Cosmetic;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public abstract class LocalAvatarStateMixin implements LocalAppearanceLayer.LocalState {
    @Unique private boolean slamaon$local;

    @Unique private Cosmetic slamaon$left;
    @Unique private Cosmetic slamaon$right;

    @Override public void slamaon$setLocal(boolean local, Cosmetic left, Cosmetic right) {
        slamaon$local = local;
        slamaon$left = left;
        slamaon$right = right;
    }
    @Override public boolean slamaon$isLocal() { return slamaon$local; }
    @Override public Cosmetic slamaon$held(boolean left) {
        return left ? slamaon$left : slamaon$right;
    }
}
