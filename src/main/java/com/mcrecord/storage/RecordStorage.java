package com.mcrecord.storage;

import com.mcrecord.core.MCRecordMod;
import com.mcrecord.core.config.ModConfig;
import com.mcrecord.input.data.InputEvent;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.zip.GZIPOutputStream;

/**
 * 录制数据存储管理器
 * 负责保存和读取录制数据
 */
public class RecordStorage {

    private final File baseDirectory;
    private final SimpleDateFormat dateFormat;

    public RecordStorage(File configDirectory) {
        this.baseDirectory = new File(configDirectory.getParentFile(), ModConfig.recordingDirectory);
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");

        // 确保基础目录存在
        if (!baseDirectory.exists()) {
            baseDirectory.mkdirs();
        }

        MCRecordMod.LOGGER.info("录制文件存储目录: {}", baseDirectory.getAbsolutePath());
    }

    /**
     * 为新的录制会话创建目录
     */
    public File createSessionFolder(long startTime) {
        String folderName = "session_" + dateFormat.format(new Date(startTime));
        File sessionFolder = new File(baseDirectory, folderName);
        sessionFolder.mkdirs();
        return sessionFolder;
    }

    /**
     * 为截图会话创建目录
     */
    public File createScreenshotSessionFolder(long startTime) {
        String folderName = "session_" + dateFormat.format(new Date(startTime));
        File sessionFolder = new File(baseDirectory, folderName);
        File screenshotsFolder = new File(sessionFolder, "screenshots");
        screenshotsFolder.mkdirs();
        return screenshotsFolder;
    }

    /**
     * 保存输入事件到文件
     */
    public void saveInputEvents(List<InputEvent> events, long startTime) {
        if (events.isEmpty()) {
            MCRecordMod.LOGGER.info("没有输入事件需要保存");
            return;
        }

        File sessionFolder = createSessionFolder(startTime);
        String filename = ModConfig.compressRecordings ? "inputs.json.gz" : "inputs.json";
        File outputFile = new File(sessionFolder, filename);

        try {
            OutputStream outputStream;
            if (ModConfig.compressRecordings) {
                outputStream = new GZIPOutputStream(new FileOutputStream(outputFile));
            } else {
                outputStream = new FileOutputStream(outputFile);
            }

            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, "UTF-8"))) {
                writer.write("{\n");
                writer.write("  \"version\": \"" + MCRecordMod.VERSION + "\",\n");
                writer.write("  \"startTime\": " + startTime + ",\n");
                writer.write("  \"eventCount\": " + events.size() + ",\n");
                writer.write("  \"events\": [\n");

                for (int i = 0; i < events.size(); i++) {
                    writer.write("    " + events.get(i).toJson());
                    if (i < events.size() - 1) {
                        writer.write(",");
                    }
                    writer.write("\n");
                }

                writer.write("  ]\n");
                writer.write("}\n");
            }

            MCRecordMod.LOGGER.info("输入事件已保存到: {}", outputFile.getAbsolutePath());

            // 同时保存一个可读的日志文件
            saveReadableLog(events, sessionFolder, startTime);

        } catch (IOException e) {
            MCRecordMod.LOGGER.error("保存输入事件失败", e);
        }
    }

    /**
     * 保存可读的事件日志
     */
    private void saveReadableLog(List<InputEvent> events, File sessionFolder, long startTime) {
        File logFile = new File(sessionFolder, "inputs_readable.txt");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile))) {
            writer.write("MC Record - 输入记录日志\n");
            writer.write("========================\n");
            writer.write("开始时间: " + dateFormat.format(new Date(startTime)) + "\n");
            writer.write("事件数量: " + events.size() + "\n");
            writer.write("------------------------\n\n");

            for (InputEvent event : events) {
                writer.write(event.getDescription() + "\n");
            }

        } catch (IOException e) {
            MCRecordMod.LOGGER.error("保存可读日志失败", e);
        }
    }

    /**
     * 获取所有录制会话
     */
    public File[] getRecordingSessions() {
        File[] sessions = baseDirectory.listFiles(file ->
            file.isDirectory() && file.getName().startsWith("session_")
        );
        return sessions != null ? sessions : new File[0];
    }

    /**
     * 获取基础目录
     */
    public File getBaseDirectory() {
        return baseDirectory;
    }

    /**
     * 清理旧的录制文件（保留最近N个会话）
     */
    public void cleanupOldSessions(int keepCount) {
        File[] sessions = getRecordingSessions();
        if (sessions.length <= keepCount) {
            return;
        }

        // 按修改时间排序
        java.util.Arrays.sort(sessions, (a, b) ->
            Long.compare(b.lastModified(), a.lastModified())
        );

        // 删除旧的会话
        for (int i = keepCount; i < sessions.length; i++) {
            deleteDirectory(sessions[i]);
            MCRecordMod.LOGGER.info("已删除旧录制会话: {}", sessions[i].getName());
        }
    }

    /**
     * 递归删除目录
     */
    private void deleteDirectory(File directory) {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    deleteDirectory(file);
                } else {
                    file.delete();
                }
            }
        }
        directory.delete();
    }
}
