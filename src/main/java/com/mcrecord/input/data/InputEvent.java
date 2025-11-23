package com.mcrecord.input.data;

/**
 * 输入事件基类
 * 所有输入事件（键盘、鼠标等）都继承自此类
 */
public abstract class InputEvent {

    /**
     * 事件类型枚举
     */
    public enum EventType {
        KEYBOARD,
        MOUSE
    }

    protected final long timestamp;      // 相对于录制开始的时间戳（毫秒）
    protected final EventType eventType;

    public InputEvent(long timestamp, EventType eventType) {
        this.timestamp = timestamp;
        this.eventType = eventType;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public EventType getEventType() {
        return eventType;
    }

    /**
     * 将事件序列化为JSON字符串
     */
    public abstract String toJson();

    /**
     * 获取事件的简要描述
     */
    public abstract String getDescription();
}
