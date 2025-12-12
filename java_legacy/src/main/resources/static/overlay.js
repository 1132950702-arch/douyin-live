// ========================================
// 抖音点赞感谢叠加层 JavaScript
// 上下浮动弹幕效果
// ========================================

class DanmakuOverlay {
    constructor() {
        this.ws = null;
        this.reconnectInterval = 3000; // 重连间隔(毫秒)
        this.colorIndex = 0; // 颜色索引
        this.config = {
            overlayIcon: null
        };

        this.init();
    }

    async init() {
        console.log('初始化弹幕叠加层...');

        // 先加载配置
        await this.loadConfig();

        // 连接 WebSocket
        this.connectWebSocket();

        // 页面关闭时断开连接
        window.addEventListener('beforeunload', () => {
            if (this.ws) {
                this.ws.close();
            }
        });
    }

    async loadConfig() {
        try {
            const res = await fetch('/api/config');
            if (res.ok) {
                this.config = await res.json();
                console.log('配置已加载:', this.config);
                // 可以在这里应用其他动态样式
            }
        } catch (e) {
            console.error('加载配置失败:', e);
        }
    }

    connectWebSocket() {
        // 使用当前主机名，兼容本地和局域网访问
        const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
        const wsUrl = `${protocol}//${window.location.host}/ws/likes`;
        console.log('连接WebSocket:', wsUrl);

        try {
            this.ws = new WebSocket(wsUrl);

            this.ws.onopen = () => {
                console.log('WebSocket连接成功！');
                this.updateStatus(true);
            };

            this.ws.onmessage = (event) => {
                // console.log('收到消息:', event.data);
                try {
                    const likeMessage = JSON.parse(event.data);
                    this.showDanmaku(likeMessage);
                } catch (error) {
                    console.error('解析消息失败:', error);
                }
            };

            this.ws.onerror = (error) => {
                console.error('WebSocket错误:', error);
                this.updateStatus(false);
            };

            this.ws.onclose = () => {
                console.log('WebSocket连接关闭，准备重连...');
                this.updateStatus(false);

                // 自动重连
                setTimeout(() => {
                    this.connectWebSocket();
                }, this.reconnectInterval);
            };
        } catch (error) {
            console.error('创建WebSocket失败:', error);
            this.updateStatus(false);

            // 重试连接
            setTimeout(() => {
                this.connectWebSocket();
            }, this.reconnectInterval);
        }
    }

    /**
     * 显示弹幕
     */
    showDanmaku(likeMessage) {
        const { nickname, count, thankMessage } = likeMessage;

        // 创建弹幕元素
        const danmakuElement = this.createDanmakuElement(nickname, thankMessage, count);

        // 获取容器（使用多轨道逻辑如果存在，或者直接添加到container）
        // 原有代码似乎没有完整的多轨道逻辑在 view_file 中显示，
        // 这里我实现一个简单的寻找空闲轨道或直接追加的逻辑
        // 假设HTML中有 .danmaku-track 元素

        const tracks = document.querySelectorAll('.danmaku-track');
        let container = document.getElementById('danmaku-container');

        if (tracks.length > 0) {
            // 简单的负载均衡：找子元素最少的轨道
            let bestTrack = tracks[0];
            let minCount = 1000;
            tracks.forEach(t => {
                if (t.childElementCount < minCount) {
                    minCount = t.childElementCount;
                    bestTrack = t;
                }
            });
            container = bestTrack;
        }

        if (!container) {
            console.error('找不到弹幕容器');
            return;
        }

        container.appendChild(danmakuElement);

        // 监听动画结束事件，移除元素
        // 注意：CSS动画必须设置了 animation 属性
        danmakuElement.addEventListener('animationend', () => {
            danmakuElement.remove();
        });

        // 保险起见，设置一个超时移除 (比如 15秒)
        setTimeout(() => {
            if (danmakuElement.isConnected) {
                danmakuElement.remove();
            }
        }, 15000);
    }

    /**
     * 创建弹幕DOM元素
     */
    createDanmakuElement(nickname, thankMessage, count) {
        const div = document.createElement('div');
        div.className = `danmaku-item color-${(this.colorIndex % 5) + 1}`;
        this.colorIndex++;

        // 构建弹幕内容
        // 优先使用自定义图标，否则使用默认小猫
        // 注意：如果config.overlayIcon是base64，直接作为src
        let iconSrc = this.config.overlayIcon || 'cat-icon.png';

        let content = `<img src="${iconSrc}" alt="icon" class="user-avatar" style="width: 48px; height: 48px; border-radius: 50%; object-fit: cover; margin-right: 8px;">`;
        content += `<div class="content">`;
        content += `<span class="nickname">${this.escapeHtml(nickname)}</span>`;
        content += `<span class="message">${this.escapeHtml(thankMessage)}</span>`;
        content += `</div>`;

        // 如果点赞数大于1，显示点赞数
        if (count > 1) {
            content += `<span class="count">×${count}</span>`;
        }

        div.innerHTML = content;
        return div;
    }

    /**
     * 更新连接状态指示器
     */
    updateStatus(connected) {
        const indicator = document.getElementById('status-indicator');
        if (indicator) {
            if (connected) {
                indicator.classList.add('connected');
                indicator.title = "已连接";
            } else {
                indicator.classList.remove('connected');
                indicator.title = "断开连接";
            }
        }
    }

    /**
     * HTML转义，防止XSS
     */
    escapeHtml(text) {
        if (!text) return '';
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }
}

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', () => {
    new DanmakuOverlay();
});
