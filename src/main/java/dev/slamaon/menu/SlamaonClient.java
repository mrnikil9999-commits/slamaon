package dev.slamaon.menu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SlamaonClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("slamaon");
    public static Settings settings = new Settings();
    public static volatile String accountNameOverride;
    private static final Gson JSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("slamaon-menu.json");
    public static class Settings {
        public boolean animations = true;
        public boolean videoBackground;
        public boolean localSlim = false;
        public boolean rotateSkin = true;
        public boolean parallax = true;
        public int particles = 2;
        public String nickname = "";
        public String skinName = "";
        public java.util.Map<String, String> cosmetics = new java.util.LinkedHashMap<>();
    }
    @Override public void onInitializeClient() {
        try {
            if (Files.isRegularFile(CONFIG)) {
                Settings loaded = JSON.fromJson(Files.readString(CONFIG), Settings.class);
                if (loaded != null) settings = loaded;
            }
        } catch (Exception e) { LOG.warn("Cannot read menu settings; using defaults", e); }
        if (settings.cosmetics == null) settings.cosmetics = new java.util.LinkedHashMap<>();
        WardrobeOutfit.refresh();
        settings.particles = Math.clamp(settings.particles, 0, 2);
        if(settings.skinName==null||(!settings.skinName.isBlank()&&!SkinLookup.valid(settings.skinName))) settings.skinName="";
        if(settings.nickname==null) settings.nickname="";
        settings.nickname=settings.nickname.strip().replaceAll("[\\p{Cntrl}§]", "");
        if(settings.nickname.length()>16) settings.nickname=settings.nickname.substring(0,16);
    }
    public static String accountName() { return accountNameOverride==null?net.minecraft.client.Minecraft.getInstance().getUser().getName():accountNameOverride; }
    public static String displayName() { return settings.nickname.isBlank()?accountName():settings.nickname; }
    public static void save() {
        try { Files.createDirectories(CONFIG.getParent()); Files.writeString(CONFIG, JSON.toJson(settings)); }
        catch (Exception e) { LOG.warn("Cannot save menu settings", e); }
    }
}
