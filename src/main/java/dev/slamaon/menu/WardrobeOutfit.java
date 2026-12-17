package dev.slamaon.menu;

import dev.slamaon.menu.CosmeticCatalog.Cosmetic;
import dev.slamaon.menu.CosmeticCatalog.Slot;

import java.util.ArrayList;
import java.util.List;

public final class WardrobeOutfit {
    private static volatile List<Cosmetic> equipped = List.of();

    private WardrobeOutfit() {}

    public static List<Cosmetic> equipped() { return equipped; }

    static Slot previewTool() {
        for (Cosmetic item : equipped) {
            if (item.slot().held() && item.slot()!=Slot.SWORD) return item.slot();
        }
        return null;
    }

    public static Cosmetic get(Slot slot) {
        return CosmeticCatalog.find(slot, SlamaonClient.settings.cosmetics.get(slot.key()));
    }

    public static void equip(Slot slot, Cosmetic item) {
        if (item != null && item.slot() != slot) throw new IllegalArgumentException("Wrong cosmetic slot");
        if (item == null) SlamaonClient.settings.cosmetics.remove(slot.key());
        else SlamaonClient.settings.cosmetics.put(slot.key(), item.id());
        refresh();
        SlamaonClient.save();
    }

    static void refresh() {
        var next = new ArrayList<Cosmetic>();
        for (Slot slot : Slot.values()) {
            Cosmetic item = get(slot);
            if (item != null) next.add(item);
            else SlamaonClient.settings.cosmetics.remove(slot.key());
        }
        equipped = List.copyOf(next);
    }
}
