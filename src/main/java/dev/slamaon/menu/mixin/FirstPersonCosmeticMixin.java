package dev.slamaon.menu.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.slamaon.menu.CosmeticCatalog;
import dev.slamaon.menu.CosmeticModel;
import dev.slamaon.menu.WardrobeOutfit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonCosmeticMixin {
    private static final String HELD_ITEM = "(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V";

    @Inject(method={"renderItem" + HELD_ITEM, "submitItem" + HELD_ITEM}, at=@At("HEAD"), cancellable=true, require=0)
    private void slamaon$heldAppearance(LivingEntity entity, ItemStack stack, ItemDisplayContext context,
                                       PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        if (entity != Minecraft.getInstance().player || (context != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                && context != ItemDisplayContext.FIRST_PERSON_LEFT_HAND)) return;
        CosmeticCatalog.Slot slot;
        if (stack.is(ItemTags.SWORDS)) slot = CosmeticCatalog.Slot.SWORD;
        else if (stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SHOVELS)
            || stack.is(ItemTags.HOES)) slot = CosmeticCatalog.Slot.TOOL;
        else return;
        var item = WardrobeOutfit.get(slot);
        if (item == null) return;
        pose.pushPose();
        try {
            pose.rotate(com.mojang.math.Axis.XP, -.52f);
            pose.rotate(com.mojang.math.Axis.YP, context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? -.22f : .22f);
            CosmeticModel.submit(item, pose, collector, light, 0);
        } finally {
            pose.popPose();
        }
        ci.cancel();
    }
}
