package com.likenotifier.controller;

import com.likenotifier.model.GlobalConfig;
import com.likenotifier.service.ConfigService;
import com.likenotifier.service.LiveRoomWatcherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ConfigController {

    private final ConfigService configService;
    private final LiveRoomWatcherService liveRoomWatcherService;

    public ConfigController(ConfigService configService, LiveRoomWatcherService liveRoomWatcherService) {
        this.configService = configService;
        this.liveRoomWatcherService = liveRoomWatcherService;
    }

    @GetMapping("/config")
    public ResponseEntity<GlobalConfig> getConfig() {
        return ResponseEntity.ok(configService.getConfig());
    }

    @PostMapping("/config")
    public ResponseEntity<Void> updateConfig(@RequestBody GlobalConfig newConfig) {
        GlobalConfig oldConfig = configService.getConfig();
        boolean urlChanged = !oldConfig.getLiveRoomUrl().equals(newConfig.getLiveRoomUrl());

        configService.saveConfig(newConfig);

        if (urlChanged) {
            liveRoomWatcherService.restartWatching();
        }

        return ResponseEntity.ok().build();
    }

    @PostMapping("/upload-icon")
    public ResponseEntity<Map<String, String>> uploadIcon(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            // 将文件转换为Base64字符串存储，这样打包后也方便携带
            // 对于大文件这不是最佳实践，但对于小图标标来说最简单且便携
            byte[] bytes = file.getBytes();
            String base64 = "data:" + file.getContentType() + ";base64," + Base64.getEncoder().encodeToString(bytes);
            
            // 更新配置中的图标
            GlobalConfig config = configService.getConfig();
            config.setOverlayIcon(base64);
            configService.saveConfig(config);

            return ResponseEntity.ok(Map.of("url", base64));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
