# 抖音直播点赞感谢叠加层系统

一个用于抖音直播的实时点赞感谢显示系统，可作为OBS浏览器源添加到直播画面中，以弹幕形式展示观众点赞感谢信息。

## ✨ 功能特点

- 🎯 **实时监听**：监听抖音直播间的点赞事件
- 💫 **弹幕显示**：以弹幕形式在直播画面上显示感谢信息
- 🎨 **多彩样式**：支持多种渐变色主题，自动轮换
- 🔄 **自动重连**：WebSocket自动重连，确保稳定性
- ⚡ **性能优化**：多轨道弹幕系统，避免重叠，自动清理
- 🎯 **透明背景**：完全透明，完美融入直播画面

## 📋 前置要求

- Java 17 或更高版本
- Maven 3.6+
- OBS Studio 或抖音直播伴侣

## 🚀 快速开始

### 1. 配置直播间URL

编辑 `src/main/resources/application.yml` 文件，修改你的直播间地址：

```yaml
liveroom:
  url: "https://live.douyin.com/你的房间号"
```

### 2. 自定义感谢语（可选）

在同一文件中，你可以自定义感谢语列表：

```yaml
liveroom:
  thank-messages:
    - "颜值+1"
    - "实力+1"
    - "魅力+1"
    - "人气+1"
    - "才艺+1"
```

### 3. 启动应用

#### macOS/Linux:
```bash
chmod +x run.sh
./run.sh
```

#### Windows:
```bash
mvnw.cmd spring-boot:run
```

#### 或者使用Maven:
```bash
mvn clean package
java -jar target/douyin-like-notifier-1.0.0.jar
```

启动成功后，你会看到：
```
===========================================
抖音直播点赞感谢系统已启动！
请在OBS中添加浏览器源: http://localhost:8080/overlay.html
===========================================
```

## 🎬 在OBS中添加叠加层

### 步骤详解：

1. **打开OBS Studio**

2. **添加浏览器源**
   - 在"来源"面板点击 `+` 按钮
   - 选择"浏览器"
   - 给源命名（如："点赞感谢"）

3. **配置浏览器源**
   - URL: `http://localhost:8080/overlay.html`
   - 宽度: `1920`
   - 高度: `1080`
   - ✅ 勾选"当源不可见时关闭"（可选）
   - ✅ 勾选"刷新时不刷新浏览器"（推荐）

4. **调整位置和大小**
   - 将浏览器源拖动到你想要的位置
   - 调整大小以适应你的直播画面
   - 确保它在直播画面上方

5. **开始直播**
   - 当观众点赞时，会自动显示弹幕感谢信息

### 在抖音直播伴侣中使用：

抖音直播伴侣也支持添加网页源，步骤类似：

1. 点击"添加素材" → "网页"
2. 输入URL: `http://localhost:8080/overlay.html`
3. 调整位置和大小

## 🎨 自定义样式

### 修改弹幕位置

编辑 `src/main/resources/static/overlay.css`，修改轨道位置：

```css
.danmaku-track[data-track="0"] { top: 50px; }   /* 第1条轨道 */
.danmaku-track[data-track="1"] { top: 150px; }  /* 第2条轨道 */
.danmaku-track[data-track="2"] { top: 250px; }  /* 第3条轨道 */
/* ... 可以调整为你想要的位置 */
```

### 修改弹幕速度

在 `overlay.css` 中找到动画设置：

```css
animation: danmaku-scroll 10s linear forwards;  /* 10s = 弹幕滚动时长 */
```

将 `10s` 改为你想要的时长（数字越小，速度越快）

### 修改弹幕大小

在 `overlay.css` 中：

```css
.danmaku-item {
    font-size: 42px;  /* 调整字体大小 */
    padding: 12px 24px;  /* 调整内边距 */
}
```

## 🔧 故障排除

### 问题1: WebSocket连接失败

- **现象**：右上角小圆点是红色
- **解决**：
  1. 确认后端服务已启动（检查终端输出）
  2. 确认端口8080未被占用
  3. 检查防火墙设置

### 问题2: 没有显示弹幕

- **可能原因**：
  1. 直播间URL配置错误
  2. 直播间还未开播
  3. 没有观众点赞
- **解决**：
  1. 检查 `application.yml` 中的直播间URL
  2. 确认直播已开始
  3. 查看后端日志确认是否收到点赞事件

### 问题3: OBS中看不到叠加层

- **解决**：
  1. 确认浏览器源URL正确
  2. 检查浏览器源是否在最上层
  3. 尝试刷新浏览器源（右键 → 刷新）

### 问题4: 弹幕重叠

- **解决**：系统已自动处理轨道分配，如果仍有重叠，可以在 `overlay.js` 中增加轨道数量或调整 `maxDanmakuPerTrack`

## 📁 项目结构

```
点赞互动/
├── pom.xml                          # Maven配置
├── src/
│   └── main/
│       ├── java/
│       │   └── com/likenotifier/
│       │       ├── Application.java              # 主应用
│       │       ├── config/
│       │       │   ├── LiveRoomConfig.java       # 直播间配置
│       │       │   └── WebSocketConfig.java      # WebSocket配置
│       │       ├── handler/
│       │       │   └── LikeNotificationHandler.java  # WebSocket处理器
│       │       ├── model/
│       │       │   └── LikeMessage.java          # 点赞消息模型
│       │       └── service/
│       │           └── LiveRoomWatcherService.java   # 直播间监听服务
│       └── resources/
│           ├── application.yml      # 应用配置
│           └── static/
│               ├── overlay.html     # 叠加层HTML
│               ├── overlay.css      # 叠加层样式
│               └── overlay.js       # 叠加层逻辑
└── run.sh                          # 启动脚本
```

## 🙏 致谢

本项目使用了以下开源库：

- [live-room-watcher](https://github.com/scx567888/live-room-watcher) - 直播间监听核心库
- [Spring Boot](https://spring.io/projects/spring-boot) - 后端框架

## 📝 许可证

MIT License

## 🤝 贡献

欢迎提交Issue和Pull Request！

## 💬 联系方式

如有问题，请在GitHub开Issue。

---

**祝你直播愉快！🎉**
