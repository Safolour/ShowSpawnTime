# ShowSpawnTime Fabric 26.1.2 / 26.2

这是 ShowSpawnTime 面向 Minecraft 26.1.2 和 26.2 的独立 Fabric 工程。

1.21.5～1.21.11 仍由原仓库 `ShowSpawnTime-2.0` 维护。本仓库改用官方 Mojmap 和 Java 25，HUD 走 `HudElementRegistry`，不再和 Yarn 多版本构建混在一起。

26.1.2 与 26.2 共用 `src/main`，版本差异代码分别放在 `src/26.1.2` 和 `src/26.2`。发布时必须按版本分别干净构建，不要混用两个 JAR。

## 构建

需要 Java 25。PowerShell 里 `-Pminecraft_version` 必须加引号，否则 `26.1.2` 会被当成数字。

默认目标为 Minecraft 26.2：

```bash
./gradlew clean build
```

构建 26.1.2：

```bash
./gradlew clean build "-Pminecraft_version=26.1.2"
```

产物位于 `build/libs`：

| 文件 | Minecraft 版本 | Fabric API |
|---|---|---|
| `ShowSpawnTime-2.1.1+26.1.2.jar` | 26.1.2 | `0.155.2+26.1.2` 或更新 |
| `ShowSpawnTime-2.1.1+26.2.jar` | 26.2 | `0.159.0+26.2` 或更新 |

## 安装

1. 安装对应 Minecraft 版本的 Fabric Loader 0.19.3。
2. 安装对应版本的 Fabric API。
3. 将匹配版本的 JAR 放入实例的 `mods` 文件夹。
4. 不要同时安装 1.21.x 的 ShowSpawnTime JAR，也不要同时安装 26.1.2 和 26.2 两个 JAR。

## 使用

命令和按键与 1.21.x 版本相同：`/sstconfig`、`/ssthud`、`/sst` 等。

Minecraft、Fabric、Hypixel 均属于各自权利人。本项目与 Mojang、Microsoft 或 Hypixel 无官方关联。
