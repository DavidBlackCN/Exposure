<div align="center">
  <img src="https://raw.githubusercontent.com/mortuusars/resources/main/media/exposure/main.png" width="225">
  <a href="https://modrinth.com/mod/exposure-unofficial"><img src="https://img.shields.io/modrinth/dt/hB899VmG?logo=modrinth&label=&suffix=%20&style=flat&color=242629&labelColor=5ca424&logoColor=1c1c1c" alt="modrinth"></a>
  <br>
</div>

<h1></h1>

<div align="center">
  <h3>[Unofficial]Camera mod for Minecraft with focus on process and aesthetics</h3>
  <a href="https://modrinth.com/mod/exposure-unofficial">Wiki</a>
</div>

## Fabric 26.3 · HanLax/26.3

本分支从 [HanLax93/Exposure 的 0.1.3 源码](https://github.com/HanLax93/Exposure/commit/c092fa7178e32a2a7387007aa64b90b9ac5ef9cb) 建立，合入了 DavidBlackCN 旧版 26.3 的 REI 集成、资源和输入修复，并适配了原作者 1.21.1 分支至 Exposure 1.9.21 的相机修复。

安装 REI 后，可以查看黑白和彩色照片打印、照片堆叠与拆分，以及相框说明。多人游戏中，客户端和服务端都安装 REI 时，服务端的胶卷冲洗、照片复制等特殊配方也会同步到查看器。没有对应的 REI 配方显示时，Exposure 会保留自己的物品提示。

开发环境使用 Java 25。在此目录执行 `.\gradlew.bat build` 构建，Fabric 发布包生成在 `fabric/build/libs/`。运行 `.\gradlew.bat :fabric:runClient -Precipe_viewer=rei` 可检查 REI 集成，`recipe_viewer` 也可选 `none`、`jei`（默认）或 `both`。
