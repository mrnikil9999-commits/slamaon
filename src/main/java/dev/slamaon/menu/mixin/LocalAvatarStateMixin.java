package dev.slamaon.menu.mixin;

import dev.slamaon.menu.LocalAppearanceLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public abstract class LocalAvatarStateMixin implements LocalAppearanceLayer.LocalState {
    @Unique private boolean slamaon$local;

    @Unique private boolean slamaon$leftOccupied;
    @Unique private boolean slamaon$rightOccupied;

    @Override public void slamaon$setLocal(boolean local, boolean leftOccupied, boolean rightOccupied) {
        slamaon$local = local;
        slamaon$leftOccupied = leftOccupied;
        slamaon$rightOccupied = rightOccupied;
    }
    @Override public boolean slamaon$isLocal() { return slamaon$local; }
    @Override public boolean slamaon$handOccupied(boolean left) {
        return left ? slamaon$leftOccupied : slamaon$rightOccupied;
    }
}
