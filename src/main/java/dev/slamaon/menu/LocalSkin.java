package dev.slamaon.menu;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.entity.player.PlayerModelType;
import net.fabricmc.loader.api.FabricLoader;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicLong;

public final class LocalSkin {
    private static final int MAX_BYTES=4*1024*1024;
    private static final Object LOCK=new Object();
    private static final AtomicLong GENERATION=new AtomicLong();
    private static volatile PlayerSkin skin;
    private static volatile boolean started;

    private static Path target() {
        return FabricLoader.getInstance().getConfigDir().resolve("menusalamon/skin.png");
    }

    private static PlayerModelType selectedModel() {
        return SlamaonClient.settings.localSlim?PlayerModelType.SLIM:PlayerModelType.WIDE;
    }

    public static PlayerSkin current() {
        if(!started) {
            started=true;
            Path saved=target();
            if(Files.isRegularFile(saved))load(saved);
        }
        refreshModel();
        return skin;
    }

    /** Rebuilds the immutable PlayerSkin while retaining the already downloaded texture. */
    public static void refreshModel() {
        synchronized(LOCK) {
            PlayerSkin current=skin;
            PlayerModelType wanted=selectedModel();
            if(current!=null&&current.model()!=wanted) {
                skin=PlayerSkin.insecure(current.body(),null,null,wanted);
            }
        }
    }

    /** Invalidates any pending file copy or texture download without clearing the current skin. */
    public static void cancelPending() {
        GENERATION.incrementAndGet();
    }

    public static CompletableFuture<Void> load(Path source) {
        long generation=GENERATION.incrementAndGet();
        var mc=Minecraft.getInstance();
        Path destination=target();

        return CompletableFuture.supplyAsync(() -> prepare(source,destination))
            .thenCompose(temp -> {
                if(generation!=GENERATION.get()) {
                    deleteQuietly(temp);
                    return CompletableFuture.<Void>failedFuture(new CancellationException("Skin load cancelled"));
                }

                try {
                    return new SkinTextureDownloader(mc.getProxy(),mc.getTextureManager(),mc)
                        .downloadAndRegisterSkin(Identifier.fromNamespaceAndPath("slamaon","local_skin"),
                            temp,temp.toUri().toString(),true)
                        .thenAccept(texture -> {
                            synchronized(LOCK) {
                                if(generation!=GENERATION.get())return;
                                try {
                                    Files.move(temp,destination,StandardCopyOption.REPLACE_EXISTING);
                                } catch(IOException error) {
                                    throw new CompletionException(error);
                                }
                                skin=PlayerSkin.insecure(texture,null,null,selectedModel());
                                started=true;
                            }
                        }).whenComplete((ignored,error)->deleteQuietly(temp));
                } catch(RuntimeException error) {
                    deleteQuietly(temp);
                    return CompletableFuture.<Void>failedFuture(error);
                }
            });
    }

    private static Path prepare(Path source,Path destination) {
        try {
            byte[] bytes=readBounded(source);
            validatePngBeforeDecode(bytes);
            Files.createDirectories(destination.getParent());
            Path temp=Files.createTempFile(destination.getParent(),"skin-",".png");
            Files.write(temp,bytes);
            return temp;
        } catch(Exception error) {
            throw new CompletionException(error);
        }
    }

    private static byte[] readBounded(Path source) throws IOException {
        try(InputStream input=Files.newInputStream(source)) {
            byte[] bytes=input.readNBytes(MAX_BYTES+1);
            if(bytes.length>MAX_BYTES)throw new IllegalArgumentException("PNG не больше 4 МБ");
            return bytes;
        }
    }

    /** Read PNG header dimensions before NativeImage allocates its decoded pixel buffer. */
    private static void validatePngBeforeDecode(byte[] bytes) throws IOException {
        var readers=ImageIO.getImageReadersByFormatName("PNG");
        if(!readers.hasNext())throw new IOException("PNG decoder unavailable");
        ImageReader reader=readers.next();
        try(ImageInputStream input=ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            if(input==null)throw new IOException("Invalid PNG stream");
            reader.setInput(input,true,true);
            int width=reader.getWidth(0),height=reader.getHeight(0);
            if(width!=64||(height!=64&&height!=32))
                throw new IllegalArgumentException("Нужен PNG 64×64 или 64×32");
            try(NativeImage decoded=NativeImage.read(bytes)) {
                if(decoded.getWidth()!=64||(decoded.getHeight()!=64&&decoded.getHeight()!=32))
                    throw new IllegalArgumentException("Нужен PNG 64×64 или 64×32");
            }
        } finally {
            reader.dispose();
        }
    }

    private static void deleteQuietly(Path path) {
        try { Files.deleteIfExists(path); } catch(IOException ignored) { }
    }

    public static void clear() {
        GENERATION.incrementAndGet();
        synchronized(LOCK) {
            skin=null;
            started=true;
            deleteQuietly(target());
        }
    }
}