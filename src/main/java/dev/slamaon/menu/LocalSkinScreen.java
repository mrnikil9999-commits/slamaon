package dev.slamaon.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.nio.file.Path;
import java.util.List;

public final class LocalSkinScreen extends Screen {
    private final Screen parent;
    private final SakuraScene scene = new SakuraScene();
    private EditBox path;
    private SakuraButton submit;
    private String status = "Выберите PNG через «Обзор» или перетащите файл в окно";
    private boolean busy;
    private String draft = "";
    private int x, y, w, h;

    public LocalSkinScreen(Screen parent) {
        super(Component.literal("Загрузить скин"));
        this.parent = parent;
    }

    @Override protected void init() {
        w = Math.min(328, width - 18);
        h = Math.min(188, height - 12);
        x = (width - w) / 2;
        y = (height - h) / 2;
        int inset = 11;
        int inner = w - inset * 2;
        int row = Math.min(25, (h - 47) / 5);
        int start = y + 29;
        path = addRenderableWidget(new EditBox(font, x + inset, start, inner-85, row, Component.literal("Путь к PNG")));
        addRenderableWidget(new SakuraButton(x+inset+inner-81,start,81,row,"Обзор…",-1,
            SakuraButton.Kind.SMALL,()->minecraft.gui.setScreen(new SkinFiles(this)))).active=!busy;
        path.setMaxLength(4096);
        path.setValue(draft);
        path.setResponder(value -> draft = value);
        path.setEditable(!busy);
        addRenderableWidget(new SakuraButton(x + inset, start + row + 4, inner, row, "Модель: " +
            (SlamaonClient.settings.localSlim ? "узкие руки" : "обычная"), -1, SakuraButton.Kind.SMALL, () -> {
                SlamaonClient.settings.localSlim = !SlamaonClient.settings.localSlim;
                LocalSkin.refreshModel();
                SlamaonClient.save();
                rebuildWidgets();
            }));
        submit = addRenderableWidget(new SakuraButton(x + inset, start + (row + 4) * 2, inner, row,
            "Загрузить PNG", -1, SakuraButton.Kind.SMALL, this::loadPath));
        submit.active = !busy;
        int half = (inner - 5) / 2;
        addRenderableWidget(new SakuraButton(x + inset, start + (row + 4) * 3, half, row,
            "Скин аккаунта", -1, SakuraButton.Kind.SMALL, () -> {
                LocalSkin.clear();
                SlamaonClient.settings.skinName = "";
                SlamaonClient.save();
                returnToParent();
            }));
        addRenderableWidget(new SakuraButton(x + inset + half + 5, start + (row + 4) * 3, inner - half - 5, row,
            "Назад", -1, SakuraButton.Kind.SMALL, this::returnToParent).sound(MenuSounds.BACK));
        setInitialFocus(path);
    }

    public void browse() { minecraft.gui.setScreen(new SkinFiles(this)); }

    private void loadPath() {
        String value = path.getValue().strip();
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) value = value.substring(1, value.length() - 1);
        try {
            if (value.isBlank()) { minecraft.gui.setScreen(new SkinFiles(this)); return; }
            load(Path.of(value));
        } catch (IllegalArgumentException ex) {
            status = "Проверьте путь к PNG";
        }
    }

    private void load(Path source) {
        if (busy) return;
        busy = true;
        status = "Загрузка…";
        submit.active = false;
        path.setEditable(false);
        LocalSkin.load(source).whenComplete((unused, failure) -> minecraft.execute(() -> {
            busy = false;
            if (minecraft.gui.screen() != this) return;
            submit.active = true;
            path.setEditable(true);
            if (failure == null) {
                MenuSounds.play(minecraft.getSoundManager(), MenuSounds.EQUIP);
                returnToParent();
            } else status = "Нужен PNG 64×64 или 64×32 до 4 МБ";
        }));
    }

    @Override public void onFilesDrop(List<Path> files) {
        if (!files.isEmpty()) load(files.getFirst());
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        if (minecraft.level == null) scene.draw(g, width, height, mx, my, false);
        g.fill(0, 0, width, height, 0x90071118);
        MenuArt.frame(g, x, y, w, h, 0xf21b252b, 0xff627873);
        MenuArt.text(g, "ЗАГРУЗИТЬ СКИН", width / 2f, y + 9, 1, 0xffeffbf2, true);
        MenuArt.text(g, status, width / 2f, y + h - 17, Math.min(.72f, (w - 20f) / MenuArt.width(status)), 0xffd0e7e9, true);
        super.extractRenderState(g, mx, my, delta);
    }

    @Override public void extractBackground(GuiGraphicsExtractor g, int x, int y, float d) {}
    @Override public boolean isPauseScreen() { return false; }
    @Override public void onClose() { MenuSounds.back(); returnToParent(); }
    private void returnToParent() {
        if (busy) LocalSkin.cancelPending();
        minecraft.gui.setScreen(parent);
    }
}
