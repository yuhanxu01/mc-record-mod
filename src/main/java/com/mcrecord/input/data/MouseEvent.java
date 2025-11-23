package com.mcrecord.input.data;

/**
 * 鼠标事件数据类
 */
public class MouseEvent extends InputEvent {

    /**
     * 鼠标事件类型
     */
    public enum MouseEventType {
        CLICK,  // 点击（按下/释放）
        MOVE,   // 移动
        SCROLL  // 滚轮
    }

    private final MouseEventType mouseEventType;
    private final int button;        // 鼠标按钮 (0=左键, 1=右键, 2=中键, -1=无按钮)
    private final boolean pressed;   // 是否按下
    private final int x;             // X坐标
    private final int y;             // Y坐标
    private final int scrollDelta;   // 滚轮增量

    public MouseEvent(long timestamp, MouseEventType mouseEventType, int button,
                     boolean pressed, int x, int y, int scrollDelta) {
        super(timestamp, EventType.MOUSE);
        this.mouseEventType = mouseEventType;
        this.button = button;
        this.pressed = pressed;
        this.x = x;
        this.y = y;
        this.scrollDelta = scrollDelta;
    }

    public MouseEventType getMouseEventType() {
        return mouseEventType;
    }

    public int getButton() {
        return button;
    }

    public boolean isPressed() {
        return pressed;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getScrollDelta() {
        return scrollDelta;
    }

    public String getButtonName() {
        switch (button) {
            case 0: return "左键";
            case 1: return "右键";
            case 2: return "中键";
            default: return "按钮" + button;
        }
    }

    @Override
    public String toJson() {
        return String.format(
            "{\"type\":\"mouse\",\"timestamp\":%d,\"mouseType\":\"%s\",\"button\":%d,\"pressed\":%b,\"x\":%d,\"y\":%d,\"scroll\":%d}",
            timestamp, mouseEventType.name(), button, pressed, x, y, scrollDelta
        );
    }

    @Override
    public String getDescription() {
        switch (mouseEventType) {
            case CLICK:
                return String.format("[%dms] 鼠标 %s %s 位置(%d,%d)",
                    timestamp, getButtonName(), pressed ? "按下" : "释放", x, y);
            case MOVE:
                return String.format("[%dms] 鼠标移动到 (%d,%d)", timestamp, x, y);
            case SCROLL:
                return String.format("[%dms] 鼠标滚轮 %d", timestamp, scrollDelta);
            default:
                return String.format("[%dms] 鼠标事件", timestamp);
        }
    }
}
