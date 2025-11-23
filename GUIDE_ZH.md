# MC Record Mod 开发指南

## 目录
1. [环境准备](#环境准备)
2. [项目结构](#项目结构)
3. [编译与运行](#编译与运行)
4. [打包发布](#打包发布)
5. [开发指南](#开发指南)
6. [常见问题](#常见问题)

---

## 环境准备

### 必需软件

1. **Java Development Kit (JDK) 8**
   - 下载地址: https://adoptium.net/
   - 注意：Minecraft 1.12.2 只支持 Java 8，不要使用更高版本
   - 安装后设置环境变量 `JAVA_HOME`

2. **集成开发环境 (IDE)**
   - 推荐 IntelliJ IDEA（社区版免费）
   - 或 Eclipse

3. **Git**（可选但推荐）
   - 用于版本控制

### 环境验证

打开终端/命令提示符，运行：
```bash
java -version
# 应显示 1.8.x

javac -version
# 应显示 1.8.x
```

---

## 项目结构

```
mc-record-mod/
├── build.gradle              # Gradle 构建配置
├── settings.gradle           # Gradle 设置
├── gradle.properties         # Gradle 属性
├── gradlew                   # Linux/Mac Gradle 包装器
├── gradlew.bat               # Windows Gradle 包装器
├── src/
│   └── main/
│       ├── java/
│       │   └── com/mcrecord/
│       │       ├── core/           # 核心模块
│       │       │   ├── MCRecordMod.java      # 主类
│       │       │   ├── config/               # 配置管理
│       │       │   └── proxy/                # 代理类
│       │       ├── input/          # 输入记录模块
│       │       │   ├── InputRecorder.java    # 输入记录器
│       │       │   └── data/                 # 数据类
│       │       ├── screen/         # 屏幕录制模块
│       │       │   └── ScreenRecorder.java   # 屏幕录制器
│       │       ├── storage/        # 数据存储模块
│       │       │   └── RecordStorage.java    # 存储管理
│       │       ├── gui/            # 用户界面模块
│       │       │   ├── KeyBindings.java      # 按键绑定
│       │       │   └── RecordingOverlay.java # HUD 叠加层
│       │       └── playback/       # 回放模块（预留）
│       │           └── PlaybackEngine.java
│       └── resources/
│           ├── mcmod.info          # Mod 元数据
│           ├── pack.mcmeta         # 资源包元数据
│           └── assets/mcrecord/
│               └── lang/           # 语言文件
│                   ├── en_us.lang
│                   └── zh_cn.lang
└── run/                      # 运行时目录（自动生成）
```

---

## 编译与运行

### 首次设置

1. **下载 Gradle Wrapper**

   首先，你需要获取 Gradle Wrapper。在项目根目录执行：

   ```bash
   # Linux/Mac
   gradle wrapper --gradle-version 4.10.3

   # 或者如果你没有安装 gradle，从 Forge 官方 MDK 下载：
   # https://files.minecraftforge.net/maven/net/minecraftforge/forge/1.12.2-14.23.5.2860/forge-1.12.2-14.23.5.2860-mdk.zip
   ```

2. **设置开发环境**

   ```bash
   # Linux/Mac
   ./gradlew setupDecompWorkspace

   # Windows
   gradlew.bat setupDecompWorkspace
   ```

   这一步会下载 Minecraft 源代码和 Forge，可能需要较长时间（10-30分钟）。

3. **生成 IDE 项目文件**

   对于 IntelliJ IDEA：
   ```bash
   ./gradlew idea
   ```

   对于 Eclipse：
   ```bash
   ./gradlew eclipse
   ```

### 在开发环境中运行

```bash
# 启动 Minecraft 客户端（开发模式）
./gradlew runClient

# 启动 Minecraft 服务端（如需要）
./gradlew runServer
```

### 重新编译

代码修改后，IDE 通常会自动编译。如需手动编译：

```bash
./gradlew build
```

---

## 打包发布

### 构建 JAR 文件

```bash
./gradlew build
```

构建完成后，JAR 文件位于：
```
build/libs/mcrecord-1.0.0.jar
```

### 安装到游戏

1. 确保已安装 Minecraft Forge 1.12.2
2. 将 JAR 文件复制到 `.minecraft/mods/` 目录
3. 启动游戏

### 发布版本

发布前建议：
1. 更新 `build.gradle` 中的版本号
2. 测试所有功能
3. 生成发布版 JAR：
   ```bash
   ./gradlew build
   ```

---

## 开发指南

### Mod 生命周期

Forge Mod 有三个初始化阶段：

1. **preInit** - 配置加载、方块/物品注册
2. **init** - 配方注册、事件监听器注册
3. **postInit** - 与其他 Mod 交互

```java
@Mod.EventHandler
public void preInit(FMLPreInitializationEvent event) {
    // 读取配置文件
}

@Mod.EventHandler
public void init(FMLInitializationEvent event) {
    // 注册事件监听器
    MinecraftForge.EVENT_BUS.register(myHandler);
}

@Mod.EventHandler
public void postInit(FMLPostInitializationEvent event) {
    // 后期初始化
}
```

### 事件系统

Forge 使用事件总线系统。监听事件的方法需要：
1. 使用 `@SubscribeEvent` 注解
2. 将包含该方法的对象注册到事件总线

```java
public class MyEventHandler {
    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        // 处理按键事件
    }
}

// 注册
MinecraftForge.EVENT_BUS.register(new MyEventHandler());
```

### 常用事件类型

| 事件类 | 说明 |
|--------|------|
| `InputEvent.KeyInputEvent` | 键盘输入 |
| `InputEvent.MouseInputEvent` | 鼠标输入 |
| `TickEvent.ClientTickEvent` | 客户端每 tick |
| `TickEvent.RenderTickEvent` | 渲染每帧 |
| `RenderGameOverlayEvent` | HUD 渲染 |

### 配置系统

使用 Forge 的配置 API：

```java
Configuration config = new Configuration(configFile);
config.load();

boolean myOption = config.getBoolean(
    "optionName",     // 配置项名称
    "category",       // 分类
    true,             // 默认值
    "描述说明"        // 注释
);

config.save();
```

### 按键绑定

```java
KeyBinding myKey = new KeyBinding(
    "key.mymod.action",  // 翻译键
    Keyboard.KEY_R,      // 默认按键
    "key.category.mymod" // 分类
);

ClientRegistry.registerKeyBinding(myKey);

// 检测按键
if (myKey.isPressed()) {
    // 执行操作
}
```

---

## 常见问题

### Q: 构建失败，提示找不到 Forge？

确保网络连接正常，Forge 需要从 Maven 仓库下载。如果在中国，可能需要配置代理或使用镜像：

```gradle
// 在 build.gradle 的 repositories 中添加
maven { url = 'https://maven.aliyun.com/repository/public' }
```

### Q: 运行时提示 Java 版本错误？

确保使用 Java 8。检查 `JAVA_HOME` 环境变量，或在 `gradle.properties` 中指定：
```
org.gradle.java.home=/path/to/jdk8
```

### Q: IDE 无法识别 Minecraft 类？

重新运行：
```bash
./gradlew --refresh-dependencies setupDecompWorkspace idea
```

### Q: 如何调试？

1. 在 IDE 中设置断点
2. 使用 Debug 模式运行 `runClient` 任务
3. 或使用 `MCRecordMod.LOGGER` 输出日志

### Q: 录制文件保存在哪里？

默认保存在 `.minecraft/recordings/` 目录下，每次录制会创建一个以时间戳命名的文件夹。

---

## 快捷键说明

| 按键 | 功能 |
|------|------|
| F6 | 开始/停止输入录制 |
| F7 | 开始/停止屏幕录制 |
| F8 | 打开录制管理器（开发中） |

---

## 下一步开发计划

1. **GUI 界面** - 录制管理、设置界面
2. **视频导出** - 将截图序列转换为视频
3. **回放功能** - 根据录制数据回放操作
4. **网络同步** - 多人游戏录制支持

---

## 参考资源

- [Forge 官方文档](https://mcforge.readthedocs.io/)
- [Forge 社区 Wiki](https://forge.gemwire.uk/wiki/)
- [LWJGL 文档](https://www.lwjgl.org/guide)
- [Minecraft 源码（通过 MCP）](http://www.modcoderpack.com/)

如有问题，欢迎在项目 Issues 中反馈！
