package dev.slamaon.menu.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.slamaon.menu.CosmeticCatalog.Slot;
import dev.slamaon.menu.CosmeticModel;
import dev.slamaon.menu.WardrobeOutfit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonCosmeticMixin {
    @Redirect(method="submitArmWithItem", at=@At(value="INVOKE",
        target="Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    private void slamaon$submitHeldAppearance(ItemStackRenderState original, PoseStack pose, SubmitNodeCollector collector,
                                              int light, int overlay, int outline, PlayerRenderState playerState,
                                              FirstPersonHandsAndItemsRenderState hands, float tick, float pitch,
                                              InteractionHand hand, float swing, ItemStack stack, float equip,
                                              PoseStack handPose, SubmitNodeCollector handCollector, int handLight) {
        var player = Minecraft.getInstance().player;
        var slot = slot(stack);
        var item = player != null && slot != null ? WardrobeOutfit.get(slot) : null;
        if (item == null) {
            original.submit(pose, collector, light, overlay, outline);
            return;
        }

        boolean left = (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.LEFT);
        pose.pushPose();
        try {
            pose.rotate(Axis.XP, -.52f);
            pose.rotate(Axis.YP, left ? -.22f : .22f);
            CosmeticModel.submit(item, pose, collector, light, outline);
        } finally {
            pose.popPose();
        }
    }

    private static Slot slot(ItemStack stack) {
        if (stack.is(ItemTags.SWORDS)) return Slot.SWORD;
        if (stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SHOVELS)
            || stack.is(ItemTags.HOES)) return Slot.TOOL;
        return null;
    }
}
