package dev.slamaon.menu;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.User;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/** Authenticated Java profile API. Tokens stay in memory and go only to Minecraft's fixed HTTPS host. */
public final class AccountNameService {
    private static final String BASE="https://api.minecraftservices.com";
    private static final HttpClient HTTP=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).followRedirects(HttpClient.Redirect.NEVER).build();
    public static boolean valid(String name) { return name.matches("[A-Za-z0-9_]{3,16}"); }
    public static CompletableFuture<String> check(User user,String name) {
        return CompletableFuture.supplyAsync(()->{
            requireSession(user);if(!valid(name))throw new Failure("От 3 до 16 символов: латиница, цифры и _.");
            verifyProfile(user);
            JsonObject eligibility=request(user,"/minecraft/profile/namechange",false);
            if(!eligibility.has("nameChangeAllowed")||!eligibility.get("nameChangeAllowed").getAsBoolean())throw new Failure("Смена имени пока недоступна для аккаунта.");
            JsonObject available=request(user,"/minecraft/profile/name/"+name+"/available",false);
            if(!available.has("status")||!"AVAILABLE".equals(available.get("status").getAsString()))throw new Failure("Это имя занято или недоступно.");
            return name;
        });
    }
    public static CompletableFuture<String> change(User user,String name) {
        return CompletableFuture.supplyAsync(()->{
            requireSession(user);if(!valid(name))throw new Failure("Неверный формат имени.");
            verifyProfile(user);
            JsonObject result=request(user,"/minecraft/profile/name/"+name,true);
            if(!sameId(user,result)||!result.has("name")||!result.get("name").getAsString().equalsIgnoreCase(name))throw new Failure("Проверьте результат в профиле Minecraft и перезапустите игру.");
            return result.get("name").getAsString();
        });
    }
    private static void requireSession(User user) {
        String token=user.getAccessToken();
        if(token==null||token.isBlank()||token.equals("0"))throw new Failure("Войдите в лицензионный аккаунт через лаунчер.");
    }
    private static boolean sameId(User user,JsonObject profile) {
        return profile.has("id")&&profile.get("id").getAsString().replace("-","").equalsIgnoreCase(user.getProfileId().toString().replace("-",""));
    }
    private static void verifyProfile(User user) {
        if(!sameId(user,request(user,"/minecraft/profile",false)))throw new Failure("Сессия не совпадает с аккаунтом. Перезайдите через лаунчер.");
    }
    private static JsonObject request(User user,String path,boolean put) {
        var builder=HttpRequest.newBuilder(URI.create(BASE+path)).timeout(Duration.ofSeconds(12)).header("Authorization","Bearer "+user.getAccessToken()).header("Accept","application/json");
        var req=(put?builder.PUT(HttpRequest.BodyPublishers.noBody()):builder.GET()).build();
        try {
            var response=HTTP.send(req,HttpResponse.BodyHandlers.ofString());
            switch(response.statusCode()) {
                case 200 -> {return JsonParser.parseString(response.body()).getAsJsonObject();}
                case 204 -> {if(put)return request(user,"/minecraft/profile",false);throw new Failure("Служба вернула пустой ответ. Попробуйте позже.");}
                case 400 -> throw new Failure("Проверьте новое имя и срок доступности смены.");
                case 401 -> throw new Failure("Сессия истекла. Перезайдите через лаунчер.");
                case 403 -> throw new Failure("Смена имени недоступна для этой учётной записи.");
                case 429 -> throw new Failure("Слишком много запросов. Попробуйте позже.");
                default -> throw new Failure("Служба Minecraft недоступна. Попробуйте позже.");
            }
        } catch(Failure e) {throw e;} catch(InterruptedException e) {Thread.currentThread().interrupt();throw new Failure("Запрос прерван.");}
        catch(Exception e) {throw new Failure("Нет связи со службой Minecraft. Попробуйте позже.");}
    }
    public static String message(Throwable error) {
        Throwable e=error;while(e.getCause()!=null)e=e.getCause();
        return e instanceof Failure?e.getMessage():"Не удалось выполнить запрос. Попробуйте позже.";
    }
    private static final class Failure extends RuntimeException {Failure(String message){super(message);}}
}
