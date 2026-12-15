package dev.slamaon.menu.mixin;

import dev.slamaon.menu.SakuraTitleScreen;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Gui.class)
public abstract class TitleScreenMixin {
    @ModifyVariable(method="setScreen",at=@At("HEAD"),argsOnly=true)
    private Screen slamaon$replaceTitle(Screen screen) {
        return screen instanceof TitleScreen && !net.minecraft.client.Minecraft.getInstance().isDemo() ? new SakuraTitleScreen() : screen;
    }
}
