package dev.slamaon.menu;

import dev.slamaon.menu.CosmeticCatalog.Cosmetic;
import dev.slamaon.menu.CosmeticCatalog.Slot;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class HeldAppearance {
    private HeldAppearance() {}

    public static Cosmetic resolve(ItemStack stack) {
        if (stack.isEmpty()) return null;
        if (stack.is(ItemTags.SWORDS)) return WardrobeOutfit.get(Slot.SWORD);
        if (stack.is(ItemTags.PICKAXES)) return WardrobeOutfit.get(Slot.TOOL);
        if (stack.is(ItemTags.AXES)) return WardrobeOutfit.get(Slot.AXE);
        if (stack.is(ItemTags.SHOVELS)) return WardrobeOutfit.get(Slot.SHOVEL);
        if (stack.is(ItemTags.HOES)) return WardrobeOutfit.get(Slot.HOE);
        if (stack.is(Items.MACE)) return WardrobeOutfit.get(Slot.MACE);
        return null;
    }
}
