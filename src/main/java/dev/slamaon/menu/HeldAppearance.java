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
        if (stack.is(ItemTags.SPEARS)) return WardrobeOutfit.get(Slot.SPEAR);
        if (stack.is(Items.TRIDENT)) return WardrobeOutfit.get(Slot.TRIDENT);
        if (stack.is(Items.BOW)) return WardrobeOutfit.get(Slot.BOW);
        if (stack.is(Items.CROSSBOW)) return WardrobeOutfit.get(Slot.CROSSBOW);
        if (stack.is(Items.FISHING_ROD)) return WardrobeOutfit.get(Slot.ROD);
        if (stack.is(Items.CARROT_ON_A_STICK)) return WardrobeOutfit.get(Slot.CARROT);
        if (stack.is(Items.WARPED_FUNGUS_ON_A_STICK)) return WardrobeOutfit.get(Slot.FUNGUS);
        return null;
    }
}
