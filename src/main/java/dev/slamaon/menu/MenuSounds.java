package dev.slamaon.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class MenuSounds {
    public static final SoundEvent PRESS = event("menu.press");
    public static final SoundEvent TAB = event("menu.tab");
    public static final SoundEvent EQUIP = event("menu.equip");
    public static final SoundEvent BACK = event("menu.back");

    private MenuSounds() {}
    private static SoundEvent event(String name) {
        return SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("slamaon",name));
    }
    public static void play(SoundManager manager, SoundEvent event) {
        manager.play(SimpleSoundInstance.forUI(event, 1, .72f));
    }
    public static void back() { play(Minecraft.getInstance().getSoundManager(), BACK); }
}
