# Exposure · Fabric 26.4

在 Minecraft 里用胶卷相机拍照，冲洗底片，再用暗房台打印照片。你可以把照片挂进相框，也可以放进相册，写下拍摄时的故事。

## 安装

使用 Minecraft **26.4**、Java **25** 和 Fabric Loader **0.20.1** 或更新版本。将以下三个模组的 Fabric 26.4 版放入 `mods` 目录。多人游戏需要客户端和服务端都安装。

- Exposure（本分支的构建产物）
- [Fabric API](https://modrinth.com/mod/fabric-api)（构建使用 0.169.3+26.4）
- [Forge Config API Port](https://modrinth.com/mod/forge-config-api-port)（26.4.2 或更高版本）

可选装 [JEI](https://modrinth.com/mod/jei) 查看照片打印和堆叠配方。请勿混装其他版本的 Exposure。

## 构建

用 JDK 25 在仓库根目录运行 `./gradlew build`（Windows 使用 `.\gradlew.bat build`）。安装包在 `fabric/build/libs/`，选择文件名不含 `-sources` 或 `-dev-shadow` 的 JAR。

本分支是 [Mortuusars 的 Exposure](https://github.com/mortuusars/Exposure) 的非官方移植，基于 [HanLax93 的 26.3 版](https://github.com/HanLax93/Exposure/tree/26.3) 和 [DavidBlackCN 的后续修复](https://github.com/DavidBlackCN/Exposure/tree/HanLax/26.3)。采用 [MIT 许可](LICENSE.md)。
