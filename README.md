# MC Record Mod

记录 Minecraft 游戏中信息的模组，核心功能包括键盘鼠标操作记录和屏幕录制。

## 功能特性

### 第一阶段（当前）
- **键盘输入记录** - 记录所有按键事件（按下/释放、时间戳）
- **鼠标输入记录** - 记录点击、滚轮事件
- **鼠标移动记录** - 可选，记录鼠标轨迹
- **屏幕截图** - 定时截取游戏画面
- **数据导出** - JSON 格式保存，支持压缩

### 未来计划
- GUI 管理界面
- 视频导出功能
- 操作回放功能
- 多人游戏支持

## 快捷键

| 按键 | 功能 |
|------|------|
| F6 | 开始/停止输入录制 |
| F7 | 开始/停止屏幕录制 |
| F8 | 打开录制管理器 |

## 安装

1. 安装 Minecraft Forge 1.12.2
2. 下载最新版本的 JAR 文件
3. 将 JAR 文件放入 `.minecraft/mods/` 目录
4. 启动游戏

## 开发

详细开发指南请参阅 [GUIDE_ZH.md](GUIDE_ZH.md)

### 快速开始

```bash
# 设置开发环境
./gradlew setupDecompWorkspace

# 运行客户端
./gradlew runClient

# 构建 JAR
./gradlew build
```

## 项目结构

```
com.mcrecord/
├── core/      # 核心模块（初始化、配置）
├── input/     # 输入记录模块
├── screen/    # 屏幕录制模块
├── storage/   # 数据存储模块
├── gui/       # 用户界面模块
└── playback/  # 回放模块（预留）
```

## 配置选项

配置文件位于 `.minecraft/config/mcrecord.cfg`

- `enableKeyboardRecording` - 启用键盘记录
- `enableMouseRecording` - 启用鼠标点击记录
- `enableMouseMovementRecording` - 启用鼠标移动记录
- `screenshotInterval` - 截图间隔（毫秒）
- `screenshotFormat` - 截图格式（PNG/JPG）
- `compressRecordings` - 压缩录制数据

## 许可证

MIT License
