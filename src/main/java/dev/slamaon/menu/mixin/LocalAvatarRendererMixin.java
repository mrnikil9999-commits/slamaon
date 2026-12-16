package dev.slamaon.menu.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.slamaon.menu.CosmeticCatalog.Slot;
import dev.slamaon.menu.CosmeticModel;
import dev.slamaon.menu.LocalAppearanceLayer;
import dev.slamaon.menu.WardrobeOutfit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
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
            appearance.slamaon$setLocal(false, false, false);
            return;
        }
        boolean leftMain = player.getMainArm() == net.minecraft.world.entity.HumanoidArm.LEFT;
        boolean main = !player.getMainHandItem().isEmpty();
        boolean off = !player.getOffhandItem().isEmpty();
        appearance.slamaon$setLocal(true, leftMain ? main : off, leftMain ? off : main);
    }

    @Inject(method="renderHand", at=@At("RETURN"), require=0)
    private void slamaon$hand(PoseStack pose, SubmitNodeCollector collector, int light, Identifier skin,
                              ModelPart arm, boolean sleeve, CallbackInfo ci) {
        boolean left = arm == getModel().leftArm;
        var item = WardrobeOutfit.get(left ? Slot.TOOL : Slot.SWORD);
        var player = Minecraft.getInstance().player;
        if (item == null || player == null) return;
        boolean main = (player.getMainArm() == net.minecraft.world.entity.HumanoidArm.LEFT) == left;
        if (!(main ? player.getMainHandItem() : player.getOffhandItem()).isEmpty()) return;
        pose.pushPose();
        try {
            LocalAppearanceLayer.hand(pose, arm, left);
            CosmeticModel.submit(item, pose, collector, light, 0);
        } finally {
            pose.popPose();
        }
    }
}
