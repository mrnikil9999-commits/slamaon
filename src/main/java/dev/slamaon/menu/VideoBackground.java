package dev.slamaon.menu;

import com.google.gson.Gson;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.awt.image.BufferedImage;
import java.nio.ByteOrder;

/** Bundled video frames: JPEG decode off-thread, one persistent GPU texture, bounded memory. */
public final class VideoBackground {
    private record Info(int width,int height,double fps,int count,String sha256,String[] parts) {}
    private record Frame(int number,NativeImage image) {}
    private static final String ROOT="/assets/slamaon/video/";
    private static final Identifier FRAME=MenuArt.id("video_frame");
    private static final Info INFO=readInfo();
    private static Player player;

    private static Info readInfo() {
        try(var in=VideoBackground.class.getResourceAsStream(ROOT+"manifest.json")) {
            if(in==null)return null;
            Info i=new Gson().fromJson(new InputStreamReader(in,StandardCharsets.UTF_8),Info.class);
            if(i==null||i.width<1||i.height<1||i.width>4096||i.height>4096||i.count<1||i.count>10000||i.fps<1||i.fps>120||i.sha256==null||!i.sha256.matches("[a-f0-9]{64}")||i.parts==null||i.parts.length>256)
                throw new IOException("Invalid video manifest");
            for(String part:i.parts)if(!part.matches("part-[0-9]{3}\\.bin"))throw new IOException("Invalid video part");
            return i;
        } catch(Exception e) {
            SlamaonClient.LOG.warn("Video manifest unavailable; using poster",e);
            return null;
        }
    }

    public static boolean isAvailable() { return INFO != null; }

    public static boolean isConfigured() { return isAvailable() && SlamaonClient.settings.videoBackground; }

    public static boolean draw(GuiGraphicsExtractor g,int w,int h,float alpha) {
        if(!isConfigured() || !MenuArt.textureReady(MenuArt.BACKGROUND))return false;
        if(player==null)player=new Player();

        // A decoder failure after a successful frame must not leave that stale frame on screen.
        if(player.failed) {
            drawPoster(g,w,h,alpha);
            return true;
        }

        int requested=(int)((MenuArt.time()*INFO.fps)%INFO.count);
        player.request(requested);
        player.upload();
        float fit=Math.max(w/(float)INFO.width,h/(float)INFO.height);
        int iw=(int)Math.ceil(INFO.width*fit),ih=(int)Math.ceil(INFO.height*fit);
        g.enableScissor(0,0,w,h);
        MenuArt.image(g,player.texture==null || !MenuArt.textureReady(FRAME) ? MenuArt.BACKGROUND : FRAME,(w-iw)/2,(h-ih)/2,iw,ih,alpha);
        g.fillGradient(0,0,w,h/4,MenuArt.fade(0x2609121b,alpha),MenuArt.fade(0x0009121b,alpha));
        g.fillGradient(0,h*3/4,w,h,MenuArt.fade(0x00071216,alpha),MenuArt.fade(0x80071216,alpha));
        g.disableScissor();
        return true;
    }

    private static void drawPoster(GuiGraphicsExtractor g,int w,int h,float alpha) {
        float fit=Math.max(w/(float)MenuArt.backgroundWidth,h/(float)MenuArt.backgroundHeight);
        int iw=(int)Math.ceil(MenuArt.backgroundWidth*fit),ih=(int)Math.ceil(MenuArt.backgroundHeight*fit);
        g.enableScissor(0,0,w,h);
        MenuArt.image(g,MenuArt.BACKGROUND,(w-iw)/2,(h-ih)/2,iw,ih,alpha);
        g.fillGradient(0,0,w,h/4,MenuArt.fade(0x2609121b,alpha),MenuArt.fade(0x0009121b,alpha));
        g.fillGradient(0,h*3/4,w,h,MenuArt.fade(0x00071216,alpha),MenuArt.fade(0x80071216,alpha));
        g.disableScissor();
    }

    public static void close() {
        Player previous = player;
        if (previous == null) return;
        player = null;
        previous.close();
        if (previous.texture != null) Minecraft.getInstance().getTextureManager().release(FRAME);
    }

    private static final class Player {
        final Object monitor=new Object();
        final AtomicReference<Frame> ready=new AtomicReference<>();
        final Thread decoder;
        volatile boolean closed,failed;
        volatile int requested=-1;
        ZipFile zip;
        DynamicTexture texture;

        Player() {
            decoder=new Thread(this::decode,"MenuSalamoN-video");
            decoder.setDaemon(true);
            decoder.start();
        }

        void request(int number) {
            synchronized(monitor) {
                if(requested!=number) {
                    requested=number;
                    monitor.notifyAll();
                }
            }
        }

        void upload() {
            Frame frame=ready.getAndSet(null);
            if(frame==null)return;
            if(texture==null) {
                texture=new DynamicTexture(()->"MenuSalamoN video",frame.image);
                Minecraft.getInstance().getTextureManager().register(FRAME,texture);
            } else {
                texture.setPixels(frame.image);
                texture.upload();
            }
        }

        private Path cache() throws Exception {
            Path dir=FabricLoader.getInstance().getConfigDir().resolve("menusalamon/cache");
            Files.createDirectories(dir);
            Path file=dir.resolve("video-"+INFO.sha256.substring(0,16)+".zip");
            if(Files.isRegularFile(file)&&hash(file).equals(INFO.sha256))return file;
            Path temp=Files.createTempFile(dir,"video-",".tmp");
            try(var out=Files.newOutputStream(temp)) {
                for(String part:INFO.parts) {
                    try(var in=VideoBackground.class.getResourceAsStream(ROOT+part)) {
                        if(in==null)throw new IOException("Missing video data");
                        in.transferTo(out);
                    }
                }
            }
            if(!hash(temp).equals(INFO.sha256)) {
                Files.deleteIfExists(temp);
                throw new IOException("Video checksum mismatch");
            }
            Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING);
            return file;
        }

        private String hash(Path path) throws Exception {
            var digest=MessageDigest.getInstance("SHA-256");
            try(var in=Files.newInputStream(path)) {
                byte[] b=new byte[65536];
                int n;
                while((n=in.read(b))>=0)digest.update(b,0,n);
            }
            return HexFormat.of().formatHex(digest.digest());
        }

        private static final class JpegDecoder implements AutoCloseable {
            private final ImageReader reader=ImageIO.getImageReadersByFormatName("JPEG").next();
            private final BufferedImage canvas=new BufferedImage(INFO.width,INFO.height,BufferedImage.TYPE_INT_RGB);
            private final int[] rgba=new int[INFO.width*INFO.height];

            NativeImage read(InputStream in) throws IOException {
                try(var stream=new MemoryCacheImageInputStream(in)) {
                    reader.setInput(stream,true,true);
                    if(reader.getWidth(0)!=INFO.width||reader.getHeight(0)!=INFO.height)
                        throw new IOException("Unexpected JPEG size");
                    var param=reader.getDefaultReadParam();
                    param.setDestination(canvas);
                    reader.read(0,param);
                    canvas.getRGB(0,0,INFO.width,INFO.height,rgba,0,INFO.width);
                    for(int i=0;i<rgba.length;i++) {
                        int c=rgba[i];
                        rgba[i]=(c&0xff00ff00)|((c>>>16)&255)|((c&255)<<16);
                    }
                    var image=new NativeImage(INFO.width,INFO.height,false);
                    try {
                        image.getPixelBytes().order(ByteOrder.LITTLE_ENDIAN).asIntBuffer().put(rgba);
                        return image;
                    } catch(Throwable error) {
                        image.close();
                        throw error;
                    }
                } finally {
                    reader.setInput(null);
                }
            }

            public void close() { reader.dispose(); }
        }

        void decode() {
            try(var jpeg=new JpegDecoder()) {
                zip=new ZipFile(cache().toFile());
                int last=-2;
                while(!closed) {
                    int target;
                    synchronized(monitor) {
                        while(!closed&&(requested<0||requested==last))monitor.wait();
                        if(closed)break;
                        target=requested;
                    }
                    var entry=zip.getEntry(String.format(java.util.Locale.ROOT,"frames/%05d.jpg",target));
                    if(entry==null)throw new IOException("Missing video frame");
                    NativeImage image;
                    try(var in=zip.getInputStream(entry)) { image=jpeg.read(in); }
                    if(image.getWidth()!=INFO.width||image.getHeight()!=INFO.height) {
                        image.close();
                        throw new IOException("Unexpected video frame size");
                    }
                    if(closed) {
                        image.close();
                        break;
                    }
                    Frame old=ready.getAndSet(new Frame(target,image));
                    if(old!=null)old.image.close();
                    last=target;
                }
            } catch(InterruptedException error) {
                Thread.currentThread().interrupt();
                if(!closed) {
                    failed=true;
                    SlamaonClient.LOG.warn("Background video decoder was interrupted; using poster",error);
                }
            } catch(Exception error) {
                if(!closed) {
                    failed=true;
                    SlamaonClient.LOG.warn("Background video unavailable; using its poster",error);
                }
            } finally {
                try { if(zip!=null)zip.close(); } catch(IOException ignored) { }
                if(closed) {
                    Frame frame=ready.getAndSet(null);
                    if(frame!=null)frame.image.close();
                }
            }
        }

        void close() {
            closed=true;
            decoder.interrupt();
            synchronized(monitor) { monitor.notifyAll(); }
            Frame frame=ready.getAndSet(null);
            if(frame!=null)frame.image.close();
        }
    }
}