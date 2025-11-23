package com.mcrecord.input.data;

/**
 * 键盘事件数据类
 */
public class KeyboardEvent extends InputEvent {

    private final int keyCode;       // LWJGL键码
    private final boolean pressed;   // true=按下, false=释放
    private final char character;    // 按键字符
    private final String keyName;    // 按键名称

    public KeyboardEvent(long timestamp, int keyCode, boolean pressed, char character, String keyName) {
        super(timestamp, EventType.KEYBOARD);
        this.keyCode = keyCode;
        this.pressed = pressed;
        this.character = character;
        this.keyName = keyName;
    }

    public int getKeyCode() {
        return keyCode;
    }

    public boolean isPressed() {
        return pressed;
    }

    public char getCharacter() {
        return character;
    }

    public String getKeyName() {
        return keyName;
    }

    @Override
    public String toJson() {
        return String.format(
            "{\"type\":\"keyboard\",\"timestamp\":%d,\"keyCode\":%d,\"pressed\":%b,\"character\":\"%s\",\"keyName\":\"%s\"}",
            timestamp, keyCode, pressed, escapeChar(character), keyName
        );
    }

    @Override
    public String getDescription() {
        return String.format("[%dms] 键盘 %s %s", timestamp, keyName, pressed ? "按下" : "释放");
    }

    private String escapeChar(char c) {
        if (c == '"') return "\\\"";
        if (c == '\\') return "\\\\";
        if (c == '\n') return "\\n";
        if (c == '\r') return "\\r";
        if (c == '\t') return "\\t";
        if (c < 32) return "";
        return String.valueOf(c);
    }
}
