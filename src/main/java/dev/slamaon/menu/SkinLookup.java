package dev.slamaon.menu;

import com.google.common.collect.ArrayListMultimap;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/** Public Mojang name lookup. No access tokens are used or sent to these endpoints. */
public final class SkinLookup {
    private record Remote(GameProfile profile,String url,PlayerModelType model){}
    private static final HttpClient HTTP=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).followRedirects(HttpClient.Redirect.NEVER).build();
    private static final Map<String,CompletableFuture<Optional<PlayerSkin>>> CACHE=new LinkedHashMap<>(){
        @Override protected boolean removeEldestEntry(Map.Entry<String,CompletableFuture<Optional<PlayerSkin>>> e){return size()>64;}
    };
    private static final java.util.regex.Pattern NAME = java.util.regex.Pattern.compile("[A-Za-z0-9_]{3,16}");
    public static boolean valid(String name){return name != null && NAME.matcher(name).matches();}
    public static synchronized CompletableFuture<Optional<PlayerSkin>> load(String name,boolean refresh) {
        if(!valid(name))return CompletableFuture.completedFuture(Optional.empty());
        String key=name.toLowerCase(Locale.ROOT);if(refresh)CACHE.remove(key);
        return CACHE.computeIfAbsent(key,k->CompletableFuture.supplyAsync(()->profile(name))
            .thenCompose(SkinLookup::downloadHttps).exceptionally(error->{
                SlamaonClient.LOG.debug("Public menu skin lookup unavailable for {}",name);return Optional.empty();
            }));
    }
    private static CompletableFuture<Optional<PlayerSkin>> downloadHttps(Remote remote){
        var mc=Minecraft.getInstance();URI uri=URI.create(remote.url);
        if(!"textures.minecraft.net".equalsIgnoreCase(uri.getHost())||!uri.getPath().matches("/texture/[a-fA-F0-9]{32,128}"))return CompletableFuture.completedFuture(Optional.empty());
        String hash=uri.getPath().substring("/texture/".length()).toLowerCase(Locale.ROOT);
        Proxy proxy=mc.getProxy();String proxyHost=System.getProperty("https.proxyHost");
        if(proxy==Proxy.NO_PROXY&&proxyHost!=null&&!proxyHost.isBlank())proxy=new Proxy(Proxy.Type.HTTP,new InetSocketAddress(proxyHost,Integer.getInteger("https.proxyPort",443)));
        var downloader=new SkinTextureDownloader(proxy,mc.getTextureManager(),mc);
        return downloader.downloadAndRegisterSkin(Identifier.fromNamespaceAndPath("slamaon","named_skin/"+hash),FabricLoader.getInstance().getConfigDir().resolve("menusalamon/skins/"+hash),"https://textures.minecraft.net"+uri.getRawPath(),true)
            .thenApply(texture->Optional.of(PlayerSkin.insecure(texture,null,null,remote.model)));
    }
    private static Remote profile(String name) {
        JsonObject found;
        try{found=get("https://api.mojang.com/users/profiles/minecraft/"+name);}
        catch(Exception e){found=get("https://api.minecraftservices.com/minecraft/profile/lookup/name/"+name);}
        String id=found.get("id").getAsString();if(!id.matches("[a-fA-F0-9]{32}"))throw new IllegalStateException("Invalid profile identifier");
        JsonObject full=get("https://sessionserver.mojang.com/session/minecraft/profile/"+id+"?unsigned=false");
        var values=ArrayListMultimap.<String,Property>create();String url=null;PlayerModelType model=PlayerModelType.WIDE;
        for(var element:full.getAsJsonArray("properties")) {
            var p=element.getAsJsonObject();if(!"textures".equals(p.get("name").getAsString()))continue;
            String value=p.get("value").getAsString();values.put("textures",new Property("textures",value,p.has("signature")?p.get("signature").getAsString():null));
            JsonObject data=JsonParser.parseString(new String(Base64.getDecoder().decode(value),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var skin=data.getAsJsonObject("textures").getAsJsonObject("SKIN");if(skin!=null){url=skin.get("url").getAsString();if(skin.has("metadata")&&"slim".equals(skin.getAsJsonObject("metadata").get("model").getAsString()))model=PlayerModelType.SLIM;}
        }
        if(url==null)throw new IllegalStateException("No skin installed");
        UUID uuid=UUID.fromString(id.substring(0,8)+"-"+id.substring(8,12)+"-"+id.substring(12,16)+"-"+id.substring(16,20)+"-"+id.substring(20));
        return new Remote(new GameProfile(uuid,found.get("name").getAsString(),new PropertyMap(values)),url,model);
    }
    private static JsonObject get(String url) {
        try {
            var response=HTTP.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(12)).GET().build(),HttpResponse.BodyHandlers.ofString());
            if(response.statusCode()!=200)throw new IllegalStateException("Profile unavailable");return JsonParser.parseString(response.body()).getAsJsonObject();
        }catch(InterruptedException e){Thread.currentThread().interrupt();throw new IllegalStateException("Interrupted");}
        catch(Exception e){throw new IllegalStateException("Skin lookup unavailable");}
    }
}
