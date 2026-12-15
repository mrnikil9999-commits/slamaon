package dev.slamaon.menu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.entity.player.PlayerModelType;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.concurrent.CompletableFuture;
public final class LocalSkin {
 private static PlayerSkin skin;private static boolean started;
 public static PlayerSkin current(){
  if(!started){started=true;Path p=FabricLoader.getInstance().getConfigDir().resolve("menusalamon/skin.png");if(Files.isRegularFile(p))load(p);}
  return skin;
 }
 public static CompletableFuture<Void> load(Path source){
  var mc=Minecraft.getInstance();Path target=FabricLoader.getInstance().getConfigDir().resolve("menusalamon/skin.png");
  return CompletableFuture.runAsync(()->{try{
   if(Files.size(source)>4*1024*1024)throw new IllegalArgumentException("PNG не больше 4 МБ");
   try(var image=com.mojang.blaze3d.platform.NativeImage.read(Files.readAllBytes(source))){if(image.getWidth()!=64||(image.getHeight()!=64&&image.getHeight()!=32))throw new IllegalArgumentException("Нужен PNG 64×64 или 64×32");}
   Files.createDirectories(target.getParent());if(!source.toAbsolutePath().normalize().equals(target.toAbsolutePath().normalize()))Files.copy(source,target,StandardCopyOption.REPLACE_EXISTING);
  }catch(Exception e){throw new java.util.concurrent.CompletionException(e);}}).thenCompose(v->new SkinTextureDownloader(mc.getProxy(),mc.getTextureManager(),mc).downloadAndRegisterSkin(Identifier.fromNamespaceAndPath("slamaon","local_skin"),target,target.toUri().toString(),true)).thenAccept(id->{skin=PlayerSkin.insecure(id,null,null,SlamaonClient.settings.localSlim?PlayerModelType.SLIM:PlayerModelType.WIDE);started=true;});
 }
 public static void clear(){skin=null;started=true;try{Files.deleteIfExists(FabricLoader.getInstance().getConfigDir().resolve("menusalamon/skin.png"));}catch(Exception ignored){}}
}
