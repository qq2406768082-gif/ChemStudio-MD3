# ChemStudio · 化学实验室 (Android Material Design 3)

[![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0-red.svg)](LICENSE)

基于 **Kotlin + Jetpack Compose + Material Design 3** 构建的离线原生 Android 化学工具库应用，严格遵循 [lwhhz/Android-MD3-Knowledge](https://github.com/lwhhz/Android-MD3-Knowledge)（2026-12 核验基线）。

## 核心功能

- **交互式元素周期表（118 种 IUPAC 元素）**
  - 标准 18 列周期表网格 + 列表双视图切换，支持中文名、英文名、符号、原子序数实时搜索与 10 类元素 `FilterChip` 筛选。
  - 元素详情页内置动态 **玻尔电子层轨道画布**（支持无障碍减少动效暂停），宽屏（Expanded+）自动展开双栏详情。
- **2D 化学结构绘图板**
  - 点按放原子、从原子拖拉按 30° 自然键角吸附成键、点键循环切换单/双/三键、苯环模板印章、原子移动、橡皮擦、撤销/重做及可撤销清空保护。
  - 实时自动补全隐式氢，计算 **Hill 分子式、摩尔质量与不饱和度 (Ω)**，内置苯环、阿司匹林、苯酚、乙醇、乙酸预设，并支持一键生成 **3D 分子视图**。
- **3D 分子结构浏览器**
  - 内置 10 种精确三维笛卡尔坐标分子（苯、咖啡因、金刚烷骨架、水、甲烷、乙醇、氨、硫酸、二氧化碳、乙炔）+ 2D 绘图实时转换模型。
  - 纯 Kotlin 透视投影与深度排序着色渲染（径向高光球体 + 标准 CPK 配色），支持单指旋转、双指缩放、双击复位、自动旋转与 **球棍 / 空间填充 / 线框** 三种渲染模式。
- **化学工具箱与实验室速查**
  - **摩尔质量解析器**：支持嵌套括号 `()`/`[]` 与结晶水（如 `CuSO4·5H2O`、`K4[Fe(CN)6]`），配合 `LinearWavyProgressIndicator` 展示质量分数。
  - **化学方程式配平器**：基于精确有理数高斯-若尔当消元自动求解最小正整数计量系数并核验左右原子守恒。
  - **溶液配制与 pH 换算**：$m = c \cdot V \cdot M$、$c_1 V_1 = c_2 V_2$ 稀释计算及 0–14 交互式 pH / pOH / $[H^+]$ / $[OH^-]$ 滑块。
  - **实验速查**：基本物化常数、酸碱指示剂变色范围与常见离子溶解性规律。

## 技术栈与 MD3 规范基线

- **Gradle**: `9.8.1` | **AGP**: `9.4.1`（内建 Kotlin） | **Kotlin**: `2.3.21`
- **Compose BOM**: `2026.12.00`（Compose `1.13.1` Stable + Material 3 `1.5.0` Stable）
- **SDK**: `compileSdk = 37` (`compileSdkMinor = 2`), `minSdk = 26`, `targetSdk = 37`
- **设计系统合规**：
  - 完整浅/深色科学蓝青色调板 + 三路径 Material You 动态色回退 + `LocalChemColors` 化学扩展语义色对
  - MD3 十档圆角体系（1.5.0 八槽位 `Shapes` + `ChemShapeTokens`）与 4dp 间距令牌
  - Expressive / Standard 弹簧动效方案可切换，使用 `HorizontalFloatingToolbar`、`LinearWavyProgressIndicator`、`rememberSliderState` 等 1.5.0 稳定 API（零弃用警告）
  - `enableEdgeToEdge()` + 五档窗口宽度断点自适应导航（`NavigationBar` ↔ `NavigationRail`）+ 类型安全路由

## 本地构建与测试

```bash
# 运行单元测试（覆盖 118 元素、公式解析、方程式配平、2D→3D 与 3D 变换）
./gradlew :app:testDebugUnitTest

# 构建 Debug APK
./gradlew :app:assembleDebug
```

## 许可证

本项目采用 **MIT + NO CLAUDE License (`MITNC-1.0`)**（`SPDX-License-Identifier: LicenseRef-MITNC-1.0`），详情见 [LICENSE](LICENSE)。
