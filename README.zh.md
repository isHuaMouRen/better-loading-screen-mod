# 更好的加载屏幕

[English](/README.md) | **简体中文**

---

此 Mod 彻底重构了原版游戏传统的存档加载界面，将其替换为更具现代感的全新加载动画与 UI。

![1](docs/1.png)

_(包含优雅的 LOADING 文本提示、实时进度百分比以及平滑的加载动画)_

此外，该优化界面同样完美支持玩家在切换维度（如进入下界、末地）时的加载过程，带来全程无缝、统一的视觉体验。

本仓库按 Minecraft 版本组织源码，当前版本位于 `26.3/`。
在仓库根目录运行 `./gradlew build` 即可构建所有已配置的版本。

## 依赖

* **必要依赖**
  + [Cloth Config API](https://modrinth.com/mod/cloth-config): >= 26.3.159
* **可选依赖**
  + [Mod Menu](https://modrinth.com/mod/modmenu): >= 21.0.0
* **已内置依赖**
  + [Gridium](https://modrinth.com/mod/gridium): >= 1.0.1+26.3

如果你不添加 `Mod Menu` 模组，你将无法打开配置页面
