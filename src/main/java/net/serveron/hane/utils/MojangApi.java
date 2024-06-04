package net.serveron.hane.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;

public class MojangApi {
    private static final HttpClient client;

    static {
        client = HttpClient.newBuilder().build();
    }

    public static Optional<String> getUsernameFromUuid(String uuid){
        HttpRequest.Builder request = HttpRequest
                .newBuilder(URI.create("https://api.mojang.com/user/profile/"+uuid))
                .timeout(Duration.ofSeconds(5))
                .GET();
        try {
            HttpResponse<String> response = client.send(request.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if(response.statusCode() < 200 || response.statusCode() >= 300) {
                return Optional.empty();
            } else {
                String json = response.body();
                JsonElement jsonElement = JsonParser.parseString(json);
                return Optional.of(jsonElement.getAsJsonObject().get("name").getAsString());
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public static Optional<String> getUuidFromUsername(String username){
        HttpRequest.Builder request = HttpRequest
                .newBuilder(URI.create("https://api.mojang.com/users/profiles/minecraft/"+username))
                .timeout(Duration.ofSeconds(5))
                .GET();
        try{
            HttpResponse<String> response = client.send(request.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return Optional.empty();
            } else {
                String json = response.body();
                JsonElement jsonElement = JsonParser.parseString(json);
                String uuid = jsonElement.getAsJsonObject().get("id").getAsString();
                return Optional.of(uuid.substring(0,8)+"-"+uuid.substring(8,12)+"-"+uuid.substring(12,16)+"-"+uuid.substring(16,20)+"-"+uuid.substring(20,32));
            }
        } catch (Exception e){
            e.printStackTrace();
            return Optional.empty();
        }
    }
}
