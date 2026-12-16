package dev.slamaon.menu.mixin;

import dev.slamaon.menu.SakuraButton;
import dev.slamaon.menu.WardrobeScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public abstract class PauseWardrobeMixin extends Screen {
    protected PauseWardrobeMixin(Component title) { super(title); }

    @Inject(method="init", at=@At("RETURN"))
    private void slamaon$wardrobe(CallbackInfo ci) {
        if (minecraft.player == null) return;
        addRenderableWidget(new SakuraButton(5, height - 23, 86, 18, "Гардероб", -1, SakuraButton.Kind.SMALL,
            () -> minecraft.gui.setScreen(new WardrobeScreen(this))));
    }
}
