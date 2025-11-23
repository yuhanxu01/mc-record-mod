package com.mcrecord.screen;

import com.mcrecord.core.MCRecordMod;
import com.mcrecord.core.config.ModConfig;
import com.mcrecord.storage.RecordStorage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.IntBuffer;
import java.util.Iterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 屏幕录制器
 * 负责定时截取游戏屏幕并保存
 */
public class ScreenRecorder {

    private final RecordStorage storage;
    private final ExecutorService saveExecutor; // 异步保存线程池

    private boolean isRecording = false;
    private long recordingStartTime = 0;
    private long lastScreenshotTime = 0;
    private int screenshotCount = 0;
    private File currentSessionFolder;

    // 复用的缓冲区
    private IntBuffer pixelBuffer;
    private int[] pixelArray;
    private int lastWidth = 0;
    private int lastHeight = 0;

    public ScreenRecorder(RecordStorage storage) {
        this.storage = storage;
        this.saveExecutor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "MCRecord-ScreenSaver");
            t.setDaemon(true);
            return t;
        });
    }

    /**
     * 开始屏幕录制
     */
    public void startRecording() {
        if (!isRecording) {
            isRecording = true;
            recordingStartTime = System.currentTimeMillis();
            lastScreenshotTime = 0;
            screenshotCount = 0;
            currentSessionFolder = storage.createScreenshotSessionFolder(recordingStartTime);
            MCRecordMod.LOGGER.info("屏幕录制已开始，保存到: {}", currentSessionFolder.getAbsolutePath());
        }
    }

    /**
     * 停止屏幕录制
     */
    public void stopRecording() {
        if (isRecording) {
            isRecording = false;
            MCRecordMod.LOGGER.info("屏幕录制已停止，共截取 {} 张图片", screenshotCount);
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
     * 每帧检查是否需要截图
     */
    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (!isRecording || !ModConfig.enableScreenRecording) {
            return;
        }

        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        // 检查是否达到最大截图数
        if (screenshotCount >= ModConfig.maxScreenshotsPerSession) {
            MCRecordMod.LOGGER.warn("已达到最大截图数量限制，自动停止屏幕录制");
            stopRecording();
            return;
        }

        long currentTime = System.currentTimeMillis();
        long elapsed = currentTime - recordingStartTime;

        // 检查是否到达截图间隔
        if (elapsed - lastScreenshotTime >= ModConfig.screenshotInterval) {
            lastScreenshotTime = elapsed;
            captureScreen(elapsed);
        }
    }

    /**
     * 截取当前屏幕
     */
    private void captureScreen(long timestamp) {
        Minecraft mc = Minecraft.getMinecraft();
        Framebuffer framebuffer = mc.getFramebuffer();

        int width = mc.displayWidth;
        int height = mc.displayHeight;

        // 检查是否需要重新分配缓冲区
        if (width != lastWidth || height != lastHeight) {
            pixelBuffer = BufferUtils.createIntBuffer(width * height);
            pixelArray = new int[width * height];
            lastWidth = width;
            lastHeight = height;
        }

        // 读取帧缓冲区像素
        pixelBuffer.clear();

        if (OpenGlHelper.isFramebufferEnabled()) {
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, framebuffer.framebufferTexture);
            GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, pixelBuffer);
        } else {
            GL11.glReadPixels(0, 0, width, height, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, pixelBuffer);
        }

        pixelBuffer.get(pixelArray);

        // 复制像素数据供异步保存使用
        final int[] pixels = pixelArray.clone();
        final int w = width;
        final int h = height;
        final long ts = timestamp;
        final int index = screenshotCount;
        final File folder = currentSessionFolder;

        screenshotCount++;

        // 异步保存图片
        saveExecutor.submit(() -> saveScreenshot(pixels, w, h, ts, index, folder));
    }

    /**
     * 保存截图到文件（在后台线程执行）
     */
    private void saveScreenshot(int[] pixels, int width, int height, long timestamp, int index, File folder) {
        try {
            // 创建BufferedImage并处理像素
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

            // 翻转图像并转换像素格式
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int srcIndex = (height - 1 - y) * width + x;
                    int pixel = pixels[srcIndex];

                    // BGRA -> RGB
                    int r = (pixel >> 16) & 0xFF;
                    int g = (pixel >> 8) & 0xFF;
                    int b = pixel & 0xFF;

                    image.setRGB(x, y, (r << 16) | (g << 8) | b);
                }
            }

            // 确定文件名和格式
            String format = ModConfig.screenshotFormat.toUpperCase();
            String extension = format.equals("JPG") || format.equals("JPEG") ? "jpg" : "png";
            String filename = String.format("frame_%06d_%08d.%s", index, timestamp, extension);
            File outputFile = new File(folder, filename);

            // 保存图像
            if (extension.equals("jpg")) {
                saveJpeg(image, outputFile, ModConfig.jpegQuality / 100.0f);
            } else {
                ImageIO.write(image, "PNG", outputFile);
            }

            MCRecordMod.LOGGER.debug("已保存截图: {}", filename);

        } catch (Exception e) {
            MCRecordMod.LOGGER.error("保存截图失败", e);
        }
    }

    /**
     * 以指定质量保存JPEG图像
     */
    private void saveJpeg(BufferedImage image, File file, float quality) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        if (!writers.hasNext()) {
            throw new IOException("No JPEG writer available");
        }

        ImageWriter writer = writers.next();
        ImageWriteParam param = writer.getDefaultWriteParam();
        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(quality);

        try (ImageOutputStream ios = ImageIO.createImageOutputStream(file)) {
            writer.setOutput(ios);
            writer.write(null, new IIOImage(image, null, null), param);
        } finally {
            writer.dispose();
        }
    }

    /**
     * 获取当前截图数量
     */
    public int getScreenshotCount() {
        return screenshotCount;
    }

    /**
     * 获取录制持续时间
     */
    public long getRecordingDuration() {
        if (!isRecording) {
            return 0;
        }
        return System.currentTimeMillis() - recordingStartTime;
    }

    /**
     * 关闭资源
     */
    public void shutdown() {
        saveExecutor.shutdown();
    }
}
