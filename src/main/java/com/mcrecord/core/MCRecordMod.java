package com.mcrecord.core;

import com.mcrecord.core.config.ModConfig;
import com.mcrecord.core.proxy.CommonProxy;
import com.mcrecord.input.InputRecorder;
import com.mcrecord.screen.ScreenRecorder;
import com.mcrecord.storage.RecordStorage;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * MC Record Mod - 主模组类
 * 用于记录Minecraft游戏中的键盘鼠标操作和屏幕录制
 *
 * 模块架构:
 * - core: 核心模块，负责mod初始化和配置管理
 * - input: 输入记录模块，捕获键盘/鼠标事件
 * - screen: 录屏模块，截图/视频录制
 * - storage: 数据存储模块，保存/读取记录数据
 * - gui: 用户界面模块
 * - playback: 回放模块（未来扩展）
 */
@Mod(modid = MCRecordMod.MOD_ID, name = MCRecordMod.MOD_NAME, version = MCRecordMod.VERSION,
     clientSideOnly = true, acceptedMinecraftVersions = "[1.12.2]")
public class MCRecordMod {

    public static final String MOD_ID = "mcrecord";
    public static final String MOD_NAME = "MC Record";
    public static final String VERSION = "1.0.0";

    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Mod.Instance(MOD_ID)
    public static MCRecordMod instance;

    @SidedProxy(clientSide = "com.mcrecord.core.proxy.ClientProxy",
                serverSide = "com.mcrecord.core.proxy.CommonProxy")
    public static CommonProxy proxy;

    // 核心组件引用
    private InputRecorder inputRecorder;
    private ScreenRecorder screenRecorder;
    private RecordStorage recordStorage;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        LOGGER.info("MC Record Mod 预初始化...");

        // 初始化配置
        ModConfig.init(event.getSuggestedConfigurationFile());

        // 初始化存储模块
        recordStorage = new RecordStorage(event.getModConfigurationDirectory());

        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        LOGGER.info("MC Record Mod 初始化...");

        // 初始化输入记录器
        inputRecorder = new InputRecorder(recordStorage);
        MinecraftForge.EVENT_BUS.register(inputRecorder);

        // 初始化屏幕录制器
        screenRecorder = new ScreenRecorder(recordStorage);
        MinecraftForge.EVENT_BUS.register(screenRecorder);

        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        LOGGER.info("MC Record Mod 初始化完成!");
        proxy.postInit(event);
    }

    // Getter方法供其他模块访问
    public InputRecorder getInputRecorder() {
        return inputRecorder;
    }

    public ScreenRecorder getScreenRecorder() {
        return screenRecorder;
    }

    public RecordStorage getRecordStorage() {
        return recordStorage;
    }
}
