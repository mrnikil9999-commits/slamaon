package dev.slamaon.menu.mixin;

import dev.slamaon.menu.HeldAppearance;
import dev.slamaon.menu.WardrobeItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemModelResolver.class)
public abstract class WardrobeItemModelMixin {
    // Replace the resolved ID before model lookup. Passing the original stack through
    // preserves using_item identity, charged projectiles, glint and cast state.
    @ModifyVariable(method="appendItemLayers", at=@At("STORE"), ordinal=0)
    private Identifier slamaon$heldModel(Identifier original, ItemStackRenderState state, ItemStack stack,
                                          ItemDisplayContext context, Level level, ItemOwner owner, int seed) {
        if (owner == null || owner != Minecraft.getInstance().player) return original;
        return switch(context) {
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> {
                var item = HeldAppearance.resolve(stack);
                yield item != null && item.imported() ? WardrobeItems.model(item) : original;
            }
            default -> original;
        };
    }
}
