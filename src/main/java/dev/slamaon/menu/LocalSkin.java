package dev.slamaon.menu;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

public final class LocalSkin {
    private static final int MAX_BYTES = 4 * 1024 * 1024;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("menusalamon/skin.png");
    private static final long PNG = 0x89504e470d0a1a0aL;
    private static volatile PlayerSkin skin;
    private static boolean started;
    private static volatile int revision;

    private LocalSkin() {}

    public static synchronized PlayerSkin current() {
        if (!started) {
            started = true;
            if (Files.isRegularFile(FILE)) load(FILE).exceptionally(error -> {
                SlamaonClient.LOG.warn("Could not load the saved local skin", error);
                return null;
            });
        }
        refreshModel();
        return skin;
    }

    public static synchronized void refreshModel() {
        PlayerSkin current = skin;
        if (current != null && current.model() != selectedModel()) {
            skin = PlayerSkin.insecure(current.body(), null, null, selectedModel());
        }
    }

    public static synchronized void cancelPending() { revision++; }

    private static PlayerModelType selectedModel() {
        return SlamaonClient.settings.localSlim ? PlayerModelType.SLIM : PlayerModelType.WIDE;
    }

    public static synchronized CompletableFuture<Void> load(Path source) {
        Minecraft client = Minecraft.getInstance();
        started = true;
        int request = ++revision;
        var id = Identifier.fromNamespaceAndPath("slamaon", "local_skin/" + request);
        return CompletableFuture.supplyAsync(() -> stage(source))
            .thenCompose(staged -> {
                if (request != revision) {
                    delete(staged);
                    return CompletableFuture.failedFuture(new CancellationException("Skin load cancelled"));
                }
                try {
                    var downloader = new SkinTextureDownloader(client.getProxy(), client.getTextureManager(), client);
                    return downloader.downloadAndRegisterSkin(id, staged, staged.toUri().toString(), true)
                        .handleAsync((registered, error) -> {
                            try {
                                if (error != null) throw new CompletionException(error);
                                synchronized (LocalSkin.class) {
                                    if (request != revision) {
                                        client.getTextureManager().release(registered.texturePath());
                                        throw new CancellationException("Skin load cancelled");
                                    }
                                    persist(staged);
                                    release(client);
                                    skin = PlayerSkin.insecure(registered, null, null, selectedModel());
                                }
                                return null;
                            } catch (IOException e) {
                                if (registered != null) client.getTextureManager().release(registered.texturePath());
                                throw new CompletionException(e);
                            } finally {
                                delete(staged);
                            }
                        }, client);
                } catch (RuntimeException error) {
                    delete(staged);
                    return CompletableFuture.failedFuture(error);
                }
            });
    }

    public static synchronized void clear() {
        revision++;
        started = true;
        release(Minecraft.getInstance());
        delete(FILE);
    }

    private static Path stage(Path source) {
        Path staged = null;
        try (var input = Files.newInputStream(source)) {
            byte[] data = input.readNBytes(MAX_BYTES + 1);
            if (data.length < 24 || data.length > MAX_BYTES) throw new IOException("Invalid skin file size");
            ByteBuffer header = ByteBuffer.wrap(data);
            if (header.getLong() != PNG || header.getInt() != 13 || header.getInt() != 0x49484452) {
                throw new IOException("Expected a PNG");
            }
            int width = header.getInt(), height = header.getInt();
            if (width != 64 || (height != 64 && height != 32)) throw new IOException("Invalid skin dimensions");
            try (var image = NativeImage.read(data)) {
                if (image.getWidth() != width || image.getHeight() != height) throw new IOException("Invalid skin image");
            }
            Files.createDirectories(FILE.getParent());
            staged = Files.createTempFile(FILE.getParent(), "skin-", ".png");
            Files.write(staged, data);
            return staged;
        } catch (IOException | RuntimeException e) {
            if (staged != null) delete(staged);
            throw new CompletionException(e);
        }
    }

    private static void persist(Path staged) throws IOException {
        try {
            Files.move(staged, FILE, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(staged, FILE, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void release(Minecraft client) {
        if (skin != null) client.getTextureManager().release(skin.body().texturePath());
        skin = null;
    }

    private static void delete(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            SlamaonClient.LOG.warn("Could not remove local skin file {}", file.getFileName(), e);
        }
    }
}
