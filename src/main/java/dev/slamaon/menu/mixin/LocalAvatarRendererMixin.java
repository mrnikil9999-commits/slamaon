package dev.slamaon.menu.mixin;

import dev.slamaon.menu.LocalAppearanceLayer;
import dev.slamaon.menu.HeldAppearance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class LocalAvatarRendererMixin<T extends Avatar & ClientAvatarEntity>
        extends LivingEntityRenderer<T, AvatarRenderState, PlayerModel> {
    protected LocalAvatarRendererMixin(EntityRendererProvider.Context context, PlayerModel model, float radius) {
        super(context, model, radius);
    }

    @Inject(method="<init>", at=@At("RETURN"))
    private void slamaon$addLayer(EntityRendererProvider.Context context, boolean slim, CallbackInfo ci) {
        addLayer(new LocalAppearanceLayer(this));
    }

    @Inject(method="extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at=@At("RETURN"))
    private void slamaon$markLocal(T avatar, AvatarRenderState state, float tick, CallbackInfo ci) {
        var player = Minecraft.getInstance().player;
        var appearance = (LocalAppearanceLayer.LocalState) (Object) state;
        if (player == null || avatar != player) {
            appearance.slamaon$setLocal(false, null, null);
            return;
        }
        boolean leftMain = player.getMainArm() == net.minecraft.world.entity.HumanoidArm.LEFT;
        var main = HeldAppearance.resolve(player.getMainHandItem());
        var off = HeldAppearance.resolve(player.getOffhandItem());
        if (main != null && main.imported()) main=null;
        if (off != null && off.imported()) off=null;
        var left = leftMain ? main : off;
        var right = leftMain ? off : main;
        appearance.slamaon$setLocal(true, left, right);
        // Only clear the extracted visual, never mutate either inventory stack.
        if (left != null) state.leftHandItemState.clear();
        if (right != null) state.rightHandItemState.clear();
    }
}
