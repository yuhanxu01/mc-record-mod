package com.mcrecord.input;

import com.mcrecord.core.MCRecordMod;
import com.mcrecord.core.config.ModConfig;
import com.mcrecord.input.data.InputEvent;
import com.mcrecord.input.data.KeyboardEvent;
import com.mcrecord.input.data.MouseEvent;
import com.mcrecord.storage.RecordStorage;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent.KeyInputEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent.MouseInputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.List;

/**
 * 输入记录器
 * 负责捕获和记录键盘/鼠标输入事件
 */
public class InputRecorder {

    private final RecordStorage storage;
    private final List<InputEvent> eventBuffer;
    private boolean isRecording = false;
    private long recordingStartTime = 0;

    // 鼠标位置追踪
    private int lastMouseX = 0;
    private int lastMouseY = 0;

    public InputRecorder(RecordStorage storage) {
        this.storage = storage;
        this.eventBuffer = new ArrayList<>();
    }

    /**
     * 开始录制
     */
    public void startRecording() {
        if (!isRecording) {
            isRecording = true;
            recordingStartTime = System.currentTimeMillis();
            eventBuffer.clear();
            MCRecordMod.LOGGER.info("输入录制已开始");
        }
    }

    /**
     * 停止录制并保存
     */
    public void stopRecording() {
        if (isRecording) {
            isRecording = false;
            storage.saveInputEvents(eventBuffer, recordingStartTime);
            MCRecordMod.LOGGER.info("输入录制已停止，共记录 {} 个事件", eventBuffer.size());
            eventBuffer.clear();
        }
    }

    /**
     * 切换录制状态
     */
    public void toggleRecording() {
        if (isRecording) {
            stopRecording();
        } else {
            startRecording();
        }
    }

    public boolean isRecording() {
        return isRecording;
    }

    /**
     * 键盘输入事件处理
     */
    @SubscribeEvent
    public void onKeyInput(KeyInputEvent event) {
        if (!isRecording || !ModConfig.enableKeyboardRecording) {
            return;
        }

        int keyCode = Keyboard.getEventKey();
        boolean pressed = Keyboard.getEventKeyState();
        char character = Keyboard.getEventCharacter();
        long timestamp = System.currentTimeMillis() - recordingStartTime;

        KeyboardEvent keyEvent = new KeyboardEvent(
            timestamp,
            keyCode,
            pressed,
            character,
            Keyboard.getKeyName(keyCode)
        );

        eventBuffer.add(keyEvent);
        MCRecordMod.LOGGER.debug("记录键盘事件: {} - {}", keyEvent.getKeyName(), pressed ? "按下" : "释放");
    }

    /**
     * 鼠标输入事件处理
     */
    @SubscribeEvent
    public void onMouseInput(MouseInputEvent event) {
        if (!isRecording || !ModConfig.enableMouseRecording) {
            return;
        }

        int button = Mouse.getEventButton();
        boolean pressed = Mouse.getEventButtonState();
        int dWheel = Mouse.getEventDWheel();
        int x = Mouse.getEventX();
        int y = Mouse.getEventY();
        long timestamp = System.currentTimeMillis() - recordingStartTime;

        // 记录鼠标点击事件
        if (button != -1) {
            MouseEvent mouseEvent = new MouseEvent(
                timestamp,
                MouseEvent.MouseEventType.CLICK,
                button,
                pressed,
                x, y,
                0
            );
            eventBuffer.add(mouseEvent);
            MCRecordMod.LOGGER.debug("记录鼠标点击: 按钮{} - {}", button, pressed ? "按下" : "释放");
        }

        // 记录滚轮事件
        if (dWheel != 0) {
            MouseEvent scrollEvent = new MouseEvent(
                timestamp,
                MouseEvent.MouseEventType.SCROLL,
                -1,
                false,
                x, y,
                dWheel
            );
            eventBuffer.add(scrollEvent);
            MCRecordMod.LOGGER.debug("记录鼠标滚轮: {}", dWheel);
        }
    }

    /**
     * 每tick记录鼠标移动（如果启用）
     */
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isRecording || !ModConfig.enableMouseMovementRecording) {
            return;
        }

        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        int currentX = Mouse.getX();
        int currentY = Mouse.getY();

        // 只有位置改变时才记录
        if (currentX != lastMouseX || currentY != lastMouseY) {
            long timestamp = System.currentTimeMillis() - recordingStartTime;
            MouseEvent moveEvent = new MouseEvent(
                timestamp,
                MouseEvent.MouseEventType.MOVE,
                -1,
                false,
                currentX, currentY,
                0
            );
            eventBuffer.add(moveEvent);

            lastMouseX = currentX;
            lastMouseY = currentY;
        }
    }

    /**
     * 获取当前录制的事件数量
     */
    public int getEventCount() {
        return eventBuffer.size();
    }

    /**
     * 获取录制持续时间（毫秒）
     */
    public long getRecordingDuration() {
        if (!isRecording) {
            return 0;
        }
        return System.currentTimeMillis() - recordingStartTime;
    }
}
