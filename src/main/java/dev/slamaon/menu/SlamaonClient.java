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
    private static final Gson JSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("slamaon-menu.json");
    public static class Settings {
        public boolean animations = true;
        public boolean parallax = true;
        public int particles = 2;
        public int character = 0;
    }
    @Override public void onInitializeClient() {
        try {
            if (Files.isRegularFile(CONFIG)) {
                Settings loaded = JSON.fromJson(Files.readString(CONFIG), Settings.class);
                if (loaded != null) settings = loaded;
            }
        } catch (Exception e) { LOG.warn("Cannot read menu settings; using defaults", e); }
        settings.particles = Math.clamp(settings.particles, 0, 2);
        settings.character = Math.floorMod(settings.character, 3);
    }
    public static void save() {
        try { Files.createDirectories(CONFIG.getParent()); Files.writeString(CONFIG, JSON.toJson(settings)); }
        catch (Exception e) { LOG.warn("Cannot save menu settings", e); }
    }
}
