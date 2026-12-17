package dev.slamaon.menu;

import dev.slamaon.menu.CosmeticCatalog.Cosmetic;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import java.util.IdentityHashMap;
import java.util.Map;

public final class WardrobeItems {
    private static final Map<Cosmetic, Identifier> MODELS = new IdentityHashMap<>();
    private WardrobeItems() {}

    public static Identifier model(Cosmetic item) {
        return MODELS.computeIfAbsent(item, c -> Identifier.fromNamespaceAndPath("slamaon","wardrobe/"+c.id()));
    }

    static void icon(GuiGraphicsExtractor g, Cosmetic item, int x, int y, int size, float opacity) {
        if (size<=0 || opacity<=0) return;
        // A menu can open before item components are bound to a world.
        // Use the baked thumbnail, never construct gameplay stacks here.
        MenuArt.image(g,CosmeticModel.icon(item),x,y,size,size,opacity);
    }
}
