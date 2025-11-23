package com.mcrecord.gui;

import com.mcrecord.core.MCRecordMod;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

/**
 * 按键绑定管理
 * 注册和处理模组的快捷键
 */
public class KeyBindings {

    private static final String KEY_CATEGORY = "key.category.mcrecord";

    // 按键绑定
    public static KeyBinding keyToggleRecording;
    public static KeyBinding keyToggleScreenRecording;
    public static KeyBinding keyOpenGui;

    /**
     * 初始化并注册所有按键绑定
     */
    public static void init() {
        // 创建按键绑定
        keyToggleRecording = new KeyBinding(
            "key.mcrecord.toggle_recording",
            Keyboard.KEY_F6,
            KEY_CATEGORY
        );

        keyToggleScreenRecording = new KeyBinding(
            "key.mcrecord.toggle_screen_recording",
            Keyboard.KEY_F7,
            KEY_CATEGORY
        );

        keyOpenGui = new KeyBinding(
            "key.mcrecord.open_gui",
            Keyboard.KEY_F8,
            KEY_CATEGORY
        );

        // 注册按键
        ClientRegistry.registerKeyBinding(keyToggleRecording);
        ClientRegistry.registerKeyBinding(keyToggleScreenRecording);
        ClientRegistry.registerKeyBinding(keyOpenGui);

        // 注册事件监听器
        MinecraftForge.EVENT_BUS.register(new KeyInputHandler());

        MCRecordMod.LOGGER.info("按键绑定已注册");
    }

    /**
     * 按键输入处理器
     */
    public static class KeyInputHandler {

        @SubscribeEvent
        public void onKeyInput(InputEvent.KeyInputEvent event) {
            // 切换输入录制
            if (keyToggleRecording.isPressed()) {
                MCRecordMod.instance.getInputRecorder().toggleRecording();

                boolean recording = MCRecordMod.instance.getInputRecorder().isRecording();
                String status = recording ? "开始" : "停止";
                MCRecordMod.LOGGER.info("输入录制已{}", status);

                // 显示提示消息
                RecordingOverlay.showMessage("输入录制: " + (recording ? "开始" : "停止"));
            }

            // 切换屏幕录制
            if (keyToggleScreenRecording.isPressed()) {
                MCRecordMod.instance.getScreenRecorder().toggleRecording();

                boolean recording = MCRecordMod.instance.getScreenRecorder().isRecording();
                String status = recording ? "开始" : "停止";
                MCRecordMod.LOGGER.info("屏幕录制已{}", status);

                // 显示提示消息
                RecordingOverlay.showMessage("屏幕录制: " + (recording ? "开始" : "停止"));
            }

            // 打开GUI（预留）
            if (keyOpenGui.isPressed()) {
                // TODO: 打开录制管理GUI
                MCRecordMod.LOGGER.info("GUI功能尚未实现");
                RecordingOverlay.showMessage("GUI功能开发中...");
            }
        }
    }
}
