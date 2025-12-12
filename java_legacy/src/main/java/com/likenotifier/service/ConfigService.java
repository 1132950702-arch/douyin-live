package com.likenotifier.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.likenotifier.config.LiveRoomConfig;
import com.likenotifier.model.GlobalConfig;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 *配置服务
 * 负责 config.json 的加载和保存
 */
@Service
public class ConfigService {

    private static final Logger logger = LoggerFactory.getLogger(ConfigService.class);
    private static final String CONFIG_FILENAME = "config.json";

    private final ObjectMapper objectMapper;
    private final LiveRoomConfig initialConfig;

    private GlobalConfig currentConfig;
    private File configFile;

    public ConfigService(LiveRoomConfig initialConfig) {
        this.initialConfig = initialConfig;
        this.objectMapper = new ObjectMapper();
    }

    @PostConstruct
    public void init() {
        // 确定配置文件位置
        // 优先在当前工作目录查找 config.json
        configFile = new File(System.getProperty("user.dir"), CONFIG_FILENAME);
        
        loadConfig();
    }

    /**
     * 加载配置
     */
    public void loadConfig() {
        if (configFile.exists()) {
            try {
                currentConfig = objectMapper.readValue(configFile, GlobalConfig.class);
                logger.info("已加载配置文件: {}", configFile.getAbsolutePath());
            } catch (IOException e) {
                logger.error("加载配置文件失败，将使用默认配置: {}", e.getMessage());
                useDefaultConfig();
            }
        } else {
            logger.info("配置文件不存在，初始化为默认配置");
            useDefaultConfig();
            saveConfig(currentConfig); // 保存一份初始配置到磁盘
        }
    }

    /**
     * 使用 application.yml 中的默认配置
     */
    private void useDefaultConfig() {
        currentConfig = new GlobalConfig();
        currentConfig.setLiveRoomUrl(initialConfig.getUrl());
        // 复制列表，避免引用问题
        currentConfig.setThankMessages(new ArrayList<>(initialConfig.getThankMessages()));
        // 默认没有自定义图标和样式
    }

    /**
     * 获取当前配置
     */
    public GlobalConfig getConfig() {
        return currentConfig;
    }

    /**
     * 保存配置
     */
    public void saveConfig(GlobalConfig config) {
        this.currentConfig = config;
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(configFile, config);
            logger.info("配置已保存到: {}", configFile.getAbsolutePath());
        } catch (IOException e) {
            logger.error("保存配置文件失败: {}", e.getMessage(), e);
            throw new RuntimeException("无法保存配置文件", e);
        }
    }
}
