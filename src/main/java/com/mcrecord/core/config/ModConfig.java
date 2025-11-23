package com.mcrecord.core.config;

import com.mcrecord.core.MCRecordMod;
import net.minecraftforge.common.config.Configuration;

import java.io.File;

/**
 * 模组配置管理类
 * 管理所有可配置的选项
 */
public class ModConfig {

    private static Configuration config;

    // 输入记录配置
    public static boolean enableKeyboardRecording = true;
    public static boolean enableMouseRecording = true;
    public static boolean enableMouseMovementRecording = false; // 鼠标移动记录（数据量大，默认关闭）

    // 屏幕录制配置
    public static boolean enableScreenRecording = true;
    public static int screenshotInterval = 1000; // 截图间隔（毫秒）
    public static int maxScreenshotsPerSession = 3600; // 每次会话最大截图数
    public static String screenshotFormat = "PNG"; // 截图格式: PNG, JPG
    public static int jpegQuality = 80; // JPEG质量 (1-100)

    // 存储配置
    public static String recordingDirectory = "recordings"; // 录制文件保存目录
    public static boolean compressRecordings = true; // 是否压缩录制文件

    // 按键绑定配置
    public static String toggleRecordingKey = "R"; // 开始/停止录制的按键

    public static void init(File configFile) {
        config = new Configuration(configFile);
        loadConfig();
    }

    public static void loadConfig() {
        try {
            config.load();

            // 输入记录配置
            enableKeyboardRecording = config.getBoolean("enableKeyboardRecording",
                "input", true, "是否启用键盘记录");
            enableMouseRecording = config.getBoolean("enableMouseRecording",
                "input", true, "是否启用鼠标点击记录");
            enableMouseMovementRecording = config.getBoolean("enableMouseMovementRecording",
                "input", false, "是否启用鼠标移动记录（数据量较大）");

            // 屏幕录制配置
            enableScreenRecording = config.getBoolean("enableScreenRecording",
                "screen", true, "是否启用屏幕录制");
            screenshotInterval = config.getInt("screenshotInterval",
                "screen", 1000, 100, 10000, "截图间隔（毫秒）");
            maxScreenshotsPerSession = config.getInt("maxScreenshotsPerSession",
                "screen", 3600, 100, 36000, "每次会话最大截图数量");
            screenshotFormat = config.getString("screenshotFormat",
                "screen", "PNG", "截图格式: PNG 或 JPG");
            jpegQuality = config.getInt("jpegQuality",
                "screen", 80, 1, 100, "JPEG质量 (1-100)");

            // 存储配置
            recordingDirectory = config.getString("recordingDirectory",
                "storage", "recordings", "录制文件保存目录");
            compressRecordings = config.getBoolean("compressRecordings",
                "storage", true, "是否压缩录制文件");

        } catch (Exception e) {
            MCRecordMod.LOGGER.error("加载配置文件失败", e);
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }

    public static void saveConfig() {
        if (config != null) {
            config.save();
        }
    }
}
