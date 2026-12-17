package dev.slamaon.menu;

import dev.slamaon.menu.CosmeticCatalog.Cosmetic;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.IdentityHashMap;
import java.util.Map;

public final class WardrobeItems {
    private static final Map<Cosmetic, Identifier> MODELS = new IdentityHashMap<>();
    private static final Map<Cosmetic, ItemStack> ICONS = new IdentityHashMap<>();
    private WardrobeItems() {}

    public static Identifier model(Cosmetic item) {
        return MODELS.computeIfAbsent(item, c -> Identifier.fromNamespaceAndPath("slamaon","wardrobe/"+c.id()));
    }

    static void icon(GuiGraphicsExtractor g, Cosmetic item, int x, int y, int size, float opacity) {
        if (size<=0 || opacity<=0) return;
        if (!item.imported()) {
            MenuArt.image(g,CosmeticModel.icon(item),x,y,size,size,opacity);
            return;
        }
        // A separate display stack keeps inventory components and game logic untouched.
        var icon = ICONS.computeIfAbsent(item, c -> {
            var stack = new ItemStack(Items.STICK);
            stack.set(DataComponents.ITEM_MODEL,model(c));
            return stack;
        });
        g.pose().pushMatrix();
        try {
            g.pose().translate(x,y);
            g.pose().scale(size/16f,size/16f);
            g.item(icon,0,0);
        } finally {
            g.pose().popMatrix();
        }
    }
}
