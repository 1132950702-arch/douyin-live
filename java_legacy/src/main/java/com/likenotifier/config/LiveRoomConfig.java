package com.likenotifier.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * 直播间配置
 */
@Configuration
@ConfigurationProperties(prefix = "liveroom")
public class LiveRoomConfig {

    /**
     * 直播间URL
     */
    private String url;

    /**
     * 感谢语列表
     */
    private List<String> thankMessages = new ArrayList<>();

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public List<String> getThankMessages() {
        return thankMessages;
    }

    public void setThankMessages(List<String> thankMessages) {
        this.thankMessages = thankMessages;
    }
}
