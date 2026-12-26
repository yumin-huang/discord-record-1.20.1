package net.yumin.discord_record;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class DiscordWebhook {
    private static final int MAX_WAITING = 1000;        // 每個網址最多排幾則，超過時捨棄最舊的
    private static final int MAX_ATTEMPTS = 5;
    private static final double MAX_RETRY_SECONDS = 60; // Discord 要求等更久時直接放棄
    private static final int FLUSH_SECONDS = 5;

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    // 每個網址各自排隊，一次只傳一則，順序才不會亂，也不會因為其中一個頻道太忙而影響其他頻道
    private static final Map<String, ExecutorService> QUEUES = new ConcurrentHashMap<>();

    public static void sendMessage(String webhookUrl, String message) {
        JsonObject payload = new JsonObject();
        payload.addProperty("content", message);

        send(webhookUrl, payload);
    }

    public static void sendEmbed(String webhookUrl, String title, String description, int color) {
        JsonObject embed = new JsonObject();
        embed.addProperty("title", title);
        embed.addProperty("description", description);
        embed.addProperty("color", color);

        JsonArray embeds = new JsonArray();
        embeds.add(embed);

        JsonObject payload = new JsonObject();
        payload.add("embeds", embeds);

        send(webhookUrl, payload);
    }

    // 伺服器關閉時呼叫，等還沒傳完的訊息傳完，最多等 FLUSH_SECONDS 秒
    public static void flush() {
        List<ExecutorService> queues = new ArrayList<>(QUEUES.values());
        QUEUES.clear();
        queues.forEach(ExecutorService::shutdown);

        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(FLUSH_SECONDS);
        try {
            for (ExecutorService queue : queues) {
                if (!queue.awaitTermination(deadline - System.nanoTime(), TimeUnit.NANOSECONDS)) {
                    DiscordRecord.LOGGER.warn("伺服器關閉前還有 Discord 訊息沒有傳完");
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            queues.forEach(ExecutorService::shutdownNow);
        }
    }

    private static void send(String webhookUrl, JsonObject payload) {
        if (webhookUrl == null || webhookUrl.isBlank()) return;

        // 不讓訊息裡的 @everyone、@here 等文字變成真的通知
        JsonObject allowedMentions = new JsonObject();
        allowedMentions.add("parse", new JsonArray());
        payload.add("allowed_mentions", allowedMentions);

        String url = webhookUrl.strip();
        String body = payload.toString();
        QUEUES.computeIfAbsent(url, key -> newQueue()).execute(() -> post(url, body));
    }

    private static ExecutorService newQueue() {
        return new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>(MAX_WAITING),
                task -> {
                    Thread thread = new Thread(task, "Discord Record");
                    thread.setDaemon(true);
                    return thread;
                },
                (task, queue) -> {
                    if (queue.isShutdown()) return;
                    DiscordRecord.LOGGER.warn("等待傳送的 Discord 訊息太多，已捨棄最舊的一則");
                    queue.getQueue().poll();
                    queue.execute(task);
                });
    }

    // 紀錄檔不能出現網址，拿到網址的人都可以在頻道發訊息
    private static void post(String url, String body) {
        HttpRequest request;
        try {
            request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
        } catch (IllegalArgumentException e) {
            DiscordRecord.LOGGER.error("Discord Webhook 網址無效，請檢查設定檔");
            return;
        }

        try {
            for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
                HttpResponse<Void> response = CLIENT.send(request, HttpResponse.BodyHandlers.discarding());
                int status = response.statusCode();
                if (status >= 200 && status < 300) return;

                double wait = status == 429 ? retryAfter(response) : Double.MAX_VALUE;
                if (wait > MAX_RETRY_SECONDS || attempt == MAX_ATTEMPTS) {
                    DiscordRecord.LOGGER.error("Discord Webhook 發送失敗，HTTP 狀態碼: {}", status);
                    return;
                }
                Thread.sleep((long) Math.ceil(wait * 1000));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            DiscordRecord.LOGGER.error("Discord Webhook 發送異常: {}", e.getClass().getSimpleName());
        }
    }

    // 傳送太頻繁時，Discord 會在 Retry-After 告知要等幾秒
    private static double retryAfter(HttpResponse<?> response) {
        try {
            return Math.max(0, Double.parseDouble(response.headers().firstValue("Retry-After").orElse("1")));
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
