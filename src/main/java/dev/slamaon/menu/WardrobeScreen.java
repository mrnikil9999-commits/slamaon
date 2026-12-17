package dev.slamaon.menu;

import dev.slamaon.menu.CosmeticCatalog.Cosmetic;
import dev.slamaon.menu.CosmeticCatalog.Slot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.SkinCustomizationScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

public final class WardrobeScreen extends Screen {
    private static final Slot[] SLOTS = Slot.values();
    private static final int TAB_COUNT = SLOTS.length + 1;
    private final Screen parent;
    private final SakuraScene scene = new SakuraScene();
    private int tab, page;
    private int x, y, w, h, ax, ay, aw, ah, gx, gy, gw, gh;
    private int pageSize, pages;
    private long opened;
    private float rotation;
    private AccountSkinWidget avatar;

    public WardrobeScreen(Screen parent) {
        super(Component.literal("Гардероб"));
        this.parent = parent;
        opened = System.nanoTime();
    }

    @Override protected void init() {
        w = Math.min(540, width - 12);
        h = Math.min(335, height - 12);
        x = (width - w) / 2;
        y = (height - h) / 2;
        int inset = 6;
        int columns = (TAB_COUNT+1)/2;
        int top = h < 190 ? 20 : 28;
        int tabHeight = h < 210 ? 15 : 21;
        int tabsY = y + top;
        for (int i = 0; i < TAB_COUNT; i++) {
            int target = i;
            int row = i / columns, col = i % columns;
            int count = row == 0 ? columns : TAB_COUNT-columns;
            int left = x + inset + col*(w-2*inset+2)/count;
            int right = x + inset + (col+1)*(w-2*inset+2)/count;
            var button = addRenderableWidget(new Card(left, tabsY+row*(tabHeight+2), right-left-2, tabHeight,
                i == 0 ? "Скин" : SLOTS[i - 1].label, null, () -> {
                    if (tab != target) {
                        tab = target;
                        page = 0;
                        opened = System.nanoTime();
                        rebuildWidgets();
                    }
                }, i == tab, MenuSounds.TAB));
            button.tabIndex = i;
            button.setTooltip(Tooltip.create(button.getMessage()));
        }

        int contentY = tabsY + tabHeight*2 + 7;
        int bottom = y + h - 24;
        boolean side = w >= 260 || h < 245;
        ax = x + inset;
        ay = contentY;
        aw = side ? Math.max(70, Math.min(208, w * 39 / 100)) : w - inset * 2;
        ah = side ? bottom - contentY - 5 : Math.min(117, (bottom - contentY) * 47 / 100);
        gx = side ? ax + aw + 6 : ax;
        gy = side ? ay : ay + ah + 5;
        gw = x + w - inset - gx;
        gh = bottom - gy;
        int avatarH = Math.max(12, ah - 19);
        int avatarW = Math.min(aw - 6, Math.max(16, avatarH * 4 / 3));
        avatar = addRenderableWidget(new AccountSkinWidget(ax + (aw - avatarW) / 2, ay, avatarW, avatarH));
        avatar.setRotation(rotation);
        avatar.previewSlot(tab==0 ? null : SLOTS[tab-1]);
        card(ax + 3, ay + ah - 17, 21, 14, "‹", () -> turn(-35), MenuSounds.TAB);
        card(ax + aw - 24, ay + ah - 17, 21, 14, "›", () -> turn(35), MenuSounds.TAB);
        if (tab == 0) skinActions();
        else cosmetics(bottom);
        card(x + inset, y + h - 19, Math.min(102, w / 3), 15, "Готово", this::returnToParent, MenuSounds.BACK);
    }

    private void turn(float amount) {
        rotation = (rotation + amount) % 360;
        avatar.setRotation(rotation);
    }

    private void skinActions() {
        int row = Math.max(13, Math.min(24, (gh - 13)/4));
        int by = gy + Math.max(2, (gh - row * 4)/2);
        card(gx, by, gw, row - 2, "Загрузить PNG", () -> minecraft.gui.setScreen(new LocalSkinScreen(this)), MenuSounds.PRESS);
        card(gx, by + row, gw, row - 2, "Скин по нику", () -> minecraft.gui.setScreen(new SkinSourceScreen(this)), MenuSounds.PRESS);
        card(gx, by + row * 2, gw, row - 2, "Части скина", () ->
            minecraft.gui.setScreen(new SkinCustomizationScreen(this, minecraft.options)), MenuSounds.PRESS);
        card(gx, by + row * 3, gw, row - 2, "Скин аккаунта", () -> {
            LocalSkin.clear();
            SlamaonClient.settings.skinName = "";
            SlamaonClient.save();
            rebuildWidgets();
        }, MenuSounds.EQUIP);
    }

    private void cosmetics(int bottom) {
        Slot slot = SLOTS[tab - 1];
        var items = CosmeticCatalog.forSlot(slot);
        int cols = gw >= 210 ? 3 : 2;
        int cell = (gw + 3) / cols;
        int usable = gh - 19;
        int rowHeight = usable >= 44 ? Math.min(63, usable / Math.max(1,usable/44)) : Math.max(15,usable);
        int rows = Math.max(1, usable / rowHeight);
        pageSize = cols * rows;
        pages = (items.size() + pageSize - 1) / pageSize;
        page = Math.clamp(page, 0, pages - 1);
        for (int i = 0; i < pageSize && page * pageSize + i < items.size(); i++) {
            Cosmetic item = items.get(page * pageSize + i);
            var card = addRenderableWidget(new Card(gx + i % cols * cell, gy + i / cols * rowHeight,
                cell - 3, rowHeight - 3, item.label(), item,
                () -> {
                    WardrobeOutfit.equip(slot, item);
                    updateSelection(slot);
                }, item.equals(WardrobeOutfit.get(slot)), MenuSounds.EQUIP));
            String hint = slot.held() ? " • В руке только для категории «" + slot.label + "»" : "";
            card.setTooltip(Tooltip.create(Component.literal(item.label() + hint)));
        }
        int prevW = 21;
        var prev = card(gx, bottom - 16, prevW, 14, "‹", () -> changePage(-1), MenuSounds.TAB);
        prev.active = page > 0;
        var next = card(gx + prevW + 3, bottom - 16, prevW, 14, "›", () -> changePage(1), MenuSounds.TAB);
        next.active = page + 1 < pages;
        var remove = card(gx + gw - 52, bottom - 16, 52, 14, "Снять", () -> {
            WardrobeOutfit.equip(slot, null);
            updateSelection(slot);
        }, MenuSounds.BACK);
        remove.active = WardrobeOutfit.get(slot) != null;
        remover = remove;
    }

    private Card remover;

    private void updateSelection(Slot slot) {
        Cosmetic selected = WardrobeOutfit.get(slot);
        for (var widget : children()) {
            if (widget instanceof Card card && card.item != null) card.selected = card.item.equals(selected);
        }
        if (remover != null) remover.active = selected != null;
    }

    private void changePage(int direction) {
        opened = System.nanoTime();
        page = Math.clamp(page + direction, 0, pages - 1);
        rebuildWidgets();
    }

    private Card card(int x, int y, int w, int h, String label, Runnable action, net.minecraft.sounds.SoundEvent sound) {
        return addRenderableWidget(new Card(x, y, w, h, label, null, action, false, sound));
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        if (minecraft.level == null) scene.draw(g, width, height, mx, my, false);
        g.fill(0, 0, width, height, 0xa608131e);
        MenuArt.frame(g, x, y, w, h, 0xf00b1933, 0xff87d8fa);
        MenuArt.text(g, "ГАРДЕРОБ", x + 8, y + (h < 190 ? 5 : 8), h < 190 ? .78f : 1.15f, 0xfff0fff2, false);
        MenuArt.text(g, SlamaonClient.displayName(), x + w - 8 - Math.round(MenuArt.width(SlamaonClient.displayName()) * .72f),
            y + 7, .72f, 0xffabe6ff, false);
        MenuArt.frame(g, ax, ay, aw, ah, 0xff102645, 0xff619ac5);
        WinterPanel.draw(g,ax,ay,aw,ah,1,0,false);
        if (tab != 0 && gw >= 132) {
            MenuArt.text(g, (page + 1) + "/" + pages, gx + (gw + 4) / 2, gy + gh - 12, .68f, 0xffaabdb2, true);
        }
        super.extractRenderState(g, mx, my, delta);
    }

    @Override public void extractBackground(GuiGraphicsExtractor g, int x, int y, float delta) {}
    @Override public boolean isPauseScreen() { return false; }
    @Override public void onClose() { MenuSounds.back(); returnToParent(); }
    private void returnToParent() { minecraft.gui.setScreen(parent); }

    private final class Card extends AbstractButton {
        private final Cosmetic item;
        private final Runnable action;
        private final net.minecraft.sounds.SoundEvent sound;
        private int tabIndex = -1;
        private boolean selected;
        private long previousTick, selectedAt;
        private float hover;

        Card(int x, int y, int w, int h, String label, Cosmetic item, Runnable action,
             boolean selected, net.minecraft.sounds.SoundEvent sound) {
            super(x, y, w, h, MenuArt.component(label));
            this.item = item;
            this.action = action;
            this.selected = selected;
            this.sound = sound;
        }

        @Override public void onPress(InputWithModifiers input) {
            selectedAt = System.nanoTime();
            action.run();
        }

        @Override public void playDownSound(SoundManager manager) { MenuSounds.play(manager, sound); }
        @Override protected void updateWidgetNarration(NarrationElementOutput out) { defaultButtonNarrationText(out); }

        @Override protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
            boolean anim = SlamaonClient.settings.animations;
            long now = System.nanoTime();
            float frame = previousTick == 0 ? .016f : Math.min(.08f,(now - previousTick) / 1e9f);
            previousTick = now;
            float target = active && isHoveredOrFocused() ? 1 : 0;
            hover = anim ? hover + (target - hover) * (1 - (float)Math.exp(-frame * 16)) : target;
            float fade = !anim || item == null ? 1 : Math.clamp((now - opened) / 170_000_000f, 0, 1);
            int bx = getX(), by = getY(), bw = getWidth(), bh = getHeight();
            WinterPanel.draw(g,bx,by,bw,bh,active?1:.54f,hover,selected);
            if (isFocused()) g.outline(bx+1,by+1,bw-2,bh-2,0xffffefb8);
            if (selected && anim && now - selectedAt < 370_000_000) {
                float flash = 1 - (now - selectedAt) / 370_000_000f;
                g.fill(bx + 2, by + 2, bx + bw - 2, by + bh - 2, MenuArt.fade(0x39e3ffb2, flash));
            }
            String text = getMessage().getString();
            int tint = active ? 0xfff3fbf7 : 0xff91a2a3;
            if (item != null && bh >= 33) {
                int size = Math.round(Math.min(42, bh - 13)*(.82f+.18f*fade));
                MenuArt.image(g, CosmeticModel.icon(item), bx + (bw - size) / 2, by + 2 - Math.round(hover), size, size, fade);
                MenuArt.text(g, text, bx + bw / 2f, by + bh - 9, Math.min(.72f, (bw - 6f) / MenuArt.width(text)), MenuArt.fade(tint,fade), true);
            } else {
                int leading = 0;
                if (tabIndex>=0 && bw>=70) {
                    int size = Math.min(16,bh-4);
                    var icon = tabIndex==0 ? WinterPanel.STAR :
                        CosmeticModel.icon(CosmeticCatalog.forSlot(SLOTS[tabIndex-1]).getFirst());
                    MenuArt.image(g,icon,bx+3,by+(bh-size)/2,size,size);
                    leading=size+4;
                }
                if (item != null && bw >= 40) {
                    int size = Math.min(17, bh - 3);
                    MenuArt.image(g, CosmeticModel.icon(item), bx + 2, by + (bh - size) / 2, size, size, fade);
                    leading = size + 2;
                }
                float scale = Math.min(.8f, (bw - leading - 5f) / Math.max(1, MenuArt.width(text)));
                MenuArt.text(g, text, bx + (bw + leading) / 2f, by + (bh - 8 * scale) / 2f,
                    scale, MenuArt.fade(tint,fade), true);
            }
        }
    }
}
