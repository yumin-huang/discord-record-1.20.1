package net.yumin.discord_record;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class DiscordWebhook {
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public static void sendMessage(String webhookUrl, String message) {
        if (webhookUrl == null || webhookUrl.trim().isEmpty()) return;

        JsonObject payload = new JsonObject();
        payload.addProperty("content", message);

        sendHttpRequest(webhookUrl, payload.toString());
    }

    public static void sendEmbed(String webhookUrl, String title, String description, int color) {
        if (webhookUrl == null || webhookUrl.trim().isEmpty()) return;

        JsonObject embed = new JsonObject();
        embed.addProperty("title", title);
        embed.addProperty("description", description);
        embed.addProperty("color", color);

        JsonArray embeds = new JsonArray();
        embeds.add(embed);

        JsonObject payload = new JsonObject();
        payload.add("embeds", embeds);

        sendHttpRequest(webhookUrl, payload.toString());
    }

    private static void sendHttpRequest(String webhookUrl, String jsonBody) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(webhookUrl))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(response -> {
                        if (response.statusCode() < 200 || response.statusCode() >= 300) {
                            DiscordRecord.LOGGER.error("Discord Webhook 發送失敗，HTTP 狀態碼: {}", response.statusCode());
                        }
                    })
                    .exceptionally(throwable -> {
                        DiscordRecord.LOGGER.error("Discord Webhook 發送異常:", throwable);
                        return null;
                    });
        } catch (Exception e) {
            DiscordRecord.LOGGER.error("無效的 Discord Webhook URL: {}", webhookUrl);
        }
    }
}