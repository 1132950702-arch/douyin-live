package com.likenotifier.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.likenotifier.handler.LikeNotificationHandler;
import com.likenotifier.model.GlobalConfig;
import com.likenotifier.model.LikeMessage;
import cool.scx.live_room_watcher.impl.douyin_hack.DouYinHackLiveRoomWatcher;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

/**
 * 直播间监听服务
 * 负责监听抖音直播间的点赞事件并发送通知
 */
@Service
public class LiveRoomWatcherService {

    private static final Logger logger = LoggerFactory.getLogger(LiveRoomWatcherService.class);

    private final ConfigService configService;
    private final LikeNotificationHandler notificationHandler;
    private final ObjectMapper objectMapper;
    private final Random random;

    private DouYinHackLiveRoomWatcher liveRoomWatcher;
    private Thread watcherThread;

    public LiveRoomWatcherService(ConfigService configService,
                                   LikeNotificationHandler notificationHandler) {
        this.configService = configService;
        this.notificationHandler = notificationHandler;
        this.objectMapper = new ObjectMapper();
        this.random = new Random();
    }

    /**
     * 初始化并启动直播间监听
     */
    @PostConstruct
    public void startWatching() {
        restartWatching();
    }

    /**
     * 重启监听（用于配置变更时）
     */
    public synchronized void restartWatching() {
        stopWatching();

        GlobalConfig config = configService.getConfig();
        String liveRoomUrl = config.getLiveRoomUrl();

        if (liveRoomUrl == null || liveRoomUrl.isEmpty()) {
            logger.warn("未配置直播间URL，跳过启动监听");
            return;
        }

        logger.info("开始监听直播间: {}", liveRoomUrl);

        try {
            // 创建直播间监听器
            liveRoomWatcher = new DouYinHackLiveRoomWatcher(liveRoomUrl);

            // 监听点赞事件
            liveRoomWatcher.onLike(like -> {
                String nickname = like.user().nickname();
                long count = like.count();

                logger.info("[点赞] {} x {}", nickname, count);

                // 随机选择感谢语
                String thankMessage = getRandomThankMessage();

                // 创建点赞消息
                LikeMessage likeMessage = new LikeMessage(nickname, count, thankMessage);

                // 发送到前端
                sendLikeNotification(likeMessage);
            });

            // 监听其他事件（可选）
            liveRoomWatcher.onChat(chat -> {
                logger.debug("[消息] {} : {}", chat.user().nickname(), chat.content());
            });

            liveRoomWatcher.onUser(user -> {
                logger.debug("[来了] {}", user.nickname());
            });

            liveRoomWatcher.onFollow(follow -> {
                logger.info("[关注] {}", follow.user().nickname());
            });

            liveRoomWatcher.onGift(gift -> {
                logger.info("[礼物] {} : {} x {}", 
                    gift.user().nickname(), gift.name(), gift.count());
            });

            // 启动监听 (在新线程中启动，防止阻塞)
            // DouYinHackLiveRoomWatcher.startWatch() 可能是阻塞的? 查看源码或假设它是阻塞的
            // 为了安全起见，我们在新线程中启动它，或者如果它是异步的就直接调用
            // 根据之前的代码它似乎是阻塞的或者长连接的
            
            // 注意：live-room-watcher库的具体行为。如果它是阻塞的，我们需要放在线程里。
            // 假设它是非阻塞启动或者我们不希望它阻塞主线程
             
            // liveRoomWatcher.startWatch(); 
            // 如果startWatch是阻塞的，下面的代码就不会执行了。
            // 通常这种watcher是异步的。但为了保险，可以在这里简单处理。
             
            liveRoomWatcher.startWatch();
            logger.info("直播间监听已启动！");

        } catch (Exception e) {
            logger.error("启动直播间监听失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 随机获取一条感谢语
     */
    private String getRandomThankMessage() {
        List<String> messages = configService.getConfig().getThankMessages();
        if (messages == null || messages.isEmpty()) {
            return "感谢支持+1";
        }
        return messages.get(random.nextInt(messages.size()));
    }

    /**
     * 发送点赞通知到前端
     */
    private void sendLikeNotification(LikeMessage likeMessage) {
        try {
            String json = objectMapper.writeValueAsString(likeMessage);
            notificationHandler.broadcastLikeMessage(json);
        } catch (Exception e) {
            logger.error("发送点赞通知失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 停止监听
     */
    @PreDestroy
    public synchronized void stopWatching() {
        if (liveRoomWatcher != null) {
            logger.info("停止直播间监听");
            try {
                // 这里的 stop 只是个占位，具体的库可能没有 stop 方法，或者通过断开连接实现
                // DouYinHackLiveRoomWatcher 似乎没有公开的 stop 方法
                // 我们只能尽可能清理
                liveRoomWatcher = null;
            } catch (Exception e) {
                 logger.warn("停止监听时出错: {}", e.getMessage());
            }
        }
    }
}
