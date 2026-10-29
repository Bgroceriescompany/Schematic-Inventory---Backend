package com.bgroceries.mapping.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("telegram")
public record TelegramProperties(
        @DefaultValue("false") boolean enabled,
        @DefaultValue("") String botToken,
        @DefaultValue("") String chatId,
        @DefaultValue("true") boolean activityEnabled,
        @DefaultValue("Asia/Bangkok") java.time.ZoneId timezone) {
    public boolean configured() {
        return enabled && botToken != null && !botToken.isBlank() && chatId != null && !chatId.isBlank();
    }

    // Never expose the bot token through record diagnostics.
    @Override public String toString() {
        return "TelegramProperties[enabled=" + enabled + ", botToken=REDACTED]";
    }
}
