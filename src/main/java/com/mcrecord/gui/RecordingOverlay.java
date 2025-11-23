package com.mcrecord.gui;

import com.mcrecord.core.MCRecordMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * 录制状态叠加层
 * 在游戏画面上显示录制状态信息
 */
public class RecordingOverlay {

    private static String currentMessage = "";
    private static long messageShowTime = 0;
    private static final long MESSAGE_DURATION = 2000; // 消息显示时间（毫秒）

    private static RecordingOverlay instance;

    public static void init() {
        instance = new RecordingOverlay();
        MinecraftForge.EVENT_BUS.register(instance);
    }

    /**
     * 显示临时消息
     */
    public static void showMessage(String message) {
        currentMessage = message;
        messageShowTime = System.currentTimeMillis();
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer fontRenderer = mc.fontRenderer;
        ScaledResolution resolution = new ScaledResolution(mc);

        int screenWidth = resolution.getScaledWidth();
        int y = 5;

        // 显示录制状态
        boolean inputRecording = MCRecordMod.instance.getInputRecorder().isRecording();
        boolean screenRecording = MCRecordMod.instance.getScreenRecorder().isRecording();

        if (inputRecording || screenRecording) {
            // 显示录制指示器（红点）
            String indicator = "\u25CF "; // 红色圆点
            String statusText = "REC";

            if (inputRecording && screenRecording) {
                statusText = "REC [输入+屏幕]";
            } else if (inputRecording) {
                statusText = "REC [输入]";
            } else {
                statusText = "REC [屏幕]";
            }

            // 闪烁效果
            long time = System.currentTimeMillis();
            boolean blink = (time / 500) % 2 == 0;

            if (blink) {
                int x = screenWidth - fontRenderer.getStringWidth(statusText) - 10;
                fontRenderer.drawStringWithShadow(statusText, x, y, 0xFF5555);
            }

            // 显示统计信息
            y += 12;
            if (inputRecording) {
                int eventCount = MCRecordMod.instance.getInputRecorder().getEventCount();
                long duration = MCRecordMod.instance.getInputRecorder().getRecordingDuration();
                String info = String.format("事件: %d | 时长: %s", eventCount, formatDuration(duration));
                int x = screenWidth - fontRenderer.getStringWidth(info) - 10;
                fontRenderer.drawStringWithShadow(info, x, y, 0xAAAAAA);
                y += 10;
            }

            if (screenRecording) {
                int frameCount = MCRecordMod.instance.getScreenRecorder().getScreenshotCount();
                long duration = MCRecordMod.instance.getScreenRecorder().getRecordingDuration();
                String info = String.format("帧数: %d | 时长: %s", frameCount, formatDuration(duration));
                int x = screenWidth - fontRenderer.getStringWidth(info) - 10;
                fontRenderer.drawStringWithShadow(info, x, y, 0xAAAAAA);
            }
        }

        // 显示临时消息
        if (!currentMessage.isEmpty()) {
            long elapsed = System.currentTimeMillis() - messageShowTime;
            if (elapsed < MESSAGE_DURATION) {
                // 淡出效果
                float alpha = 1.0f;
                if (elapsed > MESSAGE_DURATION - 500) {
                    alpha = (MESSAGE_DURATION - elapsed) / 500.0f;
                }

                int color = ((int)(alpha * 255) << 24) | 0xFFFFFF;
                int msgWidth = fontRenderer.getStringWidth(currentMessage);
                int x = (screenWidth - msgWidth) / 2;
                int msgY = resolution.getScaledHeight() / 4;

                // 背景
                net.minecraft.client.gui.Gui.drawRect(
                    x - 5, msgY - 3,
                    x + msgWidth + 5, msgY + 12,
                    ((int)(alpha * 180) << 24)
                );

                fontRenderer.drawStringWithShadow(currentMessage, x, msgY, color);
            } else {
                currentMessage = "";
            }
        }
    }

    /**
     * 格式化时长显示
     */
    private String formatDuration(long millis) {
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;

        if (minutes > 0) {
            return String.format("%d:%02d", minutes, seconds);
        } else {
            return String.format("%ds", seconds);
        }
    }
}
