package com.likenotifier.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 全局配置模型
 * 用于存储运行时可修改的配置，对应 config.json
 */
public class GlobalConfig {

    /**
     * 直播间URL
     */
    private String liveRoomUrl;

    /**
     * 感谢语列表
     */
    private List<String> thankMessages = new ArrayList<>();

    /**
     * 叠加层图标 (Base64字符串或图片路径)
     * 如果为空，则使用默认图标
     */
    private String overlayIcon;

    /**
     * 叠加层自定义样式
     * key: css变量名 (e.g. --text-color), value: 值
     */
    private Map<String, String> overlayStyles = new HashMap<>();

    public String getLiveRoomUrl() {
        return liveRoomUrl;
    }

    public void setLiveRoomUrl(String liveRoomUrl) {
        this.liveRoomUrl = liveRoomUrl;
    }

    public List<String> getThankMessages() {
        return thankMessages;
    }

    public void setThankMessages(List<String> thankMessages) {
        this.thankMessages = thankMessages;
    }

    public String getOverlayIcon() {
        return overlayIcon;
    }

    public void setOverlayIcon(String overlayIcon) {
        this.overlayIcon = overlayIcon;
    }

    public Map<String, String> getOverlayStyles() {
        return overlayStyles;
    }

    public void setOverlayStyles(Map<String, String> overlayStyles) {
        this.overlayStyles = overlayStyles;
    }
}
