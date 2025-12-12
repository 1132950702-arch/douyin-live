package com.likenotifier;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 抖音直播点赞感谢叠加层系统
 * 主应用入口
 */
@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        System.out.println("===========================================");
        System.out.println("抖音直播点赞感谢系统已启动！");
        System.out.println("请在OBS中添加浏览器源: http://localhost:8080/overlay.html");
        System.out.println("===========================================");
    }
}
