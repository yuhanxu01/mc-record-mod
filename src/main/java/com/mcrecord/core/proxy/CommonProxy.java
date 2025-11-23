package com.mcrecord.core.proxy;

import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/**
 * 通用代理类
 * 处理服务端和客户端共同的初始化逻辑
 */
public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        // 通用预初始化
    }

    public void init(FMLInitializationEvent event) {
        // 通用初始化
    }

    public void postInit(FMLPostInitializationEvent event) {
        // 通用后初始化
    }
}
