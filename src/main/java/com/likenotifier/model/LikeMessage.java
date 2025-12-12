package com.likenotifier.model;

/**
 * 点赞消息模型
 */
public class LikeMessage {

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 点赞数量
     */
    private long count;

    /**
     * 感谢语
     */
    private String thankMessage;

    /**
     * 时间戳
     */
    private long timestamp;

    public LikeMessage() {
    }

    public LikeMessage(String nickname, long count, String thankMessage) {
        this.nickname = nickname;
        this.count = count;
        this.thankMessage = thankMessage;
        this.timestamp = System.currentTimeMillis();
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    public String getThankMessage() {
        return thankMessage;
    }

    public void setThankMessage(String thankMessage) {
        this.thankMessage = thankMessage;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
