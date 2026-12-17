package dev.slamaon.gametest.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Gui.class)
public interface TitleScreenCleanup {
    @Accessor("screen")
    void setVanillaScreenForGameTest(Screen screen);
}
