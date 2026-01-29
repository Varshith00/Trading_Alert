package com.tradealert.notifiers;

import com.tradealert.config.TelegramConfig;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Component
public class TelegramNotifier implements Notifier {

    private static final Logger logger = LoggerFactory.getLogger(TelegramNotifier.class);
    private final OkHttpClient httpClient;
    private final TelegramConfig config;

    public TelegramNotifier(TelegramConfig config) {
        this.config = config;
        this.httpClient = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build();
    }

    @Override
    public void sendNotification(String message) {
        if (!config.isEnabled()) {
            logger.info("Telegram disabled, skipping notification: {}", message);
            return;
        }

        String url = String.format(
            "https://api.telegram.org/bot%s/sendMessage",
            config.getBotToken()
        );

        String encodedMessage = URLEncoder.encode(message, StandardCharsets.UTF_8);
        RequestBody body = new FormBody.Builder()
            .add("chat_id", config.getChatId())
            .add("text", message)
            .add("parse_mode", "HTML")
            .build();

        Request request = new Request.Builder()
            .url(url)
            .post(body)
            .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (response.isSuccessful()) {
                logger.info("Telegram notification sent successfully");
            } else {
                logger.error("Failed to send Telegram notification: status={}", response.code());
            }
        } catch (IOException e) {
            logger.error("Error sending Telegram notification: {}", e.getMessage());
        }
    }
}
